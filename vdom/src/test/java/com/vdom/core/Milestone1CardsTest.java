package com.vdom.core;

import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.BeforeClass;
import org.junit.Test;

import com.vdom.api.Card;

public class Milestone1CardsTest {

    @BeforeClass
    public static void setupClass() {
        Game.junit = true;
        Game.debug = false;
    }

    @Test
    public void testExpansionRostersAndCounts() {
        assertEquals(27, Expansion.Seaside2E.getKingdomCards().size());
        assertEquals(25, Expansion.Prosperity2E.getKingdomCards().size());
        assertEquals(13, Expansion.Cornucopia2E.getKingdomCards().size());
        assertEquals(26, Expansion.Hinterlands2E.getKingdomCards().size());
        assertEquals(13, Expansion.Guilds2E.getKingdomCards().size());
        assertEquals(6, Cards.rewardCards.size());

        // Verify all 42 new cards are registered in cardNameToCard
        Card[] allNew = new Card[] {
            // Seaside 2E (9)
            Cards.astrolabe, Cards.blockade, Cards.corsair, Cards.monkey, Cards.pirate,
            Cards.sailor, Cards.seaChart, Cards.seaWitch, Cards.tidePools,
            // Prosperity 2E (9)
            Cards.anvil, Cards.charlatan, Cards.clerk, Cards.collection, Cards.crystalBall,
            Cards.investment, Cards.magnate, Cards.tiara, Cards.warChest,
            // Hinterlands 2E (9)
            Cards.berserker, Cards.cauldron, Cards.guardDog, Cards.nomads, Cards.souk,
            Cards.trail, Cards.weaver, Cards.wheelwright, Cards.witchsHut,
            // Cornucopia 2E (5) + Rewards (6)
            Cards.carnival, Cards.farmhands, Cards.ferryman, Cards.joust, Cards.shop,
            Cards.coronet, Cards.courser, Cards.demesne, Cards.housecarl, Cards.hugeTurnip, Cards.renown,
            // Guilds 2E (3)
            Cards.farrier, Cards.footpad, Cards.infirmary,
            // Promo (1)
            Cards.marchland
        };
        assertEquals(42, allNew.length);
        for (Card c : allNew) {
            assertNotNull("Card should not be null", c);
            assertNotNull("Card should be in cardNameToCard: " + c.getName(), Cards.cardNameToCard.get(c.getName()));
            boolean hasStandardStats = c.getAddCards() > 0 || c.getAddActions() > 0 || c.getAddBuys() > 0
                    || c.getAddGold() > 0 || c.getAddVictoryTokens() > 0
                    || c.getAddCardsNextTurn() > 0 || c.getAddActionsNextTurn() > 0
                    || c.getAddBuysNextTurn() > 0 || c.getAddGoldNextTurn() > 0;
            assertTrue("Card should have either description text or standard stats: " + c.getName(),
                    !c.getDescription().isEmpty() || hasStandardStats);
        }
        for (Card reward : Cards.rewardCards) {
            assertTrue("Reward must have Type.Reward: " + reward.getName(), reward.is(Type.Reward));
            assertFalse("Reward must not be a supply card: " + reward.getName(), Cards.isSupplyCard(reward));
        }
        assertTrue(Expansion.Promo.getKingdomCards().contains(Cards.marchland));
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
        for (String name : kingdomCardNames) {
            if (!name.startsWith("ferryman+")) {
                assertTrue("Expected card in game: " + name, game.piles.containsKey(name));
            }
        }
        for (Player p : Game.players) {
            assertTrue("Player should have cards at end of game", p.getAllCardCount() > 0);
        }
    }

    @Test
    public void testSimulateSeaside2EGame() throws Exception {
        runSimulatedGame(3,
            "Astrolabe", "Blockade", "Corsair", "Monkey", "Pirate",
            "Sailor", "SeaChart", "SeaWitch", "TidePools", "Village");
    }

    @Test
    public void testSimulateProsperity2EGame() throws Exception {
        runSimulatedGame(3,
            "Anvil", "Charlatan", "Clerk", "Collection", "CrystalBall",
            "Investment", "Magnate", "Tiara", "WarChest", "Village");
    }

    @Test
    public void testSimulateHinterlands2EGame() throws Exception {
        runSimulatedGame(3,
            "Berserker", "Cauldron", "GuardDog", "Nomads", "Souk",
            "Trail", "Weaver", "Wheelwright", "WitchsHut", "Village");
    }

    @Test
    public void testSimulateCornucopiaGuilds2EAndMarchlandGame() throws Exception {
        runSimulatedGame(3,
            "Carnival", "Farmhands", "Ferryman", "Joust", "Shop",
            "Farrier", "Footpad", "Infirmary", "Marchland", "Village");
    }

    @Test
    public void testSimulateCrossExpansion2EGame2Players() throws Exception {
        runSimulatedGame(2,
            "Charlatan", "Pirate", "Footpad", "Joust", "Ferryman",
            "Blockade", "Corsair", "Monkey", "Berserker", "Marchland");
    }

    @Test
    public void testCharlatanMakesCurseATreasureWorthOneCoin() throws Exception {
        Game game = setupBoardWithCards(2, "Charlatan", "Village", "Smithy", "Market", "Moat",
                "Cellar", "Mine", "Remodel", "Workshop", "Militia");
        Player p0 = Game.players[0];
        MoveContext ctx = new MoveContext(game, p0);
        assertTrue("Curse must be a Treasure when Charlatan is in game", Cards.curse.is(Type.Treasure, p0, ctx));
        Card curseInst = Cards.curse.instantiate();
        p0.hand.add(curseInst);
        int coinsBefore = ctx.getCoins();
        curseInst.play(game, ctx, true);
        assertEquals(coinsBefore + 1, ctx.getCoins());
    }

    @Test
    public void testSoukCoinsClampedAtZero() throws Exception {
        Game game = setupBoardWithCards(2, "Souk", "Village", "Smithy", "Market", "Moat",
                "Cellar", "Mine", "Remodel", "Workshop", "Militia");
        Player p0 = Game.players[0];
        p0.hand.clear();
        for (int i = 0; i < 4; i++) p0.hand.add(Cards.copper.instantiate());
        Card souk = Cards.souk.instantiate();
        p0.hand.add(souk);
        MoveContext ctx = new MoveContext(game, p0);
        souk.play(game, ctx, true);
        // 4 cards remain in hand after playing Souk -> +$7 - $4 = $3, +1 Buy
        assertEquals(3, ctx.getCoins());
        assertEquals(2, ctx.buys);

        // Now with 10 cards in hand -> cannot go below 0
        for (int i = 0; i < 6; i++) p0.hand.add(Cards.copper.instantiate());
        Card souk2 = Cards.souk.instantiate();
        p0.hand.add(souk2);
        souk2.play(game, ctx, true);
        assertEquals(0, ctx.getCoins());
    }

    @Test
    public void testMarchlandAndDemesneScoring() throws Exception {
        Game game = setupBoardWithCards(2, "Marchland", "Joust", "Village", "Smithy", "Market",
                "Moat", "Cellar", "Mine", "Remodel", "Workshop");
        Player p0 = Game.players[0];
        p0.hand.clear();
        p0.deck.clear();
        p0.discard.clear();
        // 3 Estates + 2 Marchlands = 5 Victory cards -> 5/3 = 1 VP per Marchland (total 3 + 2 = 5 VP)
        for (int i = 0; i < 3; i++) p0.deck.add(Cards.estate.instantiate());
        p0.deck.add(Cards.marchland.instantiate());
        p0.deck.add(Cards.marchland.instantiate());
        assertEquals(5, p0.getVPs());

        // Add 1 Demesne (Victory) + 4 Golds -> now 6 Victory cards -> 2 VP per Marchland (4) + 3 Estates (3) + 1 Demesne (4 VP) = 11 VP
        p0.deck.add(Cards.demesne.instantiate());
        for (int i = 0; i < 4; i++) p0.deck.add(Cards.gold.instantiate());
        assertEquals(11, p0.getVPs());
    }

    @Test
    public void testJoustRewardCountsAndFerrymanSetup() throws Exception {
        Game game2p = setupBoardWithCards(2, "Joust", "Ferryman", "Village", "Smithy", "Market",
                "Moat", "Cellar", "Mine", "Remodel", "Workshop");
        for (Card reward : Cards.rewardCards) {
            assertEquals("2-player Joust should have 1 of each Reward", 1, game2p.pileSize(reward));
        }
        assertNotNull("Ferryman should set up a non-supply $3/$4 card", game2p.ferrymanCard);
        assertFalse("Ferryman setup pile must not be in Supply", game2p.getPile(game2p.ferrymanCard).isSupply());

        Game game3p = setupBoardWithCards(3, "Joust", "Village", "Smithy", "Market", "Moat",
                "Cellar", "Mine", "Remodel", "Workshop", "Militia");
        for (Card reward : Cards.rewardCards) {
            assertEquals("3-player Joust should have 2 of each Reward", 2, game3p.pileSize(reward));
        }
    }

    @Test
    public void testHugeTurnipAndRenownAndHousecarl() throws Exception {
        Game game = setupBoardWithCards(2, "Joust", "Village", "Smithy", "Market", "Moat",
                "Cellar", "Mine", "Remodel", "Workshop", "Militia");
        Player p0 = Game.players[0];
        MoveContext ctx = new MoveContext(game, p0);

        // Huge Turnip: +2 Coffers, +$1 per Coffers
        Card turnip = Cards.hugeTurnip.instantiate();
        p0.hand.add(turnip);
        turnip.play(game, ctx, true);
        assertEquals(2, p0.getGuildsCoinTokenCount());
        assertEquals(2, ctx.getCoins());

        // Renown: +1 Buy, cards cost $2 less this turn
        Card renown = Cards.renown.instantiate();
        p0.hand.add(renown);
        int buysBefore = ctx.buys;
        renown.play(game, ctx, true);
        assertEquals(buysBefore + 1, ctx.buys);
        assertEquals(3, Cards.market.getCost(ctx)); // $5 - $2 = $3

        // Housecarl: +1 Card per differently named Action in play (Renown + Housecarl = 2 distinct Actions)
        p0.deck.clear();
        p0.deck.add(Cards.copper.instantiate());
        p0.deck.add(Cards.silver.instantiate());
        int handBefore = p0.hand.size();
        Card housecarl = Cards.housecarl.instantiate();
        p0.hand.add(housecarl);
        housecarl.play(game, ctx, true);
        assertEquals(handBefore + 2, p0.hand.size());
    }

    @Test
    public void testCollectionAndNomads() throws Exception {
        Game game = setupBoardWithCards(2, "Collection", "Nomads", "Village", "Smithy", "Market",
                "Moat", "Cellar", "Mine", "Remodel", "Workshop");
        Player p0 = Game.players[0];
        MoveContext ctx = new MoveContext(game, p0);
        int vpBefore = p0.getVictoryTokens();
        Card col = Cards.collection.instantiate();
        p0.hand.add(col);
        col.play(game, ctx, true);
        assertEquals(2, ctx.getCoins());
        assertEquals(2, ctx.buys);

        // Gain Nomads (Action) -> +1 VP from Collection and +$2 from Nomads on-gain!
        p0.gainNewCard(Cards.nomads, null, ctx);
        assertEquals(vpBefore + 1, p0.getVictoryTokens());
        assertEquals(4, ctx.getCoins());

        // Trash Nomads -> +$2!
        Card nomadsInst = Cards.nomads.instantiate();
        p0.trash(nomadsInst, null, ctx);
        assertEquals(6, ctx.getCoins());
    }

    @Test
    public void testCorsairTrashesFirstSilverAndKeepsCoins() throws Exception {
        Game game = setupBoardWithCards(2, "Corsair", "Village", "Smithy", "Market", "Moat",
                "Cellar", "Mine", "Remodel", "Workshop", "Militia");
        Player p0 = Game.players[0];
        Player p1 = Game.players[1];
        Game.playersTurn = 0;
        p1.hand.clear(); // No Moat to defend
        MoveContext ctx0 = new MoveContext(game, p0);
        Card corsair = Cards.corsair.instantiate();
        p0.hand.add(corsair);
        corsair.play(game, ctx0, true);
        assertEquals(2, ctx0.getCoins());
        assertTrue("p1 should be under Corsair attack", game.corsairAttacks(p1));

        // On p1's turn, first Silver gives $2 and is trashed; second Silver gives $2 and stays in play
        Game.playersTurn = 1;
        MoveContext ctx1 = new MoveContext(game, p1);
        Card s1 = Cards.silver.instantiate();
        Card s2 = Cards.silver.instantiate();
        p1.hand.add(s1);
        p1.hand.add(s2);
        int trashBefore = game.trashPile.size();
        s1.play(game, ctx1, true);
        assertEquals(2, ctx1.getCoins());
        assertEquals(trashBefore + 1, game.trashPile.size());
        s2.play(game, ctx1, true);
        assertEquals(4, ctx1.getCoins());
        assertEquals(trashBefore + 1, game.trashPile.size());
    }

    @Test
    public void testFootpadActionPhaseDrawAndSeaChart() throws Exception {
        Game game = setupBoardWithCards(2, "Footpad", "SeaChart", "Village", "Smithy", "Market",
                "Moat", "Cellar", "Mine", "Remodel", "Workshop");
        Player p0 = Game.players[0];
        Game.playersTurn = 0;
        p0.hand.clear();
        p0.deck.clear();
        p0.deck.add(Cards.copper.instantiate());
        p0.deck.add(Cards.seaChart.instantiate());
        p0.deck.add(Cards.silver.instantiate());

        // Sea Chart draws Silver (top), reveals SeaChart (copy in play!) -> puts SeaChart into hand!
        MoveContext ctx = new MoveContext(game, p0);
        game.currentTurnPhase = MoveContext.TurnPhase.Action;
        Card sc = Cards.seaChart.instantiate();
        p0.hand.add(sc);
        sc.play(game, ctx, true);
        assertTrue("Sea Chart should draw Silver and put matching SeaChart into hand", p0.hand.size() == 2);

        // Footpad in game: gaining a card in Action phase draws +1 Card!
        int handBefore = p0.hand.size();
        p0.gainNewCard(Cards.copper, null, ctx);
        assertEquals("Footpad should draw +1 Card on gain in Action phase", handBefore + 1, p0.hand.size());
    }

    @Test
    public void testFerrymanGainsSetupCard() throws Exception {
        Game game = setupBoardWithCards(2, "Ferryman", "ferryman+Village", "Smithy", "Market", "Moat",
                "Cellar", "Mine", "Remodel", "Workshop", "Militia", "Gardens");
        assertEquals(Cards.village, game.ferrymanCard);
        assertFalse(game.getPile(Cards.village).isSupply());
        Player p0 = Game.players[0];
        MoveContext ctx = new MoveContext(game, p0);
        int villageBefore = p0.getMyCardCount(Cards.village);
        p0.gainNewCard(Cards.ferryman, null, ctx);
        assertEquals("Gaining Ferryman must also gain its setup card", villageBefore + 1, p0.getMyCardCount(Cards.village));
    }

    private Game setupBoardWithCards(int numPlayers, String... kingdomCardNames) throws Exception {
        Game game = new Game();
        Game.numPlayers = numPlayers;
        Game.cardsSpecifiedAtLaunch = kingdomCardNames;
        Game.gameType = com.vdom.api.GameType.Specified;
        Game.playerClassesAndJars = new ArrayList<String[]>();
        for (int i = 0; i < numPlayers; i++) {
            Game.playerClassesAndJars.add(new String[] { "com.vdom.players.VDomPlayerSarah", null, "Sarah" + (i + 1) });
        }
        game.initGameBoard();
        return game;
    }
}
