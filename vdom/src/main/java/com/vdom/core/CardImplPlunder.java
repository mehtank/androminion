package com.vdom.core;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;

import com.vdom.api.Card;
import com.vdom.api.GameEvent;

public class CardImplPlunder extends CardImpl {
    private static final long serialVersionUID = 1L;

    public CardImplPlunder(CardImpl.Builder builder) {
        super(builder);
    }

    protected CardImplPlunder() {
    }

    @Override
    public void followInstructions(Game game, MoveContext context, Card responsible, Player currentPlayer, boolean isThronedEffect, PlayContext playContext) {
        super.followInstructions(game, context, responsible, currentPlayer, isThronedEffect, playContext);
        switch (this.getKind()) {
            // 40 Plunder Kingdom Cards
            case Abundance:
                currentPlayer.addStartTurnDurationEffect(this, -1, isThronedEffect);
                break;
            case BuriedTreasure:
                // addBuysNextTurn(1), addGoldNextTurn(3) handled by super; on-gain play handled in Game
                break;
            case CabinBoy:
                currentPlayer.addStartTurnDurationEffect(this, 1, isThronedEffect);
                break;
            case Cage:
                cage(game, context, currentPlayer, isThronedEffect);
                break;
            case Crew:
                currentPlayer.addStartTurnDurationEffect(this, 1, isThronedEffect);
                break;
            case Crucible:
                crucible(context, currentPlayer, playContext);
                break;
            case Cutthroat:
                cutthroat(game, context, currentPlayer, isThronedEffect);
                break;
            case Enlarge:
                doEnlargeRemodel(game, context, currentPlayer, this);
                currentPlayer.addStartTurnDurationEffect(this, 1, isThronedEffect);
                break;
            case Figurine:
                figurine(context, currentPlayer, playContext);
                break;
            case FirstMate:
                firstMate(game, context, currentPlayer, playContext);
                break;
            case Flagship:
                currentPlayer.addStartTurnDurationEffect(this, -1, isThronedEffect);
                break;
            case FortuneHunter:
                fortuneHunter(game, context, currentPlayer);
                break;
            case Frigate:
                currentPlayer.addStartTurnDurationEffect(this, 1, isThronedEffect);
                break;
            case Gondola:
                gondola(context, currentPlayer, isThronedEffect, playContext);
                break;
            case Grotto:
                grotto(context, currentPlayer, isThronedEffect);
                break;
            case HarborVillage:
                context.harborVillagePending++;
                break;
            case JewelledEgg:
                // +$1, +1 Buy handled by super; on-trash Loot handled in isTrashed
                break;
            case KingsCache:
                kingsCache(game, context, currentPlayer);
                break;
            case LandingParty:
                currentPlayer.addStartTurnDurationEffect(this, -1, isThronedEffect);
                break;
            case Longship:
                // +2 Actions, +2 Cards next turn handled by super
                break;
            case Mapmaker:
                mapmaker(game, context, currentPlayer);
                break;
            case Maroon:
                maroon(game, context, currentPlayer, playContext);
                break;
            case MiningRoad:
                context.miningRoadEffects++;
                break;
            case Pendant:
                pendant(context, currentPlayer, playContext);
                break;
            case Pickaxe:
                pickaxe(game, context, currentPlayer);
                break;
            case Pilgrim:
                pilgrim(context, currentPlayer);
                break;
            case Quartermaster:
                currentPlayer.addStartTurnDurationEffect(this, -1, isThronedEffect);
                break;
            case Rope:
                currentPlayer.addStartTurnDurationEffect(this, 1, isThronedEffect);
                break;
            case SackOfLoot:
                game.gainLoot(context, currentPlayer, this, false, false);
                break;
            case Search:
                currentPlayer.addStartTurnDurationEffect(this, -1, isThronedEffect);
                break;
            case SecludedShrine:
                currentPlayer.addStartTurnDurationEffect(this, -1, isThronedEffect);
                break;
            case Shaman:
                shaman(context, currentPlayer);
                break;
            case SilverMine:
                silverMine(context, currentPlayer);
                break;
            case Siren:
                siren(game, context, currentPlayer, isThronedEffect);
                break;
            case Stowaway:
                // +2 Cards next turn handled by super
                break;
            case SwampShacks:
                swampShacks(game, context, currentPlayer, playContext);
                break;
            case Taskmaster:
                if (context.gainedFiveCostThisTurn) {
                    currentPlayer.addStartTurnDurationEffect(this, 1, isThronedEffect);
                }
                break;
            case Tools:
                tools(game, context, currentPlayer);
                break;
            case Trickster:
                trickster(game, context, currentPlayer);
                break;
            case WealthyVillage:
                // +1 Card, +2 Actions handled by super; on-gain Loot handled in Game
                break;

            // 15 Plunder Loot Cards
            case Amphora:
                amphora(context, currentPlayer, isThronedEffect, playContext);
                break;
            case Doubloons:
                // +$3 handled by super; on-gain Gold handled in Game
                break;
            case EndlessChalice:
                currentPlayer.addStartTurnDurationEffect(this, -1, isThronedEffect);
                break;
            case Figurehead:
                // +$3, +2 Cards next turn handled by super
                break;
            case Hammer:
                hammer(context, currentPlayer);
                break;
            case Insignia:
                context.insigniaEffects++;
                break;
            case Jewels:
                currentPlayer.addStartTurnDurationEffect(this, 1, isThronedEffect);
                break;
            case Orb:
                orb(game, context, currentPlayer, playContext);
                break;
            case PrizeGoat:
                prizeGoat(context, currentPlayer);
                break;
            case PuzzleBox:
                puzzleBox(context, currentPlayer);
                break;
            case Sextant:
                sextant(game, context, currentPlayer);
                break;
            case Shield:
                // +$3, +1 Buy handled by super; attack defense handled in Util
                break;
            case SpellScroll:
                spellScroll(game, context, currentPlayer);
                break;
            case Staff:
                staff(game, context, currentPlayer);
                break;
            case Sword:
                sword(game, context, currentPlayer);
                break;
            default:
                break;
        }
    }

    @Override
    public void isTrashed(MoveContext context) {
        super.isTrashed(context);
        if (this.getKind() == Cards.Kind.JewelledEgg) {
            context.game.gainLoot(context, context.getPlayer(), this, false, false);
        }
    }

    @Override
    public void isBuying(MoveContext context) {
        super.isBuying(context);
        Player currentPlayer = context.getPlayer();
        Game game = context.game;
        switch (this.getKind()) {
            case Avoid:
                context.buys += 1;
                context.avoidEffects++;
                break;
            case Bury:
                context.buys += 1;
                if (!currentPlayer.discard.isEmpty()) {
                    Card chosen = currentPlayer.controlPlayer.bury_cardToBottomdeck(context, currentPlayer.discard.toArray());
                    if (chosen != null && currentPlayer.discard.remove(chosen)) {
                        currentPlayer.deck.add(chosen);
                    }
                }
                break;
            case Deliver:
                context.buys += 1;
                context.deliverEffects++;
                break;
            case Foray:
                foray(game, context, currentPlayer);
                break;
            case Invasion:
                invasion(game, context, currentPlayer);
                break;
            case Journey:
                context.journeyBought = true;
                break;
            case Launch:
                context.launchBought = true;
                context.returnToActionPhase = true;
                game.drawToHand(context, this, 1, new PlayContext());
                context.addActions(1, this);
                context.buys += 1;
                break;
            case Looting:
                game.gainLoot(context, currentPlayer, this, false, false);
                break;
            case Maelstrom:
                maelstrom(game, context, currentPlayer);
                break;
            case Mirror:
                context.buys += 1;
                context.mirrorEffects++;
                break;
            case Peril:
                peril(game, context, currentPlayer);
                break;
            case Prepare:
                prepare(context, currentPlayer);
                break;
            case Prosper:
                prosper(game, context, currentPlayer);
                break;
            case Rush:
                context.buys += 1;
                context.rushEffects++;
                break;
            case Scrounge:
                scrounge(game, context, currentPlayer);
                break;
            default:
                break;
        }
    }

    // ---- Kingdom Card Implementations ----

    private void cage(Game game, MoveContext context, Player currentPlayer, boolean isThronedEffect) {
        ArrayList<Card> setAside = new ArrayList<Card>();
        if (!currentPlayer.hand.isEmpty()) {
            Card[] chosen = currentPlayer.controlPlayer.cage_cardsToSetAside(context);
            if (chosen != null) {
                for (Card c : chosen) {
                    if (setAside.size() >= 4) break;
                    int idx = currentPlayer.hand.indexOf(c);
                    if (idx >= 0) {
                        setAside.add(currentPlayer.hand.remove(idx));
                    }
                }
            }
        }
        currentPlayer.cage.add(setAside);
        currentPlayer.addStartTurnDurationEffect(this, -1, isThronedEffect);
    }

    private void crucible(MoveContext context, Player currentPlayer, PlayContext playContext) {
        if (currentPlayer.hand.isEmpty()) return;
        Card toTrash = currentPlayer.controlPlayer.crucible_cardToTrash(context);
        if (toTrash == null || !currentPlayer.hand.contains(toTrash)) {
            toTrash = currentPlayer.hand.get(0);
        }
        int coinCost = toTrash.getCost(context);
        currentPlayer.trashFromHand(toTrash, this, context);
        context.addCoins(coinCost, this, playContext);
    }

    private void cutthroat(Game game, MoveContext context, Player currentPlayer, boolean isThronedEffect) {
        for (Player target : game.getPlayersInTurnOrder()) {
            if (target != currentPlayer && !Util.isDefendedFromAttack(game, target, this)) {
                target.attacked(this, context);
                MoveContext targetCtx = new MoveContext(game, target);
                targetCtx.attackedPlayer = target;
                int numToDiscard = target.hand.size() - 3;
                if (numToDiscard > 0) {
                    Card[] chosen = target.controlPlayer.cutthroat_attack_cardsToDiscard(targetCtx, numToDiscard);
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

    public static void doEnlargeRemodel(Game game, MoveContext context, Player currentPlayer, Card responsible) {
        if (currentPlayer.hand.isEmpty()) return;
        Card toTrash = currentPlayer.controlPlayer.enlarge_cardToTrash(context);
        if (toTrash == null || !currentPlayer.hand.contains(toTrash)) {
            toTrash = currentPlayer.hand.get(0);
        }
        int maxCost = toTrash.getCost(context) + 2;
        int maxDebt = toTrash.getDebtCost(context);
        boolean potion = toTrash.costPotion();
        currentPlayer.trashFromHand(toTrash, responsible, context);
        Card toGain = currentPlayer.controlPlayer.enlarge_cardToGain(context, maxCost, maxDebt, potion);
        if (toGain != null && Cards.isSupplyCard(toGain)
                && toGain.getCost(context) <= maxCost
                && toGain.getDebtCost(context) <= maxDebt
                && (!toGain.costPotion() || potion)) {
            currentPlayer.gainNewCard(toGain, responsible, context);
        }
    }

    private void figurine(MoveContext context, Player currentPlayer, PlayContext playContext) {
        boolean hasAction = false;
        for (Card c : currentPlayer.hand) {
            if (c.is(Type.Action, currentPlayer)) {
                hasAction = true;
                break;
            }
        }
        if (!hasAction) return;
        Card toDiscard = currentPlayer.controlPlayer.figurine_cardToDiscard(context);
        if (toDiscard != null && toDiscard.is(Type.Action, currentPlayer) && currentPlayer.hand.contains(toDiscard)) {
            currentPlayer.hand.remove(toDiscard);
            currentPlayer.discard(toDiscard, this, context);
            context.buys += 1;
            context.addCoins(1, this, playContext);
        }
    }

    private void firstMate(Game game, MoveContext context, Player currentPlayer, PlayContext playContext) {
        Card chosen = currentPlayer.controlPlayer.firstMate_cardToPlay(context);
        if (chosen != null && chosen.is(Type.Action, currentPlayer)) {
            String targetName = chosen.getName();
            ArrayList<Card> copies = new ArrayList<Card>();
            for (Card c : currentPlayer.hand) {
                if (c.getName().equals(targetName)) {
                    copies.add(c);
                }
            }
            if (copies.isEmpty() && chosen.is(Type.Shadow, currentPlayer)) {
                for (Card c : currentPlayer.deck) {
                    if (c.getName().equals(targetName)) {
                        copies.add(c);
                    }
                }
            }
            for (Card c : copies) {
                if (currentPlayer.hand.contains(c) || (c.is(Type.Shadow, currentPlayer) && currentPlayer.deck.contains(c))) {
                    c.play(game, context, true);
                }
            }
        }
        while (currentPlayer.hand.size() < 6) {
            if (!game.drawToHand(context, this, 6 - currentPlayer.hand.size(), playContext)) break;
        }
    }

    private void fortuneHunter(Game game, MoveContext context, Player currentPlayer) {
        ArrayList<Card> top = new ArrayList<Card>();
        for (int i = 0; i < 3; i++) {
            Card c = game.draw(context, this, 3 - i);
            if (c != null) top.add(c);
        }
        if (top.isEmpty()) return;
        ArrayList<Card> treasures = new ArrayList<Card>();
        for (Card c : top) {
            if (c.is(Type.Treasure, currentPlayer, context)) {
                treasures.add(c);
            }
        }
        if (!treasures.isEmpty()) {
            Card toPlay = currentPlayer.controlPlayer.fortuneHunter_cardToPlay(context, treasures.toArray(new Card[0]));
            if (toPlay != null && top.remove(toPlay)) {
                toPlay.play(game, context, false, false, false);
            }
        }
        if (top.size() == 1) {
            currentPlayer.putOnTopOfDeck(top.get(0), context, false);
        } else if (top.size() > 1) {
            Card[] ordered = currentPlayer.controlPlayer.topOfDeck_orderCards(context, top.toArray(new Card[0]));
            for (int i = ordered.length - 1; i >= 0; i--) {
                currentPlayer.putOnTopOfDeck(ordered[i], context, false);
            }
        }
    }

    private void gondola(MoveContext context, Player currentPlayer, boolean isThronedEffect, PlayContext playContext) {
        Player.GondolaOption chosen = currentPlayer.controlPlayer.gondola_chooseOption(context, Player.GondolaOption.values());
        if (chosen == Player.GondolaOption.NextTurn) {
            currentPlayer.addStartTurnDurationEffect(this, 1, isThronedEffect);
        } else {
            context.addCoins(2, this, playContext);
        }
    }

    private void grotto(MoveContext context, Player currentPlayer, boolean isThronedEffect) {
        ArrayList<Card> setAside = new ArrayList<Card>();
        if (!currentPlayer.hand.isEmpty()) {
            Card[] chosen = currentPlayer.controlPlayer.grotto_cardsToSetAside(context);
            if (chosen != null) {
                for (Card c : chosen) {
                    if (setAside.size() >= 4) break;
                    int idx = currentPlayer.hand.indexOf(c);
                    if (idx >= 0) {
                        setAside.add(currentPlayer.hand.remove(idx));
                    }
                }
            }
        }
        if (!setAside.isEmpty()) {
            currentPlayer.grotto.add(setAside);
            currentPlayer.addStartTurnDurationEffect(this, 1, isThronedEffect);
        }
    }

    private void kingsCache(Game game, MoveContext context, Player currentPlayer) {
        Card toPlay = currentPlayer.controlPlayer.kingsCache_cardToPlay(context);
        if (toPlay != null && toPlay.is(Type.Treasure, currentPlayer, context) && currentPlayer.hand.contains(toPlay)) {
            toPlay.play(game, context, true, false, false);
            toPlay.play(game, context, false, true, true);
            toPlay.play(game, context, false, true, true);
        }
    }

    private void mapmaker(Game game, MoveContext context, Player currentPlayer) {
        ArrayList<Card> top = new ArrayList<Card>();
        for (int i = 0; i < 4; i++) {
            Card c = game.draw(context, this, 4 - i);
            if (c != null) top.add(c);
        }
        if (top.isEmpty()) return;
        if (top.size() <= 2) {
            for (Card c : top) currentPlayer.hand.add(c);
            return;
        }
        Card[] keep = currentPlayer.controlPlayer.mapmaker_cardsToKeep(context, top.toArray(new Card[0]));
        ArrayList<Card> kept = new ArrayList<Card>();
        if (keep != null) {
            for (Card c : keep) {
                if (kept.size() >= 2) break;
                if (top.remove(c)) kept.add(c);
            }
        }
        while (kept.size() < 2 && !top.isEmpty()) {
            kept.add(top.remove(0));
        }
        for (Card c : kept) currentPlayer.hand.add(c);
        for (Card c : top) currentPlayer.discard(c, this, context);
    }

    private void maroon(Game game, MoveContext context, Player currentPlayer, PlayContext playContext) {
        if (currentPlayer.hand.isEmpty()) return;
        Card toTrash = currentPlayer.controlPlayer.maroon_cardToTrash(context);
        if (toTrash == null || !currentPlayer.hand.contains(toTrash)) {
            toTrash = currentPlayer.hand.get(0);
        }
        int numTypes = toTrash.getNumberOfTypes(currentPlayer);
        currentPlayer.trashFromHand(toTrash, this, context);
        int toDraw = numTypes * 2;
        for (int i = 0; i < toDraw; i++) {
            game.drawToHand(context, this, toDraw - i, playContext);
        }
    }

    private void pendant(MoveContext context, Player currentPlayer, PlayContext playContext) {
        HashSet<String> names = new HashSet<String>();
        for (Card c : currentPlayer.playedCards) {
            if (c.is(Type.Treasure, currentPlayer, context)) {
                names.add(c.getName());
            }
        }
        context.addCoins(names.size(), this, playContext);
    }

    private void pickaxe(Game game, MoveContext context, Player currentPlayer) {
        if (currentPlayer.hand.isEmpty()) return;
        Card toTrash = currentPlayer.controlPlayer.pickaxe_cardToTrash(context);
        if (toTrash == null || !currentPlayer.hand.contains(toTrash)) {
            toTrash = currentPlayer.hand.get(0);
        }
        int cost = toTrash.getCost(context);
        currentPlayer.trashFromHand(toTrash, this, context);
        if (cost >= 3) {
            game.gainLoot(context, currentPlayer, this, true, false);
        }
    }

    private void pilgrim(MoveContext context, Player currentPlayer) {
        if (currentPlayer.hand.isEmpty()) return;
        Card toTop = currentPlayer.controlPlayer.pilgrim_cardToPutOnDeck(context);
        if (toTop == null || !currentPlayer.hand.contains(toTop)) {
            toTop = currentPlayer.hand.get(0);
        }
        currentPlayer.hand.remove(toTop);
        currentPlayer.putOnTopOfDeck(toTop, context, true);
    }

    private void shaman(MoveContext context, Player currentPlayer) {
        if (currentPlayer.hand.isEmpty()) return;
        Card toTrash = currentPlayer.controlPlayer.shaman_cardToTrash(context);
        if (toTrash != null && currentPlayer.hand.contains(toTrash)) {
            currentPlayer.trashFromHand(toTrash, this, context);
        }
    }

    private void silverMine(MoveContext context, Player currentPlayer) {
        int myCost = this.getCost(context);
        int myDebt = this.getDebtCost(context);
        boolean myPotion = this.costPotion();
        Card toGain = currentPlayer.controlPlayer.silverMine_cardToGain(context, myCost - 1, myDebt, myPotion);
        if (toGain != null && toGain.is(Type.Treasure, currentPlayer, context) && Cards.isSupplyCard(toGain)
                && toGain.getCost(context) < myCost
                && toGain.getDebtCost(context) <= myDebt
                && (!toGain.costPotion() || myPotion)) {
            Card gained = currentPlayer.gainNewCard(toGain, this, context);
            if (gained != null && currentPlayer.discard.remove(gained)) {
                currentPlayer.hand.add(gained);
            }
        }
    }

    private void siren(Game game, MoveContext context, Player currentPlayer, boolean isThronedEffect) {
        for (Player target : game.getPlayersInTurnOrder()) {
            if (target != currentPlayer && !Util.isDefendedFromAttack(game, target, this)) {
                target.attacked(this, context);
                MoveContext targetCtx = new MoveContext(game, target);
                targetCtx.attackedPlayer = target;
                target.gainNewCard(Cards.curse, this, targetCtx);
            }
        }
        currentPlayer.addStartTurnDurationEffect(this, 1, isThronedEffect);
    }

    private void swampShacks(Game game, MoveContext context, Player currentPlayer, PlayContext playContext) {
        int count = currentPlayer.playedCards.size() / 3;
        for (int i = 0; i < count; i++) {
            game.drawToHand(context, this, count - i, playContext);
        }
    }

    private void tools(Game game, MoveContext context, Player currentPlayer) {
        ArrayList<Card> candidates = new ArrayList<Card>();
        HashSet<String> seen = new HashSet<String>();
        for (Player p : game.getPlayersInTurnOrder()) {
            for (Card c : p.playedCards) {
                if (!seen.contains(c.getName()) && Cards.isSupplyCard(c) && !game.isPileEmpty(c)) {
                    seen.add(c.getName());
                    candidates.add(c.getTemplateCard());
                }
            }
        }
        if (candidates.isEmpty()) return;
        Card chosen = currentPlayer.controlPlayer.tools_cardToGain(context, candidates.toArray(new Card[0]));
        if (chosen == null || !seen.contains(chosen.getName())) {
            chosen = candidates.get(0);
        }
        currentPlayer.gainNewCard(chosen, this, context);
    }

    private void trickster(Game game, MoveContext context, Player currentPlayer) {
        for (Player target : game.getPlayersInTurnOrder()) {
            if (target != currentPlayer && !Util.isDefendedFromAttack(game, target, this)) {
                target.attacked(this, context);
                MoveContext targetCtx = new MoveContext(game, target);
                targetCtx.attackedPlayer = target;
                target.gainNewCard(Cards.curse, this, targetCtx);
            }
        }
        context.tricksterEffects++;
    }

    // ---- Loot Card Implementations ----

    private void amphora(MoveContext context, Player currentPlayer, boolean isThronedEffect, PlayContext playContext) {
        boolean elder = context.elderEffect;
        context.elderEffect = false;
        if (elder) {
            context.buys += 1;
            context.addCoins(3, this, playContext);
            currentPlayer.addStartTurnDurationEffect(this, 1, isThronedEffect);
            return;
        }
        Player.AmphoraOption chosen = currentPlayer.controlPlayer.amphora_chooseOption(context, Player.AmphoraOption.values());
        if (chosen == Player.AmphoraOption.NextTurn) {
            currentPlayer.addStartTurnDurationEffect(this, 1, isThronedEffect);
        } else {
            context.buys += 1;
            context.addCoins(3, this, playContext);
        }
    }

    private void hammer(MoveContext context, Player currentPlayer) {
        Card toGain = currentPlayer.controlPlayer.hammer_cardToGain(context);
        if (toGain != null && Cards.isSupplyCard(toGain) && toGain.getCost(context) <= 4 && toGain.getDebtCost(context) == 0 && !toGain.costPotion()) {
            currentPlayer.gainNewCard(toGain, this, context);
        }
    }

    private void orb(Game game, MoveContext context, Player currentPlayer, PlayContext playContext) {
        boolean elder = context.elderEffect;
        context.elderEffect = false;
        ArrayList<Card> playable = new ArrayList<Card>();
        for (Card c : currentPlayer.discard) {
            if (c.is(Type.Action, currentPlayer) || c.is(Type.Treasure, currentPlayer, context)) {
                playable.add(c);
            }
        }
        Player.OrbOption chosen = playable.isEmpty()
                ? Player.OrbOption.BuyAndGold
                : currentPlayer.controlPlayer.orb_chooseOption(context, Player.OrbOption.values());
        if (elder || chosen == Player.OrbOption.PlayFromDiscard) {
            if (!playable.isEmpty()) {
                Card toPlay = currentPlayer.controlPlayer.orb_cardToPlay(context, playable.toArray(new Card[0]));
                if (toPlay != null && currentPlayer.discard.remove(toPlay)) {
                    toPlay.play(game, context, false, false, false);
                }
            }
        }
        if (elder || chosen == Player.OrbOption.BuyAndGold) {
            context.buys += 1;
            context.addCoins(3, this, playContext);
        }
    }

    private void prizeGoat(MoveContext context, Player currentPlayer) {
        if (currentPlayer.hand.isEmpty()) return;
        Card toTrash = currentPlayer.controlPlayer.prizeGoat_cardToTrash(context);
        if (toTrash != null && currentPlayer.hand.contains(toTrash)) {
            currentPlayer.trashFromHand(toTrash, this, context);
        }
    }

    private void puzzleBox(MoveContext context, Player currentPlayer) {
        if (currentPlayer.hand.isEmpty()) return;
        Card toSetAside = currentPlayer.controlPlayer.puzzleBox_cardToSetAside(context);
        if (toSetAside != null && currentPlayer.hand.contains(toSetAside)) {
            currentPlayer.hand.remove(toSetAside);
            currentPlayer.puzzleBox.add(toSetAside);
        }
    }

    private void sextant(Game game, MoveContext context, Player currentPlayer) {
        ArrayList<Card> top = new ArrayList<Card>();
        for (int i = 0; i < 5; i++) {
            Card c = game.draw(context, this, 5 - i);
            if (c != null) top.add(c);
        }
        if (top.isEmpty()) return;
        Card[] toDiscard = currentPlayer.controlPlayer.sextant_cardsToDiscard(context, top.toArray(new Card[0]));
        if (toDiscard != null) {
            for (Card dc : toDiscard) {
                if (top.remove(dc)) {
                    currentPlayer.discard(dc, this, context);
                }
            }
        }
        if (top.size() == 1) {
            currentPlayer.putOnTopOfDeck(top.get(0), context, false);
        } else if (top.size() > 1) {
            Card[] ordered = currentPlayer.controlPlayer.topOfDeck_orderCards(context, top.toArray(new Card[0]));
            for (int i = ordered.length - 1; i >= 0; i--) {
                currentPlayer.putOnTopOfDeck(ordered[i], context, false);
            }
        }
    }

    private void spellScroll(Game game, MoveContext context, Player currentPlayer) {
        int myCost = this.getCost(context);
        int myDebt = this.getDebtCost(context);
        boolean myPotion = this.costPotion();
        if (currentPlayer.isInPlay(this)) {
            currentPlayer.trashFromPlay(this, this, context);
            Card toGain = currentPlayer.controlPlayer.spellScroll_cardToGain(context, myCost - 1, myDebt, myPotion);
            if (toGain != null && Cards.isSupplyCard(toGain)
                    && toGain.getCost(context) < myCost
                    && toGain.getDebtCost(context) <= myDebt
                    && (!toGain.costPotion() || myPotion)) {
                Card gained = currentPlayer.gainNewCard(toGain, this, context);
                if (gained != null && (gained.is(Type.Action, currentPlayer) || gained.is(Type.Treasure, currentPlayer, context))) {
                    if (currentPlayer.controlPlayer.spellScroll_shouldPlay(context, gained)) {
                        if (currentPlayer.discard.remove(gained) || currentPlayer.hand.remove(gained) || currentPlayer.deck.remove(gained)) {
                            gained.play(game, context, false, false, false);
                        }
                    }
                }
            }
        }
    }

    private void staff(Game game, MoveContext context, Player currentPlayer) {
        Card toPlay = currentPlayer.controlPlayer.staff_actionToPlay(context);
        if (toPlay != null && toPlay.is(Type.Action, currentPlayer)
                && (currentPlayer.hand.contains(toPlay) || (toPlay.is(Type.Shadow, currentPlayer) && currentPlayer.deck.contains(toPlay)))) {
            toPlay.play(game, context, true);
        }
    }

    private void sword(Game game, MoveContext context, Player currentPlayer) {
        for (Player target : game.getPlayersInTurnOrder()) {
            if (target != currentPlayer && !Util.isDefendedFromAttack(game, target, this)) {
                target.attacked(this, context);
                MoveContext targetCtx = new MoveContext(game, target);
                targetCtx.attackedPlayer = target;
                int numToDiscard = target.hand.size() - 4;
                if (numToDiscard > 0) {
                    Card[] chosen = target.controlPlayer.sword_attack_cardsToDiscard(targetCtx, numToDiscard);
                    if (chosen != null) {
                        for (Card c : chosen) {
                            if (target.hand.size() <= 4) break;
                            if (target.hand.contains(c)) {
                                target.hand.remove(c);
                                target.discard(c, this, targetCtx);
                            }
                        }
                    }
                    while (target.hand.size() > 4) {
                        target.discard(target.hand.remove(0), this, targetCtx);
                    }
                }
            }
        }
    }

    // ---- Plunder Event Implementations ----

    private void foray(Game game, MoveContext context, Player currentPlayer) {
        HashSet<String> names = new HashSet<String>();
        int discarded = 0;
        if (currentPlayer.hand.size() <= 3) {
            while (!currentPlayer.hand.isEmpty()) {
                Card c = currentPlayer.hand.remove(0);
                names.add(c.getName());
                currentPlayer.discard(c, this, context);
                discarded++;
            }
        } else {
            Card[] chosen = currentPlayer.controlPlayer.foray_cardsToDiscard(context);
            if (chosen != null) {
                for (Card c : chosen) {
                    if (discarded >= 3) break;
                    if (currentPlayer.hand.contains(c)) {
                        currentPlayer.hand.remove(c);
                        names.add(c.getName());
                        currentPlayer.discard(c, this, context);
                        discarded++;
                    }
                }
            }
            while (discarded < 3 && !currentPlayer.hand.isEmpty()) {
                Card c = currentPlayer.hand.remove(0);
                names.add(c.getName());
                currentPlayer.discard(c, this, context);
                discarded++;
            }
        }
        if (names.size() >= 3) {
            game.gainLoot(context, currentPlayer, this, false, false);
        }
    }

    private void invasion(Game game, MoveContext context, Player currentPlayer) {
        Card atk = currentPlayer.controlPlayer.invasion_attackToPlay(context);
        if (atk != null && atk.is(Type.Attack, currentPlayer)
                && (currentPlayer.hand.contains(atk) || (atk.is(Type.Shadow, currentPlayer) && currentPlayer.deck.contains(atk)))) {
            atk.play(game, context, true);
        }
        currentPlayer.gainNewCard(Cards.duchy, this, context);
        Card act = currentPlayer.controlPlayer.invasion_actionToGain(context);
        if (act != null && act.is(Type.Action, currentPlayer) && Cards.isSupplyCard(act)) {
            Card gained = currentPlayer.gainNewCard(act, this, context);
            if (gained != null && currentPlayer.discard.remove(gained)) {
                currentPlayer.putOnTopOfDeck(gained, context, true);
            }
        }
        game.gainLoot(context, currentPlayer, this, false, true);
    }

    private void maelstrom(Game game, MoveContext context, Player currentPlayer) {
        int trashed = 0;
        if (currentPlayer.hand.size() <= 3) {
            while (!currentPlayer.hand.isEmpty()) {
                currentPlayer.trashFromHand(currentPlayer.hand.get(0), this, context);
                trashed++;
            }
        } else {
            Card[] chosen = currentPlayer.controlPlayer.maelstrom_cardsToTrash(context);
            if (chosen != null) {
                for (Card c : chosen) {
                    if (trashed >= 3) break;
                    if (currentPlayer.hand.contains(c)) {
                        currentPlayer.trashFromHand(c, this, context);
                        trashed++;
                    }
                }
            }
            while (trashed < 3 && !currentPlayer.hand.isEmpty()) {
                currentPlayer.trashFromHand(currentPlayer.hand.get(0), this, context);
                trashed++;
            }
        }
        for (Player other : game.getPlayersInTurnOrder()) {
            if (other != currentPlayer && other.hand.size() >= 5) {
                MoveContext oCtx = new MoveContext(game, other);
                Card oTrash = other.controlPlayer.maelstrom_otherPlayerCardToTrash(oCtx);
                if (oTrash == null || !other.hand.contains(oTrash)) {
                    oTrash = other.hand.get(0);
                }
                other.trashFromHand(oTrash, this, oCtx);
            }
        }
    }

    private void peril(Game game, MoveContext context, Player currentPlayer) {
        Card act = currentPlayer.controlPlayer.peril_actionToTrash(context);
        if (act != null && act.is(Type.Action, currentPlayer) && currentPlayer.hand.contains(act)) {
            currentPlayer.trashFromHand(act, this, context);
            game.gainLoot(context, currentPlayer, this, false, false);
        }
    }

    private void prepare(MoveContext context, Player currentPlayer) {
        ArrayList<Card> setAside = new ArrayList<Card>();
        while (!currentPlayer.hand.isEmpty()) {
            setAside.add(currentPlayer.hand.remove(0));
        }
        if (!setAside.isEmpty()) {
            currentPlayer.prepareCards.add(setAside);
        }
    }

    private void prosper(Game game, MoveContext context, Player currentPlayer) {
        game.gainLoot(context, currentPlayer, this, false, false);
        HashSet<String> gainedNames = new HashSet<String>();
        while (true) {
            ArrayList<Card> remaining = new ArrayList<Card>();
            for (CardPile pile : game.placeholderPiles.values()) {
                if (pile.isSupply() && !pile.isEmpty()) {
                    Card top = pile.topCard();
                    if (top.is(Type.Treasure, currentPlayer, context) && !gainedNames.contains(top.getName())) {
                        remaining.add(top);
                    }
                }
            }
            if (remaining.isEmpty()) break;
            Card chosen = currentPlayer.controlPlayer.prosper_treasureToGain(context, remaining.toArray(new Card[0]));
            if (chosen == null || gainedNames.contains(chosen.getName()) || !chosen.is(Type.Treasure, currentPlayer, context) || !Cards.isSupplyCard(chosen)) {
                break;
            }
            gainedNames.add(chosen.getName());
            currentPlayer.gainNewCard(chosen, this, context);
        }
    }

    private void scrounge(Game game, MoveContext context, Player currentPlayer) {
        Player.ScroungeOption chosen = currentPlayer.controlPlayer.scrounge_chooseOption(context, Player.ScroungeOption.values());
        if (chosen == Player.ScroungeOption.GainEstate) {
            int estIdx = -1;
            for (int i = 0; i < game.trashPile.size(); i++) {
                if (game.trashPile.get(i).equals(Cards.estate)) {
                    estIdx = i;
                    break;
                }
            }
            if (estIdx >= 0) {
                Card est = game.trashPile.remove(estIdx);
                currentPlayer.gainCardAlreadyInPlay(est, this, context);
                Card toGain = currentPlayer.controlPlayer.scrounge_cardToGain(context);
                if (toGain != null && Cards.isSupplyCard(toGain) && toGain.getCost(context) <= 5 && toGain.getDebtCost(context) == 0 && !toGain.costPotion()) {
                    currentPlayer.gainNewCard(toGain, this, context);
                }
            }
        } else {
            if (!currentPlayer.hand.isEmpty()) {
                Card toTrash = currentPlayer.controlPlayer.scrounge_cardToTrash(context);
                if (toTrash == null || !currentPlayer.hand.contains(toTrash)) {
                    toTrash = currentPlayer.hand.get(0);
                }
                currentPlayer.trashFromHand(toTrash, this, context);
            }
        }
    }
}
