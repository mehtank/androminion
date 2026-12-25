package com.vdom.core;

import static org.junit.Assert.*;

import java.util.ArrayList;

import org.junit.BeforeClass;
import org.junit.Test;

import com.vdom.api.Card;

public class Milestone3PlunderTest {

    @BeforeClass
    public static void setupClass() {
        Game.junit = true;
        Game.debug = false;
    }

    private Game createTestGame(int numPlayers, String... kingdomCardNames) throws Exception {
        Game.numGames = 1;
        Game.numPlayers = numPlayers;
        Game.cardsSpecifiedAtLaunch = kingdomCardNames;
        Game.gameType = com.vdom.api.GameType.Specified;
        Game.playerClassesAndJars = new ArrayList<String[]>();
        for (int i = 0; i < numPlayers; i++) {
            Game.playerClassesAndJars.add(new String[] { "com.vdom.players.VDomPlayerSarah", null, "Sarah" + (i + 1), "" });
        }
        Game game = new Game();
        game.initGameBoard();
        return game;
    }

    private void runSimulatedGame(int numPlayers, String... kingdomCardNames) throws Exception {
        Game.numGames = 1;
        Game.numPlayers = numPlayers;
        Game.cardsSpecifiedAtLaunch = kingdomCardNames;
        Game.gameType = com.vdom.api.GameType.Specified;
        Game.playerClassesAndJars = new ArrayList<String[]>();
        for (int i = 0; i < numPlayers; i++) {
            Game.playerClassesAndJars.add(new String[] { "com.vdom.players.VDomPlayerSarah", null, "Sarah" + (i + 1), "" });
        }
        Game game = new Game();
        game.start();
        assertTrue("Game should finish cleanly", game.gameOver);
        assertEquals(numPlayers, Game.players.length);
        for (Player p : Game.players) {
            assertTrue("Player should have cards at end of game", p.getAllCardCount() > 0);
        }
    }

    @Test
    public void testPlunderRosterAndCounts() {
        assertEquals(40, Expansion.Plunder.getKingdomCards().size());
        assertEquals(15, Cards.lootCards.size());
        assertEquals(15, Expansion.Plunder.getTraitCards().size());
        assertEquals(15, Expansion.Plunder.getEventCards().size());

        for (Card c : Expansion.Plunder.getKingdomCards()) {
            assertEquals(Expansion.Plunder, c.getExpansion());
            assertTrue("Kingdom card should be supply: " + c.getName(), Cards.isSupplyCard(c));
        }
        for (Card c : Cards.lootCards) {
            assertTrue(c.is(Type.Loot));
            assertEquals(7, c.getCost(null));
            assertFalse("Loot should not be supply: " + c.getName(), Cards.isSupplyCard(c));
        }
        for (Card c : Expansion.Plunder.getTraitCards()) {
            assertTrue(c.is(Type.Trait));
            assertFalse("Trait should not be supply: " + c.getName(), Cards.isSupplyCard(c));
        }
        for (Card c : Expansion.Plunder.getEventCards()) {
            assertTrue(c.is(Type.Event));
            assertFalse("Event should not be supply: " + c.getName(), Cards.isSupplyCard(c));
        }
    }

    @Test
    public void testLootDeckCreationAndGain() throws Exception {
        Game game = createTestGame(2,
                "SackOfLoot", "JewelledEgg", "Pickaxe", "Cutthroat", "Search",
                "WealthyVillage", "CabinBoy", "Crew", "Crucible", "Grotto");
        assertTrue(game.needsLootDeck());
        CardPile lootPile = game.piles.get(Cards.virtualLoot.getName());
        assertNotNull("Loot pile should be created automatically", lootPile);
        assertEquals(30, lootPile.getCount());
        assertFalse(lootPile.isSupply());

        Player p1 = Game.players[0];
        MoveContext ctx = new MoveContext(game, p1);
        Card loot = game.gainLoot(ctx, p1, Cards.sackOfLoot, false, false);
        assertNotNull(loot);
        assertTrue(loot.is(Type.Loot));
        assertEquals(29, lootPile.getCount());

        // Test Jewelled Egg on-trash grants a Loot
        Card egg = Cards.jewelledEgg.instantiate();
        p1.hand.add(egg);
        p1.trashFromHand(egg, Cards.crucible, ctx);
        assertEquals(28, lootPile.getCount());
    }

    @Test
    public void testTraitsCheapNearbyRichInherited() throws Exception {
        Game game = createTestGame(2,
                "Village", "Smithy", "Market", "Laboratory", "Festival",
                "Moat", "Chapel", "Cellar", "Mine", "Witch",
                "trait+Cheap", "trait+Nearby", "trait+Rich", "trait+Inherited");

        Card cheapPile = game.getTraitPile(Cards.cheap);
        assertNotNull("Cheap should be assigned to a Kingdom pile", cheapPile);
        MoveContext ctx = new MoveContext(game, Game.players[0]);
        assertEquals(Math.max(0, cheapPile.getCost(null) - 1), cheapPile.getCost(ctx));

        Card nearbyPile = game.getTraitPile(Cards.nearby);
        assertNotNull(nearbyPile);
        int buysBefore = ctx.buys;
        Game.players[0].gainNewCard(nearbyPile, Cards.workshop, ctx);
        assertEquals(buysBefore + 1, ctx.buys);

        Card richPile = game.getTraitPile(Cards.rich);
        assertNotNull(richPile);
        int silverPileBefore = game.pileSize(Cards.silver);
        Game.players[0].gainNewCard(richPile, Cards.workshop, ctx);
        assertEquals(silverPileBefore - 1, game.pileSize(Cards.silver));

        // Inherited: each player started with 1 copy of the Inherited pile card
        Card inheritedPile = game.getTraitPile(Cards.inherited);
        assertNotNull(inheritedPile);
        for (Player p : Game.players) {
            boolean hasInherited = false;
            for (Card c : p.getAllCards()) {
                if (c.equals(inheritedPile)) hasInherited = true;
            }
            assertTrue("Player should start with Inherited card", hasInherited);
        }
    }

    @Test
    public void testHarborVillageAndAbundance() throws Exception {
        Game game = createTestGame(2,
                "HarborVillage", "Abundance", "Festival", "Village", "Smithy",
                "Market", "Moat", "Cellar", "Chapel", "Witch");
        Player p1 = Game.players[0];
        MoveContext ctx = new MoveContext(game, p1);

        // Play Harbor Village, then Festival (gives +$2 -> Harbor Village gives +$1 extra = $3 total)
        Card hv = Cards.harborVillage.instantiate();
        p1.hand.add(hv);
        hv.play(game, ctx, true);
        assertEquals(1, ctx.harborVillagePending);
        int coinsBefore = ctx.getCoins();
        Card fest = Cards.festival.instantiate();
        p1.hand.add(fest);
        fest.play(game, ctx, true);
        assertEquals(coinsBefore + 3, ctx.getCoins());

        // Play Abundance, then gain an Action -> +1 Buy and +$3
        Card ab = Cards.abundance.instantiate();
        p1.hand.add(ab);
        ab.play(game, ctx, true);
        int buysBefore = ctx.buys;
        int cBefore = ctx.getCoins();
        p1.gainNewCard(Cards.village, Cards.workshop, ctx);
        assertEquals(buysBefore + 1, ctx.buys);
        assertEquals(cBefore + 3, ctx.getCoins());
    }

    @Test
    public void testSimulatedPlunderBatch1() throws Exception {
        runSimulatedGame(2,
                "Abundance", "BuriedTreasure", "CabinBoy", "Cage", "Crew",
                "Crucible", "Cutthroat", "Enlarge", "Figurine", "FirstMate",
                "trait+Cheap", "Avoid", "Bury", "Deliver");
    }

    @Test
    public void testSimulatedPlunderBatch2() throws Exception {
        runSimulatedGame(2,
                "Flagship", "FortuneHunter", "Frigate", "Gondola", "Grotto",
                "HarborVillage", "JewelledEgg", "KingsCache", "LandingParty", "Longship",
                "trait+Cursed", "trait+Fated", "Foray", "Invasion", "Journey");
    }

    @Test
    public void testSimulatedPlunderBatch3() throws Exception {
        runSimulatedGame(2,
                "Mapmaker", "Maroon", "MiningRoad", "Pendant", "Pickaxe",
                "Pilgrim", "Quartermaster", "Rope", "SackOfLoot", "Search",
                "trait+Fawning", "trait+Friendly", "trait+Hasty", "Launch", "Looting", "Maelstrom");
    }

    @Test
    public void testSimulatedPlunderBatch4() throws Exception {
        runSimulatedGame(2,
                "SecludedShrine", "Shaman", "SilverMine", "Siren", "Stowaway",
                "SwampShacks", "Taskmaster", "Tools", "Trickster", "WealthyVillage",
                "trait+Inspiring", "trait+Patient", "trait+Pious", "trait+Reckless", "trait+Shy", "trait+Tireless",
                "Mirror", "Peril", "Prepare", "Prosper", "Rush", "Scrounge");
    }
}
