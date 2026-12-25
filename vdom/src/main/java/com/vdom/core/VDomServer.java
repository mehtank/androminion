package com.vdom.core;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CountDownLatch;

import com.vdom.comms.Comms;
import com.vdom.comms.Event;
import com.vdom.comms.Event.EType;
import com.vdom.comms.Event.EventObject;
import com.vdom.comms.EventHandler;

// TODO(matt): On second thought, it looks like this might be fine staying in the androminion code.
// It looks like you don't need this to have a RemotePlayer talk to the Game; the point of this is
// to hook together the Androminion client to the Game code.

public class VDomServer implements EventHandler {
    private static final String TAG = "VDomServer";

    private final boolean DEBUGGING = true;

    private CountDownLatch waitingPlayers = new CountDownLatch(0);

    /**
     * This class will be run when a new game was created,
     * it is given all the arguments from the game preceded with a -
     * as well as all the player names
     *
     */

    private class GameStarter implements Runnable {
        private static final String TAG = "GameStarter";

        private String[] args;
        public GameStarter(String[] args) {
            this.args = args;
        }
        @Override
        public void run() {
            isRunning = true;
            try {
                Game.go(args, false); // don't call main(), which is only for commandline calling and catches the ExitException which /we want to handle here/.
            } catch (ExitException e) {
                debug("Game exception!");
                e.printStackTrace();
                //clean = "ExitException in Game.java\n" + e.toString();
            }
            debug("Game ended!");
            isRunning = false;
            endGame();
        }
    }

    static final String remotePlayerString = "Human Player";
    /**
     * List of all players name => classname
     */
    static final HashMap<String, String> allPlayers = new HashMap<String, String> ();
    static {
        allPlayers.put(remotePlayerString, "com.vdom.core.RemotePlayer");
        // allPlayers.put("Drew's VDom player (AI)", "com.vdom.drew.VDomPlayer@http://www.delvegames.com/DrewsVDomPlayer.jar");
        // allPlayers.put("Best yet (AI)", "net.spack.vdom.BestYet@http://earlcahill.com/myVdom.jar");
    };

    public static final int DEFAULT_PORT = 1251;
    public static int serverPort = DEFAULT_PORT;

    public static void setServerPort(int port) {
        if (port >= 1024 && port <= 65535) {
            serverPort = port;
        }
    }

    public static void setRemoteBasePort(int basePort) {
        RemotePlayer.setBasePort(basePort);
    }

    public static VDomServer me;  // will be the only instance of this class
    public static int maxPause = 3600000; // 60 minutes in ms (allows long screen-off pauses)
    static boolean debugOutput = false;

    String gameType;
    ArrayList<String> gamePlayers = new ArrayList<String>();
    ArrayList<RemotePlayer> remotePlayers = new ArrayList<RemotePlayer>();

    Thread gt;
    volatile boolean isStarted = false;
    volatile boolean isRunning = false;
    Comms comm;
    Thread commThread;
    private volatile ServerSocket lobbyServerSocket;
    private volatile boolean serverActive = false;
    private volatile int boundPort = 0;
    private volatile String boundHost = null;

    @Override
    public void debug(String str) {
        if (DEBUGGING)
            System.out.println(str);
    }
    public void error(String str) {
        System.err.println(TAG + ": " + str);
    }

    public int getPort() {
        return boundPort;
    }
    public String getHost() {
        return boundHost;
    }

    /**
     * initialize one instance of VDomServer.
     *
     * This one instance is stored in 'me'. Also
     * run me.start().
     *
     * @param args list of players 'name' 'classname'
     */
    public static void main(String[] args) {
        if (args != null) {
            for (int i = 0; i < args.length; i++) {
                if ("-port".equals(args[i]) && i + 1 < args.length) {
                    try {
                        setServerPort(Integer.parseInt(args[++i]));
                    } catch (NumberFormatException ignored) {}
                } else if ("-baseport".equals(args[i]) && i + 1 < args.length) {
                    try {
                        setRemoteBasePort(Integer.parseInt(args[++i]));
                    } catch (NumberFormatException ignored) {}
                } else if (args[i].endsWith("debug")) {
                    debugOutput = true;
                } else if (i + 1 < args.length) {
                    allPlayers.put(args[i], args[i + 1]);
                    i++;
                }
            }
        }

        if (me != null) {
            try {
                me.quit();
            } catch (Exception ignored) {}
        }
        me = new VDomServer();
        me.start();
    }

    private void start() {
        RemotePlayer.setVdomserver(this);
        connect();
    }

    private void connect() {
        try {
            ServerSocket ss = new ServerSocket();
            ss.setReuseAddress(true);
            ss.bind(new InetSocketAddress(serverPort));
            lobbyServerSocket = ss;
            boundPort = ss.getLocalPort();
            boundHost = ss.getInetAddress().getHostAddress();
            serverActive = true;

            commThread = new Thread(new Runnable() {
                @Override
                public void run() {
                    acceptLoop(ss);
                }
            }, "VDomServer-Accept-" + boundPort);
            commThread.setDaemon(true);
            commThread.start();
            debug("VDomServer listening persistently on " + boundHost + ":" + boundPort);
        } catch (IOException e) {
            e.printStackTrace();
            error("Could not start server on port " + serverPort + ": " + e.getMessage());
            lobbyServerSocket = null;
            boundPort = 0;
            boundHost = null;
            serverActive = false;
        }
    }

    private void acceptLoop(final ServerSocket ss) {
        while (serverActive && !ss.isClosed()) {
            try {
                final Socket clientSocket = ss.accept();
                Thread clientWorker = new Thread(new Runnable() {
                    @Override
                    public void run() {
                        handleClientConnection(clientSocket);
                    }
                }, "VDomServer-Client");
                clientWorker.setDaemon(true);
                clientWorker.start();
            } catch (IOException e) {
                if (serverActive && !ss.isClosed()) {
                    debug("Accept error on VDomServer: " + e.getMessage());
                }
            }
        }
    }

    private void handleClientConnection(Socket clientSocket) {
        ObjectOutputStream oos = null;
        ObjectInputStream ois = null;
        try {
            clientSocket.setSoTimeout(30000);
            oos = new ObjectOutputStream(clientSocket.getOutputStream());
            oos.flush();
            ois = new ObjectInputStream(clientSocket.getInputStream());

            while (serverActive && !clientSocket.isClosed()) {
                Object obj;
                try {
                    obj = ois.readObject();
                } catch (EOFException eof) {
                    break;
                }
                if (!(obj instanceof Event)) {
                    continue;
                }
                Event e = (Event) obj;
                if (e.t == EType.PING) {
                    oos.writeObject(new Event(EType.PONG));
                    oos.flush();
                } else if (e.t == EType.GETSERVER) {
                    oos.writeObject(new Event(EType.SERVER).setString(boundHost).setInteger(boundPort));
                    oos.flush();
                } else if (e.t == EType.STARTGAME) {
                    startGame(e.o.ss);
                    Event stats = gameStats();
                    oos.writeObject(stats);
                    oos.flush();
                } else if (e.t == EType.HELLO) {
                    Event stats = gameStats();
                    oos.writeObject(stats);
                    oos.flush();
                } else if (e.t == EType.DISCONNECT || e.t == EType.QUIT) {
                    break;
                }
            }
        } catch (Exception e) {
            debug("VDomServer client connection closed: " + e.getMessage());
        } finally {
            try { if (oos != null) oos.close(); } catch (Exception ignored) {}
            try { if (ois != null) ois.close(); } catch (Exception ignored) {}
            try { clientSocket.close(); } catch (Exception ignored) {}
        }
    }

    private void disconnect() {
        serverActive = false;
        ServerSocket ss = lobbyServerSocket;
        lobbyServerSocket = null;
        boundPort = 0;
        boundHost = null;
        if (ss != null) {
            try {
                ss.close();
            } catch (Exception ignored) {}
        }
        if (comm != null) {
            comm.stop();
            comm = null;
        }
        commThread = null;
    }

    private void reconnect() {
        disconnect();
        connect();
    }

    /**
     * returns game stats as an event
     * is sent as a reply to HELLO
     * @return
     */
    private Event gameStats() {
        Event e = new Event(EType.GAMESTATS)
                .setBoolean(isStarted);

        if (isStarted) {
            //    while (!isRunning); // WE SOLVE THIS WITH THE COUNTDOWN LATCH
            while (true) {
                try {
                    waitingPlayers.await();
                    break;
                } catch (InterruptedException ie) {}
            }
            int currentHuman = 0;
            ArrayList<String> runningStrings = new ArrayList<String>();

            synchronized (this) {
                for (String s : gamePlayers) {  // We infer gamePlayers from the Game.java-command line arguments we received via the STARTGAME event.
                    if (s.equals(remotePlayerString)) {   // the player is human
                        if (currentHuman >= remotePlayers.size()) {
                            runningStrings.add("Human player (not connected)");
                            continue;
                        }
                        RemotePlayer rp = remotePlayers.get(currentHuman++);
                        String name = "Human player";
                        String rpName = rp.getPlayerName();
                        if (rpName != null && !rpName.isEmpty())
                            name += ": " + rpName; // name is now "Human player: <chosen player name>"
                        if (rp.hasJoined())
                            runningStrings.add(name + " (playing)");
                        else if (rp.getPort() > 0)
                            runningStrings.add(name + " (seat open)||" + rp.getPort());
                        else
                            runningStrings.add(name + " (not connected)");

                    } else
                        runningStrings.add(s);
                }
            }
            // runningStrings: list of strings "Human player: <player name> (playing|seat open|not connected)"
            // (not connected) happens only in race conditions, since the RemotePlayer thread sets its port shortly after setting
            e.setString(gameType)
                    .setObject(new EventObject(runningStrings.toArray(new String[0])));
        } else {
            // TODO(matt): to be fixed.  The code that was here was dead, and we might need to
            // modify something here to get a "join game" kind of dialog.  But we'll see about that
            // later.
        }
        return e;
    }

    /**
     * Gets executed in response to the STARTGAME event
     * runs Game.main(args) as a new thread
     * @param args the event's eventobject string list
     * args[0]: gameType
     */
    private synchronized void startGame(String[] args) {
        if (isStarted) {
            endGame();
        }
        RemotePlayer.setVdomserver(this);
        RemotePlayer.resetNextPort();
        gamePlayers.clear();
        remotePlayers.clear();

        ArrayList<String> gameArgs = new ArrayList<String>();

        gameType = args[0];
        gameArgs.add("-type" + args[0]);
        if (debugOutput)
            gameArgs.add("-debug");

        int humanCount = 0;
        for (int i=1; i < args.length; i++) {
            if(!args[i].startsWith("-")) {
                if(args[i].equalsIgnoreCase(Player.RANDOM_AI)) {
                    args[i] = this.getRandomAI(args);
                }

                gamePlayers.add(args[i]);
                if (remotePlayerString.equals(args[i])) {
                    humanCount++;
                }

                gameArgs.add(allPlayers.get(args[i]));
            } else {
                gameArgs.add(args[i]);
            }
        }
        waitingPlayers = new CountDownLatch(Math.max(1, humanCount));
        isStarted = true;
        gt = new Thread(new GameStarter(gameArgs.toArray(new String[0])));
        gt.start();
        //    try {
        //        Thread.sleep(1000); // Made obsolete by CountDownLatch
        //    } catch (InterruptedException e) {}
    }

    public synchronized void registerRemotePlayer(RemotePlayer rp) {
        remotePlayers.add(rp);
        waitingPlayers.countDown();
    }
    @Override
    public boolean handle(Event e) {
        return false;
    }

    @Override
    public void sendErrorHandler(Exception e) {
        debug("Error while sending something on VDomServer: " + (e != null ? e.getMessage() : "unknown"));
    }

    public synchronized void endGame() {
        if (isStarted) {
            for (RemotePlayer rp : remotePlayers) {
                try {
                    rp.sendQuit();
                } catch (Exception e) {
                    // whatever
                }
            }

            if (isRunning && !remotePlayers.isEmpty()) {
                remotePlayers.get(0).kill_game(); // What we actually /want/ to do here: kill the vdom-thread.
            }
            gamePlayers.clear();
            remotePlayers.clear();
            gt = null;

            isStarted = false;
        }
    }

    public void quit() {
        endGame();
        disconnect();
    }
    public void say(String string) {
        for (RemotePlayer rp : remotePlayers) {
            /*
             * The following try/catch block is made obsolete by the addition of
             * sendErrorHandler to the EventHandler interface.
             */
            //            try {
            rp.comm.put_ts(new Event(Event.EType.CHAT).setString(string));
            //            } catch (Exception e) {
            //                // whatever
            //            }
        }
    }

    public String getRandomAI(final String[] args) {
        final List<String> playersInGame = new ArrayList<String>();
        final List<String> randomPlayers = new ArrayList<String>();

        for(String arg : args) {
            if(arg.contains(" (AI)")) {
                playersInGame.add(arg);
            }
        }

        for(String player : allPlayers.keySet()) {
            if(player.contains(" (AI)") && !playersInGame.contains(player)) {
                randomPlayers.add(player);
            }
        }

        final Random rand = new Random(System.currentTimeMillis());

        return randomPlayers.get(rand.nextInt(randomPlayers.size()));
    }

}
