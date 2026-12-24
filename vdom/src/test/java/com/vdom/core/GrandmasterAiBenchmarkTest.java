package com.vdom.core;

import static org.junit.Assert.*;

import org.junit.Test;

import com.vdom.players.VDomPlayerGrandmaster;
import com.vdom.players.VDomPlayerPatrick;
import com.vdom.players.VDomPlayerSarah;

/**
 * Benchmarks VDomPlayerGrandmaster against Sarah (AI) and Patrick (AI) across
 * diverse kingdoms (Base, 2E, Allies, Plunder, Rising Sun) to ensure strong,
 * bug-free, superior gameplay.
 */
public class GrandmasterAiBenchmarkTest {

    private int[] runMatch(String label, String p1Class, String p2Class, String[][] kingdoms, int gamesPerKingdom) throws Exception {
        int p1Wins = 0;
        int p2Wins = 0;
        int ties = 0;

        for (int ki = 0; ki < kingdoms.length; ki++) {
            String[] kingdom = kingdoms[ki];
            int kw1 = 0, kw2 = 0, kt = 0;
            int vp1Sum = 0, vp2Sum = 0;
            for (int g = 0; g < gamesPerKingdom; g++) {
                boolean swap = (g % 2 == 1);
                String first = swap ? p2Class : p1Class;
                String second = swap ? p1Class : p2Class;

                String[] args = new String[2 + kingdom.length];
                args[0] = first;
                args[1] = second;
                System.arraycopy(kingdom, 0, args, 2, kingdom.length);

                Game game = new Game();
                game.go(args, false);

                Player[] players = Game.players;
                assertNotNull("Players should be initialized", players);
                assertEquals(2, players.length);
                Player gm = (players[0] instanceof VDomPlayerGrandmaster) ? players[0] : players[1];
                Player opp = (gm == players[0]) ? players[1] : players[0];

                int gmVp = gm.getVPs();
                int oppVp = opp.getVPs();
                vp1Sum += gmVp;
                vp2Sum += oppVp;
                if (gmVp > oppVp || (gmVp == oppVp && gm.getTurnCount() < opp.getTurnCount())) {
                    p1Wins++; kw1++;
                } else if (oppVp > gmVp || (oppVp == gmVp && opp.getTurnCount() < gm.getTurnCount())) {
                    p2Wins++; kw2++;
                } else {
                    ties++; kt++;
                }
            }
            System.out.println("  [" + label + " K" + (ki + 1) + "] W=" + kw1 + " L=" + kw2 + " T=" + kt
                    + " avgVP=" + (vp1Sum / gamesPerKingdom) + " vs " + (vp2Sum / gamesPerKingdom));
        }
        return new int[] { p1Wins, p2Wins, ties };
    }

    @Test
    public void testGrandmasterBeatsSarahAndPatrick() throws Exception {
        Game.debug = false;
        String gm = VDomPlayerGrandmaster.class.getName();
        String sarah = VDomPlayerSarah.class.getName();
        String patrick = VDomPlayerPatrick.class.getName();
        String drew = com.vdom.players.VDomPlayerDrew.class.getName();

        String[][] kingdoms = new String[][] {
            // 1. Classic Base engine/trashing kingdom
            { "-typeSpecified", "-cards=Chapel-Village-Smithy-Market-Festival-Laboratory-Witch-Militia-Sentry-Remodel" },
            // 2. Seaside 2E + Prosperity 2E
            { "-typeSpecified", "-cards=Wharf-SeaWitch-Corsair-Sailor-Astrolabe-Collection-Magnate-Tiara-FishingVillage-Bazaar" },
            // 3. Allies kingdom
            { "-typeSpecified", "-cards=Underling-Broker-Courier-Town-Sycophant-CapitalCity-Contract-Galleria-Guildmaster-Marquis" },
            // 4. Plunder kingdom
            { "-typeSpecified", "-cards=WealthyVillage-HarborVillage-MiningRoad-Pickaxe-Shaman-Pilgrim-Crew-SackOfLoot-JewelledEgg-Longship" },
            // 5. Rising Sun kingdom
            { "-typeSpecified", "-cards=TeaHouse-RusticVillage-Daimyo-GoldMine-MountainShrine-RiceBroker-Artist-Ninja-Alley-Poet" }
        };

        int[] vsSarah = runMatch("vsSarah", gm, sarah, kingdoms, 8);
        int[] vsPatrick = runMatch("vsPatrick", gm, patrick, kingdoms, 8);
        int[] vsDrew = runMatch("vsDrew", gm, drew, kingdoms, 4);

        System.out.println("Grandmaster vs Sarah   (40 games): W=" + vsSarah[0] + " L=" + vsSarah[1] + " T=" + vsSarah[2]);
        System.out.println("Grandmaster vs Patrick (40 games): W=" + vsPatrick[0] + " L=" + vsPatrick[1] + " T=" + vsPatrick[2]);
        System.out.println("Grandmaster vs Drew    (20 games): W=" + vsDrew[0] + " L=" + vsDrew[1] + " T=" + vsDrew[2]);

        // Grandmaster must clearly outperform Sarah, Patrick, and Drew!
        assertTrue("Grandmaster should clearly beat Sarah (got W=" + vsSarah[0] + " L=" + vsSarah[1] + ")",
                vsSarah[0] > vsSarah[1]);
        assertTrue("Grandmaster should clearly beat Patrick (got W=" + vsPatrick[0] + " L=" + vsPatrick[1] + ")",
                vsPatrick[0] > vsPatrick[1]);
        assertTrue("Grandmaster should dominate Drew (got W=" + vsDrew[0] + " L=" + vsDrew[1] + " T=" + vsDrew[2] + ")",
                vsDrew[0] >= 12 && vsDrew[0] >= vsDrew[1] * 2);
        assertTrue("Grandmaster should win >= 55% overall vs Sarah & Patrick (got W=" + (vsSarah[0] + vsPatrick[0]) + " L=" + (vsSarah[1] + vsPatrick[1]) + ")",
                (vsSarah[0] + vsPatrick[0]) >= 44);
    }
}
