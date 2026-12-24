package com.vdom.core;

import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.Map;

import org.junit.BeforeClass;
import org.junit.Test;

import com.vdom.api.Card;

public class Milestone2AlliesTest {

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
    public void testAlliesRosterAndCounts() {
        assertEquals(31, Expansion.Allies.getKingdomCards().size());
        assertEquals(23, Expansion.Allies.getAllyCards().size());
        assertEquals(23, Cards.allyCards.size());

        Card[] all78 = new Card[] {
            // 25 standard kingdom cards
            Cards.bauble, Cards.sycophant, Cards.underling, Cards.broker, Cards.carpenter,
            Cards.courier, Cards.innkeeper, Cards.merchantCamp, Cards.modify, Cards.royalGalley,
            Cards.sentinel, Cards.town, Cards.barbarian, Cards.capitalCity, Cards.contract,
            Cards.emissary, Cards.galleria, Cards.guildmaster, Cards.highwayman, Cards.hunter,
            Cards.importer, Cards.marquis, Cards.skirmisher, Cards.specialist, Cards.swap,
            // 6 rotating split pile randomizers + 24 split pile cards
            Cards.virtualAugurs, Cards.herbGatherer, Cards.acolyte, Cards.sorceress, Cards.sibyl,
            Cards.virtualClashes, Cards.battlePlan, Cards.archer, Cards.warlord, Cards.territory,
            Cards.virtualForts, Cards.tent, Cards.garrison, Cards.hillFort, Cards.stronghold,
            Cards.virtualOdysseys, Cards.oldMap, Cards.voyage, Cards.sunkenTreasure, Cards.distantShore,
            Cards.virtualTownsfolk, Cards.townCrier, Cards.blacksmith, Cards.miller, Cards.elder,
            Cards.virtualWizards, Cards.student, Cards.conjurer, Cards.sorcerer, Cards.lich,
            // 23 Allies landscape cards
            Cards.architectsGuild, Cards.bandOfNomads, Cards.caveDwellers, Cards.circleOfWitches,
            Cards.cityState, Cards.coastalHaven, Cards.craftersGuild, Cards.desertGuides,
            Cards.familyOfInventors, Cards.fellowshipOfScribes, Cards.forestDwellers,
            Cards.gangOfPickpockets, Cards.islandFolk, Cards.leagueOfBankers,
            Cards.leagueOfShopkeepers, Cards.marketTowns, Cards.mountainFolk,
            Cards.orderOfAstrologers, Cards.orderOfMasons, Cards.peacefulCult,
            Cards.plateauShepherds, Cards.trappersLodge, Cards.woodworkersGuild
        };
        assertEquals(78, all78.length);
        for (Card c : all78) {
            assertNotNull("Card should not be null", c);
            assertNotNull("Card should be in cardNameToCard: " + c.getName(), Cards.cardNameToCard.get(c.getName()));
        }
        for (Card ally : Cards.allyCards) {
            assertTrue("Ally must have Type.Ally: " + ally.getName(), ally.is(Type.Ally));
            assertFalse("Ally must not be a supply card: " + ally.getName(), Cards.isSupplyCard(ally));
        }
    }

    @Test
    public void testRotatingSplitPileMechanics() throws Exception {
        Game game = createTestGame(2,
            "Augurs", "Clashes", "Forts", "Odysseys", "Townsfolk",
            "Wizards", "Village", "Smithy", "Market", "Cellar");
        CardPile augurs = game.getPile(Cards.virtualAugurs);
        assertNotNull(augurs);
        assertEquals(16, augurs.getCount());
        assertEquals(Cards.herbGatherer, augurs.topCard());

        // Rotate moves all 4 Herb Gatherers to bottom, exposing Acolyte
        assertTrue(game.rotatePile(augurs, null));
        assertEquals(16, augurs.getCount());
        assertEquals(Cards.acolyte, augurs.topCard());

        // Rotate again exposes Sorceress, then Sibyl, then back to Herb Gatherer
        assertTrue(game.rotatePile(augurs, null));
        assertEquals(Cards.sorceress, augurs.topCard());
        assertTrue(game.rotatePile(augurs, null));
        assertEquals(Cards.sibyl, augurs.topCard());
        assertTrue(game.rotatePile(augurs, null));
        assertEquals(Cards.herbGatherer, augurs.topCard());

        // Rotating a uniform pile does nothing
        CardPile village = game.getPile(Cards.village);
        assertFalse(game.rotatePile(village, null));
    }

    @Test
    public void testLiaisonAllySetupAndImporterFavors() throws Exception {
        Game game = createTestGame(2,
            "Importer", "Underling", "Village", "Smithy", "Market",
            "Cellar", "Moat", "Festival", "Laboratory", "Witch",
            "ally+MountainFolk");
        assertTrue(game.hasLiaisonInGame());
        assertEquals(Cards.mountainFolk, game.allyCard);
        assertTrue(game.cardInGame(Cards.mountainFolk));
        // 1 starting Favor from Liaison + 4 starting Favors from Importer = 5
        for (Player p : Game.players) {
            assertEquals(5, p.getFavors());
        }
    }

    @Test
    public void testTerritoryAndPlateauShepherdsScoring() throws Exception {
        Game game = createTestGame(2,
            "Clashes", "Bauble", "Underling", "Village", "Smithy",
            "Market", "Cellar", "Moat", "Festival", "Laboratory",
            "ally+PlateauShepherds");
        Player p = Game.players[0];
        // Player starts with 3 Estates ($2 Victory) and 1 Favor.
        // Add 2 more Favors (total 3 Favors) and 1 Bauble ($2) + 1 Territory (Victory) + 1 Duchy (Victory).
        p.gainFavors(2, null, null);
        p.discard.add(Cards.bauble.instantiate());
        p.discard.add(Cards.territory.instantiate());
        p.discard.add(Cards.duchy.instantiate());

        Map<Card, Integer> totals = p.getVictoryPointTotals();
        // Distinct Victory cards: Estate, Duchy, Territory => 3 VP per Territory
        assertEquals(Integer.valueOf(3), totals.get(Cards.territory));
        // Plateau Shepherds: 3 Favors paired with 4 $2-cost cards (3 Estates + 1 Bauble) => 3 pairs * 2 VP = 6 VP
        assertEquals(Integer.valueOf(6), totals.get(Cards.plateauShepherds));
    }

    @Test
    public void testFamilyOfInventorsCostReduction() throws Exception {
        Game game = createTestGame(2,
            "Underling", "Village", "Smithy", "Market", "Cellar",
            "Moat", "Festival", "Laboratory", "Witch", "Mine",
            "ally+FamilyOfInventors");
        Player p = Game.players[0];
        MoveContext ctx = new MoveContext(game, p);
        assertEquals(5, Cards.market.getCost(ctx));
        game.getPile(Cards.market).addFavorToken();
        assertEquals(4, Cards.market.getCost(ctx));
        game.getPile(Cards.market).addFavorToken();
        assertEquals(3, Cards.market.getCost(ctx));
    }

    @Test
    public void testElderDoubleChoiceAndLichTrash() throws Exception {
        Game game = createTestGame(2,
            "Townsfolk", "Town", "Wizards", "Village", "Smithy",
            "Market", "Cellar", "Moat", "Festival", "Laboratory",
            "ally+LeagueOfBankers");
        Player p = Game.players[0];
        MoveContext ctx = new MoveContext(game, p);
        p.hand.clear();
        Card elder = Cards.elder.instantiate();
        Card town = Cards.town.instantiate();
        p.hand.add(elder);
        p.hand.add(town);

        int actionsBefore = ctx.getActions();
        int buysBefore = ctx.buys;
        elder.play(game, ctx, true);
        // Elder (+$2) plays Town with elderEffect=true => BOTH options chosen: (+1 Card, +2 Actions) AND (+1 Buy, +$2)
        assertEquals(actionsBefore + 2, ctx.getActions());
        assertEquals(buysBefore + 1, ctx.buys);
        assertEquals(4, ctx.getCoins());

        // Test Lich on-trash: discards Lich and gains cheaper card from trash
        Card silver = Cards.silver.instantiate();
        game.trashPile.add(silver);
        Card lich = Cards.lich.instantiate();
        p.hand.add(lich);
        p.trashFromHand(lich, Cards.chapel, ctx);
        assertFalse("Lich should not remain in trash", game.trashPile.contains(lich));
        assertTrue("Lich should be discarded to player's discard", p.discard.contains(lich));
        assertTrue("Cheaper card (Silver) should be gained from trash", p.discard.contains(silver));
    }

    @Test
    public void testSimulateAlliesKingdomBatch1() throws Exception {
        runSimulatedGame(3,
            "Bauble", "Sycophant", "Underling", "Broker", "Carpenter",
            "Courier", "Innkeeper", "MerchantCamp", "Modify", "RoyalGalley",
            "ally+MountainFolk");
    }

    @Test
    public void testSimulateAlliesKingdomBatch2() throws Exception {
        runSimulatedGame(3,
            "Sentinel", "Town", "Barbarian", "CapitalCity", "Contract",
            "Emissary", "Galleria", "Guildmaster", "Highwayman", "Hunter",
            "ally+ArchitectsGuild");
    }

    @Test
    public void testSimulateAlliesKingdomBatch3() throws Exception {
        runSimulatedGame(3,
            "Importer", "Marquis", "Skirmisher", "Specialist", "Swap",
            "Augurs", "Clashes", "Forts", "Odysseys", "Townsfolk",
            "ally+BandOfNomads");
    }

    @Test
    public void testSimulateAlliesKingdomBatch4AndSplitPiles() throws Exception {
        runSimulatedGame(3,
            "Wizards", "Augurs", "Clashes", "Forts", "Odysseys",
            "Townsfolk", "Bauble", "Importer", "Guildmaster", "Contract",
            "ally+LeagueOfShopkeepers");
    }

    @Test
    public void testSimulateDiverseAlliesLandscapeCards() throws Exception {
        String[] alliesToTest = new String[] {
            "CaveDwellers", "CircleOfWitches", "CityState", "CoastalHaven",
            "CraftersGuild", "DesertGuides", "FamilyOfInventors", "FellowshipOfScribes",
            "ForestDwellers", "GangOfPickpockets", "IslandFolk", "LeagueOfBankers",
            "MarketTowns", "OrderOfAstrologers", "OrderOfMasons", "PeacefulCult",
            "PlateauShepherds", "TrappersLodge", "WoodworkersGuild"
        };
        for (String ally : alliesToTest) {
            runSimulatedGame(2,
                "Underling", "Bauble", "Sycophant", "Importer", "Guildmaster",
                "Town", "Village", "Smithy", "Market", "Wizards",
                "ally+" + ally);
        }
    }
}
