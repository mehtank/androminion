package com.vdom.core;

import static org.junit.Assert.*;

import org.junit.Test;

import com.vdom.comms.Comms;
import com.vdom.comms.Event;
import com.vdom.comms.Event.EType;
import com.vdom.comms.Event.EventObject;
import com.vdom.comms.EventHandler;
import com.vdom.comms.GameStatus;
import com.vdom.players.VDomPlayerGrandmaster;

/**
 * Verifies integrated multiplayer server configuration (custom server port, custom player base port,
 * multi-human CountDownLatch handshake) and GameStatus Favors transmission.
 */
public class MultiplayerAndFavorsTest {

    @Test
    public void testGameStatusFavorsField() {
        GameStatus gs = new GameStatus();
        assertEquals(-1, gs.sunTokens);
        int[] favors = new int[] { 3, 5 };
        gs.setFavors(favors);
        gs.setSunTokens(5);
        assertNotNull(gs.favors);
        assertArrayEquals(favors, gs.favors);
        assertEquals(5, gs.sunTokens);
    }

    @Test
    public void testConfigurableMultiplayerServerHandshake() throws Exception {
        int testServerPort = 18251;
        int testBasePort = 19255;

        VDomServer.setServerPort(testServerPort);
        VDomServer.setRemoteBasePort(testBasePort);
        VDomServer.main(new String[] {
            "Grandmaster (AI)", VDomPlayerGrandmaster.class.getName()
        });

        try {
            assertNotNull("VDomServer.me should be initialized", VDomServer.me);
            assertEquals("Server should bind to configured custom port", testServerPort, VDomServer.me.getPort());

            EventHandler dummyHandler = new EventHandler() {
                @Override public boolean handle(Event e) { return false; }
                @Override public void debug(String s) {}
                @Override public void sendErrorHandler(Exception e) {}
            };

            Comms client = new Comms(dummyHandler, "localhost", testServerPort);
            try {
                // Request a 2-Human + 1-AI game so VDomServer must register BOTH RemotePlayers cleanly
                String[] startArgs = new String[] {
                    "FirstGame", "Human Player", "Human Player", "Grandmaster (AI)"
                };
                client.put_ts(new Event(EType.STARTGAME).setObject(new EventObject(startArgs)));
                Event resp = client.doWait();
                assertNotNull("Expected GAMESTATS response from VDomServer", resp);
                assertEquals(EType.GAMESTATS, resp.t);
                assertTrue("Game should be marked started", resp.b);
                assertNotNull("Player seat list should be returned", resp.o.ss);
                assertEquals("Should report 3 player slots (2 Human + 1 AI)", 3, resp.o.ss.length);

                int openSeats = 0;
                int seat1Port = 0;
                for (String seat : resp.o.ss) {
                    assertFalse("Seat label should not contain 'null': " + seat, seat.contains("null"));
                    if (seat.contains("||")) {
                        openSeats++;
                        int seatPort = Integer.parseInt(seat.split("\\|\\|")[1]);
                        assertTrue("Seat port should be >= configured base port", seatPort >= testBasePort);
                        if (seat1Port == 0) seat1Port = seatPort;
                    }
                }
                assertEquals("Both Human Player seats should be open with valid ports", 2, openSeats);

                // Close lobby client just like Host's GameActivity does after GAMESTATS
                client.stop();

                // 1) Host connects to Seat 1 RemotePlayer and sends HELLO -> receives NEWGAME
                Comms player1 = new Comms(dummyHandler, "localhost", seat1Port);
                Comms player2Lobby = null;
                Comms player2 = null;
                try {
                    player1.put_ts(new Event(EType.HELLO).setString("HostAlice"));
                    Event p1NewGame = player1.doWait();
                    assertNotNull("Player 1 should receive NEWGAME", p1NewGame);
                    assertEquals(EType.NEWGAME, p1NewGame.t);
                    assertNotNull(p1NewGame.o.ng);
                    assertEquals("NEWGAME should list all 3 players immediately", 3, p1NewGame.o.ng.players.length);

                    // 2) Player 2 connects to persistent VDomServer lobby on testServerPort and sends HELLO
                    player2Lobby = new Comms(dummyHandler, "localhost", testServerPort);
                    player2Lobby.put_ts(new Event(EType.HELLO).setString("GuestBob"));
                    Event p2Stats = player2Lobby.doWait();
                    assertNotNull("Player 2 should receive GAMESTATS from persistent VDomServer", p2Stats);
                    assertEquals(EType.GAMESTATS, p2Stats.t);
                    assertTrue("Game should still be started", p2Stats.b);

                    int remainingOpenSeats = 0;
                    int seat2Port = 0;
                    boolean sawAlicePlaying = false;
                    for (String seat : p2Stats.o.ss) {
                        if (seat.contains("HostAlice") && seat.contains("(playing)")) {
                            sawAlicePlaying = true;
                        }
                        if (seat.contains("||")) {
                            remainingOpenSeats++;
                            seat2Port = Integer.parseInt(seat.split("\\|\\|")[1]);
                        }
                    }
                    assertTrue("Player 2 should see HostAlice already playing", sawAlicePlaying);
                    assertEquals("Exactly 1 seat should remain open for Player 2", 1, remainingOpenSeats);
                    assertTrue("Seat 2 port should differ from Seat 1 port", seat2Port >= testBasePort && seat2Port != seat1Port);
                    player2Lobby.stop();
                    player2Lobby = null;

                    // 3) Player 2 connects to Seat 2 RemotePlayer and sends HELLO -> receives NEWGAME
                    player2 = new Comms(dummyHandler, "localhost", seat2Port);
                    player2.put_ts(new Event(EType.HELLO).setString("GuestBob"));
                    Event p2NewGame = player2.doWait();
                    assertNotNull("Player 2 should receive NEWGAME", p2NewGame);
                    assertEquals(EType.NEWGAME, p2NewGame.t);
                    assertNotNull(p2NewGame.o.ng);
                    assertEquals(3, p2NewGame.o.ng.players.length);
                } finally {
                    if (player2 != null) player2.stop();
                    if (player2Lobby != null) player2Lobby.stop();
                    player1.stop();
                }
            } finally {
                client.stop();
            }
        } finally {
            if (VDomServer.me != null) {
                VDomServer.me.quit();
            }
            // Restore defaults
            VDomServer.setServerPort(VDomServer.DEFAULT_PORT);
            VDomServer.setRemoteBasePort(2255);
        }
    }

    @Test
    public void testStartNewGameAfterPreviousGameEnds() throws Exception {
        int testServerPort = 18351;
        int testBasePort = 19355;

        VDomServer.setServerPort(testServerPort);
        VDomServer.setRemoteBasePort(testBasePort);
        VDomServer.main(new String[] {
            "Grandmaster (AI)", VDomPlayerGrandmaster.class.getName()
        });

        EventHandler dummyHandler = new EventHandler() {
            @Override public boolean handle(Event e) { return false; }
            @Override public void debug(String s) {}
            @Override public void sendErrorHandler(Exception e) {}
        };

        try {
            // Game 1: start and join
            Comms lobby1 = new Comms(dummyHandler, "localhost", testServerPort);
            Comms p1 = null;
            try {
                lobby1.put_ts(new Event(EType.STARTGAME).setObject(new EventObject(new String[] {
                    "FirstGame", "Human Player", "Grandmaster (AI)"
                })));
                Event stats1 = lobby1.doWait();
                assertNotNull(stats1);
                assertEquals(EType.GAMESTATS, stats1.t);
                assertTrue(stats1.b);
                int port1 = Integer.parseInt(stats1.o.ss[0].split("\\|\\|")[1]);
                lobby1.stop();

                p1 = new Comms(dummyHandler, "localhost", port1);
                p1.put_ts(new Event(EType.HELLO).setString("Player1"));
                Event ng1 = p1.doWait();
                assertNotNull(ng1);
                assertEquals(EType.NEWGAME, ng1.t);

                // End Game 1 cleanly
                VDomServer.me.endGame();
            } finally {
                if (p1 != null) p1.stop();
                lobby1.stop();
            }

            // Game 2: immediately start a new game on the same server (simulating 3-dot menu -> New Game)
            Comms lobby2 = new Comms(dummyHandler, "localhost", testServerPort);
            Comms p2 = null;
            try {
                lobby2.put_ts(new Event(EType.STARTGAME).setObject(new EventObject(new String[] {
                    "FirstGame", "Human Player", "Grandmaster (AI)"
                })));
                Event stats2 = lobby2.doWait();
                assertNotNull("Second game should return GAMESTATS", stats2);
                assertEquals(EType.GAMESTATS, stats2.t);
                assertTrue("Second game should be started", stats2.b);
                int port2 = Integer.parseInt(stats2.o.ss[0].split("\\|\\|")[1]);
                lobby2.stop();

                p2 = new Comms(dummyHandler, "localhost", port2);
                p2.put_ts(new Event(EType.HELLO).setString("Player1"));
                Event ng2 = p2.doWait();
                assertNotNull("Second game should deliver NEWGAME cleanly", ng2);
                assertEquals(EType.NEWGAME, ng2.t);
                assertNotNull(ng2.o.ng);
                assertEquals(2, ng2.o.ng.players.length);
            } finally {
                if (p2 != null) p2.stop();
                lobby2.stop();
            }
        } finally {
            if (VDomServer.me != null) {
                VDomServer.me.quit();
            }
            VDomServer.setServerPort(VDomServer.DEFAULT_PORT);
            VDomServer.setRemoteBasePort(2255);
        }
    }
}

