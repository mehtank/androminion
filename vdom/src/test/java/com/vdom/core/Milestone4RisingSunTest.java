package com.vdom.core;

import static org.junit.Assert.*;

import java.util.ArrayList;

import org.junit.BeforeClass;
import org.junit.Test;

import com.vdom.api.Card;

public class Milestone4RisingSunTest {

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
    public void testRisingSunRosterAndCounts() {
        assertEquals(25, Expansion.RisingSun.getKingdomCards().size());
        assertEquals(15, Expansion.RisingSun.getProphecyCards().size());
        assertEquals(15, Cards.prophecyCards.size());
        assertEquals(10, Expansion.RisingSun.getEventCards().size());

        assertEquals(8, Cards.artist.getDebtCost(null));
        assertEquals(6, Cards.daimyo.getDebtCost(null));
        assertEquals(5, Cards.mountainShrine.getDebtCost(null));
        assertEquals(8, Cards.continueEvent.getDebtCost(null));

        for (Card c : Expansion.RisingSun.getKingdomCards()) {
            assertEquals(Expansion.RisingSun, c.getExpansion());
            assertTrue("Kingdom card should be supply: " + c.getName(), Cards.isSupplyCard(c));
        }
        for (Card c : Expansion.RisingSun.getProphecyCards()) {
            assertTrue(c.is(Type.Prophecy));
            assertFalse("Prophecy should not be supply: " + c.getName(), Cards.isSupplyCard(c));
        }
        for (Card c : Expansion.RisingSun.getEventCards()) {
            assertTrue(c.is(Type.Event));
            assertFalse("Event should not be supply: " + c.getName(), Cards.isSupplyCard(c));
        }
    }

    @Test
    public void testOmenSunTokensAndProphecyActivation() throws Exception {
        Game game = createTestGame(2,
                "TeaHouse", "Poet", "RusticVillage", "Village", "Smithy",
                "Market", "Moat", "Cellar", "Chapel", "Festival",
                "prophecy+FlourishingTrade");

        assertTrue(game.hasOmenInGame());
        assertEquals(Cards.flourishingTrade, game.prophecyCard);
        assertEquals(5, game.sunTokens);
        assertFalse(game.isProphecyActive(Cards.flourishingTrade));

        Player p1 = Game.players[0];
        MoveContext ctx = new MoveContext(game, p1);
        assertEquals(3, Cards.village.getCost(ctx));

        for (int i = 0; i < 5; i++) {
            Card th = Cards.teaHouse.instantiate();
            p1.hand.add(th);
            th.play(game, ctx, true);
        }
        assertEquals(0, game.sunTokens);
        assertTrue(game.isProphecyActive(Cards.flourishingTrade));
        assertEquals(2, Cards.village.getCost(ctx));
    }

    @Test
    public void testDivineWindReplacesKingdomPiles() throws Exception {
        Game game = createTestGame(2,
                "TeaHouse", "Village", "Smithy", "Market", "Moat",
                "Cellar", "Chapel", "Festival", "Mine", "Witch",
                "prophecy+DivineWind");
        assertEquals(5, game.sunTokens);
        assertTrue(game.piles.containsKey(Cards.teaHouse.getName()));

        Player p1 = Game.players[0];
        MoveContext ctx = new MoveContext(game, p1);
        for (int i = 0; i < 5; i++) {
            game.removeSunToken(ctx, Cards.teaHouse);
        }
        assertEquals(0, game.sunTokens);
        assertFalse("Old kingdom pile should be removed by Divine Wind", game.piles.containsKey(Cards.teaHouse.getName()));
        int newKingdomCount = 0;
        for (CardPile pile : game.placeholderPiles.values()) {
            if (pile.isSupply() && Cards.isKingdomCard(pile.placeholderCard().getTemplateCard())) {
                newKingdomCount++;
            }
        }
        assertEquals("Divine Wind should set up 10 new random Kingdom piles", 10, newKingdomCount);
    }

    @Test
    public void testShadowCardsBottomOfDeckAndPlayFromDeck() throws Exception {
        Game game = createTestGame(2,
                "Alley", "Fishmonger", "Ninja", "Ronin", "Tanuki",
                "Village", "Smithy", "Market", "Moat", "Festival");
        Player p1 = Game.players[0];
        MoveContext ctx = new MoveContext(game, p1);

        // Shuffling puts Shadow card at bottom of deck
        p1.deck.clear();
        p1.discard.clear();
        for (int i = 0; i < 5; i++) p1.discard.add(Cards.copper.instantiate());
        Card fish = Cards.fishmonger.instantiate();
        p1.discard.add(fish);
        p1.replenishDeck(ctx, null, 0);
        assertEquals("Shadow card should be on bottom of deck after shuffle", Cards.fishmonger, p1.deck.get(p1.deck.size() - 1));

        // Shadow card in deck is valid Action and plays directly from deck
        assertTrue(game.isValidAction(ctx, fish));
        int buysBefore = ctx.buys;
        int coinsBefore = ctx.getCoins();
        fish.play(game, ctx, true);
        assertFalse("Shadow card should be removed from deck when played", p1.deck.contains(fish));
        assertTrue("Shadow card should be in playedCards", p1.playedCards.contains(fish));
        assertEquals(buysBefore + 1, ctx.buys);
        assertEquals(coinsBefore + 1, ctx.getCoins());
    }

    @Test
    public void testRiverboatAndApproachingArmySetup() throws Exception {
        Game game = createTestGame(2,
                "Riverboat", "TeaHouse", "Village", "Smithy", "Market",
                "Moat", "Cellar", "Chapel", "Festival", "Mine",
                "prophecy+ApproachingArmy");
        assertNotNull("Riverboat should set aside an unused $5 non-Duration Action", game.riverboatCard);
        assertEquals(5, game.riverboatCard.getCost(null));
        assertTrue(game.riverboatCard.is(Type.Action));
        assertFalse(game.riverboatCard.is(Type.Duration));

        // Approaching Army adds an 11th Attack Kingdom pile
        int kingdomCount = 0;
        for (CardPile pile : game.placeholderPiles.values()) {
            if (pile.isSupply() && Cards.isKingdomCard(pile.placeholderCard().getTemplateCard())) {
                kingdomCount++;
            }
        }
        assertEquals(11, kingdomCount);
    }

    @Test
    public void testEnlightenmentTreasuresAreActions() throws Exception {
        Game game = createTestGame(2,
                "TeaHouse", "Village", "Smithy", "Market", "Moat",
                "Cellar", "Chapel", "Festival", "Mine", "Witch",
                "prophecy+Enlightenment");
        Player p1 = Game.players[0];
        MoveContext ctx = new MoveContext(game, p1);
        ctx.phase = MoveContext.TurnPhase.Action;
        assertFalse(Cards.copper.is(Type.Action, p1));
        for (int i = 0; i < 5; i++) game.removeSunToken(ctx, Cards.teaHouse);
        assertTrue(game.isProphecyActive(Cards.enlightenment));
        assertTrue("With Enlightenment active, Treasures are also Actions", Cards.copper.is(Type.Action, p1));
        int handBefore = p1.hand.size();
        int actionsBefore = ctx.getActions();
        Card cop = Cards.copper.instantiate();
        p1.hand.add(cop);
        cop.play(game, ctx, true);
        assertEquals(actionsBefore + 1, ctx.getActions());
        assertEquals(handBefore + 1, p1.hand.size());
    }

    @Test
    public void testSimulatedRisingSunBatch1() throws Exception {
        runSimulatedGame(2,
                "Alley", "Aristocrat", "Artist", "Change", "Craftsman",
                "Daimyo", "Fishmonger", "GoldMine", "ImperialEnvoy", "Kitsune",
                "prophecy+GreatLeader", "Amass", "Asceticism", "Continue", "Credit");
    }

    @Test
    public void testSimulatedRisingSunBatch2() throws Exception {
        runSimulatedGame(2,
                "Litter", "MountainShrine", "Ninja", "Poet", "Rice",
                "RiceBroker", "RiverShrine", "Riverboat", "Ronin", "RootCellar",
                "prophecy+GoodHarvest", "Foresight", "Gather", "Kintsugi");
    }

    @Test
    public void testSimulatedRisingSunBatch3() throws Exception {
        runSimulatedGame(2,
                "RusticVillage", "Samurai", "SnakeWitch", "Tanuki", "TeaHouse",
                "Alley", "Aristocrat", "Daimyo", "Kitsune", "Poet",
                "prophecy+KindEmperor", "Practice", "ReceiveTribute", "SeaTrade");
    }

    @Test
    public void testSimulatedAllRemainingProphecies() throws Exception {
        String[] prophecies = {
            "ApproachingArmy", "BidingTime", "Bureaucracy", "DivineWind", "Enlightenment",
            "FlourishingTrade", "Growth", "HarshWinter", "Panic", "Progress",
            "RapidExpansion", "Sickness"
        };
        for (String pr : prophecies) {
            runSimulatedGame(2,
                    "TeaHouse", "Poet", "RusticVillage", "Alley", "Craftsman",
                    "GoldMine", "Litter", "Ronin", "SnakeWitch", "Rice",
                    "prophecy+" + pr);
        }
    }

    @Test
    public void testRusticVillageDiscardsTwoIdenticalCards() throws Exception {
        Game game = createTestGame(2,
                "RusticVillage", "Village", "Smithy", "Market", "Moat",
                "Cellar", "Chapel", "Festival", "Mine", "Witch",
                "prophecy+GreatLeader");
        Player p1 = Game.players[0];
        p1.hand.clear();
        p1.discard.clear();
        p1.deck.clear();
        // Put 2 cards in deck (1 drawn by Rustic Village's +1 Card, 1 drawn after discarding 2 Coppers)
        p1.deck.add(Cards.silver.instantiate());
        p1.deck.add(Cards.gold.instantiate());
        // Hand has Rustic Village + 2 identical Coppers
        Card rv = Cards.rusticVillage.instantiate();
        p1.hand.add(rv);
        p1.hand.add(Cards.copper.instantiate());
        p1.hand.add(Cards.copper.instantiate());

        // Override controlPlayer to explicitly discard two identical Coppers
        Player origCtrl = p1.controlPlayer;
        p1.controlPlayer = new com.vdom.players.VDomPlayerSarah() {
            @Override
            public Card[] rusticVillage_cardsToDiscard(MoveContext context) {
                return new Card[] { Cards.copper, Cards.copper };
            }
        };
        try {
            MoveContext ctx = new MoveContext(game, p1);
            rv.play(game, ctx, true);
            assertEquals("Both identical Coppers should be discarded", 2, p1.discard.size());
            assertTrue(p1.discard.get(0).equals(Cards.copper));
            assertTrue(p1.discard.get(1).equals(Cards.copper));
            // Hand started with RV + 2 Coppers -> played RV, drew Silver (+1 Card), discarded 2 Coppers, drew Gold (+1 Card) -> 2 cards in hand!
            assertEquals("Should have drawn 1 card from Rustic Village + 1 card for discarding 2 identical Coppers", 2, p1.hand.size());
        } finally {
            p1.controlPlayer = origCtrl;
        }
    }

    @Test
    public void testRiceBrokerDrawScenarios() throws Exception {
        Game game = createTestGame(2,
                "RiceBroker", "Village", "Smithy", "Market", "Moat",
                "Alley", "Fishmonger", "Crown", "Festival", "Mine",
                "prophecy+GreatLeader");
        Player p1 = Game.players[0];
        Player origCtrl = p1.controlPlayer;

        // Track CardAddedToHand events (mirrors what the UI game log shows)
        final int[] addedEvents = { 0 };
        com.vdom.api.GameEventListener counter = new com.vdom.api.GameEventListener() {
            @Override
            public void gameEvent(com.vdom.api.GameEvent event) {
                if (event.getType() == com.vdom.api.GameEvent.EventType.CardAddedToHand && event.getPlayer() == p1) {
                    addedEvents[0]++;
                }
            }
        };
        game.listeners.add(counter);

        try {
            // Scenario 1: Trashing an Action with 3 in deck + 4 in discard (including a Shadow card) -> must draw all 5
            p1.hand.clear();
            p1.deck.clear();
            p1.discard.clear();
            for (int i = 0; i < 3; i++) p1.deck.add(Cards.copper.instantiate());
            for (int i = 0; i < 3; i++) p1.discard.add(Cards.silver.instantiate());
            p1.discard.add(Cards.fishmonger.instantiate());
            Card rb1 = Cards.riceBroker.instantiate();
            Card act1 = Cards.village.instantiate();
            p1.hand.add(rb1);
            p1.hand.add(act1);
            p1.controlPlayer = new com.vdom.players.VDomPlayerSarah() {
                @Override
                public Card riceBroker_cardToTrash(MoveContext context) {
                    return Cards.village;
                }
            };
            addedEvents[0] = 0;
            rb1.play(game, new MoveContext(game, p1), true);
            assertEquals("Should draw 5 cards across deck+discard reshuffle", 5, p1.hand.size());
            assertEquals("Game log should record 5 CardAddedToHand events", 5, addedEvents[0]);

            // Scenario 2: Trashing an Action when only 3 cards remain in deck + discard -> draws all 3 and stops
            p1.hand.clear();
            p1.deck.clear();
            p1.discard.clear();
            p1.deck.add(Cards.copper.instantiate());
            p1.discard.add(Cards.silver.instantiate());
            p1.discard.add(Cards.gold.instantiate());
            Card rb2 = Cards.riceBroker.instantiate();
            Card act2 = Cards.alley.instantiate();
            p1.hand.add(rb2);
            p1.hand.add(act2);
            p1.controlPlayer = new com.vdom.players.VDomPlayerSarah() {
                @Override
                public Card riceBroker_cardToTrash(MoveContext context) {
                    return Cards.alley;
                }
            };
            addedEvents[0] = 0;
            rb2.play(game, new MoveContext(game, p1), true);
            assertEquals("With only 3 cards in deck+discard, should draw 3", 3, p1.hand.size());
            assertEquals("Game log should record 3 CardAddedToHand events", 3, addedEvents[0]);

            // Scenario 3: Trashing an Action-Treasure (Crown) -> draws 2 + 5 = 7 cards
            p1.hand.clear();
            p1.deck.clear();
            p1.discard.clear();
            for (int i = 0; i < 8; i++) p1.deck.add(Cards.copper.instantiate());
            Card rb3 = Cards.riceBroker.instantiate();
            Card crown = Cards.crown.instantiate();
            p1.hand.add(rb3);
            p1.hand.add(crown);
            p1.controlPlayer = new com.vdom.players.VDomPlayerSarah() {
                @Override
                public Card riceBroker_cardToTrash(MoveContext context) {
                    return Cards.crown;
                }
            };
            addedEvents[0] = 0;
            rb3.play(game, new MoveContext(game, p1), true);
            assertEquals("Trashing Action-Treasure should draw 7 cards", 7, p1.hand.size());
            assertEquals("Game log should record 7 CardAddedToHand events", 7, addedEvents[0]);
        } finally {
            p1.controlPlayer = origCtrl;
            game.listeners.remove(counter);
        }
    }
}

