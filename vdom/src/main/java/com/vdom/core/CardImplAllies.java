package com.vdom.core;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.vdom.api.Card;
import com.vdom.api.GameEvent;
import com.vdom.core.Player.BlacksmithOption;
import com.vdom.core.Player.BrokerOption;
import com.vdom.core.Player.HillFortOption;
import com.vdom.core.Player.InnkeeperOption;
import com.vdom.core.Player.ModifyOption;
import com.vdom.core.Player.SpecialistOption;
import com.vdom.core.Player.StrongholdOption;
import com.vdom.core.Player.TownCrierOption;
import com.vdom.core.Player.TownOption;
import com.vdom.core.Player.BaubleOption;

public class CardImplAllies extends CardImpl {
    private static final long serialVersionUID = 1L;

    public CardImplAllies(CardImpl.Builder builder) {
        super(builder);
    }

    protected CardImplAllies() {}

    @Override
    public void followInstructions(Game game, MoveContext context, Card responsible, Player currentPlayer, boolean isThronedEffect, PlayContext playContext) {
        super.followInstructions(game, context, responsible, currentPlayer, isThronedEffect, playContext);
        switch (getKind()) {
            case Bauble:
                bauble(game, context, currentPlayer, playContext);
                break;
            case Sycophant:
                sycophant(game, context, currentPlayer, playContext);
                break;
            case Underling:
                break;
            case Broker:
                broker(game, context, currentPlayer, playContext);
                break;
            case Carpenter:
                carpenter(game, context, currentPlayer);
                break;
            case Courier:
                courier(game, context, currentPlayer);
                break;
            case Innkeeper:
                innkeeper(game, context, currentPlayer, playContext);
                break;
            case MerchantCamp:
                break;
            case Modify:
                modify(game, context, currentPlayer, playContext);
                break;
            case RoyalGalley:
                royalGalley(game, context, currentPlayer, isThronedEffect);
                break;
            case Sentinel:
                sentinel(game, context, currentPlayer);
                break;
            case Town:
                town(game, context, currentPlayer, playContext);
                break;
            case Barbarian:
                barbarian(game, context, currentPlayer);
                break;
            case CapitalCity:
                capitalCity(game, context, currentPlayer, playContext);
                break;
            case Contract:
                contract(game, context, currentPlayer, isThronedEffect);
                break;
            case Emissary:
                emissary(game, context, currentPlayer, playContext);
                break;
            case Galleria:
                context.galleriaEffects++;
                break;
            case Guildmaster:
                context.guildmasterEffects++;
                break;
            case Highwayman:
                durationAttack(game, context, currentPlayer);
                currentPlayer.addStartTurnDurationEffect(this, 1, isThronedEffect);
                break;
            case Hunter:
                hunter(game, context, currentPlayer);
                break;
            case Importer:
                currentPlayer.addStartTurnDurationEffect(this, 1, isThronedEffect);
                break;
            case Marquis:
                marquis(game, context, currentPlayer, playContext);
                break;
            case Skirmisher:
                context.skirmisherEffects++;
                break;
            case Specialist:
                specialist(game, context, currentPlayer);
                break;
            case Swap:
                swap(game, context, currentPlayer);
                break;
            // Augurs
            case HerbGatherer:
                herbGatherer(game, context, currentPlayer);
                break;
            case Acolyte:
                acolyte(game, context, currentPlayer);
                break;
            case Sorceress:
                sorceress(game, context, currentPlayer);
                break;
            case Sibyl:
                sibyl(game, context, currentPlayer);
                break;
            // Clashes
            case BattlePlan:
                battlePlan(game, context, currentPlayer, playContext);
                break;
            case Archer:
                archer(game, context, currentPlayer);
                break;
            case Warlord:
                durationAttack(game, context, currentPlayer);
                break;
            case Territory:
                break;
            // Forts
            case Tent:
                if (canRotate(game, Cards.virtualForts) && currentPlayer.controlPlayer.rotate_shouldRotate(context, Cards.virtualForts)) {
                    game.rotatePile(game.getPile(Cards.virtualForts), context);
                }
                break;
            case Garrison:
                int idx = currentPlayer.garrisonTokens.size();
                currentPlayer.garrisonTokens.add(0);
                context.garrisonTokenIndices.add(idx);
                currentPlayer.addStartTurnDurationEffect(this, 1, isThronedEffect);
                break;
            case HillFort:
                hillFort(game, context, currentPlayer, playContext);
                break;
            case Stronghold:
                stronghold(game, context, currentPlayer, isThronedEffect, playContext);
                break;
            // Odysseys
            case OldMap:
                oldMap(game, context, currentPlayer, playContext);
                break;
            case Voyage:
                context.voyagePlayed = true;
                currentPlayer.addStartTurnDurationEffect(this, 1, isThronedEffect);
                break;
            case SunkenTreasure:
                sunkenTreasure(game, context, currentPlayer);
                break;
            case DistantShore:
                currentPlayer.gainNewCard(Cards.estate, this, context);
                break;
            // Townsfolk
            case TownCrier:
                townCrier(game, context, currentPlayer, playContext);
                break;
            case Blacksmith:
                blacksmith(game, context, currentPlayer, playContext);
                break;
            case Miller:
                miller(game, context, currentPlayer);
                break;
            case Elder:
                elder(game, context, currentPlayer);
                break;
            // Wizards
            case Student:
                student(game, context, currentPlayer);
                break;
            case Conjurer:
                conjurer(game, context, currentPlayer, isThronedEffect);
                break;
            case Sorcerer:
                sorcerer(game, context, currentPlayer);
                break;
            case Lich:
                currentPlayer.skipTurns++;
                break;
            default:
                break;
        }
    }

    @Override
    public void isTrashed(MoveContext context) {
        Player player = context.getPlayer();
        switch (getKind()) {
            case Sycophant:
                player.gainFavors(2, context, this);
                break;
            case Lich:
                // When you trash this, discard it and gain a cheaper card from the trash.
                if (context.game.trashPile.remove(this)) {
                    player.discard(this, this, context);
                }
                ArrayList<Card> cheaper = new ArrayList<Card>();
                int lichCost = this.getCost(context);
                int lichDebt = this.getDebtCost(context);
                for (Card c : context.game.trashPile) {
                    if (c.getCost(context) < lichCost && c.getDebtCost(context) <= lichDebt && !c.costPotion()) {
                        cheaper.add(c);
                    }
                }
                if (!cheaper.isEmpty()) {
                    Card chosen = player.controlPlayer.lich_cardToGainFromTrash(context, cheaper.toArray(new Card[0]));
                    if (chosen == null || !cheaper.contains(chosen)) {
                        chosen = cheaper.get(0);
                    }
                    int trashIdx = context.game.trashPile.indexOf(chosen);
                    if (trashIdx >= 0) {
                        Card gained = context.game.trashPile.remove(trashIdx);
                        player.gainCardAlreadyInPlay(gained, this, context);
                    }
                }
                break;
            default:
                break;
        }
    }

    private boolean canRotate(Game game, Card placeholder) {
        CardPile pile = game.getPile(placeholder);
        if (pile == null || pile.getCount() <= 1) return false;
        Card top = pile.topCard();
        for (Card t : pile.getTemplateCards()) {
            if (!t.equals(top)) {
                // Check if another card actually remains in pile
                for (Card c : pile.cards) {
                    if (!c.equals(top)) return true;
                }
            }
        }
        return false;
    }

    private void bauble(Game game, MoveContext context, Player currentPlayer, PlayContext playContext) {
        List<BaubleOption> remaining = new ArrayList<BaubleOption>(Arrays.asList(BaubleOption.values()));
        int choices = context.elderEffect ? 3 : 2;
        for (int i = 0; i < choices && !remaining.isEmpty(); i++) {
            BaubleOption opt = currentPlayer.controlPlayer.bauble_chooseOption(context, remaining.toArray(new BaubleOption[0]));
            if (opt == null || !remaining.contains(opt)) {
                opt = remaining.get(0);
            }
            remaining.remove(opt);
            switch (opt) {
                case AddBuy:
                    context.buys += 1;
                    break;
                case AddGold:
                    context.addCoins(1, this, playContext);
                    break;
                case AddFavor:
                    currentPlayer.gainFavors(1, context, this);
                    break;
                case Topdeck:
                    context.baubleTopdeck = true;
                    break;
            }
        }
    }

    private void sycophant(Game game, MoveContext context, Player currentPlayer, PlayContext playContext) {
        if (currentPlayer.hand.size() > 0) {
            discardMultiple(context, currentPlayer, 3);
            context.addCoins(3, this, playContext);
        }
    }

    private void broker(Game game, MoveContext context, Player currentPlayer, PlayContext playContext) {
        if (currentPlayer.hand.size() == 0) return;
        Card toTrash = currentPlayer.controlPlayer.broker_cardToTrash(context);
        if (toTrash == null || !currentPlayer.hand.contains(toTrash)) {
            toTrash = currentPlayer.hand.get(0);
        }
        int cost = toTrash.getCost(context);
        currentPlayer.trashFromHand(toTrash, this, context);

        List<BrokerOption> remaining = new ArrayList<BrokerOption>(Arrays.asList(BrokerOption.values()));
        int choices = context.elderEffect ? 2 : 1;
        for (int i = 0; i < choices && !remaining.isEmpty(); i++) {
            BrokerOption opt = currentPlayer.controlPlayer.broker_chooseOption(context, remaining.toArray(new BrokerOption[0]), cost);
            if (opt == null || !remaining.contains(opt)) {
                opt = remaining.get(0);
            }
            remaining.remove(opt);
            switch (opt) {
                case AddCards:
                    for (int k = 0; k < cost; k++) {
                        game.drawToHand(context, this, cost - k, playContext);
                    }
                    break;
                case AddActions:
                    context.addActions(cost, this);
                    break;
                case AddGold:
                    context.addCoins(cost, this, playContext);
                    break;
                case AddFavors:
                    currentPlayer.gainFavors(cost, context, this);
                    break;
            }
        }
    }

    private void carpenter(Game game, MoveContext context, Player currentPlayer) {
        if (game.emptyPiles() == 0) {
            context.addActions(1, this);
            Card toGain = currentPlayer.controlPlayer.carpenter_cardToGain(context);
            if (toGain != null && toGain.getCost(context) <= 4 && toGain.getDebtCost(context) == 0 && !toGain.costPotion()) {
                currentPlayer.gainNewCard(toGain, this, context);
            }
        } else {
            if (currentPlayer.hand.size() == 0) return;
            Card toTrash = currentPlayer.controlPlayer.carpenter_cardToTrash(context);
            if (toTrash == null || !currentPlayer.hand.contains(toTrash)) {
                toTrash = currentPlayer.hand.get(0);
            }
            int maxCost = toTrash.getCost(context) + 2;
            int maxDebt = toTrash.getDebtCost(context);
            boolean potion = toTrash.costPotion();
            currentPlayer.trashFromHand(toTrash, this, context);
            Card toGain = currentPlayer.controlPlayer.carpenter_cardToGainRemodel(context, maxCost, maxDebt, potion);
            if (toGain != null && toGain.getCost(context) <= maxCost && toGain.getDebtCost(context) <= maxDebt && (!toGain.costPotion() || potion)) {
                currentPlayer.gainNewCard(toGain, this, context);
            }
        }
    }

    private void courier(Game game, MoveContext context, Player currentPlayer) {
        Card top = game.draw(context, this, 1);
        if (top != null) {
            currentPlayer.discard(top, this, context);
        }
        ArrayList<Card> playable = new ArrayList<Card>();
        for (Card c : currentPlayer.discard) {
            if (c.is(Type.Action, currentPlayer) || c.is(Type.Treasure, currentPlayer, context)) {
                playable.add(c);
            }
        }
        if (!playable.isEmpty()) {
            Card toPlay = currentPlayer.controlPlayer.courier_cardToPlay(context, playable.toArray(new Card[0]));
            if (toPlay != null && currentPlayer.discard.contains(toPlay)
                    && (toPlay.is(Type.Action, currentPlayer) || toPlay.is(Type.Treasure, currentPlayer, context))) {
                int idx = currentPlayer.discard.indexOf(toPlay);
                Card actual = currentPlayer.discard.remove(idx);
                actual.play(game, context, false);
            }
        }
    }

    private void innkeeper(Game game, MoveContext context, Player currentPlayer, PlayContext playContext) {
        List<InnkeeperOption> remaining = new ArrayList<InnkeeperOption>(Arrays.asList(InnkeeperOption.values()));
        int choices = context.elderEffect ? 2 : 1;
        for (int i = 0; i < choices && !remaining.isEmpty(); i++) {
            InnkeeperOption opt = currentPlayer.controlPlayer.innkeeper_chooseOption(context, remaining.toArray(new InnkeeperOption[0]));
            if (opt == null || !remaining.contains(opt)) {
                opt = remaining.get(0);
            }
            remaining.remove(opt);
            switch (opt) {
                case DrawOne:
                    game.drawToHand(context, this, 1, playContext);
                    break;
                case DrawThreeDiscardThree:
                    for (int k = 0; k < 3; k++) {
                        game.drawToHand(context, this, 3 - k, playContext);
                    }
                    discardMultiple(context, currentPlayer, 3);
                    break;
                case DrawFiveDiscardSix:
                    for (int k = 0; k < 5; k++) {
                        game.drawToHand(context, this, 5 - k, playContext);
                    }
                    discardMultiple(context, currentPlayer, 6);
                    break;
            }
        }
    }

    private void modify(Game game, MoveContext context, Player currentPlayer, PlayContext playContext) {
        Card toTrash = null;
        if (currentPlayer.hand.size() > 0) {
            toTrash = currentPlayer.controlPlayer.modify_cardToTrash(context);
            if (toTrash == null || !currentPlayer.hand.contains(toTrash)) {
                toTrash = currentPlayer.hand.get(0);
            }
            currentPlayer.trashFromHand(toTrash, this, context);
        }
        List<ModifyOption> remaining = new ArrayList<ModifyOption>(Arrays.asList(ModifyOption.values()));
        int choices = context.elderEffect ? 2 : 1;
        for (int i = 0; i < choices && !remaining.isEmpty(); i++) {
            ModifyOption opt = currentPlayer.controlPlayer.modify_chooseOption(context, remaining.toArray(new ModifyOption[0]), toTrash);
            if (opt == null || !remaining.contains(opt)) {
                opt = remaining.get(0);
            }
            remaining.remove(opt);
            switch (opt) {
                case DrawAndAction:
                    game.drawToHand(context, this, 1, playContext);
                    context.addActions(1, this);
                    break;
                case GainCard:
                    if (toTrash != null) {
                        int maxCost = toTrash.getCost(context) + 2;
                        int maxDebt = toTrash.getDebtCost(context);
                        boolean potion = toTrash.costPotion();
                        Card toGain = currentPlayer.controlPlayer.modify_cardToGain(context, maxCost, maxDebt, potion);
                        if (toGain != null && toGain.getCost(context) <= maxCost && toGain.getDebtCost(context) <= maxDebt && (!toGain.costPotion() || potion)) {
                            currentPlayer.gainNewCard(toGain, this, context);
                        }
                    }
                    break;
            }
        }
    }

    private void royalGalley(Game game, MoveContext context, Player currentPlayer, boolean isThronedEffect) {
        ArrayList<Card> valid = new ArrayList<Card>();
        for (Card c : currentPlayer.hand) {
            if (c.is(Type.Action, currentPlayer) && !c.is(Type.Duration, currentPlayer)) {
                valid.add(c);
            }
        }
        if (valid.isEmpty()) return;
        Card toPlay = currentPlayer.controlPlayer.royalGalley_cardToPlay(context);
        if (toPlay != null && valid.contains(toPlay)) {
            Card actual = currentPlayer.hand.get(currentPlayer.hand.indexOf(toPlay));
            actual.play(game, context, true);
            if (currentPlayer.isInPlay(actual)) {
                currentPlayer.playedCards.remove(currentPlayer.playedCards.indexOf(actual.getId()));
                currentPlayer.royalGalley.add(actual);
                GameEvent event = new GameEvent(GameEvent.EventType.CardSetAside, context);
                event.card = actual;
                event.responsible = this;
                event.setPlayer(currentPlayer);
                game.broadcastEvent(event);
                currentPlayer.addStartTurnDurationEffect(this, 1, isThronedEffect);
            }
        }
    }

    private void sentinel(Game game, MoveContext context, Player currentPlayer) {
        ArrayList<Card> topCards = new ArrayList<Card>();
        for (int i = 0; i < 5; i++) {
            Card c = game.draw(context, this, 5 - i);
            if (c != null) topCards.add(c);
        }
        if (topCards.isEmpty()) return;
        Card[] toTrash = currentPlayer.controlPlayer.sentinel_cardsToTrash(context, topCards.toArray(new Card[0]));
        if (toTrash != null) {
            int trashed = 0;
            for (Card t : toTrash) {
                if (trashed >= 2) break;
                if (topCards.remove(t)) {
                    currentPlayer.trash(t, this, context);
                    trashed++;
                }
            }
        }
        if (topCards.size() == 1) {
            currentPlayer.putOnTopOfDeck(topCards.get(0), context, false);
        } else if (topCards.size() > 1) {
            Card[] ordered = currentPlayer.controlPlayer.topOfDeck_orderCards(context, topCards.toArray(new Card[0]));
            for (int i = ordered.length - 1; i >= 0; i--) {
                currentPlayer.putOnTopOfDeck(ordered[i], context, false);
            }
        }
    }

    private void town(Game game, MoveContext context, Player currentPlayer, PlayContext playContext) {
        List<TownOption> remaining = new ArrayList<TownOption>(Arrays.asList(TownOption.values()));
        int choices = context.elderEffect ? 2 : 1;
        for (int i = 0; i < choices && !remaining.isEmpty(); i++) {
            TownOption opt = currentPlayer.controlPlayer.town_chooseOption(context, remaining.toArray(new TownOption[0]));
            if (opt == null || !remaining.contains(opt)) {
                opt = remaining.get(0);
            }
            remaining.remove(opt);
            switch (opt) {
                case DrawAndActions:
                    game.drawToHand(context, this, 1, playContext);
                    context.addActions(2, this);
                    break;
                case BuyAndGold:
                    context.buys += 1;
                    context.addCoins(2, this, playContext);
                    break;
            }
        }
    }

    private void barbarian(Game game, MoveContext context, Player currentPlayer) {
        for (Player target : game.getPlayersInTurnOrder()) {
            if (target != currentPlayer && !Util.isDefendedFromAttack(game, target, this)) {
                target.attacked(this, context);
                MoveContext targetCtx = new MoveContext(game, target);
                targetCtx.attackedPlayer = target;
                Card top = game.draw(targetCtx, this, 1);
                if (top != null) {
                    int cost = top.getCost(targetCtx);
                    int debt = top.getDebtCost(targetCtx);
                    boolean potion = top.costPotion();
                    target.trash(top, this, targetCtx);
                    if (cost >= 3) {
                        Card toGain = target.controlPlayer.barbarian_cardToGain(targetCtx, top);
                        if (toGain != null && Cards.isSupplyCard(toGain)
                                && toGain.getCost(targetCtx) < cost
                                && toGain.getDebtCost(targetCtx) <= debt
                                && (!toGain.costPotion() || potion)
                                && sharesType(top, toGain, target)) {
                            target.gainNewCard(toGain, this, targetCtx);
                        }
                    } else {
                        target.gainNewCard(Cards.curse, this, targetCtx);
                    }
                }
            }
        }
    }

    public static boolean sharesType(Card a, Card b, Player p) {
        for (Type t : a.getTypes(p)) {
            if (b.is(t, p)) return true;
        }
        return false;
    }

    private void capitalCity(Game game, MoveContext context, Player currentPlayer, PlayContext playContext) {
        if (currentPlayer.hand.size() >= 2 && currentPlayer.controlPlayer.capitalCity_shouldDiscard(context)) {
            discardMultiple(context, currentPlayer, 2);
            context.addCoins(2, this, playContext);
        }
        if (context.getCoins() >= 2 && currentPlayer.controlPlayer.capitalCity_shouldPayForCards(context)) {
            context.spendCoins(2);
            for (int i = 0; i < 2; i++) {
                game.drawToHand(context, this, 2 - i, playContext);
            }
        }
    }

    private void contract(Game game, MoveContext context, Player currentPlayer, boolean isThronedEffect) {
        ArrayList<Card> actions = new ArrayList<Card>();
        for (Card c : currentPlayer.hand) {
            if (c.is(Type.Action, currentPlayer)) actions.add(c);
        }
        if (actions.isEmpty()) return;
        Card toSetAside = currentPlayer.controlPlayer.contract_cardToSetAside(context);
        if (toSetAside != null && actions.contains(toSetAside)) {
            Card actual = currentPlayer.hand.remove(currentPlayer.hand.indexOf(toSetAside));
            currentPlayer.contract.add(actual);
            GameEvent event = new GameEvent(GameEvent.EventType.CardSetAside, context);
            event.card = actual;
            event.responsible = this;
            event.setPlayer(currentPlayer);
            game.broadcastEvent(event);
            currentPlayer.addStartTurnDurationEffect(this, 1, isThronedEffect);
        }
    }

    private void emissary(Game game, MoveContext context, Player currentPlayer, PlayContext playContext) {
        boolean prevShuffled = context.emissaryShuffled;
        context.emissaryShuffled = false;
        for (int i = 0; i < 3; i++) {
            game.drawToHand(context, this, 3 - i, playContext);
        }
        if (context.emissaryShuffled) {
            context.addActions(1, this);
            currentPlayer.gainFavors(2, context, this);
        }
        context.emissaryShuffled = context.emissaryShuffled || prevShuffled;
    }

    private void hunter(Game game, MoveContext context, Player currentPlayer) {
        ArrayList<Card> revealed = new ArrayList<Card>();
        for (int i = 0; i < 3; i++) {
            Card c = game.draw(context, this, 3 - i);
            if (c != null) {
                currentPlayer.reveal(c, this, context);
                revealed.add(c);
            }
        }
        Type[] wanted = new Type[] { Type.Action, Type.Treasure, Type.Victory };
        for (Type t : wanted) {
            ArrayList<Card> matches = new ArrayList<Card>();
            for (Card c : revealed) {
                if (c.is(t, currentPlayer, context)) {
                    matches.add(c);
                }
            }
            if (matches.size() == 1) {
                Card pick = matches.get(0);
                revealed.remove(pick);
                currentPlayer.hand.add(pick);
            } else if (matches.size() > 1) {
                // Check if all matches have the same name
                boolean allSame = true;
                for (Card m : matches) {
                    if (!m.equals(matches.get(0))) {
                        allSame = false;
                        break;
                    }
                }
                Card pick;
                if (allSame) {
                    pick = matches.get(0);
                } else {
                    pick = currentPlayer.controlPlayer.hunter_cardToPutInHand(context, matches.toArray(new Card[0]), t);
                    if (pick == null || !matches.contains(pick)) {
                        pick = matches.get(0);
                    }
                }
                revealed.remove(pick);
                currentPlayer.hand.add(pick);
            }
        }
        for (Card c : revealed) {
            currentPlayer.discard(c, this, context);
        }
    }

    private void marquis(Game game, MoveContext context, Player currentPlayer, PlayContext playContext) {
        int handSize = currentPlayer.hand.size();
        for (int i = 0; i < handSize; i++) {
            game.drawToHand(context, this, handSize - i, playContext);
        }
        if (currentPlayer.hand.size() > 10) {
            discardMultiple(context, currentPlayer, currentPlayer.hand.size() - 10);
        }
    }

    private void specialist(Game game, MoveContext context, Player currentPlayer) {
        ArrayList<Card> eligible = new ArrayList<Card>();
        for (Card c : currentPlayer.hand) {
            if (c.is(Type.Action, currentPlayer) || c.is(Type.Treasure, currentPlayer, context)) {
                eligible.add(c);
            }
        }
        if (eligible.isEmpty()) return;
        Card toPlay = currentPlayer.controlPlayer.specialist_cardToPlay(context);
        if (toPlay == null || !eligible.contains(toPlay)) return;
        Card actual = currentPlayer.hand.get(currentPlayer.hand.indexOf(toPlay));
        actual.play(game, context, true);

        List<SpecialistOption> remaining = new ArrayList<SpecialistOption>(Arrays.asList(SpecialistOption.values()));
        int choices = context.elderEffect ? 2 : 1;
        for (int i = 0; i < choices && !remaining.isEmpty(); i++) {
            SpecialistOption opt = currentPlayer.controlPlayer.specialist_chooseOption(context, remaining.toArray(new SpecialistOption[0]), actual);
            if (opt == null || !remaining.contains(opt)) {
                opt = remaining.get(0);
            }
            remaining.remove(opt);
            switch (opt) {
                case PlayAgain:
                    actual.play(game, context, false, true, true);
                    if (actual.is(Type.Duration, currentPlayer)) {
                        multiplyCard(actual);
                    }
                    break;
                case GainCopy:
                    currentPlayer.gainNewCard(actual.getTemplateCard(), this, context);
                    break;
            }
        }
    }

    private void swap(Game game, MoveContext context, Player currentPlayer) {
        ArrayList<Card> actions = new ArrayList<Card>();
        for (Card c : currentPlayer.hand) {
            if (c.is(Type.Action, currentPlayer) && game.getPile(c) != null) {
                actions.add(c);
            }
        }
        if (actions.isEmpty()) return;
        Card toReturn = currentPlayer.controlPlayer.swap_cardToReturn(context);
        if (toReturn != null && actions.contains(toReturn)) {
            Card actual = currentPlayer.hand.remove(currentPlayer.hand.indexOf(toReturn));
            CardPile pile = game.getPile(actual);
            if (pile != null) {
                pile.addCard(actual);
            }
            Card toGain = currentPlayer.controlPlayer.swap_cardToGain(context, actual);
            if (toGain != null && toGain.is(Type.Action, currentPlayer) && !toGain.equals(actual)
                    && toGain.getCost(context) <= 5 && toGain.getDebtCost(context) == 0 && !toGain.costPotion()) {
                Card gained = currentPlayer.gainNewCard(toGain, this, context);
                if (gained != null && currentPlayer.discard.contains(gained)) {
                    currentPlayer.discard.remove(gained);
                    currentPlayer.hand.add(gained);
                }
            }
        }
    }

    private void herbGatherer(Game game, MoveContext context, Player currentPlayer) {
        currentPlayer.deckToDiscard(context, this);
        ArrayList<Card> treasures = new ArrayList<Card>();
        for (Card c : currentPlayer.discard) {
            if (c.is(Type.Treasure, currentPlayer, context)) {
                treasures.add(c);
            }
        }
        if (!treasures.isEmpty()) {
            Card toPlay = currentPlayer.controlPlayer.herbGatherer_cardToPlay(context, treasures.toArray(new Card[0]));
            if (toPlay != null && currentPlayer.discard.contains(toPlay) && toPlay.is(Type.Treasure, currentPlayer, context)) {
                Card actual = currentPlayer.discard.remove(currentPlayer.discard.indexOf(toPlay));
                actual.play(game, context, false);
            }
        }
        if (canRotate(game, Cards.virtualAugurs) && currentPlayer.controlPlayer.rotate_shouldRotate(context, Cards.virtualAugurs)) {
            game.rotatePile(game.getPile(Cards.virtualAugurs), context);
        }
    }

    private void acolyte(Game game, MoveContext context, Player currentPlayer) {
        ArrayList<Card> eligible = new ArrayList<Card>();
        for (Card c : currentPlayer.hand) {
            if (c.is(Type.Action, currentPlayer) || c.is(Type.Victory, currentPlayer)) {
                eligible.add(c);
            }
        }
        if (!eligible.isEmpty()) {
            Card toTrash = currentPlayer.controlPlayer.acolyte_cardToTrash(context);
            if (toTrash != null && eligible.contains(toTrash)) {
                if (currentPlayer.trashFromHand(toTrash, this, context)) {
                    currentPlayer.gainNewCard(Cards.gold, this, context);
                }
            }
        }
        if (currentPlayer.isInPlay(this) && currentPlayer.controlPlayer.acolyte_shouldTrashSelf(context)) {
            if (currentPlayer.trashSelfFromPlay(this, context)) {
                CardPile augurs = game.getPile(Cards.virtualAugurs);
                if (augurs != null && !augurs.isEmpty()) {
                    currentPlayer.gainNewCard(augurs.topCard(), this, context);
                }
            }
        }
    }

    private void sorceress(Game game, MoveContext context, Player currentPlayer) {
        Card named = currentPlayer.controlPlayer.sorceress_cardToName(context);
        if (named != null) {
            GameEvent nameEvent = new GameEvent(GameEvent.EventType.CardNamed, context);
            nameEvent.card = named;
            nameEvent.responsible = this;
            game.broadcastEvent(nameEvent);
        }
        Card top = game.draw(context, this, 1);
        if (top != null) {
            currentPlayer.reveal(top, this, context);
            currentPlayer.hand.add(top);
            if (named != null && top.equals(named)) {
                witchFamiliar(game, context, currentPlayer);
            }
        }
    }

    private void sibyl(Game game, MoveContext context, Player currentPlayer) {
        if (currentPlayer.hand.size() > 0) {
            Card top = currentPlayer.controlPlayer.sibyl_cardToTopdeck(context);
            if (top == null || !currentPlayer.hand.contains(top)) {
                top = currentPlayer.hand.get(0);
            }
            Card actualTop = currentPlayer.hand.remove(currentPlayer.hand.indexOf(top));
            currentPlayer.putOnTopOfDeck(actualTop, context, true);
        }
        if (currentPlayer.hand.size() > 0) {
            Card bot = currentPlayer.controlPlayer.sibyl_cardToBottomdeck(context);
            if (bot == null || !currentPlayer.hand.contains(bot)) {
                bot = currentPlayer.hand.get(0);
            }
            Card actualBot = currentPlayer.hand.remove(currentPlayer.hand.indexOf(bot));
            currentPlayer.deck.add(actualBot);
        }
    }

    private void battlePlan(Game game, MoveContext context, Player currentPlayer, PlayContext playContext) {
        ArrayList<Card> attacks = new ArrayList<Card>();
        for (Card c : currentPlayer.hand) {
            if (c.is(Type.Attack, currentPlayer)) {
                attacks.add(c);
            }
        }
        if (!attacks.isEmpty()) {
            Card toReveal = currentPlayer.controlPlayer.battlePlan_cardToReveal(context);
            if (toReveal != null && attacks.contains(toReveal)) {
                currentPlayer.reveal(toReveal, this, context);
                game.drawToHand(context, this, 1, playContext);
            }
        }
        ArrayList<Card> rotatable = new ArrayList<Card>();
        for (CardPile pile : game.placeholderPiles.values()) {
            if (pile.isSupply() && canRotate(game, pile.placeholderCard())) {
                rotatable.add(pile.topCard());
            }
        }
        if (!rotatable.isEmpty()) {
            Card chosen = currentPlayer.controlPlayer.battlePlan_pileToRotate(context, rotatable.toArray(new Card[0]));
            if (chosen != null) {
                game.rotatePile(game.getPile(chosen), context);
            }
        }
    }

    private void archer(Game game, MoveContext context, Player currentPlayer) {
        for (Player target : game.getPlayersInTurnOrder()) {
            if (target != currentPlayer && !Util.isDefendedFromAttack(game, target, this)) {
                target.attacked(this, context);
                if (target.hand.size() >= 5) {
                    MoveContext targetCtx = new MoveContext(game, target);
                    targetCtx.attackedPlayer = target;
                    Card hidden = target.controlPlayer.archer_cardToHide(targetCtx);
                    if (hidden == null || !target.hand.contains(hidden)) {
                        hidden = target.hand.get(0);
                    }
                    int hiddenIdx = target.hand.indexOf(hidden);
                    ArrayList<Card> revealed = new ArrayList<Card>();
                    for (int i = 0; i < target.hand.size(); i++) {
                        if (i != hiddenIdx) {
                            Card c = target.hand.get(i);
                            target.reveal(c, this, targetCtx);
                            revealed.add(c);
                        }
                    }
                    if (!revealed.isEmpty()) {
                        Card toDiscard = currentPlayer.controlPlayer.archer_cardToDiscard(context, target, revealed.toArray(new Card[0]));
                        if (toDiscard == null || !revealed.contains(toDiscard)) {
                            toDiscard = revealed.get(0);
                        }
                        int dIdx = target.hand.indexOf(toDiscard);
                        if (dIdx >= 0) {
                            Card actual = target.hand.remove(dIdx);
                            target.discard(actual, this, targetCtx);
                        }
                    }
                }
            }
        }
    }

    private void hillFort(Game game, MoveContext context, Player currentPlayer, PlayContext playContext) {
        Card toGain = currentPlayer.controlPlayer.hillFort_cardToGain(context);
        Card gained = null;
        if (toGain != null && toGain.getCost(context) <= 4 && toGain.getDebtCost(context) == 0 && !toGain.costPotion()) {
            gained = currentPlayer.gainNewCard(toGain, this, context);
        }
        List<HillFortOption> remaining = new ArrayList<HillFortOption>(Arrays.asList(HillFortOption.values()));
        int choices = context.elderEffect ? 2 : 1;
        for (int i = 0; i < choices && !remaining.isEmpty(); i++) {
            HillFortOption opt = currentPlayer.controlPlayer.hillFort_chooseOption(context, remaining.toArray(new HillFortOption[0]), gained);
            if (opt == null || !remaining.contains(opt)) {
                opt = remaining.get(0);
            }
            remaining.remove(opt);
            switch (opt) {
                case ToHand:
                    if (gained != null && currentPlayer.discard.contains(gained)) {
                        currentPlayer.discard.remove(gained);
                        currentPlayer.hand.add(gained);
                    }
                    break;
                case DrawAndAction:
                    game.drawToHand(context, this, 1, playContext);
                    context.addActions(1, this);
                    break;
            }
        }
    }

    private void stronghold(Game game, MoveContext context, Player currentPlayer, boolean isThronedEffect, PlayContext playContext) {
        List<StrongholdOption> remaining = new ArrayList<StrongholdOption>(Arrays.asList(StrongholdOption.values()));
        int choices = context.elderEffect ? 2 : 1;
        for (int i = 0; i < choices && !remaining.isEmpty(); i++) {
            StrongholdOption opt = currentPlayer.controlPlayer.stronghold_chooseOption(context, remaining.toArray(new StrongholdOption[0]));
            if (opt == null || !remaining.contains(opt)) {
                opt = remaining.get(0);
            }
            remaining.remove(opt);
            switch (opt) {
                case AddGold:
                    context.addCoins(3, this, playContext);
                    break;
                case NextTurnCards:
                    currentPlayer.addStartTurnDurationEffect(this, 1, isThronedEffect);
                    break;
            }
        }
    }

    private void oldMap(Game game, MoveContext context, Player currentPlayer, PlayContext playContext) {
        if (currentPlayer.hand.size() > 0) {
            Card toDiscard = currentPlayer.controlPlayer.oldMap_cardToDiscard(context);
            if (toDiscard == null || !currentPlayer.hand.contains(toDiscard)) {
                toDiscard = currentPlayer.hand.get(0);
            }
            Card actual = currentPlayer.hand.remove(currentPlayer.hand.indexOf(toDiscard));
            currentPlayer.discard(actual, this, context);
        }
        game.drawToHand(context, this, 1, playContext);
        if (canRotate(game, Cards.virtualOdysseys) && currentPlayer.controlPlayer.rotate_shouldRotate(context, Cards.virtualOdysseys)) {
            game.rotatePile(game.getPile(Cards.virtualOdysseys), context);
        }
    }

    private void sunkenTreasure(Game game, MoveContext context, Player currentPlayer) {
        ArrayList<Card> valid = new ArrayList<Card>();
        for (CardPile pile : game.placeholderPiles.values()) {
            if (pile.isSupply() && !pile.isEmpty()) {
                Card top = pile.topCard();
                if (top.is(Type.Action, currentPlayer) && !currentPlayer.hasCopyInPlay(top)) {
                    valid.add(top);
                }
            }
        }
        if (valid.isEmpty()) return;
        Card toGain = currentPlayer.controlPlayer.sunkenTreasure_cardToGain(context, valid.toArray(new Card[0]));
        if (toGain == null || !valid.contains(toGain)) {
            toGain = valid.get(0);
        }
        currentPlayer.gainNewCard(toGain, this, context);
    }

    private void townCrier(Game game, MoveContext context, Player currentPlayer, PlayContext playContext) {
        List<TownCrierOption> remaining = new ArrayList<TownCrierOption>(Arrays.asList(TownCrierOption.values()));
        int choices = context.elderEffect ? 2 : 1;
        for (int i = 0; i < choices && !remaining.isEmpty(); i++) {
            TownCrierOption opt = currentPlayer.controlPlayer.townCrier_chooseOption(context, remaining.toArray(new TownCrierOption[0]));
            if (opt == null || !remaining.contains(opt)) {
                opt = remaining.get(0);
            }
            remaining.remove(opt);
            switch (opt) {
                case AddGold:
                    context.addCoins(2, this, playContext);
                    break;
                case GainSilver:
                    currentPlayer.gainNewCard(Cards.silver, this, context);
                    break;
                case DrawAndAction:
                    game.drawToHand(context, this, 1, playContext);
                    context.addActions(1, this);
                    break;
            }
        }
        if (canRotate(game, Cards.virtualTownsfolk) && currentPlayer.controlPlayer.rotate_shouldRotate(context, Cards.virtualTownsfolk)) {
            game.rotatePile(game.getPile(Cards.virtualTownsfolk), context);
        }
    }

    private void blacksmith(Game game, MoveContext context, Player currentPlayer, PlayContext playContext) {
        List<BlacksmithOption> remaining = new ArrayList<BlacksmithOption>(Arrays.asList(BlacksmithOption.values()));
        int choices = context.elderEffect ? 2 : 1;
        for (int i = 0; i < choices && !remaining.isEmpty(); i++) {
            BlacksmithOption opt = currentPlayer.controlPlayer.blacksmith_chooseOption(context, remaining.toArray(new BlacksmithOption[0]));
            if (opt == null || !remaining.contains(opt)) {
                opt = remaining.get(0);
            }
            remaining.remove(opt);
            switch (opt) {
                case DrawToSix:
                    while (currentPlayer.hand.size() < 6) {
                        if (!game.drawToHand(context, this, 6 - currentPlayer.hand.size(), playContext)) {
                            break;
                        }
                    }
                    break;
                case DrawTwo:
                    for (int k = 0; k < 2; k++) {
                        game.drawToHand(context, this, 2 - k, playContext);
                    }
                    break;
                case DrawAndAction:
                    game.drawToHand(context, this, 1, playContext);
                    context.addActions(1, this);
                    break;
            }
        }
    }

    private void miller(Game game, MoveContext context, Player currentPlayer) {
        ArrayList<Card> topCards = new ArrayList<Card>();
        for (int i = 0; i < 4; i++) {
            Card c = game.draw(context, this, 4 - i);
            if (c != null) topCards.add(c);
        }
        if (topCards.isEmpty()) return;
        Card chosen = currentPlayer.controlPlayer.miller_cardToPutInHand(context, topCards.toArray(new Card[0]));
        if (chosen == null || !topCards.contains(chosen)) {
            chosen = topCards.get(0);
        }
        topCards.remove(chosen);
        currentPlayer.hand.add(chosen);
        for (Card c : topCards) {
            currentPlayer.discard(c, this, context);
        }
    }

    private void elder(Game game, MoveContext context, Player currentPlayer) {
        ArrayList<Card> actions = new ArrayList<Card>();
        for (Card c : currentPlayer.hand) {
            if (c.is(Type.Action, currentPlayer)) actions.add(c);
        }
        if (actions.isEmpty()) return;
        Card toPlay = currentPlayer.controlPlayer.elder_cardToPlay(context);
        if (toPlay != null && actions.contains(toPlay)) {
            boolean prevElder = context.elderEffect;
            context.elderEffect = true;
            try {
                Card actual = currentPlayer.hand.get(currentPlayer.hand.indexOf(toPlay));
                actual.play(game, context, true);
            } finally {
                context.elderEffect = prevElder;
            }
        }
    }

    private void student(Game game, MoveContext context, Player currentPlayer) {
        if (canRotate(game, Cards.virtualWizards) && currentPlayer.controlPlayer.rotate_shouldRotate(context, Cards.virtualWizards)) {
            game.rotatePile(game.getPile(Cards.virtualWizards), context);
        }
        if (currentPlayer.hand.size() == 0) return;
        Card toTrash = currentPlayer.controlPlayer.student_cardToTrash(context);
        if (toTrash == null || !currentPlayer.hand.contains(toTrash)) {
            toTrash = currentPlayer.hand.get(0);
        }
        boolean isTreasure = toTrash.is(Type.Treasure, currentPlayer, context);
        currentPlayer.trashFromHand(toTrash, this, context);
        if (isTreasure) {
            currentPlayer.gainFavors(1, context, this);
            if (currentPlayer.isInPlay(this)) {
                currentPlayer.playedCards.remove(currentPlayer.playedCards.indexOf(this.getId()));
                currentPlayer.putOnTopOfDeck(this, context, true);
            }
        }
    }

    private void conjurer(Game game, MoveContext context, Player currentPlayer, boolean isThronedEffect) {
        Card toGain = currentPlayer.controlPlayer.conjurer_cardToGain(context);
        if (toGain != null && toGain.getCost(context) <= 4 && toGain.getDebtCost(context) == 0 && !toGain.costPotion()) {
            currentPlayer.gainNewCard(toGain, this, context);
        }
        currentPlayer.addStartTurnDurationEffect(this, 1, isThronedEffect);
    }

    private void sorcerer(Game game, MoveContext context, Player currentPlayer) {
        for (Player target : game.getPlayersInTurnOrder()) {
            if (target != currentPlayer && !Util.isDefendedFromAttack(game, target, this)) {
                target.attacked(this, context);
                MoveContext targetCtx = new MoveContext(game, target);
                targetCtx.attackedPlayer = target;
                Card named = target.controlPlayer.sorcerer_cardToName(targetCtx);
                if (named != null) {
                    GameEvent nameEvent = new GameEvent(GameEvent.EventType.CardNamed, targetCtx);
                    nameEvent.card = named;
                    nameEvent.responsible = this;
                    game.broadcastEvent(nameEvent);
                }
                Card top = game.draw(targetCtx, this, 1);
                if (top != null) {
                    target.reveal(top, this, targetCtx);
                    target.putOnTopOfDeck(top, targetCtx, false);
                    if (named == null || !top.equals(named)) {
                        target.gainNewCard(Cards.curse, this, targetCtx);
                    }
                } else {
                    target.gainNewCard(Cards.curse, this, targetCtx);
                }
            }
        }
    }
}
