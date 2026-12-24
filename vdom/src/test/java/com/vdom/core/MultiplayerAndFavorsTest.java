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
        int[] favors = new int[] { 3, 5 };
        gs.setFavors(favors);
        assertNotNull(gs.favors);
        assertArrayEquals(favors, gs.favors);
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
                for (String seat : resp.o.ss) {
                    if (seat.contains("||")) {
                        openSeats++;
                        int seatPort = Integer.parseInt(seat.split("\\|\\|")[1]);
                        assertTrue("Seat port should be >= configured base port", seatPort >= testBasePort);
                    }
                }
                assertEquals("Both Human Player seats should be open with valid ports", 2, openSeats);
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
}
