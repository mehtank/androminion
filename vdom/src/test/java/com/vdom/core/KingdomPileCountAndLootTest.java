package com.vdom.core;

import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.BeforeClass;
import org.junit.Test;

import com.vdom.api.Card;
import com.vdom.api.GameType;
import com.vdom.core.CardSet.ExpansionAllocation;

/**
 * Verifies that:
 * 1) Random kingdoms ALWAYS select exactly 10 unique kingdom piles (even with Plunder Traits,
 *    combined sideways decks, Proportional/Even allocation, or overlapping 1E/2E expansions).
 * 2) The Plunder Loot deck contains exactly 30 cards = 2 copies of each of the 15 Loot cards,
 *    and CardPile.getCount(card) accurately reports 2 per Loot card rather than 30.
 */
public class KingdomPileCountAndLootTest {

    @BeforeClass
    public static void setupClass() {
        Game.junit = true;
        Game.debug = false;
    }

    private boolean isSidewaysLandscape(Card c) {
        return c.is(Type.Event) || c.is(Type.Project) || c.is(Type.Landmark)
                || c.is(Type.Way) || c.is(Type.Trait) || c.is(Type.Ally) || c.is(Type.Prophecy);
    }

    private void assertExactTenUniqueKingdomCards(String label, CardSet set) {
        assertNotNull(label + ": CardSet should not be null", set);
        Set<Card> kingdomCards = new HashSet<Card>();
        int kingdomCount = 0;
        for (Card c : set.getCards()) {
            if (!isSidewaysLandscape(c)) {
                kingdomCount++;
                assertTrue(label + ": duplicate kingdom card " + c.getName(), kingdomCards.add(c));
            }
        }
        assertEquals(label + ": must have exactly 10 unique kingdom piles", 10, kingdomCount);
    }

    @Test
    public void testRandomKingdomsAlwaysHaveTenUniquePiles() {
        // 1) Combined randomizer deck with Traits & sideways cards enabled (previously Traits stole kingdom slots!)
        for (int i = 0; i < 60; i++) {
            CardSet set = CardSet.getCardSet(
                    GameType.Random, -1, null, null, 0,
                    ExpansionAllocation.Random, -2, 0, 0, 0,
                    true, false, false);
            assertExactTenUniqueKingdomCards("CombinedRandom#" + i, set);
        }

        // 2) Proportional allocation across all expansions (previously Math.round caused <10 or >10!)
        for (int i = 0; i < 40; i++) {
            CardSet set = CardSet.getCardSet(
                    GameType.Random, -1, null, null, 0,
                    ExpansionAllocation.Proportional, -2, 0, 0, 0,
                    true, false, false);
            assertExactTenUniqueKingdomCards("ProportionalAll#" + i, set);
        }

        // 3) Even allocation with overlapping 1E + 2E expansions (previously duplicates caused <10!)
        List<Expansion> overlapping = Arrays.asList(
                Expansion.Seaside, Expansion.Seaside2E, Expansion.Prosperity, Expansion.Prosperity2E);
        for (int i = 0; i < 40; i++) {
            CardSet set = CardSet.getCardSet(
                    GameType.Random, -1, overlapping, null, 0,
                    ExpansionAllocation.Even, 0, 0, 0, 0,
                    false, false, false);
            assertExactTenUniqueKingdomCards("OverlappingEven#" + i, set);
        }

        // 4) Plunder-only with combined sideways (high density of Traits!)
        List<Expansion> plunderOnly = Collections.singletonList(Expansion.Plunder);
        for (int i = 0; i < 60; i++) {
            CardSet set = CardSet.getCardSet(
                    GameType.Random, -1, plunderOnly, null, 0,
                    ExpansionAllocation.Random, -2, 0, 0, 0,
                    true, true, false);
            assertExactTenUniqueKingdomCards("PlunderWithTraits#" + i, set);
        }
    }

    @Test
    public void testLootDeckHasTwoCopiesOfEachLootCard() {
        assertEquals("There must be 15 distinct Loot cards", 15, Cards.lootCards.size());
        CardPile lootPile = Cards.virtualLoot.getPileCreator().create(Cards.virtualLoot, 30);
        assertEquals("Total Loot deck size must be 30", 30, lootPile.getCount());

        for (Card lootCard : Cards.lootCards) {
            assertEquals("Each Loot card must have exactly 2 copies: " + lootCard.getName(),
                    2, lootPile.getCount(lootCard));
        }

        // Remove top card and verify its specific count drops from 2 to 1 while total drops to 29
        Card removed = lootPile.removeCard();
        assertNotNull(removed);
        assertEquals(29, lootPile.getCount());
        assertEquals(1, lootPile.getCount(removed));

        // Verify UI pile mapping: only virtualLoot is shown as a single NON_SUPPLY_PILE;
        // individual Loot cards use VARIABLE_CARDS_PILE so they don't clutter the table as 15 piles.
        com.vdom.comms.MyCard virtualLootUi = RemotePlayer.makeMyCard(Cards.virtualLoot, 1, false, false, false, false, true);
        assertEquals(com.vdom.comms.MyCard.NON_SUPPLY_PILE, virtualLootUi.pile);
        for (Card lootCard : Cards.lootCards) {
            com.vdom.comms.MyCard itemUi = RemotePlayer.makeMyCard(lootCard, 2, false, false, false, false, false);
            assertEquals("Individual Loot card should not appear as separate table pile: " + lootCard.getName(),
                    com.vdom.comms.MyCard.VARIABLE_CARDS_PILE, itemUi.pile);
            assertTrue(itemUi.isLoot);
        }
    }
}
