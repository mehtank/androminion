package com.vdom.players;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import com.vdom.api.Card;
import com.vdom.core.BasePlayer;
import com.vdom.core.CardList;
import com.vdom.core.Cards;
import com.vdom.core.GetCardsInGameOptions;
import com.vdom.core.MoveContext;
import com.vdom.core.Player;
import com.vdom.core.Type;

/**
 * Strong strategic Dominion AI ("Grandmaster (AI)") designed for all expansions
 * (Base through Rising Sun, including 2nd Editions, Allies, Plunder, and Rising Sun).
 *
 * Key strengths over legacy AIs:
 * - Dynamic deck analysis (coin density, terminal/village action balance, trashing needs)
 * - Real-time VP differential and 3-pile / Province / Colony endgame awareness
 * - Smart action sequencing (villages/cantrips/multipliers/trashers/draw/payloads + Shadow cards)
 * - Smart Coffers, Villagers, Debt, Loot, Event, and Project decisions
 * - Expansion-aware card valuation across all sets rather than random highest-cost buying
 */
public class VDomPlayerGrandmaster extends BasePlayer {

    private static final Card[] TRASH_PRIORITY = new Card[] {
        Cards.curse,
        Cards.rats,
        Cards.overgrownEstate,
        Cards.ruinedVillage,
        Cards.ruinedMarket,
        Cards.survivors,
        Cards.ruinedLibrary,
        Cards.abandonedMine,
        Cards.virtualRuins,
        Cards.hovel,
        Cards.necropolis,
        Cards.estate,
        Cards.cursedGold,
        Cards.copper,
        Cards.masterpiece,
        Cards.pasture,
        Cards.pouch,
        Cards.magicLamp
    };

    private static final Set<Cards.Kind> TOP_TRASHERS = new HashSet<Cards.Kind>();
    private static final Set<Cards.Kind> GOOD_TRASHERS = new HashSet<Cards.Kind>();
    private static final Set<Cards.Kind> STRONG_DRAW = new HashSet<Cards.Kind>();
    private static final Set<Cards.Kind> STRONG_ATTACKS = new HashSet<Cards.Kind>();
    private static final Set<Cards.Kind> ACTION_MULTIPLIERS = new HashSet<Cards.Kind>();
    private static final Set<Cards.Kind> MANDATORY_HAND_TRASHERS = new HashSet<Cards.Kind>();

    static {
        // Premier deck thinners
        TOP_TRASHERS.add(Cards.Kind.Chapel);
        TOP_TRASHERS.add(Cards.Kind.Sentry);
        TOP_TRASHERS.add(Cards.Kind.Steward);
        TOP_TRASHERS.add(Cards.Kind.JunkDealer);
        TOP_TRASHERS.add(Cards.Kind.Forager);
        TOP_TRASHERS.add(Cards.Kind.Raze);
        TOP_TRASHERS.add(Cards.Kind.Recruiter);
        TOP_TRASHERS.add(Cards.Kind.Priest);
        TOP_TRASHERS.add(Cards.Kind.Shaman);
        TOP_TRASHERS.add(Cards.Kind.Pickaxe);
        TOP_TRASHERS.add(Cards.Kind.RiceBroker);
        TOP_TRASHERS.add(Cards.Kind.MountainShrine);
        TOP_TRASHERS.add(Cards.Kind.SecludedShrine);
        TOP_TRASHERS.add(Cards.Kind.Forge);
        TOP_TRASHERS.add(Cards.Kind.Count);
        TOP_TRASHERS.add(Cards.Kind.Masquerade);
        TOP_TRASHERS.add(Cards.Kind.Ambassador);
        TOP_TRASHERS.add(Cards.Kind.Lookout);
        TOP_TRASHERS.add(Cards.Kind.Salvager);
        TOP_TRASHERS.add(Cards.Kind.TradingPost);

        // Useful remodelers / single trashers
        GOOD_TRASHERS.add(Cards.Kind.Remodel);
        GOOD_TRASHERS.add(Cards.Kind.Expand);
        GOOD_TRASHERS.add(Cards.Kind.Upgrade);
        GOOD_TRASHERS.add(Cards.Kind.Moneylender);
        GOOD_TRASHERS.add(Cards.Kind.Mine);
        GOOD_TRASHERS.add(Cards.Kind.Remake);
        GOOD_TRASHERS.add(Cards.Kind.Develop);
        GOOD_TRASHERS.add(Cards.Kind.Bishop);
        GOOD_TRASHERS.add(Cards.Kind.Apprentice);
        GOOD_TRASHERS.add(Cards.Kind.SpiceMerchant);
        GOOD_TRASHERS.add(Cards.Kind.Butcher);
        GOOD_TRASHERS.add(Cards.Kind.StoneMason);
        GOOD_TRASHERS.add(Cards.Kind.Modify);
        GOOD_TRASHERS.add(Cards.Kind.Broker);
        GOOD_TRASHERS.add(Cards.Kind.Student);
        GOOD_TRASHERS.add(Cards.Kind.Rope);
        GOOD_TRASHERS.add(Cards.Kind.PrizeGoat);
        GOOD_TRASHERS.add(Cards.Kind.Crucible);
        GOOD_TRASHERS.add(Cards.Kind.Replace);
        GOOD_TRASHERS.add(Cards.Kind.Graverobber);
        GOOD_TRASHERS.add(Cards.Kind.Altar);
        GOOD_TRASHERS.add(Cards.Kind.Catapult);
        GOOD_TRASHERS.add(Cards.Kind.Sacrifice);
        GOOD_TRASHERS.add(Cards.Kind.Lurker);
        GOOD_TRASHERS.add(Cards.Kind.Mill);

        // Premier draw engines
        STRONG_DRAW.add(Cards.Kind.Wharf);
        STRONG_DRAW.add(Cards.Kind.Laboratory);
        STRONG_DRAW.add(Cards.Kind.Smithy);
        STRONG_DRAW.add(Cards.Kind.Witch);
        STRONG_DRAW.add(Cards.Kind.SeaWitch);
        STRONG_DRAW.add(Cards.Kind.CouncilRoom);
        STRONG_DRAW.add(Cards.Kind.Margrave);
        STRONG_DRAW.add(Cards.Kind.Torturer);
        STRONG_DRAW.add(Cards.Kind.HuntingGrounds);
        STRONG_DRAW.add(Cards.Kind.Rabble);
        STRONG_DRAW.add(Cards.Kind.Minion);
        STRONG_DRAW.add(Cards.Kind.Library);
        STRONG_DRAW.add(Cards.Kind.WatchTower);
        STRONG_DRAW.add(Cards.Kind.Courtier);
        STRONG_DRAW.add(Cards.Kind.Patrol);
        STRONG_DRAW.add(Cards.Kind.Stables);
        STRONG_DRAW.add(Cards.Kind.Pilgrim);
        STRONG_DRAW.add(Cards.Kind.Crew);
        STRONG_DRAW.add(Cards.Kind.SwampShacks);
        STRONG_DRAW.add(Cards.Kind.ImperialEnvoy);
        STRONG_DRAW.add(Cards.Kind.RootCellar);
        STRONG_DRAW.add(Cards.Kind.Artist);
        STRONG_DRAW.add(Cards.Kind.Marquis);
        STRONG_DRAW.add(Cards.Kind.Litter);
        STRONG_DRAW.add(Cards.Kind.LandingParty);
        STRONG_DRAW.add(Cards.Kind.Longship);
        STRONG_DRAW.add(Cards.Kind.Stowaway);
        STRONG_DRAW.add(Cards.Kind.Figurine);
        STRONG_DRAW.add(Cards.Kind.TidePools);
        STRONG_DRAW.add(Cards.Kind.GuardDog);
        STRONG_DRAW.add(Cards.Kind.Garrison);
        STRONG_DRAW.add(Cards.Kind.Warlord);

        // Premier attacks
        STRONG_ATTACKS.add(Cards.Kind.Witch);
        STRONG_ATTACKS.add(Cards.Kind.SeaWitch);
        STRONG_ATTACKS.add(Cards.Kind.Mountebank);
        STRONG_ATTACKS.add(Cards.Kind.Torturer);
        STRONG_ATTACKS.add(Cards.Kind.Militia);
        STRONG_ATTACKS.add(Cards.Kind.GhostShip);
        STRONG_ATTACKS.add(Cards.Kind.Goons);
        STRONG_ATTACKS.add(Cards.Kind.Margrave);
        STRONG_ATTACKS.add(Cards.Kind.Rabble);
        STRONG_ATTACKS.add(Cards.Kind.Familiar);
        STRONG_ATTACKS.add(Cards.Kind.YoungWitch);
        STRONG_ATTACKS.add(Cards.Kind.Jester);
        STRONG_ATTACKS.add(Cards.Kind.Cultist);
        STRONG_ATTACKS.add(Cards.Kind.Swindler);
        STRONG_ATTACKS.add(Cards.Kind.Minion);
        STRONG_ATTACKS.add(Cards.Kind.Soothsayer);
        STRONG_ATTACKS.add(Cards.Kind.SwampHag);
        STRONG_ATTACKS.add(Cards.Kind.HauntedWoods);
        STRONG_ATTACKS.add(Cards.Kind.Enchantress);
        STRONG_ATTACKS.add(Cards.Kind.OldWitch);
        STRONG_ATTACKS.add(Cards.Kind.Gatekeeper);
        STRONG_ATTACKS.add(Cards.Kind.Barbarian);
        STRONG_ATTACKS.add(Cards.Kind.Corsair);
        STRONG_ATTACKS.add(Cards.Kind.Frigate);
        STRONG_ATTACKS.add(Cards.Kind.Cutthroat);
        STRONG_ATTACKS.add(Cards.Kind.Ninja);
        STRONG_ATTACKS.add(Cards.Kind.SnakeWitch);
        STRONG_ATTACKS.add(Cards.Kind.Footpad);

        // Action multipliers
        ACTION_MULTIPLIERS.add(Cards.Kind.KingsCourt);
        ACTION_MULTIPLIERS.add(Cards.Kind.ThroneRoom);
        ACTION_MULTIPLIERS.add(Cards.Kind.Disciple);
        ACTION_MULTIPLIERS.add(Cards.Kind.Crown);
        ACTION_MULTIPLIERS.add(Cards.Kind.Procession);
        ACTION_MULTIPLIERS.add(Cards.Kind.Flagship);
        ACTION_MULTIPLIERS.add(Cards.Kind.Daimyo);

        // Cards that force trashing from hand (don't play if hand only has great cards!)
        MANDATORY_HAND_TRASHERS.add(Cards.Kind.Remodel);
        MANDATORY_HAND_TRASHERS.add(Cards.Kind.Expand);
        MANDATORY_HAND_TRASHERS.add(Cards.Kind.Upgrade);
        MANDATORY_HAND_TRASHERS.add(Cards.Kind.Remake);
        MANDATORY_HAND_TRASHERS.add(Cards.Kind.Develop);
        MANDATORY_HAND_TRASHERS.add(Cards.Kind.Bishop);
        MANDATORY_HAND_TRASHERS.add(Cards.Kind.Apprentice);
        MANDATORY_HAND_TRASHERS.add(Cards.Kind.Salvager);
        MANDATORY_HAND_TRASHERS.add(Cards.Kind.JunkDealer);
        MANDATORY_HAND_TRASHERS.add(Cards.Kind.Pickaxe);
        MANDATORY_HAND_TRASHERS.add(Cards.Kind.RiceBroker);
        MANDATORY_HAND_TRASHERS.add(Cards.Kind.Crucible);
        MANDATORY_HAND_TRASHERS.add(Cards.Kind.Replace);
        MANDATORY_HAND_TRASHERS.add(Cards.Kind.Altar);
        MANDATORY_HAND_TRASHERS.add(Cards.Kind.Sacrifice);
        MANDATORY_HAND_TRASHERS.add(Cards.Kind.Catapult);
        MANDATORY_HAND_TRASHERS.add(Cards.Kind.Forge);
        MANDATORY_HAND_TRASHERS.add(Cards.Kind.Trader);
        MANDATORY_HAND_TRASHERS.add(Cards.Kind.Modify);
        MANDATORY_HAND_TRASHERS.add(Cards.Kind.Broker);
        MANDATORY_HAND_TRASHERS.add(Cards.Kind.Student);
    }

    private static class DeckStats {
        int totalCards;
        int totalCoin;
        double avgCoin;
        int coppers;
        int silvers;
        int golds;
        int platinums;
        int loots;
        int actions;
        int terminals;
        int villages;
        int cantrips;
        int netActionDelta;
        int drawCards;
        int trashers;
        int attacks;
        int extraBuys;
        int junkCount;
        int victoryCount;
        int curseCount;
        int estateCount;
        int duchyCount;
        int provinceCount;
        int colonyCount;
        int uniqueCardNames;
        int distinctActionTypes;
        int debtCards;
        Map<Cards.Kind, Integer> counts = new HashMap<Cards.Kind, Integer>();

        // Game state
        boolean colonyGame;
        int provincesLeft;
        int coloniesLeft;
        int cursesLeft;
        int emptyPiles;
        int myVp;
        int maxOppVp;
        int vpLead;
        boolean endgame;
        boolean lateGame;
        boolean urgentEndgame;

        int count(Cards.Kind k) {
            Integer v = counts.get(k);
            return v == null ? 0 : v;
        }
    }

    @Override
    public boolean isAi() {
        return true;
    }

    @Override
    public String getPlayerName() {
        return getPlayerName(false);
    }

    @Override
    public String getPlayerName(boolean maskName) {
        return maskName ? "Player " + (playerNumber + 1) : "Grandmaster";
    }

    @Override
    public void newGame(MoveContext context) {
        super.newGame(context);
        midGame = 11;
    }

    @Override
    public Card[] getTrashCards() {
        return TRASH_PRIORITY;
    }

    private DeckStats analyze(MoveContext context) {
        DeckStats s = new DeckStats();
        ArrayList<Card> all = getAllCards();
        s.totalCards = all.size();
        Set<String> names = new HashSet<String>();
        Set<Cards.Kind> actionKinds = new HashSet<Cards.Kind>();

        for (Card c : all) {
            names.add(c.getName());
            Cards.Kind k = c.getKind();
            Integer cur = s.counts.get(k);
            s.counts.put(k, cur == null ? 1 : cur + 1);

            if (c.is(Type.Treasure, this, context)) {
                int coinVal = c.getAddGold();
                if (k == Cards.Kind.FoolsGold) coinVal = 2;
                else if (k == Cards.Kind.Bank) coinVal = 3;
                else if (k == Cards.Kind.Venture) coinVal = 2;
                else if (k == Cards.Kind.Platinum) coinVal = 5;
                else if (c.is(Type.Loot)) coinVal = Math.max(coinVal, 3);
                s.totalCoin += coinVal;
            }
            if (c.is(Type.Action, this)) {
                s.actions++;
                actionKinds.add(k);
                s.totalCoin += c.getAddGold() + c.getAddGoldNextTurn() + c.getAddCoffers();
                int addA = c.getAddActions() + c.getAddActionsNextTurn();
                s.netActionDelta += (addA - 1);
                if (addA == 0) s.terminals++;
                else if (addA >= 2) s.villages++;
                else if (c.getAddCards() > 0) s.cantrips++;

                if (c.getAddCards() >= 2 || c.getAddCardsNextTurn() >= 2 || STRONG_DRAW.contains(k)) {
                    s.drawCards++;
                }
                if (TOP_TRASHERS.contains(k) || GOOD_TRASHERS.contains(k)) {
                    s.trashers++;
                }
                if (c.is(Type.Attack, this)) {
                    s.attacks++;
                }
            }
            if (c.getAddBuys() > 0 || c.getAddBuysNextTurn() > 0) {
                s.extraBuys += c.getAddBuys() + c.getAddBuysNextTurn();
            }
            if (c.is(Type.Loot)) s.loots++;
            if (k == Cards.Kind.Copper) s.coppers++;
            else if (k == Cards.Kind.Silver) s.silvers++;
            else if (k == Cards.Kind.Gold) s.golds++;
            else if (k == Cards.Kind.Platinum) s.platinums++;
            else if (k == Cards.Kind.Curse) { s.curseCount++; s.junkCount++; }
            else if (k == Cards.Kind.Estate) { s.estateCount++; s.junkCount++; s.victoryCount++; }
            else if (k == Cards.Kind.Duchy) { s.duchyCount++; s.victoryCount++; }
            else if (k == Cards.Kind.Province) { s.provinceCount++; s.victoryCount++; }
            else if (k == Cards.Kind.Colony) { s.colonyCount++; s.victoryCount++; }
            else if (c.is(Type.Victory, this)) s.victoryCount++;
            else if (c.is(Type.Ruins) || c.is(Type.Shelter)) s.junkCount++;

            if (c.getDebtCost(context) > 0) s.debtCards++;
        }

        // Excess coppers beyond 3 are always prime trash targets (e.g. for Chapel!)
        s.junkCount += Math.max(0, s.coppers - 3);

        s.uniqueCardNames = names.size();
        s.distinctActionTypes = actionKinds.size();
        s.avgCoin = s.totalCards > 0 ? ((double) s.totalCoin) / s.totalCards : 0.7;

        s.colonyGame = context.cardInGame(Cards.colony);
        s.provincesLeft = context.game.pileSize(Cards.province);
        s.coloniesLeft = s.colonyGame ? context.game.pileSize(Cards.colony) : 99;
        s.cursesLeft = context.game.pileSize(Cards.curse);
        s.emptyPiles = context.game.emptyPiles();

        s.myVp = this.getVPs();
        s.maxOppVp = Integer.MIN_VALUE;
        for (Player p : context.game.getPlayersInTurnOrder()) {
            if (p != this) {
                int oppVp = p.getVPs();
                if (oppVp > s.maxOppVp) s.maxOppVp = oppVp;
            }
        }
        if (s.maxOppVp == Integer.MIN_VALUE) s.maxOppVp = 0;
        s.vpLead = s.myVp - s.maxOppVp;

        int keyGreenLeft = s.colonyGame ? Math.min(s.provincesLeft, s.coloniesLeft) : s.provincesLeft;
        s.lateGame = keyGreenLeft <= 5 || s.emptyPiles >= 2 || turnCount >= 11;
        s.endgame = keyGreenLeft <= 4 || (s.emptyPiles >= 2 && keyGreenLeft <= 6);
        s.urgentEndgame = keyGreenLeft <= 2 || s.emptyPiles >= 2;
        return s;
    }

    // =========================================================================
    // ACTION PHASE: Smart sequencing & play evaluation
    // =========================================================================

    @Override
    public Card doAction(MoveContext context) {
        if (context.getActionsLeft() <= 0) {
            return null;
        }

        ArrayList<Card> candidates = new ArrayList<Card>();
        for (Card c : getHand()) {
            if (c.is(Type.Action, this) && context.canPlay(c)) {
                candidates.add(c);
            }
        }

        if (candidates.isEmpty()) {
            return null;
        }

        DeckStats stats = analyze(context);
        int actionsLeft = context.getActionsLeft();

        int otherPlayableActions = 0;
        int terminalsInHand = 0;
        int villagesInHand = 0;
        int highValueActionTargets = 0;
        int trashTargetsInHand = countTrashTargetsInHand(stats);
        int junkToDiscardInHand = countDiscardableJunkInHand();

        for (Card c : candidates) {
            otherPlayableActions++;
            if (c.getAddActions() == 0) terminalsInHand++;
            if (c.getAddActions() >= 2) villagesInHand++;
            if (!ACTION_MULTIPLIERS.contains(c.getKind())
                    && !MANDATORY_HAND_TRASHERS.contains(c.getKind())
                    && (c.getAddCards() >= 2 || c.getAddGold() >= 2 || c.getAddActions() >= 2
                        || c.is(Type.Attack, this) || c.is(Type.Duration))) {
                highValueActionTargets++;
            }
        }

        Card bestCard = null;
        double bestScore = 0.0; // Threshold > 0 means worth playing

        for (Card c : candidates) {
            double score = scoreActionToPlay(c, context, stats, actionsLeft,
                    otherPlayableActions, terminalsInHand, villagesInHand,
                    highValueActionTargets, trashTargetsInHand, junkToDiscardInHand);
            if (score > bestScore) {
                bestScore = score;
                bestCard = c;
            }
        }

        return bestCard;
    }

    private double scoreActionToPlay(Card c, MoveContext context, DeckStats stats,
                                     int actionsLeft, int playableActions, int terminalsInHand,
                                     int villagesInHand, int highValueTargets,
                                     int trashTargetsInHand, int junkToDiscardInHand) {
        Cards.Kind k = c.getKind();

        // Guard against actively harmful plays
        if (k == Cards.Kind.TreasureMap) {
            int tmCount = 0;
            for (Card h : getHand()) {
                if (h.getKind() == Cards.Kind.TreasureMap) tmCount++;
            }
            return tmCount >= 2 ? 95.0 : -100.0;
        }
        if (k == Cards.Kind.Tactician) {
            if (context.countCardsInPlay(Cards.tactician) > 0) return -100.0;
            int estCoin = getCoinEstimate(context);
            if (estCoin >= 8 || (stats.colonyGame && estCoin >= 11)) return -50.0;
            if (getHand().size() <= 1) return -50.0;
            return 28.0;
        }
        if (k == Cards.Kind.Moneylender) {
            return getHand().contains(Cards.copper) ? 62.0 : -10.0;
        }
        if (k == Cards.Kind.Chapel) {
            int chapelTargets = countChapelTargetsInHand(stats);
            return chapelTargets > 0 ? 86.0 : -10.0;
        }
        if (k == Cards.Kind.Mine) {
            if (getHand().contains(Cards.silver) && context.game.pileSize(Cards.gold) > 0) return 58.0;
            if (getHand().contains(Cards.copper) && context.game.pileSize(Cards.silver) > 0) return 45.0;
            return -10.0;
        }
        if (k == Cards.Kind.Island) {
            // Play Island if we hold a Victory card to tuck away, or late game
            for (Card h : getHand()) {
                if (h != c && h.is(Type.Victory, this)) return 55.0;
            }
            return stats.endgame ? 25.0 : -5.0;
        }
        if (k == Cards.Kind.Cellar || k == Cards.Kind.Warehouse) {
            // Play sifters if we have junk to discard or extra actions
            if (junkToDiscardInHand > 0) return 74.0;
            return (c.getAddActions() >= 1 && getHand().size() >= 4) ? 15.0 : -5.0;
        }
        if (k == Cards.Kind.ShantyTown) {
            // Best when it's the last action in hand for +2 Cards
            if (playableActions == 1) return 85.0;
            if (actionsLeft == 1 && terminalsInHand >= 1) return 80.0;
            return 35.0;
        }
        if (k == Cards.Kind.Menagerie) {
            Set<String> seen = new HashSet<String>();
            boolean dup = false;
            for (Card h : getHand()) {
                if (h == c) continue;
                if (!seen.add(h.getName())) { dup = true; break; }
            }
            return dup ? 45.0 : 94.0;
        }

        // Action multipliers: hold for a strong target
        if (ACTION_MULTIPLIERS.contains(k)) {
            if (k == Cards.Kind.Flagship || k == Cards.Kind.Daimyo) {
                // Next-action multipliers: great right before a strong non-Command Action
                return highValueTargets > 0 ? 92.0 : (playableActions > 1 ? 68.0 : 12.0);
            }
            if (highValueTargets > 0) {
                // Play villages first if we're at 1 action and want to keep chaining, else multiply!
                return (actionsLeft == 1 && villagesInHand > 0) ? 72.0 : 88.0;
            }
            return playableActions > 1 ? 40.0 : -5.0;
        }

        // Mandatory trashers: don't destroy valuable cards!
        if (MANDATORY_HAND_TRASHERS.contains(k)) {
            if (getHand().size() <= 1) return -20.0;
            if (trashTargetsInHand == 0 && !canProfitablyRemodelFromHand(context, stats)) {
                return -15.0;
            }
            double base = (c.getAddActions() >= 1) ? 76.0 : 56.0;
            return base + trashTargetsInHand * 4.0;
        }

        int addActions = c.getAddActions();
        int addCards = c.getAddCards();
        int addGold = c.getAddGold();
        int addBuys = c.getAddBuys();
        int addCoffers = c.getAddCoffers();
        int addVillagers = c.getAddVillagers();
        int addFavors = c.getAddFavors();
        int nextDraw = c.getAddCardsNextTurn();
        int nextGold = c.getAddGoldNextTurn();
        int nextActions = c.getAddActionsNextTurn();

        // 1. Non-terminal Villages (+2 Actions) go FIRST so we never get action-starved
        if (addActions >= 2) {
            double score = 84.0 + addCards * 4.0 + addGold * 2.5 + addBuys * 2.0 + nextDraw * 3.0;
            if (terminalsInHand > 0 && actionsLeft <= 1) score += 15.0;
            return score;
        }

        // 2. Pure cantrips / non-terminal actions (+1 Action) go before terminals
        if (addActions == 1) {
            double score = 70.0 + addCards * 5.0 + addGold * 3.0 + addBuys * 2.0
                    + addCoffers * 2.5 + addVillagers * 3.0 + addFavors * 2.0
                    + nextDraw * 3.0 + nextGold * 2.0 + nextActions * 2.0;
            if (TOP_TRASHERS.contains(k) && trashTargetsInHand > 0) score += 10.0;
            if (c.is(Type.Attack, this)) score += 6.0;
            return score;
        }

        // 3. Terminal actions (addActions == 0)
        // If we have extra actions left, play terminal DRAW first so we can draw more villages/actions!
        double score = 20.0 + addCards * 7.5 + nextDraw * 5.5
                + addGold * 4.5 + nextGold * 3.5
                + addBuys * 3.0 + addCoffers * 4.0 + addVillagers * 5.0 + addFavors * 2.5;

        if (actionsLeft >= 2 && (addCards >= 2 || STRONG_DRAW.contains(k))) {
            score += 24.0; // Draw first while we have spare actions!
        }
        if (STRONG_ATTACKS.contains(k)) {
            score += 12.0;
            if ((k == Cards.Kind.Witch || k == Cards.Kind.SeaWitch || k == Cards.Kind.Mountebank
                    || k == Cards.Kind.Familiar || k == Cards.Kind.Soothsayer || k == Cards.Kind.OldWitch)
                    && stats.cursesLeft > 0) {
                score += 14.0;
            }
        }
        if (TOP_TRASHERS.contains(k) && trashTargetsInHand > 0) {
            score += 18.0;
        }
        if (c.is(Type.Duration)) {
            score += 6.0;
        }
        // Slight penalty for debt-giving terminals if already holding heavy debt
        if ((k == Cards.Kind.ImperialEnvoy || k == Cards.Kind.RootCellar || k == Cards.Kind.Litter)
                && getDebtTokenCount() >= 4) {
            score -= 10.0;
        }
        // Prefer playing from hand slightly over Shadow deck unless Shadow card is stronger
        if (c.is(Type.Shadow) && !getHand().contains(c)) {
            score -= 1.0;
        }

        return score;
    }

    private int countChapelTargetsInHand(DeckStats stats) {
        int count = 0;
        int remCoin = stats.totalCoin;
        for (Card h : getHand()) {
            Cards.Kind k = h.getKind();
            if (k == Cards.Kind.Curse || h.is(Type.Ruins) || k == Cards.Kind.Rats
                    || k == Cards.Kind.OvergrownEstate || k == Cards.Kind.Hovel) {
                count++;
            } else if (k == Cards.Kind.Estate && !stats.urgentEndgame && stats.provincesLeft > 3) {
                count++;
            } else if (k == Cards.Kind.Copper && remCoin > 4) {
                count++;
                remCoin--;
            }
        }
        return count;
    }

    private int countTrashTargetsInHand(DeckStats stats) {
        int count = 0;
        for (Card h : getHand()) {
            Cards.Kind k = h.getKind();
            if (k == Cards.Kind.Curse || h.is(Type.Ruins) || k == Cards.Kind.Rats
                    || k == Cards.Kind.OvergrownEstate || k == Cards.Kind.Hovel) {
                count++;
            } else if (k == Cards.Kind.Estate && !stats.urgentEndgame) {
                count++;
            } else if (k == Cards.Kind.Copper && stats.totalCoin > 5 && stats.coppers > 2) {
                count++;
            } else if (k == Cards.Kind.JewelledEgg) {
                count++; // Trashing Jewelled Egg gains a Loot!
            }
        }
        return count;
    }

    private int countDiscardableJunkInHand() {
        int count = 0;
        for (Card h : getHand()) {
            if (h.getKind() == Cards.Kind.Curse || h.getKind() == Cards.Kind.Tunnel
                    || h.getKind() == Cards.Kind.FaithfulHound
                    || (h.is(Type.Victory, this) && !h.is(Type.Action, this) && !h.is(Type.Treasure, this, null))
                    || h.is(Type.Ruins)) {
                count++;
            }
        }
        return count;
    }

    private boolean canProfitablyRemodelFromHand(MoveContext context, DeckStats stats) {
        for (Card h : getHand()) {
            int cost = h.getCost(context);
            if (h.getKind() == Cards.Kind.Gold && stats.provincesLeft > 0) return true;
            if (h.getKind() == Cards.Kind.Estate && !stats.urgentEndgame) return true;
            if (h.getKind() == Cards.Kind.JewelledEgg) return true;
            if (h.getKind() == Cards.Kind.Province && stats.colonyGame && stats.coloniesLeft > 0) return true;
            if (h.getKind() == Cards.Kind.Silver && cost + 2 >= 5) return true;
        }
        return false;
    }

    // =========================================================================
    // BUY PHASE & GENERAL CARD VALUATION
    // =========================================================================

    @Override
    public Card doBuy(MoveContext context) {
        if (context.getBuysLeft() <= 0) {
            return null;
        }
        // Cannot buy cards while in Debt (engine handles paying off debt first, safeguard here)
        if (getDebtTokenCount() > 0) {
            return null;
        }

        DeckStats stats = analyze(context);
        int coins = context.getCoinAvailableForBuy();

        Card[] buyables = context.getCardsInGame(GetCardsInGameOptions.Buyables);
        Card bestCard = null;
        double bestScore = 1.5; // Must beat passing (passing = 0)

        for (Card card : buyables) {
            if (!context.canBuy(card)) {
                continue;
            }
            double score = scoreCardToGain(card, context, stats, true, coins);
            if (score > bestScore) {
                bestScore = score;
                bestCard = card;
            }
        }

        return bestCard;
    }

    @Override
    protected Card bestCardInPlay(final MoveContext context, int maxCost, boolean exactCost, int maxDebtCost,
                                  boolean potion, boolean actionOnly, boolean victoryCardAllowed,
                                  boolean mustCostLessThanMax, boolean mustPick, Card except,
                                  GetCardsInGameOptions cardsInGameType, boolean durationsAllowed,
                                  boolean commandsAllowed) {
        boolean isBuy = (maxCost == -1);
        if (isBuy) {
            maxCost = COST_MAX;
            maxDebtCost = COST_MAX;
        }

        Card[] cards = context.getCardsInGame(cardsInGameType, true);
        DeckStats stats = analyze(context);
        int maxPotionCost = potion ? 1 : 0;

        Card bestGood = null;
        double bestGoodScore = -1e9;
        Card bestAny = null;
        double bestAnyScore = -1e9;

        for (Card card : cards) {
            int cardCost = card.getCost(context);
            int cardDebt = card.getDebtCost(context);
            int cardPotion = card.costPotion() ? 1 : 0;

            if (card.is(Type.Landmark, context.player)
                    || card.is(Type.Way, context.player)
                    || card.is(Type.Shelter, context.player)
                    || card.is(Type.Ally)
                    || card.is(Type.Trait)
                    || card.is(Type.Prophecy)
                    || card.equals(Cards.abandonedMine)
                    || card.equals(Cards.ruinedLibrary)
                    || card.equals(Cards.ruinedMarket)
                    || card.equals(Cards.ruinedVillage)
                    || card.equals(Cards.survivors)
                    || (except != null && card.equals(except))
                    || (card.is(Type.Knight, null) && !card.equals(Cards.virtualKnight))
                    || !Cards.isSupplyCard(card)
                    || !context.isCardOnTop(card)
                    || (actionOnly && !card.is(Type.Action))
                    || (!victoryCardAllowed && card.is(Type.Victory, context.player) && !card.equals(Cards.curse))
                    || (!durationsAllowed && card.is(Type.Duration, null))
                    || (!commandsAllowed && card.is(Type.Command, null))
                    || (exactCost && (cardCost != maxCost || cardDebt != maxDebtCost || maxPotionCost != cardPotion))
                    || (cardCost > maxCost || cardDebt > maxDebtCost || cardPotion > maxPotionCost)
                    || (mustCostLessThanMax && (cardCost == maxCost && cardDebt == maxDebtCost && maxPotionCost == cardPotion))
                    || (isBuy && !context.canBuy(card))) {
                continue;
            }

            double score = scoreCardToGain(card, context, stats, isBuy, maxCost);
            if (score > bestAnyScore) {
                bestAnyScore = score;
                bestAny = card;
            }
            if (score > 0.0 && !card.equals(Cards.curse) && score > bestGoodScore) {
                bestGoodScore = score;
                bestGood = card;
            }
        }

        if (bestGood != null) {
            return bestGood;
        }
        if (mustPick && bestAny != null) {
            return bestAny;
        }
        return null;
    }

    private double scoreCardToGain(Card card, MoveContext context, DeckStats stats, boolean isBuy, int budget) {
        Cards.Kind k = card.getKind();

        // Never voluntarily buy/gain Curse, Ruins, Copper (unless forced), Rats
        if (k == Cards.Kind.Curse || card.is(Type.Ruins) || k == Cards.Kind.Rats) {
            return -500.0;
        }
        if (k == Cards.Kind.Copper) {
            if (stats.totalCoin < 3) {
                return 120.0; // Recover economy (e.g. under Panic prophecy)
            }
            // Only gain Copper if Gardens/alt-VP endgame win or forced
            if (stats.count(Cards.Kind.Gardens) >= 3 && stats.urgentEndgame && stats.totalCards % 10 == 9) {
                return 12.0;
            }
            return -100.0;
        }
        if (k == Cards.Kind.Potion && !shouldBuyPotion()) {
            return -200.0;
        }
        if (k == Cards.Kind.Potion && potionCount >= 1) {
            return -150.0;
        }

        int embargos = context.getEmbargosIfCursesLeft(card);
        if (isBuy && embargos > 0) {
            // Embargoed pile is usually awful unless it wins the game
            if (!wouldWinGameNow(card, context, stats)) {
                return -80.0 * embargos;
            }
        }

        // Check immediate game-ending impact (3-pile, last Province, last Colony)
        boolean endsGame = wouldEndGame(card, context, stats);
        int gainVp = estimateCardVp(card, context, stats);
        if (endsGame) {
            if (stats.vpLead + gainVp > 0) {
                return 10000.0 + gainVp * 100.0; // Instant win!
            } else if (stats.vpLead + gainVp < 0) {
                return -1000.0; // Don't end the game in a loss!
            }
        }

        // Events & Projects
        if (card.is(Type.Event)) {
            return scoreEvent(card, context, stats, budget);
        }
        if (card.is(Type.Project)) {
            return scoreProject(card, context, stats);
        }

        int cost = card.getCost(context);
        int debt = card.getDebtCost(context);
        int owned = stats.count(k);

        // =====================================================================
        // VICTORY CARDS (Exact Competitive Greening & Endgame Thresholds)
        // =====================================================================
        if (k == Cards.Kind.Colony) {
            return 1200.0;
        }
        if (k == Cards.Kind.Province) {
            if (stats.colonyGame) {
                if (stats.provincesLeft <= 4 || stats.coloniesLeft <= 4 || stats.vpLead < -6 || turnCount >= 13) {
                    return 900.0;
                }
                // Early in Colony games, prefer Platinum ($9) or top engine over early Province
                return (budget == 8 && stats.totalCoin >= 14) ? 550.0 : 250.0;
            }
            return 1000.0;
        }
        if (k == Cards.Kind.Duchy) {
            if (stats.colonyGame) {
                if (stats.coloniesLeft <= 2 || stats.provincesLeft <= 2) return 800.0;
                if (stats.coloniesLeft <= 3 || stats.provincesLeft <= 3) return 460.0;
                return -30.0;
            }
            if (stats.provincesLeft <= 2) return 840.0; // Beats Gold when 1-2 Provinces left!
            if (stats.provincesLeft == 3) return (stats.vpLead < 0) ? 740.0 : 580.0; // Beats all $5 cards; beats Gold if behind!
            if (stats.provincesLeft == 4) return 490.0; // Beats Silver & $5 actions when $5, below Gold (700)!
            if (stats.emptyPiles >= 2 && stats.provincesLeft <= 6) return 520.0;
            if (stats.count(Cards.Kind.Duke) >= 2 && stats.provincesLeft <= 6) return 460.0;
            return -40.0;
        }
        if (k == Cards.Kind.Estate) {
            if (stats.provincesLeft <= 1 || stats.coloniesLeft <= 1) return 660.0;
            if (stats.provincesLeft <= 2 || stats.coloniesLeft <= 2) return 440.0; // Beats Silver on $2-$4!
            if (stats.provincesLeft <= 3 && budget <= 2) return 220.0;
            if (stats.emptyPiles >= 2 && stats.provincesLeft <= 4) return 260.0;
            return -60.0;
        }

        // Pure Victory cards (Gardens, Duke, Silk Road, Fairgrounds, Vineyard, Distant Lands, etc.)
        if (card.is(Type.Victory, this) && !card.is(Type.Action, this) && !card.is(Type.Treasure, this, context)) {
            if (stats.provincesLeft <= 4 || stats.emptyPiles >= 2) {
                return gainVp * 155.0;
            }
            if (gainVp >= 4 && stats.provincesLeft <= 6) {
                return gainVp * 100.0;
            }
            if (k == Cards.Kind.Tunnel && stats.provincesLeft <= 5) {
                return 260.0;
            }
            return -30.0;
        }

        // =====================================================================
        // BASIC & PREMIER TREASURES (Golden Rule of Dominion Economy!)
        // Gold = 700-760, Silver = 380-435
        // =====================================================================
        if (k == Cards.Kind.Platinum) {
            if (stats.coloniesLeft <= 2 || stats.provincesLeft <= 2) return 300.0;
            return 960.0 - stats.platinums * 35.0;
        }
        if (k == Cards.Kind.Gold) {
            double score = 700.0;
            if (stats.golds == 0) score += 45.0;
            else if (stats.golds == 1) score += 20.0;
            if (stats.avgCoin < 1.50) score += 25.0;
            if (stats.provincesLeft <= 2 && !stats.colonyGame) score -= 280.0;
            return score;
        }
        if (k == Cards.Kind.Silver) {
            double score = 385.0;
            if (stats.silvers <= 1 && turnCount <= 4) score += 30.0;
            if (stats.avgCoin < 1.25) score += 20.0;
            if (stats.silvers >= 4) score -= 45.0;
            if (stats.silvers >= 6) score -= 90.0;
            if (stats.provincesLeft <= 2 && !stats.colonyGame) score -= 240.0;
            return score;
        }

        // =====================================================================
        // FOCUSED ACTION / TREASURE / HYBRID EVALUATION
        // Strictly calibrated against Silver (385-435) and Gold (700-765)!
        // =====================================================================
        int addCards = card.getAddCards();
        int addActions = card.getAddActions();
        int addBuys = card.getAddBuys();
        int addGold = card.getAddGold();
        int addCoffers = card.getAddCoffers();
        int addVillagers = card.getAddVillagers();
        int addFavors = card.getAddFavors();
        int nextCards = card.getAddCardsNextTurn();
        int nextActions = card.getAddActionsNextTurn();
        int nextBuys = card.getAddBuysNextTurn();
        int nextGold = card.getAddGoldNextTurn();

        boolean isAction = card.is(Type.Action, this);
        boolean isTreasure = card.is(Type.Treasure, this, context);
        boolean isTerminal = isAction && (addActions == 0 && nextActions == 0);
        boolean isVillage = isAction && (addActions >= 2 || nextActions >= 2);
        boolean isCantrip = isAction && (addActions == 1 && addCards >= 1);

        // Honest baseline (~150-380 for ordinary cards; only truly strong cards beat Silver, only S-tier beat Gold!)
        double score = 35.0 + cost * 22.0 + (card.costPotion() ? 35.0 : 0.0);

        int totalGoldVal = addGold + nextGold + addCoffers;
        score += totalGoldVal * 60.0;

        // Card draw scales with deck coin density
        double drawUnit = Math.max(45.0, stats.avgCoin * 56.0);
        if (addCards >= 2) {
            score += (addCards - (isTerminal ? 0.35 : 0.0)) * drawUnit;
        } else if (addCards == 1) {
            score += (isAction && addActions >= 1) ? 28.0 : 8.0;
        }
        if (nextCards >= 1) {
            score += nextCards * (drawUnit * 0.92);
        }

        if (addBuys + nextBuys > 0) {
            score += (addBuys + nextBuys) * (stats.totalCoin >= 13 ? 40.0 : 15.0);
        }
        score += addVillagers * 35.0 + addFavors * 16.0;

        if (isCantrip) score += 26.0;
        else if (addActions == 1) score += 10.0;

        if (gainVp > 0) {
            score += gainVp * (stats.provincesLeft <= 5 ? 105.0 : 35.0);
        }

        // 1. PREMIER EARLY TRASHER (ONLY 1 trasher total on Turns 1-4, NEVER beating Gold on $6+!)
        if (TOP_TRASHERS.contains(k)) {
            if (stats.trashers == 0 && stats.junkCount >= 4 && turnCount <= 4) {
                score += (budget <= cost + 2) ? 240.0 : 90.0;
            } else if (stats.trashers >= 1) {
                score -= 300.0;
            }
        } else if (GOOD_TRASHERS.contains(k)) {
            if (stats.trashers == 0 && stats.junkCount >= 4 && turnCount <= 4) {
                score += 95.0;
            } else if (owned >= 1) {
                score -= 150.0;
            }
        }

        // 2. STRICT TERMINAL COLLISION & ENGINE RATIO DISCIPLINE
        if (isAction) {
            int maxTerminalsAllowed = (k == Cards.Kind.Wharf ? 3 : 2) + stats.villages * 2;
            if (isTerminal) {
                if (stats.terminals >= maxTerminalsAllowed) {
                    score -= 280.0 * (stats.terminals - maxTerminalsAllowed + 1);
                } else if (stats.terminals == maxTerminalsAllowed - 1 && stats.villages == 0 && k != Cards.Kind.Wharf) {
                    score -= 50.0;
                }
            } else if (isVillage) {
                if (stats.terminals >= 2 && stats.villages < stats.terminals) {
                    score += 195.0;
                } else if (stats.terminals >= 1 && stats.villages == 0 && totalGoldVal >= 1) {
                    score += 110.0;
                } else if (stats.terminals == 0 && totalGoldVal == 0) {
                    score -= 240.0;
                } else if (stats.villages >= stats.terminals + 1) {
                    score -= 210.0;
                }
            }

            // Anti-salad deck focus: stick to the 2-3 strongest action types + Gold/Silver!
            if (owned == 0 && stats.distinctActionTypes >= 3 && !isVillage && !card.is(Type.Victory, this)) {
                score -= 150.0;
            } else if (owned == 0 && stats.distinctActionTypes >= 2 && totalGoldVal == 0 && addCards < 2 && !isVillage) {
                score -= 120.0;
            }
            if (turnCount >= 6 && totalGoldVal == 0 && addCards < 2 && nextCards < 2 && !isVillage && !card.is(Type.Victory, this)) {
                score -= 130.0;
            }

            // Cap non-economy action clutter
            double actionRatio = stats.totalCards > 0 ? ((double) stats.actions) / stats.totalCards : 0.0;
            if (actionRatio > 0.42 && totalGoldVal == 0 && addCards < 2 && !isVillage) {
                score -= 200.0;
            }
            if (owned >= 2 && isTerminal && !STRONG_DRAW.contains(k)) {
                score -= 180.0;
            } else if (owned >= 3 && isTerminal && k != Cards.Kind.Wharf) {
                score -= 200.0;
            } else if (owned >= 4) {
                score -= 180.0;
            }
        }

        // 3. CURSERS & DISRUPTIVE ATTACKS
        if (STRONG_ATTACKS.contains(k)) {
            boolean isCurser = (k == Cards.Kind.Witch || k == Cards.Kind.SeaWitch || k == Cards.Kind.Mountebank
                    || k == Cards.Kind.Familiar || k == Cards.Kind.Soothsayer || k == Cards.Kind.OldWitch
                    || k == Cards.Kind.SwampHag || k == Cards.Kind.SnakeWitch || k == Cards.Kind.WitchsHut
                    || k == Cards.Kind.Cauldron || k == Cards.Kind.Jester || k == Cards.Kind.Torturer);
            if (isCurser && stats.cursesLeft >= 4) {
                score += (owned == 0 ? 280.0 : (owned == 1 ? 110.0 : -180.0));
            } else if (isCurser && stats.cursesLeft > 0) {
                score += (owned == 0 ? 150.0 : -120.0);
            } else {
                score += (owned == 0 ? 65.0 : -90.0);
            }
        }

        // 4. PREMIUM CARD KNOWLEDGE (Calibrated to Gold=700, Silver=385!)
        score += premiumCardBonus(card, context, stats, owned, budget);

        // 5. ACTION MULTIPLIERS
        if (ACTION_MULTIPLIERS.contains(k)) {
            if (stats.actions < 3) score -= 240.0;
            else if (owned >= 2) score -= 200.0;
            else score += 95.0;
        }

        // 6. SPECIAL TREASURE CARDS
        if (isTreasure && !isAction) {
            if (k == Cards.Kind.Bank) score += (stats.totalCoin >= 13 ? 250.0 : -60.0);
            else if (k == Cards.Kind.Venture) score += 150.0;
            else if (k == Cards.Kind.Hoard) score += (stats.lateGame ? 160.0 : 40.0);
            else if (k == Cards.Kind.RoyalSeal) score += 70.0;
            else if (k == Cards.Kind.SackOfLoot) score += (owned < 2 ? 530.0 : (owned == 2 ? 320.0 : 80.0)); // #1-#2 beat Gold!
            else if (k == Cards.Kind.BuriedTreasure) score += (owned < 2 ? 330.0 : 150.0);
            else if (k == Cards.Kind.JewelledEgg) score += (stats.trashers > 0 ? 185.0 : 60.0);
            else if (k == Cards.Kind.Figurine) score += 145.0;
            else if (k == Cards.Kind.Rope) score += (stats.junkCount >= 3 ? 145.0 : 50.0);
            else if (k == Cards.Kind.Rice) score += 160.0;
            else if (k == Cards.Kind.GrandMarket) score += 340.0;
            else if (k == Cards.Kind.Masterpiece && budget < 6) score -= 240.0;
            else if (k == Cards.Kind.Contraband) score -= 220.0;
            else if (k == Cards.Kind.Loan && stats.coppers <= 3) score -= 180.0;
            else if (k == Cards.Kind.Quarry && stats.actions >= 4) score += 100.0;
        }

        // 7. DEBT COST CAUTION
        if (debt > 0) {
            score -= debt * 35.0;
            if (stats.provincesLeft <= 3 && !card.is(Type.Victory, this)) {
                score -= 190.0;
            }
        }

        // 8. COST UTILIZATION: Don't waste $6-$7 on cheap $2-$3 cards!
        if (isBuy && budget >= 6 && cost <= 3 && k != Cards.Kind.Chapel) {
            score -= 150.0;
        }
        if (cost <= 2 && !TOP_TRASHERS.contains(k)
                && k != Cards.Kind.Lighthouse && k != Cards.Kind.Moat && k != Cards.Kind.Squire
                && k != Cards.Kind.FoolsGold && k != Cards.Kind.Pawn && k != Cards.Kind.Hamlet
                && k != Cards.Kind.Stowaway && k != Cards.Kind.Search && k != Cards.Kind.Cage
                && k != Cards.Kind.Fishmonger && k != Cards.Kind.Alley && k != Cards.Kind.RootCellar) {
            score -= 170.0;
        }

        // 9. ENDGAME TAPER FOR NON-VP CARDS
        if (stats.provincesLeft <= 2 && !stats.colonyGame && gainVp == 0) {
            score *= 0.30;
        }

        return score;
    }

    private double premiumCardBonus(Card card, MoveContext context, DeckStats stats, int owned, int budget) {
        Cards.Kind k = card.getKind();
        switch (k) {
            // S-Tier powerhouses (only #1-#2 of the very best beat Gold=700!)
            case Wharf: return (owned < 2) ? 430.0 : ((owned < 3 && stats.golds >= 2) ? 350.0 : 120.0);
            case KingsCourt: return (stats.actions >= 3 && owned < 2) ? 450.0 : -120.0;
            case Goons: return (owned < 2) ? 410.0 : 120.0;
            case Mountebank: return (stats.cursesLeft >= 4 && owned == 0) ? 260.0 : 40.0;
            case GrandMarket: return 360.0;
            case Laboratory: return (owned < 3) ? 210.0 : 90.0;
            case Smithy: return (owned < 2 && (stats.terminals <= 1 || stats.villages >= 1)) ? 195.0 : -110.0;
            case HuntingGrounds: return (owned < 2) ? 185.0 : -40.0;
            case Chapel: return (owned == 0 && stats.junkCount >= 5 && turnCount <= 2 && budget <= 4) ? 240.0 : -340.0;
            case Sentry: return (owned == 0 && stats.junkCount >= 4 && turnCount <= 5) ? 95.0 : -160.0;
            case Moneylender: return (owned == 0 && stats.coppers >= 5 && turnCount <= 4) ? 145.0 : -210.0;
            case Witch: return (stats.cursesLeft >= 4 && owned == 0) ? 210.0 : -90.0;
            case Militia: return (owned == 0 && turnCount <= 5) ? 115.0 : -120.0;
            case GhostShip: return (owned == 0) ? 110.0 : -130.0;
            case Torturer: return (owned < 2) ? 140.0 : -110.0;
            case Masquerade: return (owned == 0 && turnCount <= 4) ? 130.0 : -160.0;
            case Vault: return (owned < 2) ? 135.0 : -80.0;
            case Monument: return (owned < 2) ? 120.0 : -60.0;
            case Peddler: return 170.0;
            case FishingVillage: return (stats.terminals >= 1 && owned < 3) ? 145.0 : -40.0;
            case Bazaar: return (stats.terminals >= 1 && owned < 2) ? 150.0 : 40.0;
            case Festival: return (stats.terminals >= 1 && owned < 2) ? 130.0 : 15.0;
            case Market: return 80.0;
            case Tactician: return -200.0;
            case TreasureMap: return -280.0;
            case Remodel: return (owned == 0 && turnCount <= 4) ? 60.0 : -140.0;

            // 2nd Edition Update Pack standouts
            case SeaWitch: return (stats.cursesLeft >= 4 && owned == 0) ? 210.0 : -90.0;
            case Corsair: return (owned < 2) ? 120.0 : -70.0;
            case TidePools: return (owned < 2) ? 150.0 : -80.0;
            case Sailor: return (owned < 2) ? 110.0 : -70.0;
            case Astrolabe: return (owned < 2) ? 175.0 : 70.0;
            case Collection: return (stats.actions >= 4 && owned < 2) ? 185.0 : 30.0;
            case Magnate: return (owned < 2) ? 185.0 : 60.0;
            case Tiara: return 120.0;
            case WarChest: return 145.0;
            case Berserker: return (owned < 2) ? 145.0 : -70.0;
            case Souk: return (owned < 2) ? 165.0 : -80.0;
            case Nomads: return 105.0;
            case WitchsHut: return (stats.cursesLeft >= 4 && owned == 0) ? 155.0 : -90.0;
            case Joust: return 155.0;
            case Footpad: return (owned < 2) ? 130.0 : -70.0;

            // Allies standouts
            case Barbarian: return (owned == 0) ? 180.0 : -80.0;
            case Contract: return (owned < 2) ? 255.0 : 110.0;
            case Galleria: return (owned < 2) ? 235.0 : 90.0;
            case Guildmaster: return (owned < 2) ? 235.0 : 90.0;
            case CapitalCity: return (owned < 2) ? 165.0 : -60.0;
            case Marquis: return (owned < 2) ? 260.0 : -90.0;
            case Town: return (owned < 2) ? 125.0 : -60.0;
            case Courier: return (owned < 2) ? 120.0 : -60.0;
            case Sycophant: return (owned < 2) ? 125.0 : -80.0;
            case Broker: return (owned == 0 && stats.junkCount >= 4) ? 105.0 : -100.0;
            case Highwayman: return (owned < 2) ? 130.0 : -80.0;

            // Plunder standouts
            case KingsCache: return 420.0;
            case MiningRoad: return (owned < 2) ? 260.0 : 80.0;
            case Pickaxe: return (owned == 0 && stats.junkCount >= 4) ? 120.0 : (owned < 2 ? 95.0 : -90.0);
            case Pilgrim: return (owned < 2) ? 210.0 : -80.0;
            case Crew: return (owned < 2) ? 210.0 : -70.0;
            case Frigate: return (owned < 2) ? 165.0 : -70.0;
            case Cutthroat: return (owned < 2) ? 155.0 : -80.0;
            case Shaman: return (owned == 0 && stats.junkCount >= 4 && budget <= 4) ? 95.0 : -140.0;
            case WealthyVillage: return (stats.terminals >= 1 && owned < 2) ? 175.0 : 20.0;
            case LandingParty: return (owned < 2) ? 175.0 : 30.0;
            case Longship: return (stats.terminals >= 1 && owned < 2) ? 165.0 : 20.0;
            case HarborVillage: return (stats.terminals >= 1 && owned < 2) ? 120.0 : -40.0;
            case Flagship: return (stats.actions >= 3 && owned < 2) ? 165.0 : -70.0;
            case Enlarge: return (owned < 2) ? 150.0 : -80.0;
            case Quartermaster: return (owned < 2) ? 145.0 : -70.0;
            case SilverMine: return (owned < 2) ? 165.0 : -60.0;
            case Siren: return (owned < 2) ? 140.0 : -80.0;
            case Trickster: return (owned < 2) ? 140.0 : -70.0;

            // Rising Sun standouts
            case TeaHouse: return (owned < 2) ? 390.0 : (owned < 3 ? 290.0 : 110.0); // #1-#2 beat Gold, #3 beats Silver!
            case GoldMine: return (owned < 2) ? 340.0 : 120.0;
            case Daimyo: return (stats.actions >= 2 && owned < 2) ? 195.0 : -60.0;
            case MountainShrine: return (owned == 0 && stats.junkCount >= 4) ? 125.0 : (owned < 2 ? 110.0 : -100.0);
            case Artist: return (owned < 2) ? 210.0 : -70.0;
            case ImperialEnvoy: return (owned < 2) ? 195.0 : -90.0;
            case Ninja: return (owned < 2) ? 155.0 : -80.0;
            case RiceBroker: return (owned == 0 && stats.junkCount >= 4) ? 95.0 : -120.0;
            case RusticVillage: return (stats.terminals >= 1 && owned < 2) ? 135.0 : -30.0;
            case Litter: return (owned < 2) ? 145.0 : -60.0;
            case Samurai: return (owned < 2) ? 175.0 : -70.0;
            case Ronin: return (owned < 2) ? 140.0 : -70.0;
            case SnakeWitch: return (stats.cursesLeft >= 4 && owned == 0) ? 150.0 : -90.0;
            case Poet: return (owned < 2) ? 90.0 : -70.0;
            case Alley: return (owned < 2) ? 80.0 : -70.0;

            default:
                return 0.0;
        }
    }

    private double scoreEvent(Card event, MoveContext context, DeckStats stats, int budget) {
        Cards.Kind k = event.getKind();
        switch (k) {
            case Donate:
                return (stats.junkCount >= 3 && turnCount <= 6) ? 650.0 : -50.0;
            case Dominate:
                return (stats.provincesLeft > 0) ? 1300.0 : -50.0;
            case Triumph:
                return (stats.lateGame && context.getNumCardsGainedThisTurn() >= 2) ? 450.0 : -20.0;
            case Annex:
                return stats.lateGame ? 320.0 : -20.0;
            case SeizeTheDay:
                return (stats.totalCoin >= 14 && turnCount >= 6) ? 380.0 : -20.0;
            case Mission:
                return (stats.totalCoin >= 12) ? 340.0 : -20.0;
            case Alms:
                return (budget == 0) ? 200.0 : -50.0;
            case Borrow:
                return (budget == 7 && stats.provincesLeft > 0) ? 350.0 : -30.0;
            case Expedition:
                return (budget == 3 || budget == 4) && turnCount >= 4 ? 180.0 : -20.0;
            case Ferry:
                return (turnCount <= 5) ? 240.0 : -20.0;
            case Pathfinding:
                return (turnCount <= 7 && stats.actions >= 3) ? 350.0 : -20.0;
            case LostArts:
                return (stats.terminals >= 2 && stats.villages == 0) ? 320.0 : -20.0;
            case Training:
                return (stats.actions >= 3 && turnCount <= 8) ? 320.0 : -20.0;
            case Gather:
                return (budget >= 7 && !stats.urgentEndgame) ? 420.0 : -20.0;
            case Continue:
                return (budget >= 8 && !stats.endgame) ? 360.0 : -20.0;
            case Credit:
                return (turnCount <= 5 && stats.totalCoin < 10) ? 310.0 : -20.0;
            case ReceiveTribute:
                return (context.getNumCardsGainedThisTurn() >= 3) ? 480.0 : -50.0;
            case Looting:
                return (budget >= 6 && !stats.urgentEndgame) ? 460.0 : -20.0;
            case Peril:
                return (budget == 2 && stats.actions >= 4 && !stats.urgentEndgame) ? 140.0 : -30.0;
            case Mirror:
                return (stats.actions >= 4 && budget == 3) ? 160.0 : -30.0;
            case Prepare:
                return (budget == 3 && getHand().size() >= 3) ? 130.0 : -30.0;
            case Foresight:
                return (budget == 2 && stats.actions >= 3) ? 150.0 : -30.0;
            default:
                return -10.0;
        }
    }

    private double scoreProject(Card project, MoveContext context, DeckStats stats) {
        if (hasProject(project)) return -500.0;
        if (stats.urgentEndgame) return -40.0;
        Cards.Kind k = project.getKind();
        switch (k) {
            case Canal: return 210.0;
            case Innovation: return 175.0;
            case Fleet: return stats.lateGame ? 160.0 : 90.0;
            case Cathedral: return (turnCount <= 5 && stats.junkCount >= 4) ? 150.0 : -30.0;
            case Piazza: return stats.actions >= 4 ? 145.0 : 60.0;
            case Citadel: return stats.actions >= 4 ? 190.0 : 70.0;
            case Academy: return stats.terminals >= 2 ? 140.0 : 60.0;
            case Guildhall: return 135.0;
            case Pageant: return 95.0;
            case Exploration: return 90.0;
            case StarChart: return 95.0;
            case RoadNetwork: return 110.0;
            case CropRotation: return stats.victoryCount >= 4 ? 130.0 : 40.0;
            case SinisterPlot: return 105.0;
            default: return 65.0;
        }
    }

    private boolean wouldEndGame(Card card, MoveContext context, DeckStats stats) {
        if (card.is(Type.Event) || card.is(Type.Project)) return false;
        int pile = context.game.pileSize(card);
        if (pile != 1) return false;
        if (card.equals(Cards.province) || card.equals(Cards.colony)) return true;
        return stats.emptyPiles >= 2;
    }

    private boolean wouldWinGameNow(Card card, MoveContext context, DeckStats stats) {
        return wouldEndGame(card, context, stats) && (stats.vpLead + estimateCardVp(card, context, stats) > 0);
    }

    private int estimateCardVp(Card card, MoveContext context, DeckStats stats) {
        Cards.Kind k = card.getKind();
        if (k == Cards.Kind.Colony) return 10;
        if (k == Cards.Kind.Province) return 6;
        if (k == Cards.Kind.Duchy) return 3;
        if (k == Cards.Kind.Estate) return 1;
        if (k == Cards.Kind.Curse) return -1;
        if (k == Cards.Kind.Gardens) return (stats.totalCards + 1) / 10;
        if (k == Cards.Kind.Duke) return stats.duchyCount;
        if (k == Cards.Kind.Vineyard) return stats.actions / 3;
        if (k == Cards.Kind.SilkRoad) return (stats.victoryCount + 1) / 4;
        if (k == Cards.Kind.Fairgrounds) return (stats.uniqueCardNames / 5) * 2;
        if (k == Cards.Kind.Feodum) return stats.silvers / 3;
        if (k == Cards.Kind.DistantLands) return 4;
        if (k == Cards.Kind.Harem || k == Cards.Kind.Nobles || k == Cards.Kind.Island
                || k == Cards.Kind.Tunnel || k == Cards.Kind.Farmland || k == Cards.Kind.DistantShore) {
            return Math.max(2, card.getVictoryPoints());
        }
        return card.getVictoryPoints();
    }

    // =========================================================================
    // SMART COFFERS, VILLAGERS, TREASURES & TRASHING
    // =========================================================================

    @Override
    public int numGuildsCoinTokensToSpend(MoveContext context, int coinTokenTotal, boolean butcher) {
        if (butcher) return 0;
        if (coinTokenTotal <= 0) return 0;
        if (context.player.isPossessed() && controlPlayer.isAi()) return coinTokenTotal;

        DeckStats stats = analyze(context);
        int gold = context.getCoinAvailableForBuy();
        if (getMinusOneCoinToken() && gold > 0) gold--;

        // Priority 0: Pay off Debt so we can actually buy!
        int debt = getDebtTokenCount();
        if (debt > 0) {
            int neededForDebt = Math.max(0, debt - gold);
            if (neededForDebt > 0 && neededForDebt <= coinTokenTotal) {
                return neededForDebt;
            }
        }

        // Priority 1: Hit Colony ($11)
        if (stats.colonyGame && game.isValidBuy(context, Cards.colony, gold + coinTokenTotal)) {
            int need = Math.max(0, Cards.colony.getCost(context) - gold);
            if (need <= coinTokenTotal) return need;
        }
        // Priority 2: Hit Platinum ($9)
        if (stats.colonyGame && !stats.urgentEndgame && game.isValidBuy(context, Cards.platinum, gold + coinTokenTotal)) {
            int need = Math.max(0, Cards.platinum.getCost(context) - gold);
            if (need > 0 && need <= coinTokenTotal) return need;
        }
        // Priority 3: Hit Province ($8)
        if (game.isValidBuy(context, Cards.province, gold + coinTokenTotal)) {
            int need = Math.max(0, Cards.province.getCost(context) - gold);
            if (need > 0 && need <= coinTokenTotal) return need;
        }
        // Priority 4: Hit Gold ($6) or Duchy ($5 in endgame) with <= 2 coffers
        if (stats.endgame && game.isValidBuy(context, Cards.duchy, gold + coinTokenTotal)) {
            int need = Math.max(0, Cards.duchy.getCost(context) - gold);
            if (need > 0 && need <= Math.min(2, coinTokenTotal)) return need;
        }
        if (!stats.urgentEndgame && game.isValidBuy(context, Cards.gold, gold + coinTokenTotal)) {
            int need = Math.max(0, Cards.gold.getCost(context) - gold);
            if (need > 0 && need <= Math.min(2, coinTokenTotal)) return need;
        }
        // Priority 5: Hit a $5 power card if we are 1 coin short
        if (gold == 4 && coinTokenTotal >= 1) {
            return 1;
        }
        return 0;
    }

    @Override
    public int numVillagerTokensToSpend(MoveContext context, int villagerTotal) {
        if (villagerTotal <= 0) return 0;
        if (context.getActionsLeft() > 0) return 0;

        // Spend 1 Villager if we have a genuinely worthwhile Action card in hand!
        int goodActions = 0;
        for (Card c : getHand()) {
            if (c.is(Type.Action, this) && context.canPlay(c)
                    && !MANDATORY_HAND_TRASHERS.contains(c.getKind())
                    && c.getKind() != Cards.Kind.TreasureMap
                    && c.getKind() != Cards.Kind.Tactician) {
                goodActions++;
            }
        }
        return goodActions > 0 ? 1 : 0;
    }

    @Override
    public ArrayList<Card> treasureCardsToPlayInOrder(MoveContext context, int maxCards, Card responsible) {
        ArrayList<Card> handTreasures = new ArrayList<Card>();
        int nonCopperCoin = 0;
        for (Card c : getHand()) {
            if (c.is(Type.Treasure, this, context)) {
                handTreasures.add(c);
                if (!c.equals(Cards.copper)) {
                    nonCopperCoin += c.getAddGold();
                }
            }
        }
        if (handTreasures.isEmpty()) {
            return super.treasureCardsToPlayInOrder(context, maxCards, responsible);
        }

        // Don't play Copper if we can afford Grand Market without it!
        if (context.cardInGame(Cards.grandMarket) && context.game.pileSize(Cards.grandMarket) > 0
                && nonCopperCoin + context.getCoins() >= Cards.grandMarket.getCost(context)) {
            ArrayList<Card> noCopper = new ArrayList<Card>();
            for (Card c : handTreasures) {
                if (!c.equals(Cards.copper)) noCopper.add(c);
            }
            if (!noCopper.isEmpty()) {
                return sortTreasuresSmartly(noCopper, maxCards);
            }
        }

        // Don't play Ill-Gotten Gains / Spoils recklessly if we don't need them? Keep standard play but smart ordering:
        return sortTreasuresSmartly(handTreasures, maxCards);
    }

    private ArrayList<Card> sortTreasuresSmartly(ArrayList<Card> treasures, int maxCards) {
        // Order: Cost-reducers & draw/action treasures first -> standard treasures -> Bank & Horn of Plenty LAST!
        Collections.sort(treasures, new Comparator<Card>() {
            @Override
            public int compare(Card a, Card b) {
                return Integer.compare(treasurePlayOrder(a), treasurePlayOrder(b));
            }
        });
        if (maxCards >= 0 && treasures.size() > maxCards) {
            return new ArrayList<Card>(treasures.subList(0, maxCards));
        }
        return treasures;
    }

    private int treasurePlayOrder(Card c) {
        Cards.Kind k = c.getKind();
        if (k == Cards.Kind.Quarry || k == Cards.Kind.Talisman || k == Cards.Kind.Hoard || k == Cards.Kind.RoyalSeal) return 10;
        if (k == Cards.Kind.Venture || k == Cards.Kind.Figurine || k == Cards.Kind.Staff || k == Cards.Kind.Sextant) return 20;
        if (k == Cards.Kind.Counterfeit || k == Cards.Kind.Crown) return 25;
        if (k == Cards.Kind.Bank || k == Cards.Kind.HornofPlenty || k == Cards.Kind.Fortune) return 90;
        if (k == Cards.Kind.Spoils) return 85;
        return 50;
    }

    @Override
    public Card[] chapel_cardsToTrash(MoveContext context) {
        DeckStats stats = analyze(context);
        ArrayList<Card> toTrash = new ArrayList<Card>();
        int remainingTreasureCoin = stats.coppers + stats.silvers * 2 + stats.golds * 3
                + stats.platinums * 5 + stats.loots * 3;

        // First pass: Curses, Ruins, Rats, Overgrown Estate, Hovel
        for (Card c : getHand()) {
            Cards.Kind k = c.getKind();
            if (k == Cards.Kind.Curse || c.is(Type.Ruins) || k == Cards.Kind.Rats
                    || k == Cards.Kind.OvergrownEstate || k == Cards.Kind.Hovel) {
                toTrash.add(c);
            }
        }
        // Second pass: Estates (unless urgent endgame!)
        if (!stats.urgentEndgame && stats.provincesLeft > 3) {
            for (Card c : getHand()) {
                if (c.getKind() == Cards.Kind.Estate) {
                    toTrash.add(c);
                }
            }
        }
        // Third pass: Coppers, always preserving at least $4 real Treasure coin in deck!
        for (Card c : getHand()) {
            if (c.getKind() == Cards.Kind.Copper && remainingTreasureCoin > 4) {
                toTrash.add(c);
                remainingTreasureCoin--;
            }
        }
        while (toTrash.size() > 4) {
            toTrash.remove(toTrash.size() - 1);
        }
        return toTrash.toArray(new Card[0]);
    }

    @Override
    public Card remodel_cardToTrash(MoveContext context) {
        if (getHand().isEmpty()) return null;
        DeckStats stats = analyze(context);

        // High-value Remodel plays:
        // 1. Gold -> Province in endgame or when rich in Gold!
        if (getHand().contains(Cards.gold) && stats.provincesLeft > 0
                && (stats.provincesLeft <= 4 || stats.golds >= 3)) {
            return Cards.gold;
        }
        // 2. Province -> Colony in Colony games!
        if (stats.colonyGame && stats.coloniesLeft > 0 && getHand().contains(Cards.province)) {
            return Cards.province;
        }
        // 3. Jewelled Egg -> Loot + $4 card!
        if (getHand().contains(Cards.jewelledEgg)) {
            return Cards.jewelledEgg;
        }
        // 4. Estate -> $4 card (early/mid game)
        if (!stats.urgentEndgame && getHand().contains(Cards.estate)) {
            return Cards.estate;
        }
        // 5. Curse / Ruins / Copper
        for (Card target : TRASH_PRIORITY) {
            if (getHand().contains(target)) {
                return target;
            }
        }
        return super.remodel_cardToTrash(context);
    }

    @Override
    public Card mine_treasureFromHandToUpgrade(MoveContext context) {
        if (getHand().contains(Cards.silver) && context.game.pileSize(Cards.gold) > 0) {
            return Cards.silver;
        }
        if (getHand().contains(Cards.gold) && context.cardInGame(Cards.platinum) && context.game.pileSize(Cards.platinum) > 0) {
            return Cards.gold;
        }
        if (getHand().contains(Cards.copper) && context.game.pileSize(Cards.silver) > 0) {
            return Cards.copper;
        }
        return super.mine_treasureFromHandToUpgrade(context);
    }

    @Override
    public Card[] lowestCards(MoveContext context, ArrayList<Card> cards, int num, boolean discard) {
        if (!discard || cards == null || cards.size() <= num) {
            return super.lowestCards(context, cards, num, discard);
        }
        // Smart hand-value preservation when discarding (e.g. Militia, Ninja, Margrave, Cellar, Warehouse, etc.):
        // Discard Tunnel/FaithfulHound -> Pure Victory/Curse/Ruins -> Redundant terminals -> Coppers -> low-value cards
        ArrayList<Card> sorted = new ArrayList<Card>(cards);
        final boolean hasVillage = hasVillageInList(sorted);
        final int[] terminalsKept = new int[] { 0 };

        Collections.sort(sorted, new Comparator<Card>() {
            @Override
            public int compare(Card a, Card b) {
                return Integer.compare(keepValueForDiscard(a, context, hasVillage),
                        keepValueForDiscard(b, context, hasVillage));
            }
        });

        Card[] result = new Card[num];
        for (int i = 0; i < num; i++) {
            result[i] = sorted.get(i);
        }
        return result;
    }

    private boolean hasVillageInList(ArrayList<Card> list) {
        for (Card c : list) {
            if (c.is(Type.Action, this) && c.getAddActions() >= 2) return true;
        }
        return false;
    }

    private int keepValueForDiscard(Card c, MoveContext context, boolean hasVillage) {
        Cards.Kind k = c.getKind();
        if (k == Cards.Kind.Tunnel || k == Cards.Kind.FaithfulHound) return -100; // Reward for discarding!
        if (k == Cards.Kind.Curse || c.is(Type.Ruins) || k == Cards.Kind.OvergrownEstate || k == Cards.Kind.Hovel) return 0;
        if (c.is(Type.Victory, this) && !c.is(Type.Action, this) && !c.is(Type.Treasure, this, context)) return 5;
        if (k == Cards.Kind.Copper) return 20;
        if (k == Cards.Kind.Silver) return 55;
        if (k == Cards.Kind.Gold) return 85;
        if (k == Cards.Kind.Platinum) return 110;
        if (c.is(Type.Loot)) return 95;
        if (c.is(Type.Treasure, this, context)) return 40 + c.getAddGold() * 18;
        if (c.is(Type.Action, this)) {
            int val = 35 + c.getAddCards() * 14 + c.getAddGold() * 15 + c.getAddActions() * 10;
            if (c.getAddActions() == 0 && !hasVillage) val -= 5;
            if (k == Cards.Kind.Chapel && turnCount <= 6) val += 40;
            if (k == Cards.Kind.Wharf || k == Cards.Kind.Witch || k == Cards.Kind.SeaWitch
                    || k == Cards.Kind.TeaHouse || k == Cards.Kind.GoldMine || k == Cards.Kind.Laboratory) {
                val += 25;
            }
            return val;
        }
        return 15 + c.getCost(context) * 5;
    }
}
