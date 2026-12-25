package com.vdom.core;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;

import com.vdom.api.Card;
import com.vdom.api.GameEvent;

public class CardImplRisingSun extends CardImpl {
    private static final long serialVersionUID = 1L;

    public CardImplRisingSun(CardImpl.Builder builder) {
        super(builder);
    }

    protected CardImplRisingSun() {
    }

    @Override
    public void followInstructions(Game game, MoveContext context, Card responsible, Player currentPlayer, boolean isThronedEffect, PlayContext playContext) {
        super.followInstructions(game, context, responsible, currentPlayer, isThronedEffect, playContext);
        switch (this.getKind()) {
            // 25 Rising Sun Kingdom Cards
            case Alley:
                alley(context, currentPlayer);
                break;
            case Aristocrat:
                aristocrat(game, context, currentPlayer, playContext);
                break;
            case Artist:
                artist(game, context, currentPlayer, playContext);
                break;
            case Change:
                change(game, context, currentPlayer, playContext);
                break;
            case Craftsman:
                craftsman(game, context, currentPlayer);
                break;
            case Daimyo:
                context.daimyoEffects++;
                break;
            case Fishmonger:
                // +1 Buy, +$1 handled by super; Shadow handled in Player/Game/CardImpl
                break;
            case GoldMine:
                goldMine(game, context, currentPlayer);
                break;
            case ImperialEnvoy:
                addDebt(game, context, currentPlayer, 2);
                break;
            case Kitsune:
                kitsune(game, context, currentPlayer, playContext);
                break;
            case Litter:
                addDebt(game, context, currentPlayer, 1);
                break;
            case MountainShrine:
                mountainShrine(game, context, currentPlayer, playContext);
                break;
            case Ninja:
                ninja(game, context, currentPlayer);
                break;
            case Poet:
                poet(game, context, currentPlayer);
                break;
            case Rice:
                rice(context, currentPlayer, playContext);
                break;
            case RiceBroker:
                riceBroker(game, context, currentPlayer, playContext);
                break;
            case RiverShrine:
                riverShrine(context, currentPlayer);
                break;
            case Riverboat:
                currentPlayer.addStartTurnDurationEffect(this, 1, isThronedEffect);
                break;
            case Ronin:
                ronin(game, context, currentPlayer, playContext);
                break;
            case RootCellar:
                addDebt(game, context, currentPlayer, 3);
                break;
            case RusticVillage:
                rusticVillage(game, context, currentPlayer, playContext);
                break;
            case Samurai:
                samurai(game, context, currentPlayer, isThronedEffect);
                break;
            case SnakeWitch:
                snakeWitch(game, context, currentPlayer);
                break;
            case Tanuki:
                tanuki(context, currentPlayer);
                break;
            case TeaHouse:
                // +1 Sun (Omen), +1 Card, +1 Action, +$2 handled by super
                break;
            default:
                break;
        }
    }

    @Override
    public void isBuying(MoveContext context) {
        super.isBuying(context);
        Player currentPlayer = context.getPlayer();
        Game game = context.game;
        switch (this.getKind()) {
            case Amass:
                amass(context, currentPlayer);
                break;
            case Asceticism:
                asceticism(context, currentPlayer);
                break;
            case Continue:
                continueEvent(game, context, currentPlayer);
                break;
            case Credit:
                credit(game, context, currentPlayer);
                break;
            case Foresight:
                foresight(game, context, currentPlayer);
                break;
            case Gather:
                gather(context, currentPlayer);
                break;
            case Kintsugi:
                kintsugi(context, currentPlayer);
                break;
            case Practice:
                practice(game, context, currentPlayer);
                break;
            case ReceiveTribute:
                receiveTribute(game, context, currentPlayer);
                break;
            case SeaTrade:
                seaTrade(game, context, currentPlayer);
                break;
            default:
                break;
        }
    }

    private void addDebt(Game game, MoveContext context, Player player, int amount) {
        if (amount <= 0) return;
        player.gainDebtTokens(amount);
        GameEvent ev = new GameEvent(GameEvent.EventType.DebtTokensObtained, context);
        ev.setAmount(amount);
        game.broadcastEvent(ev);
    }

    // ---- Rising Sun Kingdom Cards ----

    private void alley(MoveContext context, Player currentPlayer) {
        if (currentPlayer.hand.isEmpty()) return;
        Card toDiscard = currentPlayer.controlPlayer.alley_cardToDiscard(context);
        if (toDiscard == null || !currentPlayer.hand.contains(toDiscard)) {
            toDiscard = currentPlayer.hand.get(0);
        }
        currentPlayer.hand.remove(toDiscard);
        currentPlayer.discard(toDiscard, this, context);
    }

    private void aristocrat(Game game, MoveContext context, Player currentPlayer, PlayContext playContext) {
        int count = context.countCardsInPlay(Cards.aristocrat);
        if (count == 1 || count == 5) {
            context.addActions(3, this);
        } else if (count == 2 || count == 6) {
            for (int i = 0; i < 3; i++) {
                game.drawToHand(context, this, 3 - i, playContext);
            }
        } else if (count == 3 || count == 7) {
            context.addCoins(3, this, playContext);
        } else if (count == 4 || count == 8) {
            context.buys += 3;
        }
    }

    private void artist(Game game, MoveContext context, Player currentPlayer, PlayContext playContext) {
        HashMap<String, Integer> counts = new HashMap<String, Integer>();
        for (Card c : currentPlayer.playedCards) {
            counts.put(c.getName(), counts.containsKey(c.getName()) ? counts.get(c.getName()) + 1 : 1);
        }
        int singles = 0;
        for (int v : counts.values()) {
            if (v == 1) singles++;
        }
        for (int i = 0; i < singles; i++) {
            game.drawToHand(context, this, singles - i, playContext);
        }
    }

    private void change(Game game, MoveContext context, Player currentPlayer, PlayContext playContext) {
        if (currentPlayer.getDebtTokenCount() > 0) {
            context.addCoins(3, this, playContext);
            return;
        }
        if (currentPlayer.hand.isEmpty()) return;
        Card toTrash = currentPlayer.controlPlayer.change_cardToTrash(context);
        if (toTrash == null || !currentPlayer.hand.contains(toTrash)) {
            toTrash = currentPlayer.hand.get(0);
        }
        int trashedCoins = toTrash.getCost(context);
        currentPlayer.trashFromHand(toTrash, this, context);
        Card toGain = currentPlayer.controlPlayer.change_cardToGain(context, trashedCoins + 1);
        if (toGain != null && Cards.isSupplyCard(toGain)
                && toGain.getCost(context) > trashedCoins
                && toGain.getDebtCost(context) == 0 && !toGain.costPotion()) {
            int diff = toGain.getCost(context) - trashedCoins;
            currentPlayer.gainNewCard(toGain, this, context);
            addDebt(game, context, currentPlayer, diff);
        }
    }

    private void craftsman(Game game, MoveContext context, Player currentPlayer) {
        addDebt(game, context, currentPlayer, 2);
        Card toGain = currentPlayer.controlPlayer.craftsman_cardToGain(context);
        if (toGain != null && Cards.isSupplyCard(toGain) && toGain.getCost(context) <= 5 && toGain.getDebtCost(context) == 0 && !toGain.costPotion()) {
            currentPlayer.gainNewCard(toGain, this, context);
        }
    }

    private void goldMine(Game game, MoveContext context, Player currentPlayer) {
        if (currentPlayer.controlPlayer.goldMine_shouldGainGold(context)) {
            currentPlayer.gainNewCard(Cards.gold, this, context);
            addDebt(game, context, currentPlayer, 4);
        }
    }

    private void kitsune(Game game, MoveContext context, Player currentPlayer, PlayContext playContext) {
        boolean elder = context.elderEffect;
        context.elderEffect = false;
        int picks = elder ? 3 : 2;
        ArrayList<Player.KitsuneOption> available = new ArrayList<Player.KitsuneOption>(Arrays.asList(Player.KitsuneOption.values()));
        for (int i = 0; i < picks && !available.isEmpty(); i++) {
            Player.KitsuneOption chosen = currentPlayer.controlPlayer.kitsune_chooseOption(context, available.toArray(new Player.KitsuneOption[0]));
            if (chosen == null || !available.contains(chosen)) {
                chosen = available.get(0);
            }
            available.remove(chosen);
            switch (chosen) {
                case AddActions:
                    context.addActions(2, this);
                    break;
                case AddGold:
                    context.addCoins(2, this, playContext);
                    break;
                case CurseAttack:
                    for (Player target : game.getPlayersInTurnOrder()) {
                        if (target != currentPlayer && !Util.isDefendedFromAttack(game, target, this)) {
                            target.attacked(this, context);
                            MoveContext targetCtx = new MoveContext(game, target);
                            targetCtx.attackedPlayer = target;
                            target.gainNewCard(Cards.curse, this, targetCtx);
                        }
                    }
                    break;
                case GainSilver:
                    currentPlayer.gainNewCard(Cards.silver, this, context);
                    break;
            }
        }
    }

    private void mountainShrine(Game game, MoveContext context, Player currentPlayer, PlayContext playContext) {
        if (!currentPlayer.hand.isEmpty()) {
            Card toTrash = currentPlayer.controlPlayer.mountainShrine_cardToTrash(context);
            if (toTrash != null && currentPlayer.hand.contains(toTrash)) {
                currentPlayer.trashFromHand(toTrash, this, context);
            }
        }
        boolean hasActionInTrash = false;
        for (Card tc : game.trashPile) {
            if (tc.is(Type.Action, currentPlayer)) {
                hasActionInTrash = true;
                break;
            }
        }
        if (hasActionInTrash) {
            game.drawToHand(context, this, 2, playContext);
            game.drawToHand(context, this, 1, playContext);
        }
    }

    private void ninja(Game game, MoveContext context, Player currentPlayer) {
        for (Player target : game.getPlayersInTurnOrder()) {
            if (target != currentPlayer && !Util.isDefendedFromAttack(game, target, this)) {
                target.attacked(this, context);
                MoveContext targetCtx = new MoveContext(game, target);
                targetCtx.attackedPlayer = target;
                int numToDiscard = target.hand.size() - 3;
                if (numToDiscard > 0) {
                    Card[] chosen = target.controlPlayer.ninja_attack_cardsToDiscard(targetCtx, numToDiscard);
                    if (chosen != null) {
                        for (Card c : chosen) {
                            if (target.hand.size() <= 3) break;
                            if (target.hand.contains(c)) {
                                target.hand.remove(c);
                                target.discard(c, this, targetCtx);
                            }
                        }
                    }
                    while (target.hand.size() > 3) {
                        target.discard(target.hand.remove(0), this, targetCtx);
                    }
                }
            }
        }
    }

    private void poet(Game game, MoveContext context, Player currentPlayer) {
        Card top = game.draw(context, this, 1);
        if (top == null) return;
        currentPlayer.reveal(top, this, context);
        if (top.getCost(context) <= 3 && top.getDebtCost(context) == 0 && !top.costPotion()) {
            currentPlayer.hand.add(top);
        } else {
            currentPlayer.putOnTopOfDeck(top, context, false);
        }
    }

    private void rice(MoveContext context, Player currentPlayer, PlayContext playContext) {
        HashSet<Type> distinctTypes = new HashSet<Type>();
        for (Card c : currentPlayer.playedCards) {
            for (Type t : c.getTypes(currentPlayer)) {
                distinctTypes.add(t);
            }
        }
        context.addCoins(distinctTypes.size(), this, playContext);
    }

    private void riceBroker(Game game, MoveContext context, Player currentPlayer, PlayContext playContext) {
        if (currentPlayer.hand.isEmpty()) return;
        Card toTrash = currentPlayer.controlPlayer.riceBroker_cardToTrash(context);
        if (toTrash == null || !currentPlayer.hand.contains(toTrash)) {
            toTrash = currentPlayer.hand.get(0);
        }
        boolean wasTreasure = toTrash.is(Type.Treasure, currentPlayer, context);
        boolean wasAction = toTrash.is(Type.Action, currentPlayer);
        currentPlayer.trashFromHand(toTrash, this, context);
        if (wasTreasure) {
            for (int i = 0; i < 2; i++) game.drawToHand(context, this, 2 - i, playContext);
        }
        if (wasAction) {
            for (int i = 0; i < 5; i++) game.drawToHand(context, this, 5 - i, playContext);
        }
    }

    private void riverShrine(MoveContext context, Player currentPlayer) {
        if (!currentPlayer.hand.isEmpty()) {
            Card[] toTrash = currentPlayer.controlPlayer.riverShrine_cardsToTrash(context);
            if (toTrash != null) {
                int count = 0;
                for (Card c : toTrash) {
                    if (count >= 2) break;
                    if (currentPlayer.hand.contains(c)) {
                        currentPlayer.trashFromHand(c, this, context);
                        count++;
                    }
                }
            }
        }
        context.riverShrinesPlayed++;
    }

    private void ronin(Game game, MoveContext context, Player currentPlayer, PlayContext playContext) {
        while (currentPlayer.hand.size() < 7) {
            if (!game.drawToHand(context, this, 7 - currentPlayer.hand.size(), playContext)) break;
        }
    }

    private void rusticVillage(Game game, MoveContext context, Player currentPlayer, PlayContext playContext) {
        if (currentPlayer.hand.size() < 2) return;
        Card[] toDiscard = currentPlayer.controlPlayer.rusticVillage_cardsToDiscard(context);
        if (toDiscard != null && toDiscard.length >= 2) {
            ArrayList<Card> handCopy = new ArrayList<Card>();
            for (Card h : currentPlayer.hand) {
                handCopy.add(h);
            }
            ArrayList<Card> valid = new ArrayList<Card>();
            for (Card c : toDiscard) {
                if (valid.size() >= 2) break;
                int idx = handCopy.indexOf(c);
                if (idx >= 0) {
                    valid.add(handCopy.remove(idx));
                }
            }
            if (valid.size() == 2) {
                for (Card c : valid) {
                    currentPlayer.hand.remove(c);
                    currentPlayer.discard(c, this, context);
                }
                game.drawToHand(context, this, 1, playContext);
            }
        }
    }

    private void samurai(Game game, MoveContext context, Player currentPlayer, boolean isThronedEffect) {
        for (Player target : game.getPlayersInTurnOrder()) {
            if (target != currentPlayer && !Util.isDefendedFromAttack(game, target, this)) {
                target.attacked(this, context);
                MoveContext targetCtx = new MoveContext(game, target);
                targetCtx.attackedPlayer = target;
                int numToDiscard = target.hand.size() - 3;
                if (numToDiscard > 0) {
                    Card[] chosen = target.controlPlayer.samurai_attack_cardsToDiscard(targetCtx, numToDiscard);
                    if (chosen != null) {
                        for (Card c : chosen) {
                            if (target.hand.size() <= 3) break;
                            if (target.hand.contains(c)) {
                                target.hand.remove(c);
                                target.discard(c, this, targetCtx);
                            }
                        }
                    }
                    while (target.hand.size() > 3) {
                        target.discard(target.hand.remove(0), this, targetCtx);
                    }
                }
            }
        }
        currentPlayer.addStartTurnDurationEffect(this, -1, isThronedEffect);
    }

    private void snakeWitch(Game game, MoveContext context, Player currentPlayer) {
        HashSet<String> names = new HashSet<String>();
        boolean hasDup = false;
        for (Card c : currentPlayer.hand) {
            if (!names.add(c.getName())) {
                hasDup = true;
                break;
            }
        }
        if (!hasDup && currentPlayer.isInPlay(this) && currentPlayer.controlPlayer.snakeWitch_shouldReturnForCurse(context)) {
            for (Card c : currentPlayer.hand) {
                currentPlayer.reveal(c, this, context);
            }
            int idx = currentPlayer.playedCards.indexOf(this.getId());
            if (idx >= 0) {
                Card self = currentPlayer.playedCards.remove(idx);
                CardPile pile = game.getGamePile(self);
                if (pile != null) pile.addCard(self);
            }
            for (Player target : game.getPlayersInTurnOrder()) {
                if (target != currentPlayer && !Util.isDefendedFromAttack(game, target, this)) {
                    target.attacked(this, context);
                    MoveContext targetCtx = new MoveContext(game, target);
                    targetCtx.attackedPlayer = target;
                    target.gainNewCard(Cards.curse, this, targetCtx);
                }
            }
        }
    }

    private void tanuki(MoveContext context, Player currentPlayer) {
        if (currentPlayer.hand.isEmpty()) return;
        Card toTrash = currentPlayer.controlPlayer.tanuki_cardToTrash(context);
        if (toTrash == null || !currentPlayer.hand.contains(toTrash)) {
            toTrash = currentPlayer.hand.get(0);
        }
        int maxCost = toTrash.getCost(context) + 2;
        int maxDebt = toTrash.getDebtCost(context);
        boolean potion = toTrash.costPotion();
        currentPlayer.trashFromHand(toTrash, this, context);
        Card toGain = currentPlayer.controlPlayer.tanuki_cardToGain(context, maxCost, maxDebt, potion);
        if (toGain != null && Cards.isSupplyCard(toGain)
                && toGain.getCost(context) <= maxCost
                && toGain.getDebtCost(context) <= maxDebt
                && (!toGain.costPotion() || potion)) {
            currentPlayer.gainNewCard(toGain, this, context);
        }
    }

    // ---- Rising Sun Events ----

    private void amass(MoveContext context, Player currentPlayer) {
        if (context.countActionCardsInPlay() > 0) return;
        Card toGain = currentPlayer.controlPlayer.amass_actionToGain(context);
        if (toGain != null && toGain.is(Type.Action, currentPlayer) && Cards.isSupplyCard(toGain)
                && toGain.getCost(context) <= 5 && toGain.getDebtCost(context) == 0 && !toGain.costPotion()) {
            currentPlayer.gainNewCard(toGain, this, context);
        }
    }

    private void asceticism(MoveContext context, Player currentPlayer) {
        int maxPay = Math.min(context.getCoins(), currentPlayer.hand.size());
        if (maxPay <= 0) return;
        int pay = currentPlayer.controlPlayer.asceticism_coinsToPay(context, maxPay);
        if (pay <= 0) return;
        if (pay > maxPay) pay = maxPay;
        context.spendCoins(pay);
        Card[] toTrash = currentPlayer.controlPlayer.asceticism_cardsToTrash(context, pay);
        int trashed = 0;
        if (toTrash != null) {
            for (Card c : toTrash) {
                if (trashed >= pay) break;
                if (currentPlayer.hand.contains(c)) {
                    currentPlayer.trashFromHand(c, this, context);
                    trashed++;
                }
            }
        }
        while (trashed < pay && !currentPlayer.hand.isEmpty()) {
            currentPlayer.trashFromHand(currentPlayer.hand.get(0), this, context);
            trashed++;
        }
    }

    private void continueEvent(Game game, MoveContext context, Player currentPlayer) {
        context.continueBought = true;
        Card toGain = currentPlayer.controlPlayer.continue_actionToGain(context);
        if (toGain != null && toGain.is(Type.Action, currentPlayer) && !toGain.is(Type.Attack, currentPlayer)
                && Cards.isSupplyCard(toGain) && toGain.getCost(context) <= 4 && toGain.getDebtCost(context) == 0 && !toGain.costPotion()) {
            Card gained = currentPlayer.gainNewCard(toGain, this, context);
            context.returnToActionPhase = true;
            if (gained != null && (currentPlayer.discard.remove(gained) || currentPlayer.hand.remove(gained) || currentPlayer.deck.remove(gained))) {
                gained.play(game, context, false, false, false);
            }
        } else {
            context.returnToActionPhase = true;
        }
        context.addActions(1, this);
        context.buys += 1;
    }

    private void credit(Game game, MoveContext context, Player currentPlayer) {
        Card toGain = currentPlayer.controlPlayer.credit_cardToGain(context);
        if (toGain != null && (toGain.is(Type.Action, currentPlayer) || toGain.is(Type.Treasure, currentPlayer, context))
                && Cards.isSupplyCard(toGain) && toGain.getCost(context) <= 8 && toGain.getDebtCost(context) == 0 && !toGain.costPotion()) {
            int cost = toGain.getCost(context);
            currentPlayer.gainNewCard(toGain, this, context);
            addDebt(game, context, currentPlayer, cost);
        }
    }

    private void foresight(Game game, MoveContext context, Player currentPlayer) {
        ArrayList<Card> discarded = new ArrayList<Card>();
        Card found = null;
        while (true) {
            Card c = game.draw(context, this, 1);
            if (c == null) break;
            currentPlayer.reveal(c, this, context);
            if (c.is(Type.Action, currentPlayer)) {
                found = c;
                break;
            } else {
                discarded.add(c);
            }
        }
        for (Card c : discarded) {
            currentPlayer.discard(c, this, context);
        }
        if (found != null) {
            currentPlayer.foresightCards.add(found);
        }
    }

    private void gather(MoveContext context, Player currentPlayer) {
        for (int cost = 3; cost <= 5; cost++) {
            Card toGain = currentPlayer.controlPlayer.gather_cardToGain(context, cost);
            if (toGain != null && Cards.isSupplyCard(toGain) && toGain.getCost(context) == cost && toGain.getDebtCost(context) == 0 && !toGain.costPotion()) {
                currentPlayer.gainNewCard(toGain, this, context);
            }
        }
    }

    private void kintsugi(MoveContext context, Player currentPlayer) {
        if (currentPlayer.hand.isEmpty()) return;
        Card toTrash = currentPlayer.controlPlayer.kintsugi_cardToTrash(context);
        if (toTrash == null || !currentPlayer.hand.contains(toTrash)) {
            toTrash = currentPlayer.hand.get(0);
        }
        int maxCost = toTrash.getCost(context) + 2;
        int maxDebt = toTrash.getDebtCost(context);
        boolean potion = toTrash.costPotion();
        currentPlayer.trashFromHand(toTrash, this, context);
        if (currentPlayer.gainedGoldThisGame) {
            Card toGain = currentPlayer.controlPlayer.kintsugi_cardToGain(context, maxCost, maxDebt, potion);
            if (toGain != null && Cards.isSupplyCard(toGain)
                    && toGain.getCost(context) <= maxCost
                    && toGain.getDebtCost(context) <= maxDebt
                    && (!toGain.costPotion() || potion)) {
                currentPlayer.gainNewCard(toGain, this, context);
            }
        }
    }

    private void practice(Game game, MoveContext context, Player currentPlayer) {
        Card toPlay = currentPlayer.controlPlayer.practice_actionToPlay(context);
        if (toPlay != null && toPlay.is(Type.Action, currentPlayer)
                && (currentPlayer.hand.contains(toPlay) || (toPlay.is(Type.Shadow, currentPlayer) && currentPlayer.deck.contains(toPlay)))) {
            toPlay.play(game, context, true, false, false);
            toPlay.play(game, context, false, true, true);
        }
    }

    private void receiveTribute(Game game, MoveContext context, Player currentPlayer) {
        if (context.totalCardsGainedThisTurn < 3) return;
        HashSet<String> gainedNames = new HashSet<String>();
        for (int i = 0; i < 3; i++) {
            ArrayList<Card> valid = new ArrayList<Card>();
            for (CardPile pile : game.placeholderPiles.values()) {
                if (pile.isSupply() && !pile.isEmpty()) {
                    Card top = pile.topCard();
                    if (top.is(Type.Action, currentPlayer)
                            && !gainedNames.contains(top.getName())
                            && context.countCardsInPlayByName(top) == 0) {
                        valid.add(top);
                    }
                }
            }
            if (valid.isEmpty()) break;
            Card chosen = currentPlayer.controlPlayer.receiveTribute_actionToGain(context, valid.toArray(new Card[0]));
            if (chosen == null || gainedNames.contains(chosen.getName()) || context.countCardsInPlayByName(chosen) > 0 || !chosen.is(Type.Action, currentPlayer)) {
                break;
            }
            gainedNames.add(chosen.getName());
            currentPlayer.gainNewCard(chosen, this, context);
        }
    }

    private void seaTrade(Game game, MoveContext context, Player currentPlayer) {
        int actionsInPlay = context.countActionCardsInPlay();
        PlayContext drawCtx = new PlayContext();
        for (int i = 0; i < actionsInPlay; i++) {
            game.drawToHand(context, this, actionsInPlay - i, drawCtx);
        }
        if (actionsInPlay > 0 && !currentPlayer.hand.isEmpty()) {
            Card[] toTrash = currentPlayer.controlPlayer.seaTrade_cardsToTrash(context, actionsInPlay);
            if (toTrash != null) {
                int trashed = 0;
                for (Card c : toTrash) {
                    if (trashed >= actionsInPlay) break;
                    if (currentPlayer.hand.contains(c)) {
                        currentPlayer.trashFromHand(c, this, context);
                        trashed++;
                    }
                }
            }
        }
    }
}
