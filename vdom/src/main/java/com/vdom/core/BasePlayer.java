package com.vdom.core;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;

import com.vdom.api.Card;
import com.vdom.api.CardCostComparator;
import com.vdom.api.CardValueComparator;
import com.vdom.api.GameEvent;
import com.vdom.api.GameEventListener;
import com.vdom.core.MoveContext.TurnPhase;

public abstract class BasePlayer extends Player implements GameEventListener {
    //trash in this order!
    protected static final Card[] EARLY_TRASH_CARDS = new Card[] { Cards.curse, Cards.rats, Cards.overgrownEstate, Cards.ruinedVillage, Cards.ruinedMarket, Cards.hovel, Cards.survivors, Cards.ruinedLibrary, Cards.abandonedMine, Cards.virtualRuins, Cards.estate, Cards.cursedGold, Cards.pasture, Cards.pouch, Cards.magicLamp };
    protected static final Card[] LATE_TRASH_CARDS = new Card[] { Cards.curse, Cards.rats, Cards.overgrownEstate, Cards.ruinedVillage, Cards.ruinedMarket, Cards.survivors, Cards.ruinedLibrary, Cards.abandonedMine, Cards.virtualRuins, Cards.estate, Cards.copper, Cards.masterpiece, Cards.cursedGold, Cards.pasture, Cards.pouch, Cards.magicLamp };
    protected static final Card[] EASY_WHEN_TRASH_CARDS = new Card[] { Cards.cultist, Cards.rats, Cards.catacombs, Cards.fortress, Cards.huntingGrounds, Cards.sirVander, Cards.overgrownEstate};
    protected static final Card[] CATAPULT_AMMO_CARDS = new Card[] { Cards.rocks, Cards.cursedGold, Cards.masterpiece, Cards.illGottenGains, Cards.silver, Cards.loan, Cards.rats, Cards.fortress, Cards.curse, Cards.estate, Cards.copper, Cards.overgrownEstate, Cards.ruinedVillage, Cards.ruinedMarket, Cards.hovel, Cards.survivors, Cards.ruinedLibrary, Cards.abandonedMine, Cards.virtualRuins};
    protected static final Card[] TREASURE_TRASH_CARDS = getTreasureCards(EARLY_TRASH_CARDS);
    
    protected Random rand = new Random(System.currentTimeMillis());
    protected static final int COST_MAX = 14;
    protected int actionCardCount = 0;
    protected int throneRoomAndKingsCourtCount = 0;
    protected int potionCount = 0;
    protected int midGame;
    
    protected HashSet<Card> reactedSet = new HashSet<Card>();

    @Override
    public void newGame(MoveContext context) {
        // When multiple games are played in one session, the same Player object
        // is used, so reset any fields in this method.
        turnCount = 0;
        throneRoomAndKingsCourtCount = 0;
        potionCount = 0;
        actionCardCount = 0;
        // All GameListeners are removed after every game, so we have to add ourselves back. Not very
        // Java-like, but does prevent a player from keeping around listeners that should be gone.
        context.addGameListener(this);
        
        midGame = 12;
    }

    private static Card[] getTreasureCards(Card[] cards) {
		ArrayList<Card> result = new ArrayList<Card>();
		for (Card c : cards) {
			if (c.is(Type.Treasure)) {
				result.add(c);
			}
		}
		return result.toArray(new Card[result.size()]);
	}

	public void gameEvent(GameEvent event) {
        // There are quite a few event types, found in the GameEvent.Type enum, that
        // are broadcast.
        if (event.getType() == GameEvent.EventType.PlayingCard) {
            reactedSet.clear();
        }
        if(event.getPlayer() == this && (event.getType() == GameEvent.EventType.CardObtained)) {
            if(event.getCard().is(Type.Action, event.getPlayer())) {
                actionCardCount++;
            }
            
            if(   event.getCard().equals(Cards.throneRoom)
               || event.getCard().equals(Cards.disciple)
               || event.getCard().equals(Cards.kingsCourt)
               || event.getCard().equals(Cards.crown)) {
                throneRoomAndKingsCourtCount++;
            }
            if(event.getCard().equals(Cards.potion)) {
                potionCount++;
            }
        }
    }

    public Card[] actionCardsToPlayInOrder(MoveContext context) {
        // Should never be called
        return null;
    }

    @Override
    public abstract Card doAction(MoveContext context);
    
    @Override
    public abstract Card doBuy(MoveContext context);
    
    @Override
    public Card nightCardToPlay(MoveContext context) {
    	for (Card c : context.getPlayer().getHand()) {
    		if (c.is(Type.Night, context.getPlayer())) {
    			return c;
    		}
    	}
    	return null;
    }
    
    @Override
    public Card[] nightCardsToPlayInOrder(MoveContext context) {
    	// Should never be called
    	return null;
    }
    
	@Override
	public Card getAttackReaction(MoveContext context, Card responsible, boolean defended, Card lastCard) {
		Card[] reactionCards = getAttackReactionCards(defended);
		for (Card c : reactionCards) 
		{
			if (!reactedSet.contains(c)) 
			{
				reactedSet.add(c);
				return c;
			} 
		}
		return null;
	}

    // ////////////////////////
    // Helper Methods
    // ////////////////////////

    //taken from MoveContext.getCoinForStatus()
    protected int getCoinEstimate(MoveContext context) {
       int coin = 0;
       int treasurecards = 0;
       int foolsgoldcount = 0;
       int bankcount = 0;
       int venturecount = 0;
       for (Card card : context.player.getHand()) {
           if (card.is(Type.Treasure, context.player, context)) {
               coin += card.getAddGold();
               if (card.getKind() != Cards.Kind.Spoils) {
                   treasurecards++;
               }
           if (card.getKind() == Cards.Kind.FoolsGold) {
                   foolsgoldcount++;
                   if (foolsgoldcount > 1) {
                       coin += 3;
                   }
               }
               if (card.getKind() == Cards.Kind.PhilosophersStone) {
                   coin += (context.player.getDeckSize() + context.player.getDiscardSize()) / 5;
               }
               if (card.getKind() == Cards.Kind.Bank) {
                   bankcount++;
               }
               if (card.getKind() == Cards.Kind.Venture) {
                   venturecount++;
                   coin += 1; //estimate: could draw potion or hornOfPlenty but also platinum
                              //Patrick estimates in getCurrencyTotal(list) coin += 1
               }
           }
       }
       coin += bankcount * (treasurecards + venturecount) - (bankcount*bankcount + bankcount) / 2;
       coin += context.player.getGuildsCoinTokenCount();
       if(context.player.getMinusOneCoinToken() && coin > 0)
    	   coin--;
       coin += context.getCoins();
       
       //TODO: estimate coin to get from actions in hand
       
       return coin;
    }
    
    protected Card bestCardInPlay(MoveContext context, int maxCost, boolean mustPick) {
        return bestCardInPlay(context, maxCost, false, false, mustPick);
    }
        
    protected Card bestCardInPlay(MoveContext context, int maxCost, boolean exactCost, boolean mustPick) {
        return bestCardInPlay(context, maxCost, exactCost, false, mustPick);
    }
    
    protected Card bestCardInPlay(MoveContext context, int maxCost, boolean exactCost, int maxDebtCost, boolean mustPick) {
        return bestCardInPlay(context, maxCost, exactCost, maxDebtCost, false, mustPick);
    }

    protected Card bestCardInPlay(MoveContext context, int maxCost, boolean exactCost, boolean potion, boolean mustPick) {
        return bestCardInPlay(context, maxCost, exactCost, potion, false, true, mustPick);
    }
    
    protected Card bestCardInPlay(MoveContext context, int maxCost, boolean exactCost, int maxDebtCost, boolean potion, boolean mustPick) {
        return bestCardInPlay(context, maxCost, exactCost, maxDebtCost, potion, false, true, mustPick);
    }
    
    protected Card bestCardInPlay(MoveContext context, int maxCost, boolean exactCost, boolean potion, boolean actionOnly, boolean victoryCardAllowed, boolean mustPick) {
        return bestCardInPlay(context, maxCost, exactCost, Integer.MAX_VALUE, potion, actionOnly, victoryCardAllowed, false, mustPick, null);
    }
    
    protected Card bestCardInPlay(MoveContext context, int maxCost, boolean exactCost, int maxDebtCost, boolean potion, boolean actionOnly, boolean victoryCardAllowed, boolean mustPick) {
        return bestCardInPlay(context, maxCost, exactCost, maxDebtCost, potion, actionOnly, victoryCardAllowed, false, mustPick, null);
    }
    
    protected Card bestCardInPlay(MoveContext context, int maxCost, boolean exactCost, int maxDebtCost, boolean potion, boolean actionOnly, boolean victoryCardAllowed, boolean mustCostLessThanMax, boolean mustPick, Card except) {
    	return bestCardInPlay(context, maxCost, exactCost, maxDebtCost, potion, actionOnly, victoryCardAllowed, mustCostLessThanMax, mustPick, except, GetCardsInGameOptions.TopOfPiles);
    }
    
    protected Card bestCardInPlay(final MoveContext context, int maxCost, boolean exactCost, int maxDebtCost, boolean potion, boolean actionOnly, boolean victoryCardAllowed, boolean mustCostLessThanMax, boolean mustPick, Card except, GetCardsInGameOptions cardsInGameType) {
    	return bestCardInPlay(context, maxCost, exactCost, maxDebtCost, potion, actionOnly, victoryCardAllowed, mustCostLessThanMax, mustPick, except, cardsInGameType, true);
    }
    
    protected Card bestCardInPlay(final MoveContext context, int maxCost, boolean exactCost, int maxDebtCost, boolean potion, boolean actionOnly, boolean victoryCardAllowed, boolean mustCostLessThanMax, boolean mustPick, Card except, GetCardsInGameOptions cardsInGameType, boolean durationsAllowed) {
    	return bestCardInPlay(context, maxCost, exactCost, maxDebtCost, potion, actionOnly, victoryCardAllowed, mustCostLessThanMax, mustPick, except, cardsInGameType, durationsAllowed, true);
    }
    
    protected Card bestCardInPlay(final MoveContext context, int maxCost, boolean exactCost, int maxDebtCost, boolean potion, boolean actionOnly, boolean victoryCardAllowed, boolean mustCostLessThanMax, boolean mustPick, Card except, GetCardsInGameOptions cardsInGameType, boolean durationsAllowed, boolean commandsAllowed) {
        boolean isBuy = (maxCost == -1);
        if (isBuy) {
            maxCost = COST_MAX;
            maxDebtCost = COST_MAX;
        }
        
        Card[] cards = context.getCardsInGame(cardsInGameType, true);
        ArrayList<Card> cardListGood = new ArrayList<Card>();
        ArrayList<Card> cardListBad = new ArrayList<Card>();
        int maxPotionCost = potion ? 1 : 0;
        for (int i = 0; i < cards.length; i++) {
            Card card = cards[i];
            int cardCost = card.getCost(context);
            int cardDebt = card.getDebtCost(context);
            int cardPotion = card.costPotion() ? 1 : 0;
            if (card.is(Type.Landmark, context.player) 
            	|| card.is(Type.Way, context.player)
            	|| card.is(Type.Shelter, context.player)
                || card.equals(Cards.abandonedMine) /*choose only virtualRuins*/
                || card.equals(Cards.ruinedLibrary)
                || card.equals(Cards.ruinedMarket)
                || card.equals(Cards.ruinedVillage) 
                || card.equals(Cards.survivors)
                || (except != null && card.equals(except))
                || (card.is(Type.Knight, null) && !card.equals(Cards.virtualKnight)) /*choose only virtualKnight*/ //TODO SPLITPILES what here?
                || !Cards.isSupplyCard(card)
                || !context.isCardOnTop(card)
                || (actionOnly && !(card.is(Type.Action))) 
                || (!victoryCardAllowed && (card.is(Type.Victory, context.player)) && !card.equals(Cards.curse))
                || (!durationsAllowed && (card.is(Type.Duration, null)))
                || (!commandsAllowed && (card.is(Type.Command, null)))
                || (exactCost && (cardCost != maxCost || cardDebt != maxDebtCost || maxPotionCost != cardPotion))
                || (cardCost > maxCost || cardDebt > maxDebtCost || cardPotion > maxPotionCost)
                || (mustCostLessThanMax && (cardCost == maxCost && cardDebt == maxDebtCost && maxPotionCost == cardPotion))
                || (isBuy && !context.canBuy(card))
                ) {
                /*card not allowed*/
            } else if (   card.equals(Cards.curse) 
                       || isTrashCard(card) 
                       || (card.equals(Cards.potion) && !shouldBuyPotion())
                      ) {
                /*card allowed, but not wanted*/
                cardListBad.add(card);
            } else {
                cardListGood.add(card);
            }
        }
        
        int variance = 1;
        if (cardListGood.size() > 0) {
        	return pickRandomBestCardFromList(cardListGood, variance);
        }
        
        if (mustPick && cardListBad.size() > 0) {
        	return pickRandomBestCardFromList(cardListBad, variance);
        }
        
        return null;
    }
    
    private int cardIntValue(Card c) {
    	return c.getCost(null) + c.getDebtCost(null) + (c.costPotion() ? 2 : 0);
    }
    
    private Card pickRandomBestCardFromList(ArrayList<Card> list, int variance) {
    	//Sort by cost
    	Collections.sort(list, new Comparator<Card>() {
			@Override
			public int compare(Card a, Card b) {
				Integer aValue = cardIntValue(a);
				Integer bValue = cardIntValue(b);
				return bValue.compareTo(aValue);
			}
		});
    	// find all cards within range of max
    	int i = 1;
    	int highestValue = cardIntValue(list.get(0));
    	for (; i < list.size(); ++i) {
    		if (highestValue - cardIntValue(list.get(i)) > variance) {
    			break;
    		}
    	}
    	return list.get(this.rand.nextInt(i));
    }
    
	
	protected Card highestCard(MoveContext context, Iterable<Card> cards) {
		float highestCost = -1;
		Card highestCard = null;
		for (Card c : cards) {
			float cost = c.getCost(context);
			float potionOffset = c.costPotion() ? 2.5f : 0.0f;
			if (cost + potionOffset > highestCost) {
				highestCost = cost + potionOffset;
				highestCard = c;
			}
		}
		return highestCard;
	}
	
	public float getCardCoinCostEquivalent(MoveContext context, Card c) {
		float cost = c.getCost(context);
		float potionOffset = c.costPotion() ? 2.5f : 0.0f;
		float debtCost = c.getDebtCost(context);
		return cost + potionOffset + debtCost;
	}
    
    public Card lowestCard(MoveContext context, CardList cards, boolean discard) {
        Card[] ret = lowestCards(context, cards, 1, discard);
        if(ret == null) {
            return null;
        }
        
        return ret[0];
    }
    
    public Card[] lowestCards(MoveContext context, CardList cards, int num, boolean discard) {
        return lowestCards(context, cards.toArrayList(), num, discard);
    }
    
    public Card[] lowestCards(MoveContext context, ArrayList<Card> cards, int num, boolean discard/*discard or trash?*/) {
        if (cards == null) {
            return null;
        }
        
        if (cards.size() == 0) {
            return null;
        }
        
        if (cards.size() <= num) {
            return cards.toArray(new Card[0]);
        }

        CardList cardArray = new CardList(controlPlayer, getPlayerName(false));
        for(Card c : cards) {
            cardArray.add(c);
        }

        ArrayList<Card> ret = new ArrayList<Card>();
        
        //if discard victory cards first
        if(discard) {
            //Tunnel first
            while (cardArray.contains(Cards.tunnel)) {
                ret.add(Cards.tunnel);
                cardArray.remove(Cards.tunnel);
                if (ret.size() == num) {
                    return ret.toArray(new Card[ret.size()]);
                }
            }
            while (cardArray.contains(Cards.faithfulHound)) {
                ret.add(Cards.faithfulHound);
                cardArray.remove(Cards.faithfulHound);
                if (ret.size() == num) {
                    return ret.toArray(new Card[ret.size()]);
                }
            }
            for (int i = cardArray.size() - 1; i >= 0; i--) {
                Card card = cardArray.get(i);
                if (isOnlyVictory(card, context.getPlayer())) {
                    ret.add(card);
                    cardArray.remove(i);
                    if (ret.size() == num) {
                        return ret.toArray(new Card[ret.size()]);
                    }
                }
            }
        }
        //next trash cards
        Card[] trashCards = pickOutCards(cardArray, (num - ret.size()), getTrashCards());
        if (trashCards != null) {
            for(Card c : trashCards) {
                ret.add(c);
                cardArray.remove(c);
                if (ret.size() == num) {
                    return ret.toArray(new Card[ret.size()]);
                }
            }
        }

        // By cost...
        int cost = 1; //start with 1 because all cards left with cost=0 should be good (prizes, Madman, spoils, ...)
        while(cost <= COST_MAX) {
            for (int i = cardArray.size() - 1; i >= 0; i--) {
                Card card = cardArray.get(i);
                if (   card.getCost(context) == cost
                    || card.getCost(context) == 0 && cost == 7) { //prizes are worth 7, see http://boardgamegeek.com/thread/651180/if-prizes-were-part-supply-how-much-would-they-cos
                    ret.add(card);
                    cardArray.remove(i);
                    
                    if(ret.size() == num) {
                        return ret.toArray(new Card[ret.size()]);
                    }
                }
            }
            cost++;
        }

        // Add all...
        for (int i = cardArray.size() - 1; i >= 0; i--) {
            Card card = cardArray.get(i);
            ret.add(card);
            cardArray.remove(i);
            
            if(ret.size() == num) {
                return ret.toArray(new Card[ret.size()]);
            }
        }
        
        // Should never get here, but just in case...
        return ret.toArray(new Card[0]);
    }
    
    public Card pickOutCard(Card[] cards, Card[] cardsToMatch) {
    	CardList cardList = new CardList(this, "temp");
    	for(Card c : cards)
    		cardList.add(c);
        Card[] ret = pickOutCards(cardList, 1, cardsToMatch);
        if(ret == null) {
            return null;
        }
        
        return ret[0];
    }
    
    public Card pickOutCard(CardList cards, Card[] cardsToMatch) {
        Card[] ret = pickOutCards(cards, 1, cardsToMatch);
        if(ret == null) {
            return null;
        }
        
        return ret[0];
    }

    public Card[] pickOutCards(CardList cards, int num, Card[] cardsToMatch) {
        if(cards == null) {
            return null;
        }
        
        if(cards.size() == 0) {
            return null;
        }
        
        ArrayList<Card> ret = new ArrayList<Card>();
        for(Card match : cardsToMatch) {
            for(Card c : cards) {
                if(c.equals(match)) {
                    ret.add(c);
                }
                
                if(ret.size() == num) {
                    return ret.toArray(new Card[0]);
                }
            }
        }
        
        if(ret.size() == 0) {
            return null;
        }
        
        return ret.toArray(new Card[0]);
    }
    

	protected ArrayList<Card> getAttackCardsLeft() {
		ArrayList<Card> options = new ArrayList<Card>();
		for (CardPile pile : game.piles.values()) {
			if (pile.getCount() > 0 && pile.topCard().is(Type.Attack, null)) {
				options.add(pile.topCard());
			}
		}
		return options;
	}
    
    public Card[] getTrashCards() {
        if(turnCount < midGame) {
            return EARLY_TRASH_CARDS;
        }
        else {
            return LATE_TRASH_CARDS;
        }
    }
    
    public Card[] getEasyWhenTrashCards() {
    	return EASY_WHEN_TRASH_CARDS;
    }
    
    protected Card[] getAttackReactionCards(boolean defended) {
        ArrayList<Card> reactionCards = new ArrayList<Card>();
        boolean moatSelected = false;
        boolean secretChamberSelected = false;

        for (Card c : getHand()) {
        	Card a = c;
            if ((a.equals(Cards.moat) || a.equals(Cards.shield)) && !defended && !moatSelected) {
                reactionCards.add(c);
                moatSelected = true;
            } else if (a.equals(Cards.secretChamber) && !secretChamberSelected) {
                reactionCards.add(c);
                secretChamberSelected = true;
            } else if (   a.equals(Cards.horseTraders)
            		   || a.equals(Cards.beggar)
            		   || a.equals(Cards.caravanGuard)
            		   || a.equals(Cards.guardDog)
                       || a.equals(Cards.diplomat) && getHand().size() >= 5
            		  ) {
                reactionCards.add(c);
            }
        }
        return reactionCards.toArray(new Card[0]);
    }
    
    protected boolean isAttackReaction(Card c) {
		return c != null && (
			c.equals(Cards.moat)
			|| c.equals(Cards.shield)
			|| c.equals(Cards.secretChamber)
			|| c.equals(Cards.horseTraders)
			|| c.equals(Cards.beggar)
			|| c.equals(Cards.caravanGuard)
			|| c.equals(Cards.guardDog));
	}

	protected boolean containsCardCostingAtLeast(MoveContext context, Iterable<Card> toSearch, Card[] toLookFor, int cost) {
    	for(Card c : toSearch) {
	    	for(Card checkCard : toLookFor) {
	            if(checkCard.equals(c) && (c.getCost(context) >= cost)) {
	                return true;
	            }
	        }
    	}
    	return false;
    }

    @Override
    public Card[] topOfDeck_orderCards(MoveContext context, Card[] cards) {
        return cards;
    }

    // //////////////////
    // Card interactions
    // //////////////////
    @Override
    public Card workshop_cardToObtain(MoveContext context) {
        return bestCardInPlay(context, 4, true);
    }

    @Override
    public Card feast_cardToObtain(MoveContext context) {
        return bestCardInPlay(context, 5, true);
    }

    @Override
    public Card remodel_cardToTrash(MoveContext context) {
        //TODO: better logic
        if (context.getPlayer().getHand().size() == 0) {
            return null;
        }
        
        for (Card c : context.getPlayer().getHand()) {
            if(isTrashCard(c)) {
                return c;
            }
        }
        
        for(int i=0; i < 3; i++) {
            Card c = Util.randomCard(context.getPlayer().getHand());
            if(!(c.is(Type.Victory, context.getPlayer()))) {
                return c;
            }
        }
        
        return Util.randomCard(context.getPlayer().getHand());
    }

    @Override
    public Card remodel_cardToObtain(MoveContext context, int maxCost, int maxDebtCost, boolean potion) {
        return bestCardInPlay(context, maxCost, false, potion, true);
    }

    @Override
    public Card[] militia_attack_cardsToKeep(MoveContext context) {
        return discardAttackCardsToKeep(context, 3);
    }
    
    private Card[] discardAttackCardsToKeep(MoveContext context, int numToKeep) {
    	ArrayList<Card> keepers = new ArrayList<Card>();
        ArrayList<Card> discards = new ArrayList<Card>();
        
        // Just add in the non-victory cards...
        for (Card card : context.attackedPlayer.getHand()) {
            if (!shouldDiscard(card, new MoveContext(context.game, context.attackedPlayer))) {
                keepers.add(card);
            } else {
                discards.add(card);
            }
        }

        while (keepers.size() < numToKeep) {
            keepers.add(discards.remove(0));
        }

        // Still more than numToKeep? Remove all but one action...
        while (keepers.size() > numToKeep) {
            int bestAction = -1;
            boolean removed = false;
            for (int i = 0; i < keepers.size(); i++) {
                if (keepers.get(i).is(Type.Action, context.player)) {
                    if (bestAction == -1) {
                        bestAction = i;
                    } else {
                        if(keepers.get(i).getCost(context) > keepers.get(bestAction).getCost(context)) {
                            keepers.remove(bestAction);
                            bestAction = i;
                        }
                        else {
                            keepers.remove(i);
                        }
                        removed = true;
                        break;
                    }
                }
            }
            if (!removed) {
                break;
            }
        }

        // Still more than numToKeep? Start removing copper...
        while (keepers.size() > numToKeep) {
            boolean removed = false;
            for (int i = 0; i < keepers.size(); i++) {
                if (keepers.get(i).equals(Cards.copper)) {
                    keepers.remove(i);
                    removed = true;
                    break;
                }
            }
            if (!removed) {
                break;
            }
        }

        // Still more than numToKeep? Start removing silver...
        while (keepers.size() > numToKeep) {
            boolean removed = false;
            for (int i = 0; i < keepers.size(); i++) {
                if (keepers.get(i).equals(Cards.silver)) {
                    keepers.remove(i);
                    removed = true;
                    break;
                }
            }
            if (!removed) {
                break;
            }
        }

        while (keepers.size() > numToKeep) {
            keepers.remove(0);
        }

        return keepers.toArray(new Card[0]);
    }

    @Override
    public boolean chancellor_shouldDiscardDeck(MoveContext context) {
        return true;
    }

    @Override
    public Card mine_treasureFromHandToUpgrade(MoveContext context) {
        ArrayList<Card> handCards = context.getPlayer().getTreasuresInHand(context);
        Collections.sort(handCards, new CardCostComparator());
        boolean hasSpoils = false;
        while (handCards.remove(Cards.spoils)) {
            hasSpoils = true;
        }

        HashSet<Integer> treasureCardValues = new HashSet<Integer>();
        for (Card card : context.getCardsInGame(GetCardsInGameOptions.TopOfPiles, true, Type.Treasure)) {
            if (Cards.isSupplyCard(card) && context.isCardOnTop(card))
                treasureCardValues.add(card.getCost(context));
        }

        for (int i = 0; i < handCards.size(); i++) {
            Card card = handCards.get(i);
            if (treasureCardValues.contains(card.getCost(context) + 3))
                return card;
        }

        if (handCards.size() > 0)
            return handCards.get(0);
        
        // mine: you MUST trash a treasure if not using errata
        if (hasSpoils && Game.errataMineForced)
            return Cards.spoils;

        return null;
    }

    @Override
    public Card mine_treasureToObtain(MoveContext context, int cost, int maxDebtCost, boolean potion) {
        Card newCard = null;
        int newCost = -1;
        for (Card card : context.getCardsInGame(GetCardsInGameOptions.TopOfPiles, true, Type.Treasure)) {
            if (Cards.isSupplyCard(card) && context.isCardOnTop(card) && card.getCost(context) <= cost && card.getCost(context) >= newCost && card.getDebtCost(context) <= maxDebtCost) {
                if (potion || (!potion && !card.costPotion())) {
                    newCard = (Card) card;
                    newCost = card.getCost(context);
                }
            }
        }

        return newCard;
    }
    
    @Override
    public boolean moneylender_shouldTrashCopper(MoveContext context) {
    	return true;
    }
    
    @Override
    public Card[] chapel_cardsToTrash(MoveContext context) {
        return pickOutCards(context.getPlayer().getHand(), 4, getTrashCards());
    }

    @Override
    public Card[] cellar_cardsToDiscard(MoveContext context) {
        ArrayList<Card> cards = new ArrayList<Card>();
        for (Card card : context.getPlayer().getHand()) {
            if (context.getActionsLeft() == 0 && card.is(Type.Action, context.player)) {
                cards.add(card);
            }
            else if ((!(card.is(Type.Action, context.player)) && !(card.is(Type.Treasure, context.player, context))) || card.equals(Cards.cellar) || card.equals(Cards.copper)) {
                cards.add(card);
            }
            else if (shouldDiscard(card, context)) {
                cards.add(card);
            }
        }

        return cards.toArray(new Card[0]);
    }

    @Override
    public boolean library_shouldKeepAction(MoveContext context, Card action) {
        if (context.getActionsLeft() == 0) {
            return false;
        }
        if (action.is(Type.Ruins, context.player)) {
            return false;
        }
        for (Card card : context.getPlayer().getHand()) {
            if (card.is(Type.Action, context.player) && !card.is(Type.Ruins, context.player)) {
                return false;
            }
        }

        return true;
    }

    @Override
    public boolean spy_shouldDiscard(MoveContext context, Player targetPlayer, Card card) {
        boolean ret;
        if (   isOnlyVictory(card, targetPlayer)
            || card.equals(Cards.copper)
            || card.equals(Cards.curse)
            || card.is(Type.Shelter, targetPlayer)
            || card.is(Type.Ruins, targetPlayer))
            ret = false;
        else {
            ret = true;
        }

        if (targetPlayer == this) {
            ret = !ret;
        }

        return ret;
    }

    @Override
    public boolean scryingPool_shouldDiscard(MoveContext context, Player targetPlayer, Card card) {
        return controlPlayer.spy_shouldDiscard(context,  targetPlayer, card);
    }
    
    @Override
    public Card artisan_cardToObtain(MoveContext context) {
    	return bestCardInPlay(context, 5, true);
    }
    
    @Override
    public Card artisan_cardToReplace(MoveContext context) {
    	return mandarin_cardToReplace(context);
    }
    
    @Override
    public Card bandit_treasureToTrash(MoveContext context, Card[] treasures) {
    	return getWostTreasureCard(context, treasures);
    }
    
    @Override
    public Card harbinger_cardToPutBackOnDeck(MoveContext context) {
    	return scavenger_cardToPutBackOnDeck(context);
    }
    
    @Override
    public Card[] poacher_cardsToDiscard(MoveContext context, int numToDiscard) {
    	return lowestCards(context, context.getPlayer().getHand(), numToDiscard, true);
    }
    
    @Override
    public SentryOption sentry_chooseOption(MoveContext context, Card card, Card[] cards) {
    	if (arrayContains(getTrashCards(), card)) {
    		return SentryOption.Trash;
    	}
    	if (isOnlyVictory(card, context.getPlayer()) || Cards.tunnel.equals(card)) {
    		return SentryOption.Discard;
    	}
    	return SentryOption.PutBack;
    }
    
    @Override
    public Card[] sentry_cardOrder(MoveContext context, Card[] cards) {
    	return cards;
    }
    
    @Override
    public boolean vassal_shouldPlayCard(MoveContext context, Card card) {
    	CardList playerHand = context.getPlayer().getHand();
    	if (playerHand.size() > 0 && card.trashForced()) {
    		return pickOutCard(playerHand, getTrashCards()) != null;
    	}
    	return true;
    }

    // ////////////////////////////////////////////
    // Card interactions - cards from the Intrigue
    // ////////////////////////////////////////////
    @Override
    public Card[] secretChamber_cardsToDiscard(MoveContext context) {
        // Discard all victory cards
        ArrayList<Card> cards = new ArrayList<Card>();
        for (Card card : context.getPlayer().getHand()) {
            if (shouldDiscard(card, context)) {
                cards.add(card);
            }
        }
        return cards.toArray(new Card[0]);
    }

    @Override
    public Card[] secretChamber_cardsToPutOnDeck(MoveContext context) {
        if (context.getPlayer().getHand().size() <= 2) {
            return context.getPlayer().getHand().toArray();
        }

        // Just putting back the first two cards, could be quite a bit smarter here...
        Card[] cards = new Card[2];
        cards[0] = context.getPlayer().getHand().get(0);
        cards[1] = context.getPlayer().getHand().get(1);

        return cards;
    }

    @Override
    public PawnOption[] pawn_chooseOptions(MoveContext context) {
        return new PawnOption[] { PawnOption.AddAction, PawnOption.AddGold };
    }

    @Override
    public TorturerOption torturer_attack_chooseOption(MoveContext context) {
        if (game.pileSize(Cards.curse) <= 0) {
            return Player.TorturerOption.TakeCurse;
        }
        CardList h = context.attackedPlayer.getHand();
        for (Card c : h) {
            if(c.equals(Cards.watchTower) || c.equals(Cards.trader)) {
                return Player.TorturerOption.TakeCurse;
            }
        }
        
        if (h.size() < 5) {
            int count = 0;
            for (Card c : h) {
                if (shouldDiscard(c, new MoveContext(context.game, context.attackedPlayer)) || c.equals(Cards.copper)) {
                    count++;
                }
            }

            if (count >=  Math.min(2, h.size())) {
                return Player.TorturerOption.DiscardTwoCards;
            }

            return Player.TorturerOption.TakeCurse;
        }
        else {
            int count = 0;
            for (Card c : h) {
                if (shouldDiscard(c, new MoveContext(context.game, context.attackedPlayer))) {
                    count++;
                }
            }

            if (count >= 2) {
                return Player.TorturerOption.DiscardTwoCards;
            }
            
            if(getCoinEstimate(context) >= 8) {
                return Player.TorturerOption.TakeCurse;
            }
            
            return Player.TorturerOption.DiscardTwoCards;
        }
    }

    @Override
    public StewardOption steward_chooseOption(MoveContext context) {
        if (getCoinEstimate(context) + 2 >= Cards.province.getCost(context)) {
            return StewardOption.AddGold;
        }
        int num = Math.min(2, context.getPlayer().getHand().size());
        if (num > 0) {
            Card[] cards = pickOutCards(context.getPlayer().getHand(), num, getTrashCards());
            if (cards != null && cards.length >= num) {
                return StewardOption.TrashCards;        
            }
        }
        return StewardOption.AddGold;
    }

    @Override
    public Card[] steward_cardsToTrash(MoveContext context) {
        return pickOutCards(context.getPlayer().getHand(), 2, getTrashCards());
    }

    @Override
    public Card swindler_cardToSwitch(MoveContext context, int cost, int debtCost, boolean potion) {
        Card[] cards = context.getCardsInGame(GetCardsInGameOptions.TopOfPiles, true);
        ArrayList<Card> changeList = new ArrayList<Card>();
        for (Card card : cards) {
            if (card.getCost(context) == cost && context.isCardOnTop(card) && card.costPotion() == potion && card.getDebtCost(context) == debtCost) {
                changeList.add(card);
            }
        }

        boolean latest = game.isColonyInGame()? 
 context.getCardsLeftInPile(Cards.province) < Game.numPlayers || context.getCardsLeftInPile(Cards.colony) < Game.numPlayers : context.getCardsLeftInPile(Cards.province) < Game.numPlayers;

        if (changeList.contains(Cards.seaHag) && context.getCardsLeftInPile(Cards.curse) <= Game.numPlayers) {
            return Cards.seaHag;
        } else if (changeList.contains(Cards.illGottenGains) && context.getCardsLeftInPile(Cards.curse) == 0) {
            return Cards.illGottenGains;
        } else if (changeList.contains(Cards.baron) && context.game.sheltersInPlay) {
            return Cards.baron;
        }
        if (!latest) {
            final Card[] VICTORY_CARDS = new Card[] { Cards.estate, Cards.silkRoad, Cards.feodum, Cards.duke, Cards.duchy, Cards.farmland, Cards.fairgrounds };
            for (Card card : VICTORY_CARDS) {
                if (changeList.contains(card)) {
                    return card;
                }
            }
        }
        final Card[] BAD_CARDS = new Card[] { Cards.curse, Cards.virtualRuins, Cards.pearlDiver, Cards.vagrant, Cards.university, Cards.masterpiece, Cards.loan, Cards.wishingWell, Cards.woodcutter, Cards.chancellor, Cards.develop, Cards.sage, Cards.rats, Cards.potion, Cards.scout, Cards.talisman, Cards.borderVillage, Cards.peddler, Cards.prince };
        for (Card card : BAD_CARDS) {
            if (changeList.contains(card)) {
                return card;
            }
        }
        //mean cards
        ArrayList<Card> keyList = new ArrayList<Card>();
        final Card[] KEY_CARDS = new Card[] { Cards.scryingPool, Cards.swindler, Cards.ambassador, Cards.familiar, Cards.militia, Cards.witch, Cards.mountebank, Cards.torturer, Cards.minion, Cards.illGottenGains, Cards.saboteur, Cards.ghostShip, Cards.wharf, Cards.goons };
        for (Card card : KEY_CARDS) {
            if (changeList.contains(card)) {
                changeList.remove(card);
                keyList.add(card);
            }
        }

        if (changeList.size() > 0) {
            return changeList.get(rand.nextInt(changeList.size()));
        }
        if (keyList.size() > 0) {
            return keyList.get(rand.nextInt(keyList.size()));
        }

        return null;
    }

    @Override
    public Card[] torturer_attack_cardsToDiscard(MoveContext context) {
        return lowestCards(context, context.attackedPlayer.getHand(), 2, true);
    }

    public Card courtyard_cardToPutBackOnDeck(MoveContext context) {
        return context.getPlayer().getHand().get(0);
    }

    @Override
    public boolean baron_shouldDiscardEstate(MoveContext context) {
        return true;
    }

    @Override
    public Card ironworks_cardToObtain(MoveContext context) {
        return bestCardInPlay(context, 4, true);
    }

    @Override
    public Card masquerade_cardToPass(MoveContext context) {
        return lowestCard(context, context.getPlayer().getHand(), false);
    }

    @Override
    public Card masquerade_cardToTrash(MoveContext context) {
        return pickOutCard(context.getPlayer().getHand(), getTrashCards());
    }

    @Override
    public boolean miningVillage_shouldTrashMiningVillage(MoveContext context, Card responsible) {
        if (turnCount >= midGame || getCoinEstimate(context) >= 6) {
            return true;
        }
        
        return false;
    }

    @Override
    public Card saboteur_cardToObtain(MoveContext context, int maxCost, int maxDebtCost, boolean potion) {
        return bestCardInPlay(context, maxCost, false, maxDebtCost, potion, false);
    }

    @Override
    public Card[] scoutPatrol_orderCards(MoveContext context, Card[] cards) {
        return cards;
    }

    @Override
    public Card replace_cardToTrash(MoveContext context) {
        return controlPlayer.remodel_cardToTrash(context);
    }

    @Override
    public Card replace_cardToObtain(MoveContext context, int maxCost, int debt, boolean potion) {
        return bestCardInPlay(context, maxCost, false, debt, potion, true);
    }

    @Override
    public Card secretPassage_cardToPutInDeck(MoveContext context) {
        return lowestCard(context,context.getPlayer().getHand(), true); //TODO make some smart choice here
    }

    @Override
    public int secretPassage_positionToPutCard(MoveContext context, Card card) {
        return 0;
    }

    @Override
    public LurkerOption lurker_selectChoice(MoveContext context, LurkerOption[] options) {
        boolean trashContainsValidCard = false;

        for (Card c : context.game.trashPile) {
            if (c.is(Type.Action) && !c.is(Type.Shelter) && !c.is(Type.Ruins)) {
                trashContainsValidCard = true;
                break;
            }
        }

        if (trashContainsValidCard) {
            return LurkerOption.GainFromTrash;
        } else {
            return LurkerOption.TrashActionFromSupply;
        }
    }

    @Override
    public Card lurker_cardToTrash(MoveContext context) {
        return bestCardInPlay(context, Integer.MAX_VALUE, false, false, true, true, true);
    }

    @Override
    public Card lurker_cardToGainFromTrash(MoveContext context) {
        ArrayList<Card> good_options = new ArrayList<Card>();
        ArrayList<Card> bad_options = new ArrayList<Card>();
        for (Card c : game.trashPile) {
            if (c.is(Type.Action)) {
                if (c.is(Type.Shelter) || c.is(Type.Ruins)) {
                    bad_options.add(c);
                } else {
                    good_options.add(c);
                }

            }
        }
        if (good_options.size() > 0) return Util.randomCard(good_options);
        if (bad_options.size() > 0) return Util.randomCard(bad_options);
        return null;
    }

    @Override
    public Card[] mandarin_orderCards(MoveContext context, Card[] cards) {
        return cards;
    }

    @Override
    public NoblesOption nobles_chooseOptions(MoveContext context) {
        int actionCards = 0;

        for (Card card : context.getPlayer().getHand()) {
            if ((card.is(Type.Action, context.player))) {
                actionCards++;
            }
        }

        if ((context.getActionsLeft() == 0) && (actionCards > 0)) {
            return Player.NoblesOption.AddActions;
        }
        return Player.NoblesOption.AddCards;    }

    // Must return two cards if possible.
    @Override
    public Card[] tradingPost_cardsToTrash(MoveContext context) {
        return lowestCards(context, context.getPlayer().getHand(), 2, false);
    }

    @Override
    public Card wishingWell_cardGuess(MoveContext context, ArrayList<Card> cardList) {
    	if (context.getPlayer().isStashOnDeck())
    		return Cards.stash;
        return Cards.silver;
    }

    @Override
    public Card upgrade_cardToTrash(MoveContext context) {
        if (context.getPlayer().getHand().size() == 0) {
            return null;
        }
        
        if (context.getPlayer().getHand().size() == 1) {
            return context.getPlayer().getHand().get(0);
        }

        Card card = pickOutCard(context.getPlayer().getHand(), getTrashCards());
        if (card != null) {
            return card;
        }
        for (Card c : context.getPlayer().getHand()) {
            if(c.is(Type.Victory, context.getPlayer())) {
                continue;
            }
            
            for(Card avail : context.getCardsInGame(GetCardsInGameOptions.TopOfPiles, true)) {
                if(avail.getCost(context) == c.getCost(context) + 1 && context.isCardOnTop(avail) && !avail.costPotion()) {
                    return c;
                }
            }
        }
        
        if (card == null) {
            card = lowestCard(context, context.getPlayer().getHand(), false);
        }

        return card;
    }
    
    @Override
    public Card upgrade_cardToObtain(MoveContext context, int exactCost, int debtCost, boolean potion) {
        return bestCardInPlay(context, exactCost, true, debtCost, potion, true);
    }

    @Override
    public MinionOption minion_chooseOption(MoveContext context) {
        if (context.getCoinAvailableForBuy() >= 5) {
            return Player.MinionOption.AddGold;
        }

        if (context.getPlayer().getHand().size() <= 3) {
            return Player.MinionOption.RolloverCards;
        }
        return Player.MinionOption.AddGold;
    }


    @Override
    public Card courtier_cardToReveal(MoveContext context) {
        int maxTypes = 0;
        Card cardToReveal = null;
        for (Card card : context.getPlayer().getHand()) {
            if (card.getNumberOfTypes(context.getPlayer()) > maxTypes) {
                maxTypes = card.getNumberOfTypes(context.getPlayer());
                cardToReveal = card;
            }
        }
        return cardToReveal;
    }

    @Override
    public CourtierOption[] courtier_chooseOptions(MoveContext context, CourtierOption[] options, int numOptions) {
        if (numOptions <= 0) return null;
        if (numOptions >= 4) return CourtierOption.values();

        CourtierOption[] ret = new CourtierOption[numOptions];
        List<CourtierOption> optionList = new ArrayList<CourtierOption>(Arrays.asList(CourtierOption.values()));
        for (int i = 0; i < numOptions; i++) {
            ret[i] = optionList.remove(rand.nextInt(optionList.size()));
        }

        return ret;
    }

    @Override
    public Card[] diplomat_cardsToDiscard(MoveContext context) {
        return lowestCards(context, context.player.getHand(), 3, true);
    }

    @Override
    public Card[] mill_cardsToDiscard(MoveContext context) {
        Card[] cards = lowestCards(context, context.player.getHand(), 2, true);
        if (cards.length != 2) return null;

        //Only discard two cards if they aren't worth more money than 2 coins.
        int numCoins = 0;
        numCoins += context.getActionsLeft() > 0 && cards[0].is(Type.Action) || cards[0].is(Type.Treasure, null, context) || cards[0].is(Type.Night) ? cards[0].getAddGold() : 0;
        numCoins += context.getActionsLeft() > 0 && cards[1].is(Type.Action) || cards[1].is(Type.Treasure, null, context) || cards[1].is(Type.Night) ? cards[1].getAddGold() : 0;

        return numCoins < 2 ? cards : null;
    }

    // ////////////////////////////////////////////
    // Card interactions - cards from the Seaside
    // ////////////////////////////////////////////
    @Override
    public Card[] ghostShip_attack_cardsToPutBackOnDeck(MoveContext context) {
        ArrayList<Card> cards = new ArrayList<Card>();
        for (int i = 0; i < context.attackedPlayer.getHand().size() - 3; i++) {
            cards.add(context.attackedPlayer.getHand().get(i));
        }

        return cards.toArray(new Card[0]);
    }

    @Override
    public Card[] warehouse_cardsToDiscard(MoveContext context) {
        ArrayList<Card> cardsToDiscard = new ArrayList<Card>();

        for (Card card : context.getPlayer().getHand()) {
            if (shouldDiscard(card, context)) {
                cardsToDiscard.add(card);
            }

            if (cardsToDiscard.size() == 3) {
                break;
            }
        }

        if (cardsToDiscard.size() < 3) {
            ArrayList<Card> handCopy = new ArrayList<Card>();
            for (Card card : context.getPlayer().getHand()) {
                handCopy.add(card);
            }

            for (Card card : cardsToDiscard) {
                handCopy.remove(card);
            }

            while (cardsToDiscard.size() < 3) {

                cardsToDiscard.add(handCopy.remove(0));

                // Card c = pickACard(context, "Warehouse:Card " + (cardsToDiscard.size() + 1) +
                // " to discard", handCopy.toArray(new Card[0]), false);
                // handCopy.remove(c);
                // cardsToDiscard.add(c);
            }
        }

        return cardsToDiscard.toArray(new Card[0]);
    }

    @Override
    public Card salvager_cardToTrash(MoveContext context) {
        if (context.getPlayer().getHand().size() == 0) {
            return null;
        }
        
        return lowestCard(context, context.getPlayer().getHand(), false);
    }

    @Override
    public boolean pirateShip_takeTreasure(MoveContext context) {
        if (getPirateShipTreasure() == 0) {
            return false;
        }

        if (getCoinEstimate(context) >= 8) {
            return false;
        }
        return this.rand.nextFloat() < getPirateShipTreasure() / 5f;
    }

    public boolean nativeVillage_takeCards(MoveContext context) {
        if (getNativeVillage().size() == 0) {
            return false;
        }

        // Half the time take the cards, half the time add one
        return rand.nextBoolean();
    }

    @Override
    public Card smugglers_cardToObtain(MoveContext context) {
        // Find the most expensive card that is still 6 or less
        Card bestCard = null;
        for (Card card : context.getCardsObtainedByLastPlayer()) {
            if (Cards.isSupplyCard(card) && context.isCardOnTop(card) && card.getCost(context) < 7 && (card.getCost(context) < 6 || !card.costPotion()) && card.getDebtCost(context) <= 0) {
                if (bestCard == null || card.getCost(context) > bestCard.getCost(context)) {
                    bestCard = card;
                }
            }
        }
        
        return bestCard;
    }

    @Override
    public Card island_cardToSetAside(MoveContext context) {
        for (Card card : context.getPlayer().getHand()) {
            if (isOnlyVictory(card, context.getPlayer())) {
                return card;
            }
        }
        return lowestCard(context, context.getPlayer().getHand(), true);
    }

    @Override
    public Card prince_cardToSetAside(MoveContext context) {
        ArrayList<Card> cardList = new ArrayList<Card>();
        for (Card c : context.getPlayer().getHand()) {
            cardList.add(c);
        }
        Card[] randList = prince_cardCandidates(context, cardList, true);
        if (randList.length != 0) {
            return Util.randomCard(randList);
        }
        return null;
    }

    @Override
    public int duration_cardToPlay(MoveContext context, Object[] cards) {
        return 0;
    }

    @Override
    public Card[] prince_cardCandidates(MoveContext context, ArrayList<Card> cardList, boolean onlyBest) {
        ArrayList<Card> actionCards = new ArrayList<Card>();
        ArrayList<Card> randList = new ArrayList<Card>();
        int maxCost = -1;
        for (Card card : cardList) {
            if (card.is(Type.Action, context.player) && card.getCost(context) <= 4 && !card.costPotion() && card.getDebtCost(context) == 0) {
                if (   !card.is(Type.Ruins, context.player)
                    && !card.equals(Cards.necropolis)
                    && !card.trashForced()
                    && !(card.is(Type.Duration, context.player))
                    && !(card.is(Type.Reserve, context.player))
                    && !(card.is(Type.Traveller, context.player))
                    && !card.equals(Cards.feast)
                    && !card.equals(Cards.embargo)
                    && !card.equals(Cards.pillage)
                    && !card.equals(Cards.shantyTown)
                    && !card.equals(Cards.island)
                    && !card.equals(Cards.lookout)
                    && !card.equals(Cards.treasureMap)
                    && !card.equals(Cards.deathCart)
                    && !card.equals(Cards.procession)
                    && !card.equals(Cards.madman)
                    && !card.equals(Cards.raze)
                    && !card.equals(Cards.prince)
                   ) {
                    actionCards.add(card);
                    if (card.is(Type.Prize, context.player)) {
                        maxCost = 99;
                    }
                    else {
                        maxCost = Math.max(maxCost, card.getCost(context));
                    }
                }
            }
        }
        for (Card card : actionCards) {
            if (   !onlyBest
                || card.getCost(context) == maxCost
                || maxCost == 99 && card.is(Type.Prize, context.player) ) {
                randList.add(card);
            }
        }
        return randList.toArray(new Card[0]);
    }
    
    @Override
    public Card blackMarket_chooseCard(MoveContext context, ArrayList<Card> cardList) {
        if(context.getCoins() == 8 && cardList.contains(Cards.prince) && turnCount < midGame && context.cardInGame(Cards.colony) && getMyCardCount(Cards.prince) < 2) {
            ArrayList<Card> allCards = new ArrayList<Card>(getAllCards());
            if (prince_cardCandidates(context, allCards, false).length >= 2 + 2*getMyCardCount(Cards.prince))
                return Cards.prince;
        }
        if (context.getCoins() >= 8) {
            return null;
        }
        
        ArrayList<Card> keyList = new ArrayList<Card>();
        final Card[] KEY_CARDS = new Card[] { Cards.scryingPool, Cards.masquerade, Cards.swindler, Cards.familiar, Cards.militia, Cards.seaHag, Cards.tournament, Cards.youngWitch, Cards.golem, Cards.cultist, Cards.mountebank, Cards.torturer, Cards.minion, Cards.governor, Cards.illGottenGains, Cards.saboteur, Cards.ghostShip, Cards.wharf, Cards.witch, Cards.goons, Cards.grandMarket };
        for (Card card : KEY_CARDS) {
            if (cardList.contains(card) && (context.getCoins() - card.getCost(context, false) <= 2 || context.potions > 0 && card.costPotion())) {
                keyList.add(card);
            }
        }
        if (keyList.size() > 0) {
            return keyList.get(rand.nextInt(keyList.size()));
        }

        keyList.clear();
        for (Card card : cardList) {
            if (context.getCoins() - card.getCost(context, false) <= 1) {
                if (   !card.equals(Cards.treasureMap)
                    && !card.equals(Cards.rats) /*AIs don't play rats*/) {
                    keyList.add(card);
                }
            }
        }
        if (keyList.size() > 0 && rand.nextInt(100) < 70) {
            return keyList.get(rand.nextInt(keyList.size()));
        }

        return null;
    }

    @Override
    public Card[] blackMarket_orderCards(MoveContext context, Card[] cards) {
        return cards;
    }
    
    @Override
    public Card haven_cardToSetAside(MoveContext context) {
        //TODO: better logic
        if (context.getPlayer().getHand().size() == 0) {
            return null;
        }

        return context.getPlayer().getHand().get(0);
    }

    @Override
    public boolean navigator_shouldDiscardTopCards(MoveContext context, Card[] cards) {
        // Discard them if there is more than 2 victory cards
        int victoryCount = 0;
        for (Card card : cards) {
            if (shouldDiscard(card, context)) {
                victoryCount++;
            }
        }
        return (victoryCount > 2);
    }

    @Override
    public Card[] navigator_cardOrder(MoveContext context, Card[] cards) {
        return cards;
    }

    @Override
    public Card embargo_supplyToEmbargo(MoveContext context) {
        // Embargo a random card
        Card card;
        ArrayList<Card> cardList = new ArrayList<Card> (Arrays.asList(context.getCardsInGame(GetCardsInGameOptions.Placeholders, true)));
        do {
            card = cardList.remove(rand.nextInt(cardList.size() - 1));
        } while (!game.isValidEmbargoPile(card));
        return card;
    }

    public Card lookout_cardToTrash(MoveContext context, Card[] cards) {
        CardList cl = new CardList(context.getPlayer(), context.getPlayer().getPlayerName());
        for(Card c : cards)
            cl.add(c);
        return lowestCard(context, cl, false);
    }

    public Card lookout_cardToDiscard(MoveContext context, Card[] cards) {
        CardList cl = new CardList(context.getPlayer(), context.getPlayer().getPlayerName());
        for(Card c : cards)
            cl.add(c);
        return lowestCard(context, cl, true);
    }

    @Override
    public Card ambassador_revealedCard(MoveContext context) {
        ArrayList<Card> ambassadorCards = new ArrayList<Card>();
        for(Card c : getTrashCards()) {
            if (!c.is(Type.Shelter, context.getPlayer())) {
                ambassadorCards.add(c);
            }
        }
        Card card = pickOutCard(context.getPlayer().getHand(), ambassadorCards.toArray(new Card[0]));
        
        if (card == null) {
            card = lowestCard(context, context.getPlayer().getHand(), false);
        }

        return card;
    }

    @Override
    public int ambassador_returnToSupplyFromHand(MoveContext context, Card card) {
        // Return as many as possible
        int count = 0;
        for (Card cardInHand : context.getPlayer().getHand()) {
            if (cardInHand.equals(card)) {
                count++;
            }

            if (count == 2) {
                break;
            }
        }

        return count;
    }

    @Override
    public boolean pearlDiver_shouldMoveToTop(MoveContext context, Card card) {
        if (isOnlyVictory(card, context.getPlayer()) || card.equals(Cards.curse) || card.equals(Cards.copper)) {
            return false;
        }

        return true;
    }

    @Override
    public boolean explorer_shouldRevealProvince(MoveContext context) {
        return true;
    }

    @Override
    public Card university_actionCardToObtain(MoveContext context) {
        //TODO: better logic
        return bestCardInPlay(context, 5, false, 0, false, true, true, false);
    }

    @Override
    public Card apprentice_cardToTrash(MoveContext context) {
        Card card = pickOutCard(context.getPlayer().getHand(), getTrashCards());
        if (card == null) {
            card = lowestCard(context, context.getPlayer().getHand(), false);
        }

        return card;
    }

    @Override
    public Card transmute_cardToTrash(MoveContext context) {
        Card card = pickOutCard(context.getPlayer().getHand(), getTrashCards());
        if (card == null) {
            card = lowestCard(context, context.getPlayer().getHand(), false);
        }

        return card;
    }

    @Override
    public boolean alchemist_backOnDeck(MoveContext context) {
        return true;
    }

    @Override
    public Card herbalist_backOnDeck(MoveContext context, Card[] cards) {
        if(cards == null || cards.length == 0) {
            return null;
        }
        
        int index = 0;
        int cost = cards[0].getCost(context);
        
        for(int i=1; i < cards.length; i++) {
            if(cards[i].getCost(context) > cost) {
                index = i;
                cost = cards[i].getCost(context);
            }
        }
        
        return cards[index];
    }

    @Override
    public ArrayList<Card> apothecary_cardsForDeck(MoveContext context, ArrayList<Card> cards) {
        return cards;
    }

    @Override
    public Card bishop_cardToTrashForVictoryTokens(MoveContext context) {
        Card card = pickOutCard(context.getPlayer().getHand(), getTrashCards());
        if (card == null) {
            card = lowestCard(context, context.getPlayer().getHand(), false);
        }

        return card;
    }

    @Override
    public Card bishop_cardToTrash(MoveContext context) {
        Card card = pickOutCard(context.getPlayer().getHand(), getTrashCards());
        return card;
    }

    @Override
    public int countingHouse_coppersIntoHand(MoveContext context, int coppersTotal) {
        return coppersTotal;
    }
    
    @Override
    public Card expand_cardToTrash(MoveContext context) {
        Card card = pickOutCard(context.getPlayer().getHand(), getTrashCards());
        if (card == null) {
            card = lowestCard(context, context.getPlayer().getHand(), false);
        }

        return card;
    }

    @Override
    public Card expand_cardToObtain(MoveContext context, int maxCost, int maxDebtCost, boolean potion) {
        return bestCardInPlay(context, maxCost, false, maxDebtCost, potion, true);
    }

    @Override
    public Card[] forge_cardsToTrash(MoveContext context) {
        return pickOutCards(context.getPlayer().getHand(), context.getPlayer().getHand().size(), getTrashCards());
    }

    @Override
    public Card forge_cardToObtain(MoveContext context, int exactCost) {
        return bestCardInPlay(context, exactCost, true, true);
    }

    @Override
    public Card[] goons_attack_cardsToKeep(MoveContext context) {
        return controlPlayer.militia_attack_cardsToKeep(context);
    }

    @Override
    public Card mint_treasureToMint(MoveContext context) {
        Card cardToMint = null;
        int cost = -1;
        for (Card c : context.getPlayer().getTreasuresInHand(context)) {
            if (c.is(Type.Treasure, context.getPlayer(), context) && context.game.pileSize(c) > 0 && Cards.isSupplyCard(c)) {
                if(c.getCost(context) > cost) {
                    cardToMint = c;
                    cost = c.getCost(context);
                }
            }
        }
        
        return cardToMint;
    }

    @Override
    public boolean mountebank_attack_shouldDiscardCurse(MoveContext context) {
        return true;
    }

    @Override
    public Card[] rabble_attack_cardOrder(MoveContext context, Card[] cards) {
        return cards;
    }

    @Override
    public Card tradeRoute_cardToTrash(MoveContext context) {
        Card card = pickOutCard(context.getPlayer().getHand(), getTrashCards());
        if (card == null) {
            card = lowestCard(context, context.getPlayer().getHand(), false);
        }

        return card;
    }
    
    @Override
    public Card[] vault_cardsToDiscardForGold(MoveContext context) {
        // TODO:: Finish prosperity
        ArrayList<Card> discardCards = context.getPlayer().getHand().toArrayListClone();
        for (Iterator<Card> it = discardCards.iterator(); it.hasNext();) {
            Card card = it.next();
            if (card.is(Type.Treasure, context.getPlayer(), context) && !card.equals(Cards.copper))
                it.remove();
        }
        return discardCards.toArray(new Card[0]);
    }

    @Override
    public Card[] vault_cardsToDiscardForCard(MoveContext context) {
        // TODO:: Finish prosperity
        return pickOutCards(context.getPlayer().getHand(), 2, getTrashCards());
    }

    @Override
    public Card contraband_cardPlayerCantBuy(MoveContext context) {
        ArrayList<Card> cantBuy = context.getCantBuy();

        if (game.isColonyInGame() && turnCount > midGame && !cantBuy.contains(Cards.colony)) {
            return Cards.colony;
        } else if (game.isColonyInGame() && turnCount < midGame && game.pileSize(Cards.platinum) > 0 && !cantBuy.contains(Cards.platinum)) {
            return Cards.platinum;
        } else if (turnCount > midGame && !cantBuy.contains(Cards.province)) {
            return Cards.province;
        } else if (game.isColonyInGame() && game.pileSize(Cards.platinum) > 0 && !cantBuy.contains(Cards.platinum)) {
            return Cards.platinum;
        } else if (turnCount > midGame && game.pileSize(Cards.duchy) > 0 && !cantBuy.contains(Cards.duchy)) {
            return Cards.duchy;
        } else if (game.pileSize(Cards.gold) > 0 && !cantBuy.contains(Cards.gold)) {
            return Cards.gold;
        } else if (turnCount > midGame && !cantBuy.contains(Cards.duchy)) {
            return Cards.duchy;
        } else {
            return Cards.silver;
        }
    }

    @Override
    public Card kingsCourt_cardToPlay(MoveContext context) {
        Card highestCostCard = null;
        float highestCost = Float.MIN_VALUE;
        for (Card c : context.getPlayer().getHand()) {
            if(c.is(Type.Action, context.getPlayer())) {
            	float cost = getCardCoinCostEquivalent(context, c);
            	if (cost > highestCost) {
            		highestCost = cost;
            		highestCostCard = c;
            	}
            }
        }
        return highestCostCard;
    }

    @Override
    public Card throneRoom_cardToPlay(MoveContext context) {
        return controlPlayer.kingsCourt_cardToPlay(context);
    }
    
    @Override
    public boolean loan_shouldTrashTreasure(MoveContext context, Card treasure) {
        // TODO:: Finish prosperity
        int money = getCurrencyTotal(context);
        for (Card trash : getTrashCards()) {
            if (trash.equals(treasure) && money >= 4) {
                return true;
            }
        }

        return false;
    }

    @Override
    public boolean royalSealTravellingFairTracker_shouldPutCardOnDeck(MoveContext context, Card responsible, Card card) {
        if(isOnlyVictory(card, context.getPlayer())) {
            return false;
        }
        
        return true;
    }

    @Override
    public WatchTowerOption watchTower_chooseOption(MoveContext context, Card card) {
        if(isTrashCard(card)) {
            return WatchTowerOption.Trash;
        }
        
        if(isOnlyVictory(card, context.getPlayer()) || card.equals(Cards.copper)) {
            return WatchTowerOption.Normal;
        }
        
        return WatchTowerOption.TopOfDeck;
    }

    @Override
    public ArrayList<Card> treasureCardsToPlayInOrder(MoveContext context, int maxCards, Card responsible) {
        ArrayList<Card> ret = new ArrayList<Card>();
        
        ArrayList<Card> cardArray = new ArrayList<Card>();
        for (Card c : context.getPlayer().getHand()) {
            if(c.is(Type.Treasure, this, context)) {
                cardArray.add(c);
            }
        }
        //TODO: handle inherited Action-Treasures

        for (int i = cardArray.size() - 1; i >= 0; i--) {
            Card card = cardArray.get(i);
            if(card.equals(Cards.contraband)) {
                ret.add(cardArray.remove(i));
            }
        }
        
        for (int i = cardArray.size() - 1; i >= 0; i--) {
            Card card = cardArray.get(i);
            if(card.equals(Cards.crown)) {
                ret.add(cardArray.remove(i));
            }
        }

        for (int i = cardArray.size() - 1; i >= 0; i--) {
            Card card = cardArray.get(i);
            if (card.equals(Cards.royalSeal)) {
                ret.add(cardArray.remove(i));
            }
        }

        for (int i = cardArray.size() - 1; i >= 0; i--) {
            Card card = cardArray.get(i);
            if(card.equals(Cards.counterfeit)) {
                ret.add(0, cardArray.remove(i));
            }
        }

        for (int i = cardArray.size() - 1; i >= 0; i--) {
            Card card = cardArray.get(i);
            if(card.equals(Cards.silver)) {
                ret.add(0, cardArray.remove(i));
            }
        }
        
        for (int i = cardArray.size() - 1; i >= 0; i--) {
            Card card = cardArray.get(i);
            if(!card.equals(Cards.bank) && !card.equals(Cards.venture) && !card.equals(Cards.hornOfPlenty) && !card.equals(Cards.illGottenGains) && !card.equals(Cards.fortune)) {
                ret.add(cardArray.remove(i));
            }
        }

        for (int i = cardArray.size() - 1; i >= 0; i--) {
            Card card = cardArray.get(i);
            if(card.equals(Cards.venture)) {
                ret.add(cardArray.remove(i));
            }
        }

        for (int i = cardArray.size() - 1; i >= 0; i--) {
            Card card = cardArray.get(i);
            if (card.equals(Cards.illGottenGains)) {
                ret.add(cardArray.remove(i));
            }
        }
        
        for (int i = cardArray.size() - 1; i >= 0; i--) {
            Card card = cardArray.get(i);
            if(card.equals(Cards.hornOfPlenty)) {
                ret.add(cardArray.remove(i));
            }
        }

        for (int i = cardArray.size() - 1; i >= 0; i--) {
            Card card = cardArray.get(i);
            if(card.equals(Cards.bank)) {
                ret.add(cardArray.remove(i));
            }
        }

        for (int i = cardArray.size() - 1; i >= 0; i--) {
            Card card = cardArray.get(i);
            if(card.equals(Cards.fortune)) {
                ret.add(cardArray.remove(i));
            }
        }
        
        return ret;
    }

    @Override
    public Card[] golem_cardOrder(MoveContext context, Card[] cards) {
        return cards;
    }

    @Override
    public Card hamlet_cardToDiscardForAction(MoveContext context) {
        int actionCards = 0;
        for (Card c : context.getPlayer().getHand()) {
            if(c.is(Type.Action, context.getPlayer())) {
                actionCards++;
            }
        }
        
        if(actionCards == 0) {
            return null;
        }
        
        return lowestCard(context, context.getPlayer().getHand(), true);
    }

    @Override
    public Card hamlet_cardToDiscardForBuy(MoveContext context) {
        return null;
    }

    @Override
    public Card hornOfPlenty_cardToObtain(MoveContext context, int maxCost) {
        return bestCardInPlay(context, maxCost, true);
    }

    @Override
    public Card[] discardMultiple_cardsToDiscard(MoveContext context, Card responsible, int numToDiscard) {
        return lowestCards(context, context.getPlayer().getHand(), numToDiscard, true);
    }

    @Override
    public JesterOption jester_chooseOption(MoveContext context, Player targetPlayer, Card card) {
        if(card.getCost(context) > 2) {
            return JesterOption.GainCopy;
        }
        
        return JesterOption.GiveCopy;
    }

    @Override
    public Card remake_cardToTrash(MoveContext context) {
        Card c = pickOutCard(context.getPlayer().getHand(), new Card[] { Cards.curse, Cards.estate });
        
        if(c == null) {
            for (Card check : context.getPlayer().getHand()) {
                if((check.getCost(context) == 7 && context.canBuy(Cards.province)) 
                   || (turnCount >= midGame && check.getCost(context) == 4 && context.canBuy(Cards.duchy))){
                    c = check;
                    break;
                }
            }
        }
        
        if(c == null) {
            for (Card check : context.getPlayer().getHand()) {
                if(isOnlyVictory(check, context.getPlayer()))
                    continue;
                
                Card best = bestCardInPlay(context, check.getCost(context) + 1, false);
                
                if(best != null) {
                    c = check;
                    break;
                }
            }
        }

        if (c == null) {
            c = Util.randomCard(context.getPlayer().getHand());
        }
        
        return c;
    }

    @Override
    public Card remake_cardToObtain(MoveContext context, int exactCost, int debtCost, boolean potion) {
        return bestCardInPlay(context, exactCost, true, debtCost, potion, true);
    }

    @Override
    public boolean tournament_shouldRevealProvince(MoveContext context) {
        return true;
    }

    
    @Override
    public TournamentOption tournament_chooseOption(MoveContext context) {
        for(Card c : context.getCardsInGame(GetCardsInGameOptions.TopOfPiles, false, Type.Prize)) {
            if(c.is(Type.Prize, null) && context.getPileSize(c) > 0) {
                return TournamentOption.GainPrize;
            }
        }
        return TournamentOption.GainDuchy;
    }

    @Override
    public Card tournament_choosePrize(MoveContext context) {
        for(Card c : context.getCardsInGame(GetCardsInGameOptions.TopOfPiles, false, Type.Prize)) {
            if(c.equals(Cards.followers) && context.getPileSize(c) > 0) {
                return c;
            } else if(c.equals(Cards.trustySteed) && context.getPileSize(c) > 0) {
                return c;
            } else if(c.equals(Cards.princess) && context.getPileSize(c) > 0) {
                return c;
            } else if(c.equals(Cards.diadem) && context.getPileSize(c) > 0) {
                return c;
            } else if(c.equals(Cards.bagOfGold) && context.getPileSize(c) > 0) {
                return c;
            }
        }
        return null;
    }

    @Override
    public Card[] youngWitch_cardsToDiscard(MoveContext context) {
        return lowestCards(context, context.getPlayer().getHand(), 2, true);
    }

    @Override
    public Card[] followers_attack_cardsToKeep(MoveContext context) {
        return controlPlayer.militia_attack_cardsToKeep(context);
    }

    @Override
    public TrustySteedOption[] trustySteed_chooseOptions(MoveContext context) {
        TrustySteedOption[] ret;
        do {
            ret = new TrustySteedOption[]{
                TrustySteedOption.values()[rand.nextInt(TrustySteedOption.values().length)],
                TrustySteedOption.values()[rand.nextInt(TrustySteedOption.values().length)],
            };
        } while( ret[0] == ret[1] );
            
        return ret;
    }

    @Override
    public Card bureaucrat_cardToReplace(MoveContext context) {
        // Not sure on this logic...
        Card[] cards = getVictoryInHand().toArray(new Card[] {});
        if (cards.length == 0) return null;

        int actions = 0;
        for (Card card : cards) {
            if (card.is(Type.Action, context.player)) {
                actions++;
            }
        }

        if(actions > 1) {
            for (Card card : cards) {
                if (card.is(Type.Victory, context.getPlayer()) && !isOnlyVictory(card, context.getPlayer())) {
                    return card;
                }
            }
        }
        
        for (Card card : cards) {
            if (card.is(Type.Victory, context.getPlayer()) && isOnlyVictory(card, context.getPlayer())) {
                return card;
            }
        }
        
        for (Card card : cards) {
            if (card.is(Type.Victory, context.getPlayer())) {
                return card;
            }
        }
        
        return null;
    }

    @Override
    public Card thief_treasureToTrash(MoveContext context, Card[] treasures) {
        return getBestTreasureCard(context, treasures);
    }

    @Override
    public Card[] thief_treasuresToGain(MoveContext context, Card[] treasures) {
        ArrayList<Card> cards = new ArrayList<Card>();
        for(Card c : treasures) {
            if(!isTrashCard(c)) {
                cards.add(c);
            }
        }
        
        return cards.toArray(new Card[0]);
    }

    @Override
    public Card pirateShip_treasureToTrash(MoveContext context, Card[] treasures) {
        return getBestTreasureCard(context, treasures);
    }
        
    public Card getBestTreasureCard(MoveContext context, Card[] treasures) {
        if(treasures == null) {
            return null;
        }
        if(treasures.length == 1) {
            return treasures[0];
        }
        int index = 0;
        int cost = treasures[0].getCost(context);
        for(int i=1; i < treasures.length; i++) {
            if(treasures[i].getCost(context) > cost) {
                index = i;
                cost = treasures[i].getCost(context);
            }
        }
        return treasures[index];
    }
    
    public Card getWostTreasureCard(MoveContext context, Card[] treasures) {
        if(treasures == null) {
            return null;
        }
        if(treasures.length == 1) {
            return treasures[0];
        }
        int index = 0;
        int cost = Integer.MAX_VALUE;
        for(int i = 0; i < treasures.length; i++) {
        	Card treasure = treasures[i];
        	int treasureValue = treasure.getCost(context);
        	if (treasure.equals(Cards.spoils)) treasureValue = 4;
        	if (treasure.equals(Cards.diadem)) treasureValue = 7;
        	if (treasure.getDebtCost(context) > 0) treasureValue += treasure.getDebtCost(context);
        	if (treasure.costPotion()) treasureValue += 2;
            if(treasureValue < cost) {
                index = i;
                cost = treasureValue;
            }
        }
        return treasures[index];
    }
    
    public Card getBestVictoryCard(MoveContext context) {
    	ArrayList<Card> cards = new ArrayList<Card>();
    	
    	for (Card c : context.getCardsInGame(GetCardsInGameOptions.TopOfPiles, true, Type.Victory)) {
    		cards.add(c);
    	}
    	
    	return getBestVictoryCard(context, cards.toArray(new Card[0]));
    }
    
    public Card getBestVictoryCard(MoveContext context, Card[] cards) {
        if(cards == null) {
            return null;
        }
        if(cards.length == 1) {
            return cards[0];
        }
        int index = 0;
        int vp = cards[0].getVictoryPoints();
        for(int i=1; i < cards.length; i++) {
            if(cards[i].getVictoryPoints() > vp) {
                index = i;
                vp = cards[i].getVictoryPoints();
            }
        }
        return cards[index];
    }
    public boolean isOnlyTreasure(Card card, Player player) {
        if(!(card.is(Type.Treasure, player))) {
            return false;
        }
        
        if(card.is(Type.Action, player) || card.is(Type.Victory, player)) {
            return false;
        }
        
        return true;
    }
    
    public boolean isTrashCard(Card card) {
        for(Card trash : getTrashCards()) {
            if(trash.equals(card)) {
                return true;
            }
        }
        
        return false;
    }
    
    public boolean isOnlyVictory(Card card, Player p) {
        if(!(card.is(Type.Victory, p))) {
            return false;
        }
        
        if(card.is(Type.Action, p) || card.is(Type.Treasure, p)) {
            return false;
        }
        
        return true;
    }
    
    public boolean shouldDiscard(Card card, MoveContext context) {
    	Player p = context.getPlayer();
        return card.is(Type.Curse, p) || isOnlyVictory(card, p) || card.is(Type.Shelter, p) || card.is(Type.Ruins, p);
    }
    
    public boolean shouldBuyPotion() {
        if(potionCount > 2) {
            return false;
        }
        else if(potionCount > 1 && rand.nextInt(5) > 0) {
            return false;
        }
        else if(potionCount > 0 && rand.nextInt(3) > 0) {
            return false;
        }
        return true;
    }

    @Override
    public boolean duchess_shouldDiscardCardFromTopOfDeck(MoveContext context, Card card) {
        if(isTrashCard(card)) {
            return true;
        }
        if(isOnlyVictory(card, context.getPlayer())) {
            return true;
        }
        return false;
    }

    @Override
    public Card oasis_cardToDiscard(MoveContext context) {
        return lowestCard(context, context.getPlayer().getHand(), true);
    }

    @Override
    public Card develop_cardToTrash(MoveContext context) {
        return lowestCard(context, context.getPlayer().getHand(), false);
    }

    @Override
    public Card develop_lowCardToGain(MoveContext context, int cost, int debt, boolean potion) {
        return bestCardInPlay(context, cost, true, debt, potion, true);
    }
    
    @Override
    public Card develop_highCardToGain(MoveContext context, int cost, int debt, boolean potion) {
        return bestCardInPlay(context, cost, true, debt, potion, true);
    }
    
    @Override
    public Card[] develop_orderCards(MoveContext context, Card[] cards) {
        return cards;
    }
    
	@Override
	public FoolsGoldOption foolsGold_chooseOption(MoveContext context)
	{
		return (game.pileSize(Cards.gold) > 0 ? FoolsGoldOption.TrashForGold : FoolsGoldOption.Pass);
	}

    @Override
    public boolean duchess_shouldGainBecauseOfDuchy(MoveContext context) {
        return true;
    }
    
    @Override
    public Card nobleBrigand_silverOrGoldToTrash(MoveContext context, Card[] silverOrGoldCards) {
        if(silverOrGoldCards[0].getCost(context) >= silverOrGoldCards[1].getCost(context)) {
            return silverOrGoldCards[0];
        }
        
        return silverOrGoldCards[1];
    }

    @Override
    public boolean jackOfAllTrades_shouldDiscardCardFromTopOfDeck(MoveContext context, Card card) {
        if(isOnlyVictory(card, context.getPlayer())) {
            return true;
        }
        if(isTrashCard(card) && (jackOfAllTrades_nonTreasureToTrash(context) != null || (card.is(Type.Treasure, context.getPlayer(), context)))) {
            return true;
        }
        return false;
    }
    
    @Override
    public Card jackOfAllTrades_nonTreasureToTrash(MoveContext context) {
        for (Card card : context.getPlayer().getHand()) {
            if(isTrashCard(card) && !(card.is(Type.Treasure, context.getPlayer(), context))) {
                return card;
            }
        }
        
        return null;
    }

    @Override
    public Card spiceMerchant_treasureToTrash(MoveContext context) {
        for (Card card : context.getPlayer().getHand()) {
            for(Card trash : getTrashCards()) {
                if(trash.equals(card) && (card.is(Type.Treasure, this, context))) {
                    return card;
                }
            }
        }

        return null;
    }

    @Override
    public SpiceMerchantOption spiceMerchant_chooseOption(MoveContext context) {
        //TODO: better logic
        if(rand.nextBoolean()) 
            return SpiceMerchantOption.AddGoldAndBuy;
        else
            return SpiceMerchantOption.AddCardsAndAction;
    }

    @Override
    public Card[] embassy_cardsToDiscard(MoveContext context) {
        return controlPlayer.warehouse_cardsToDiscard(context);
    }

    @Override
    public Card[] cartographer_cardsFromTopOfDeckToDiscard(MoveContext context, Card[] cards) {
        ArrayList<Card> cardsToDiscard = new ArrayList<Card>();
        for(Card card : cards) {
            if(isTrashCard(card) || isOnlyVictory(card, context.getPlayer())) {
                cardsToDiscard.add(card);
            }
        }
        
        return cardsToDiscard.toArray(new Card[0]);
    }

    @Override
    public Card[] cartographer_cardOrder(MoveContext context, Card[] cards) {
        return cards;
    }
    
    @Override
    public boolean tunnel_shouldReveal(MoveContext context) {
        return true;
    }
    
    @Override
    public Card scheme_actionToPutOnTopOfDeck(MoveContext context, Card[] actions) {
        /* don't put prince cards back on top */
        if(actions == null || actions.length == 0) {
            return null;
        }
        
        int i = -1;
        int cost = -1;
        for(int index = 0; index < actions.length; index++) {
            if(actions[index].getCost(context) >= cost) {
                cost = actions[index].getCost(context);
                i = index;
            }
        }
        
        if (i > 0) {
            return actions[i];
        }
        else {
            return null;
        }
    }
    
    @Override
    public boolean trader_shouldGainSilverInstead(MoveContext context, Card card) {
        if(isTrashCard(card)) {
            return true;
        }
        
        return false;
    }

    @Override
    public Card trader_cardToTrash(MoveContext context) {
        if (context.getPlayer().getHand().size() == 0) {
            return null;
        }

        Card card = pickOutCard(context.getPlayer().getHand(), getTrashCards());
        if (card != null) 
            return card;
        
        return context.getPlayer().getHand().get(0);
    }

    @Override
    public boolean oracle_shouldDiscard(MoveContext context, Player player, ArrayList<Card> cards) {
        boolean discard = true;
        boolean copper = false;
        boolean costThree = false;
        for(Card c : cards) {
            if (c.equals(Cards.copper)) {
                copper = true;
            }

            if(isTrashCard(c) || isOnlyVictory(c, context.getPlayer())) {
                discard = false;
            }
            else if(   c.getCost(null) >= 5
                    || c.costPotion()
                    || c.is(Type.Prize, player)
                    || c.equals(Cards.madman)
                    || c.equals(Cards.mercenary)
                    || c.equals(Cards.spoils)) {
                discard = true;
                break;
            }
            else if( c.getCost(null) >= 3 ) {
                costThree = true;
            }
        }
        if (copper && costThree) {
            discard = true;
        }
        
        if(player == this) {
            discard = !discard;
        }
        return discard;
    }

    @Override
    public Card[] oracle_orderCards(MoveContext context, Card[] cards) {
        return cards;
    }
    
    @Override
    public boolean illGottenGains_gainCopper(MoveContext context) {
        return false;
    }

    @Override
    public Card haggler_cardToObtain(MoveContext context, int maxCost, int maxDebtCost, boolean potion) {
        if (maxCost < 0)
            return null;
        return bestCardInPlay(context, maxCost, false, maxDebtCost, potion, false, false, true, true, null);
    }
    
    @Override
    public Card[] inn_cardsToDiscard(MoveContext context) {
        ArrayList<Card> cardsToDiscard = new ArrayList<Card>();

        for (Card card : context.getPlayer().getHand()) {
            if (shouldDiscard(card, context)) {
                cardsToDiscard.add(card);
            }

            if (cardsToDiscard.size() == 2) {
                break;
            }
        }

        if (cardsToDiscard.size() < 2) {
            ArrayList<Card> handCopy = new ArrayList<Card>();
            for (Card card : context.getPlayer().getHand()) {
                handCopy.add(card);
            }

            for (Card card : cardsToDiscard) {
                handCopy.remove(card);
            }

            while (cardsToDiscard.size() < 2) {
                cardsToDiscard.add(handCopy.remove(0));
            }
        }

        return cardsToDiscard.toArray(new Card[0]);
    }
    
    @Override
    public boolean inn_shuffleCardBackIntoDeck(MoveContext context, Card card) {
        return true;
    }

    @Override
    public Card borderVillage_cardToObtain(MoveContext context, int maxCost) {
        return bestCardInPlay(context, maxCost, true);
    }

    @Override
    public Card farmland_cardToTrash(MoveContext context) {
        return controlPlayer.remodel_cardToTrash(context);
    }

    @Override
    public Card farmland_cardToObtain(MoveContext context, int exactCost, int debt, boolean potion) {
        return bestCardInPlay(context, exactCost, true, debt, potion, true);
    }

    @Override
    public Card stables_treasureToDiscard(MoveContext context) {
        return plaza_treasureToDiscard(context);
    }
    
    @Override
    public Card mandarin_cardToReplace(MoveContext context) {
        if (context.getActionsLeft() == 0) {
            for (Card card : context.getPlayer().getHand()) {
                if (card.is(Type.Action, context.getPlayer())) {
                    return card;
                }
            }
        }
        //TODO: better logic
        return Util.randomCard(context.getPlayer().getHand());
    }
    
    @Override
    public Card[] margrave_attack_cardsToKeep(MoveContext context) {
        return controlPlayer.militia_attack_cardsToKeep(context);
    }    
    
    @Override
    public Card rats_cardToTrash(MoveContext context) {
        ArrayList<Card> nonRatsChoices = new ArrayList<Card>();

        // Look for the low hanging fruit -- cards generally considered trash
        for (Card c : context.getPlayer().getHand()) {
            if (!c.equals(Cards.rats) && isTrashCard(c)) {
                return c;
            } else if (c.getKind() != Cards.Kind.Rats) {
                // Build a list of the cards we can trash
                nonRatsChoices.add(c);
            }
        }
        
        if (nonRatsChoices.size() > 1) {
            Collections.sort(nonRatsChoices, new CardCostComparator());
        }
        
        return nonRatsChoices.get(0);
    }
    
    @Override
    public boolean revealBane(MoveContext context) {
        return true;
    }
    
    @Override
    public PutBackOption selectPutBackOption(MoveContext context, List<PutBackOption> options) {
        /* don't put certain cards on top if needed - used to do Prince cards */
        Collections.sort(options);
        for(int i = 0; i < options.size(); i++) {
            return options.get(i);
        }
        return PutBackOption.None;
    }
    
    @Override
    public SquireOption squire_chooseOption(MoveContext context) {
        return SquireOption.AddActions;
    }
    
    @Override
    public Card altar_cardToTrash(MoveContext context) {
        Card card = pickOutCard(context.getPlayer().getHand(), getTrashCards());
        if (card == null) {
            card = lowestCard(context, context.getPlayer().getHand(), false);
        }

        return card;
    }

    @Override
    public Card altar_cardToObtain(MoveContext context) {
        return bestCardInPlay(context, 5, true);
    }

  @Override
    public boolean beggar_shouldDiscard(MoveContext context, Card responsible) {
        if (responsible.equals(Cards.pirateShip)) {
            return false;
        }
        return true;
    }

    @Override
    public Card armory_cardToObtain(MoveContext context) {
        return bestCardInPlay(context, 4, true);
    }

	@Override
	public Card squire_cardToObtain(MoveContext context) {
		ArrayList<Card> options = getAttackCardsLeft();
		
		if (options.size() > 0) {
			return Util.randomCard(options);
		} else {
			return null;
		}
	}

	@Override
	public boolean catacombs_shouldDiscardTopCards(MoveContext context, Card[] array) {
		int discards = 0;
		for (Card c : array) 
			if (shouldDiscard(c, context))
				discards++;
		
		return (discards > 1);
	}

	@Override
	public Card catacombs_cardToObtain(MoveContext context, int maxCost) {
		return bestCardInPlay(context, maxCost, true);
	}

	@Override
	public CountFirstOption count_chooseFirstOption(MoveContext context) {
        if (getCurrencyTotal(context) < 6) return Player.CountFirstOption.GainCopper;
        
        return Player.CountFirstOption.PutOnDeck;
	}

	@Override
	public CountSecondOption count_chooseSecondOption(MoveContext context) {
		if (game.pileSize(Cards.colony) > 3 || game.pileSize(Cards.province) > 3)
			return Player.CountSecondOption.Coins;
		else
			return Player.CountSecondOption.GainDuchy;
	}

	@Override
	public Card[] count_cardsToDiscard(MoveContext context) {
        return lowestCards(context, hand, 2, true);
	}

	@Override
	public Card count_cardToPutBackOnDeck(MoveContext context) {
		return Util.randomCard(hand);
	}
	
	@Override
	public Card forager_cardToTrash(MoveContext context) {
		return lowestCard(context, context.getPlayer().getHand(), false);
	}
	@Override
	public Card deathCart_actionToTrash(MoveContext context)
	{
		for (Card c : context.player.hand)
		{
			if (c.is(Type.Ruins, context.player)) {
				return c;
			}
		}
		for (Card c : context.player.hand)
		{
			if (c.is(Type.Action, context.player) && c.getCost(context) <= Cards.deathCart.getCost(context)) {
				return c;
			}
		}
		return null;
	}

	@Override
	public GraverobberOption graverobber_chooseOption(MoveContext context) {
		
		boolean trashContainsValidCard = false;
		
		for (Card c : context.game.trashPile) {
			if (!c.costPotion() && c.getCost(context) >= 3 && c.getCost(context) <= 6) {
				trashContainsValidCard = true;
				break;
			}
		}
		
		if (trashContainsValidCard) {
			return GraverobberOption.GainFromTrash;
		} else {
			return GraverobberOption.TrashActionCard;
		}
	}

	@Override
	public Card graverobber_cardToGainFromTrash(MoveContext context) {
		ArrayList<Card> options = new ArrayList<Card>();
		for (Card c : game.trashPile) {
			if (!c.costPotion() && c.getCost(context) >= 3 && c.getCost(context) <= 6) {
				options.add(c);
			}
		}
		return Util.randomCard(options);
	}

	@Override
	public Card graverobber_cardToTrash(MoveContext context) {
		CardList ac = new CardList(controlPlayer, getPlayerName(false));
		for (Card c : context.getPlayer().getHand()) {
			if (c.is(Type.Action, context.getPlayer())) {
				ac.add(c);
			}
		}
		
		if (ac.size() > 0) {
	    	Card card = pickOutCard(ac, getTrashCards());
	    	if (card == null) {
	    		card = lowestCard(context, ac, false);
	    	}
	    	return card;
		} 
		return null;
	}

	@Override
	public Card graverobber_cardToReplace(MoveContext context, int maxCost, int maxDebt, boolean potion) {
		return bestCardInPlay(context, maxCost, false, maxDebt, potion, true);
	}

	@Override
	public HuntingGroundsOption huntingGrounds_chooseOption(MoveContext context) {
		return HuntingGroundsOption.GainDuchy;
	}

	@Override
	public boolean ironmonger_shouldDiscard(MoveContext context, Card card) {
		if (card.equals(Cards.copper) || card.equals(Cards.masterpiece)) {
			return true;
		}
		return this.shouldDiscard(card, context);
	}

	@Override
	public Card junkDealer_cardToTrash(MoveContext context) {
        if (context.getPlayer().getHand().size() == 0) {
            return null;
        }

        Card card = pickOutCard(context.getPlayer().getHand(), getTrashCards());
    	if (card != null) 
    		return card;
        
        return context.getPlayer().getHand().get(0);
	}

	@Override
	public boolean marketSquare_shouldDiscard(MoveContext context, Card reactionCard) {
		return true;
	}

	@Override
	public Card mystic_cardGuess(MoveContext context, ArrayList<Card> cardList) {
		if (context.getPlayer().isStashOnDeck())
			return Cards.stash;
	    return Cards.silver;
	}

	@Override
	public boolean scavenger_shouldDiscardDeck(MoveContext context) {
		return true;
	}

	@Override
	public Card scavenger_cardToPutBackOnDeck(MoveContext context) {
		ArrayList<Card> localDiscard = Util.copy(discard);
		Iterator<Card> it = localDiscard.iterator();
		while (it.hasNext()) {
			Card c = it.next();
			if (isOnlyVictory(c, this))
				it.remove();
		}
		return highestCard(context, localDiscard);
	}

	@Override
	public Card[] storeroom_cardsToDiscardForCards(MoveContext context) {
        ArrayList<Card> cards = new ArrayList<Card>();
        for (Card card : context.getPlayer().getHand()) {
            if ((!(card.is(Type.Action, context.getPlayer())) && !(card.is(Type.Treasure, context.getPlayer(), context))) || card.equals(Cards.cellar) || card.equals(Cards.storeroom) || card.equals(Cards.copper)) {
                cards.add(card);
            }
        }

        if (context.getActionsLeft() == 0) {
            for (Card c : context.getPlayer().getHand()) {
                if ((c.is(Type.Action, context.getPlayer()))) {
                    cards.add(c);
                }
            }
        }
        
        return cards.toArray(new Card[0]);
	}

	@Override
	public Card[] storeroom_cardsToDiscardForCoins(MoveContext context) {
        ArrayList<Card> cards = new ArrayList<Card>();
        for (Card card : context.getPlayer().getHand()) {
            if ((!(card.is(Type.Action, context.getPlayer())) && !(card.is(Type.Treasure, context.getPlayer(), context))) || card.equals(Cards.cellar) || card.equals(Cards.storeroom) || card.equals(Cards.copper)) {
                cards.add(card);
            }
        }

        if (context.getActionsLeft() == 0) {
            for (Card c : context.getPlayer().getHand()) {
                if ((c.is(Type.Action, context.getPlayer()))) {
                    cards.add(c);
                }
            }
        }
        
        return cards.toArray(new Card[0]);
	}

	@Override
	public Card procession_cardToPlay(MoveContext context) {
		for (Card c : context.getPlayer().getHand()) {
            if(c.is(Type.Action, context.getPlayer()) && !c.is(Type.Duration, context.getPlayer())) {
                return c;
            }
        }
        
        return null;
	}

	@Override
	public Card procession_cardToGain(MoveContext context, int exactCost, int debt, boolean potion) {
		return bestCardInPlay(context, exactCost, true, debt, potion, true, false, true);
	}

	@Override
	public Card rebuild_cardToPick(MoveContext context, ArrayList<Card> cardList) {
		if (context.game.isColonyInGame())
			return Cards.colony;
		else
			return Cards.province;
	}

	@Override
	public Card rebuild_cardToGain(MoveContext context, int maxCost, int maxDebt, boolean costPotion) {
		ArrayList<Card> cards = new ArrayList<Card>();
		for (Card c: context.getCardsInGame(GetCardsInGameOptions.TopOfPiles, true, Type.Victory)) {
			if (c.getCost(context) <= maxCost && c.getDebtCost(context) <= maxDebt && (!c.costPotion() || costPotion) && !game.isPileEmpty(c) && Cards.isSupplyCard(c)) {
				cards.add(c);
			}
		}
		return (cards.size() == 0) ? null : this.getBestVictoryCard(context, cards.toArray(new Card[0]));
	}

	@Override
	public Card rogue_cardToGain(MoveContext context) {
		ArrayList<Card> options = new ArrayList<Card>();
		for (Card c : game.trashPile) {
			if (!c.costPotion() && c.getCost(context) >= 3 && c.getCost(context) <= 6) {
				options.add(c);
			}
		}
		Card ret = Util.randomCard(options);
		if (ret.equals(Cards.masterpiece)) {
			if (options.contains(Cards.silver))
				ret = Cards.silver;
			if (options.contains(Cards.vault))
				ret = Cards.vault;
			if (options.contains(Cards.gold))
				ret = Cards.gold;
		}
		if (ret.equals(Cards.silver) || ret.equals(Cards.loan)) {
			if (options.contains(Cards.vault))
				ret = Cards.vault;
			if (options.contains(Cards.gold))
				ret = Cards.gold;
		}
		if (ret.equals(Cards.contraband) || ret.equals(Cards.cache)) {
			if (options.contains(Cards.gold))
				ret = Cards.gold;
		}
		return ret;
	}

	@Override
	public Card rogue_cardToTrash(MoveContext context, ArrayList<Card> canTrash) {
		return this.lowestCards(context, canTrash, 1, false)[0];
	}

	@Override
	public Card counterfeit_cardToPlay(MoveContext context) {
		//it is important to return a card from hand. Don't use return (TreasureCard) Cards.spoils;
		if (context.getPlayer().getHand().contains(Cards.spoils)) {
			return context.getPlayer().getHand().get(Cards.spoils);
		}
		if (context.getPlayer().getHand().contains(Cards.copper)) {
			return context.getPlayer().getHand().get(Cards.copper);
		}
		return null;
	}
	
	@Override
	public Card pillage_opponentCardToDiscard(MoveContext context, ArrayList<Card> handCards)
	{
		Card cardToDiscard = null;

		ArrayList<Card> goodCards = new ArrayList<Card>();
    	for (Card c : handCards)
    		if (c.is(Type.Treasure, context.getPlayer(), context) || c.is(Type.Action, context.getPlayer()))
    			goodCards.add(c);

    	if (goodCards.size() > 0) {
        	cardToDiscard = Util.getMostExpensiveCard(goodCards.toArray(new Card[0]));
		}

    	if (cardToDiscard == null) {
			cardToDiscard = Util.randomCard(handCards);
		}
		
		return cardToDiscard;
	}
	
	@Override
	public boolean hovel_shouldTrash(MoveContext context)
	{
		return true;
	}
	
	@Override
	public GovernorOption governor_chooseOption(MoveContext context) {
		return GovernorOption.AddCards;
	}
	
	@Override
    public Card governor_cardToTrash(MoveContext context) {
		if (context.getPlayer().getHand().size() == 0) {
            return null;
        }

        Card card = pickOutCard(context.getPlayer().getHand(), getTrashCards());
        if (card != null) {
            return card;
        }
        for (Card c : context.getPlayer().getHand()) {
            if(c.is(Type.Victory, context.getPlayer())) {
                continue;
            }
            
            for(Card avail : context.getCardsInGame(GetCardsInGameOptions.TopOfPiles, true)) {
                if(avail.getCost(context) == c.getCost(context) + 1 && context.isCardOnTop(avail) && !avail.costPotion()) {
                    return c;
                }
            }
        }

        return card;
    }

    @Override
    public Card governor_cardToObtain(MoveContext context, int exactCost, int debt, boolean potion) {
    	return bestCardInPlay(context, exactCost, true, debt, potion, true);
    }
    
    @Override
    public Card envoy_cardToDiscard(MoveContext context, Card[] cards) {
    	// build list of "good" cards
		CardList cl = new CardList(context.getPlayer(), context.getPlayer().getPlayerName());
    	Player p = context.getPlayer();
        
        Card copper = null;
    	for(Card card : cards) {
    		if (!isOnlyVictory(card, p) && !card.is(Type.Curse, p) && !isTrashCard(card) && !(context.getActions() == 0 && (card.is(Type.Action, p)))) {
    			cl.add(card);
			}
    		if (card.equals(Cards.copper)) {
                copper = card;
    		}
    	}

    	// not enough to choose from
    	if (cl.size() == 0) {
    		if (copper != null) {
                return copper;
    		}
    		return cards[0];
    	} else if (cl.size() == 1) {
    		return cl.get(0);
    	}
		cards = cl.sort(new Util.CardCostComparatorDesc());

    	// pick out mean cards and big treasure
    	if (cl.contains(Cards.saboteur)) {
			return cl.get(Cards.saboteur);
		} else if (cl.contains(Cards.platinum)) {
			return cl.get(Cards.platinum);
		} else if (cl.contains(Cards.prince)) {
			return cl.get(Cards.prince);
		} else if (cl.contains(Cards.possession)) {
			return cl.get(Cards.possession);
		} else if (game.pileSize(Cards.curse) > 0 && !this.hand.contains(Cards.moat) && !this.hand.contains(Cards.watchTower)
				&& (cl.contains(Cards.witch) || cl.contains(Cards.seaHag) || cl.contains(Cards.torturer))) {
			if (cl.contains(Cards.witch)) return cl.get(Cards.witch);
			if (cl.contains(Cards.seaHag)) return cl.get(Cards.seaHag);
			if (cl.contains(Cards.torturer)) return cl.get(Cards.torturer);
		}

    	for (Card card : cl) {
			if (card.is(Type.Prize, context.player)) {
				return card;
			}
		}
    	
    	if (!this.hand.contains(Cards.moat)) {
        	for (Card card : cl) {
    			if (card.is(Type.Attack, context.player)) {
					return card;
				}
    		}
    	}
    	
		if (cl.contains(Cards.gold)) {
			return cl.get(Cards.gold);
		}
		
		Card[] left = cl.sort(new Util.CardCostComparatorDesc());
        return left[0];
    }
    
    @Override
    public int stash_chooseDeckPosition(MoveContext context, Card responsible, int deckSize, int numStashes, int cardsToDraw) {
    	if (responsible == null) {
    		if (numStashes <= cardsToDraw)
    			return 0;
    		return cardsToDraw;
    	}
    	
    	if (context.attackedPlayer == this && !Cards.margrave.equals(responsible)
    			&& !Cards.soothsayer.equals(responsible))
    		return cardsToDraw;
    	if (Cards.vagrant.equals(responsible)
    			|| Cards.doctor.equals(responsible)
    			|| Cards.herald.equals(responsible)
    			|| Cards.envoy.equals(responsible)
				|| Cards.advisor.equals(responsible)
				|| Cards.secretChamber.equals(responsible)
				|| Cards.tribute.equals(responsible)) {
    		return cardsToDraw;
    	}
    		
    	return 0;
    }
    
    @Override
    public boolean sauna_shouldPlayAvanto(MoveContext context) {
    	return true;
    }
    
    @Override
    public Card sauna_cardToTrash(MoveContext context) {
    	return pickOutCard(context.getPlayer().getHand(), getTrashCards());
    }
    
    @Override
    public boolean avanto_shouldPlaySauna(MoveContext context) {
    	return true;
    }
    
    @Override
    public Card dismantle_cardToTrash(MoveContext context) {
    	CardList hand = context.getPlayer().getHand();
    	//favor golds for trashing, then estates
    	Card card = pickOutCard(hand, new Card[]{Cards.gold, Cards.estate});
    	if (card != null) 
            return card;
    	    	
    	if (card == null) {
        	card = lowestCard(context, hand, false);
        }
    	return card;
    }
    
    @Override
    public Card captain_cardToPlay(MoveContext context) {
    	if (context.getPlayer().getHand().contains(Cards.treasureMap) 
    			&& !game.isPileEmpty(Cards.treasureMap)
    			&& Cards.treasureMap.getCost(context) <= 4) {
    		return Cards.treasureMap;
    	}
    	return bestCardInPlay(context, 4, false, 0, false, true, true, false, true, null, GetCardsInGameOptions.TopOfPiles, false, false);
    }
    
    @Override
    public Card[] church_cardsToSetAside(MoveContext context) {
    	//TODO: better logic - Which cards to set aside for next turn
        return null;
    }
    
    @Override
    public Card church_cardToTrash(MoveContext context) {
    	return pickOutCard(context.getPlayer().getHand(), getTrashCards());
    }
    
    @Override
    public Card dismantle_cardToObtain(MoveContext context, int maxCost, int maxDebtCost, boolean potion) {
    	if (maxCost < 0)
            return null;
        return bestCardInPlay(context, maxCost, false, maxDebtCost, potion, false, false, true, true, null);
    }

	@Override
	public boolean survivors_shouldDiscardTopCards(MoveContext context, Card[] array) {
        ArrayList<Card> cards = new ArrayList<Card>();
        for(int i=0; i < array.length; i++) {
            if(array[i] != null) {
                cards.add(array[i]);
            }
        }
	    return oracle_shouldDiscard(context, this, cards);
/*	    
        // Discard them if there is more than 1 victory card
        int victoryCount = 0;
        for (Card card : array) {
            if (shouldDiscard(card)) {
                victoryCount++;
            }
        }
        return (victoryCount > 1);
*/        
	}

	@Override
	public Card[] survivors_cardOrder(MoveContext context, Card[] array) {
		return array;
	}

	@Override
	public boolean cultist_shouldPlayNext(MoveContext context) {
		return true;
	}
	
	@Override
    public Card[] urchin_attack_cardsToKeep(MoveContext context) 
	{
		// Using the Militia discard logic for now...
		
        ArrayList<Card> keepers = new ArrayList<Card>();
        ArrayList<Card> discards = new ArrayList<Card>();
        
        // Just add in the non-victory cards...
        for (Card card : context.attackedPlayer.getHand()) {
            if (!shouldDiscard(card, new MoveContext(context.game, context.attackedPlayer))) {
                keepers.add(card);
            } else {
            	discards.add(card);
            }
        }

        while (keepers.size() < 4) {
        	keepers.add(discards.remove(0));
        }

        // Still more than 4? Remove all but one action...
        while (keepers.size() > 4) {
            int bestAction = -1;
            boolean removed = false;
            for (int i = 0; i < keepers.size(); i++) {
                if (keepers.get(i).is(Type.Action, context.getPlayer())) {
                    if (bestAction == -1) {
                        bestAction = i;
                    } else {
                        if(keepers.get(i).getCost(context) > keepers.get(bestAction).getCost(context)) {
                            keepers.remove(bestAction);
                            bestAction = i;
                        }
                        else {
                            keepers.remove(i);
                        }
                        removed = true;
                        break;
                    }
                }
            }
            if (!removed) {
                break;
            }
        }

        // Still more than 4? Start removing copper...
        while (keepers.size() > 4) {
            boolean removed = false;
            for (int i = 0; i < keepers.size(); i++) {
                if (keepers.get(i).equals(Cards.copper)) {
                    keepers.remove(i);
                    removed = true;
                    break;
                }
            }
            if (!removed) {
                break;
            }
        }

        // Still more than 4? Start removing silver...
        while (keepers.size() > 4) {
            boolean removed = false;
            for (int i = 0; i < keepers.size(); i++) {
                if (keepers.get(i).equals(Cards.silver)) {
                    keepers.remove(i);
                    removed = true;
                    break;
                }
            }
            if (!removed) {
                break;
            }
        }

        while (keepers.size() > 4) {
            keepers.remove(0);
        }

        return keepers.toArray(new Card[0]);
    }
	
	@Override
	public boolean urchin_shouldTrashForMercenary(MoveContext context, Card responsible)
	{
		return true;
	}
	
	@Override
	public Card[] mercenary_cardsToTrash(MoveContext context) {
		return pickOutCards(context.getPlayer().getHand(), 2, getTrashCards());
	}
	
    @Override
    public Card[] mercenary_attack_cardsToKeep(MoveContext context) {
        return controlPlayer.militia_attack_cardsToKeep(context);
    }

	@Override
	public Card hermit_cardToTrash(MoveContext context, ArrayList<Card> cardList, int nonTreasureCountInDiscard) 
	{	
		CardList cl = new CardList(controlPlayer, getPlayerName(false));
		for (Card c : cardList) {
			if (c.is(Type.Action, context.getPlayer())) {
				cl.add(c);
			}
		}
		return pickOutCard(cl, getTrashCards());
	}
	
	@Override
	public Card hermit_cardToGain(MoveContext context)
	{
		return bestCardInPlay(context, 3, false, false, true);
	}
	
	@Override
	public boolean madman_shouldReturnToPile(MoveContext context)
	{
		return true;
	}
	
	@Override
	public Card[] dameAnna_cardsToTrash(MoveContext context) {
		return pickOutCards(context.getPlayer().getHand(), 2, getTrashCards());
	}

	@Override
	public Card knight_cardToTrash(MoveContext context, ArrayList<Card> canTrash) {
		return this.lowestCards(context, canTrash, 1, false)[0];
	}

	@Override
	public Card[] sirMichael_attack_cardsToKeep(MoveContext context) {
		return controlPlayer.militia_attack_cardsToKeep(context);	
	}

	@Override
	public Card dameNatalie_cardToObtain(MoveContext context) {
        return bestCardInPlay(context, 3, false);
	}

    @Override
    public Card bandOfMisfits_actionCardToPlay(MoveContext context, int maxCost) {
    	if (context.getPlayer().getHand().contains(Cards.treasureMap) 
    			&& !game.isPileEmpty(Cards.treasureMap)
    			&& Cards.treasureMap.getCost(context) <= maxCost) {
    		return Cards.treasureMap;
    	}
    	return bestCardInPlay(context, maxCost, false, 0, false, true, true, true, true, null, GetCardsInGameOptions.TopOfPiles, true, false);
    }

    @Override
    public Card taxman_treasureToTrash(MoveContext context) {
        ArrayList<Card> handCards = context.getPlayer().getTreasuresInHand(context);
        Collections.sort(handCards, new CardValueComparator());
        while (handCards.remove(Cards.spoils));

        HashSet<Integer> treasureCardValues = new HashSet<Integer>();
        for (Card card : context.getCardsInGame(GetCardsInGameOptions.TopOfPiles, true, Type.Treasure)) {
            if (Cards.isSupplyCard(card) && context.isCardOnTop(card))
                treasureCardValues.add(card.getCost(context));
        }

        ArrayList<Card> ret = new ArrayList<Card>();
        for (int i = 0; i < handCards.size(); i++) {
            Card card = handCards.get(i);
            if (treasureCardValues.contains(card.getCost(context) + 3))
                return card;
            if (treasureCardValues.contains(card.getCost(context) + 2) || treasureCardValues.contains(card.getCost(context) + 1))
            	ret.add(card);
        }

        if (ret.size() > 0)
            return ret.get(0);

        return null;
    }
    
    @Override
    public Card taxman_treasureToObtain(MoveContext context, int cost, int debt, boolean potion) {
        Card newCard = null;
        int newCost = -1;
        for (Card card : context.getCardsInGame(GetCardsInGameOptions.TopOfPiles, true, Type.Treasure)) {
        	int cardCost = card.getCost(context);
            if (Cards.isSupplyCard(card) && context.isCardOnTop(card)
            		&& cardCost <= cost && cardCost >= newCost && card.getDebtCost(context) <= debt
            		&& (potion || !card.costPotion())) {
            		newCard = card;
            		newCost = cardCost;
            }
        }

        return newCard;
    }
    
    @Override
    public Card plaza_treasureToDiscard(MoveContext context) {
        for (Card card : context.getPlayer().getHand()) {
            for(Card trash : getTrashCards()) {
                if(trash.equals(card) && (card.is(Type.Treasure, this, context))) {
                    return card;
                }
            }
        }
        
        if (context.getPlayer().getHand().contains(Cards.loan)) {
            return context.getPlayer().fromHand(Cards.loan);        	
        }
        if (context.getPlayer().getHand().contains(Cards.illGottenGains)) {
            return context.getPlayer().fromHand(Cards.illGottenGains);        	
        }
        
        if (context.getPlayer().isAi() && Game.rand.nextBoolean() && context.getPlayer().getHand().contains(Cards.silver)) {
            return context.getPlayer().fromHand(Cards.silver);
        }

        return null;
    }
    
    @Override
    public int numGuildsCoinTokensToSpend(MoveContext context, int coinTokenTotal, boolean butcher)
    {
    	if (butcher)
            return 0;
    	
    	if (context.player.isPossessed() && controlPlayer.isAi())
    		return coinTokenTotal;
    	
    	int gold = context.getCoinAvailableForBuy();
    	if(getMinusOneCoinToken())
    		gold--;
    	int coinTokenToSpend = 0;
    	
        if(game.isValidBuy(context, Cards.colony, gold + coinTokenTotal)) {
        	coinTokenToSpend = Math.max(0, Cards.colony.getCost(context) - gold);
            if( !(   game.isValidBuy(context, Cards.platinum, gold + coinTokenTotal)
              	  && turnCount < midGame
              	  && coinTokenToSpend == 2) ) {
	            if (coinTokenToSpend <= coinTokenTotal)
	            	return coinTokenToSpend;
            }
        }
        
        if(game.isValidBuy(context, Cards.platinum, gold + coinTokenTotal) && turnCount < midGame) {
        	/* strategy doesn't match to every AI. Sometimes they buy a province with 9 gold, eg. Patrick */  
        	coinTokenToSpend = Math.max(0, Cards.platinum.getCost(context) - gold);
            if (coinTokenToSpend <= coinTokenTotal)
            	return coinTokenToSpend;
        }
        
        if(game.isValidBuy(context, Cards.province, gold + coinTokenTotal)) {
        	coinTokenToSpend = Math.max(0, Cards.province.getCost(context) - gold);
            if (   coinTokenToSpend <= coinTokenTotal
            	&& (coinTokenToSpend == 1 || turnCount >= midGame))
            	return coinTokenToSpend;
        }

        return 0;        
    }
    
    @Override
    public int numDebtTokensToPayOff(MoveContext context) {
    	return Math.min(context.getCoins(), context.getPlayer().getDebtTokenCount());
    }
    
    @Override
    public Card butcher_cardToTrash(MoveContext context) {
        if (context.getPlayer().getHand().size() == 0) {
            return null;
        }
        
        if (context.getPlayer().getHand().size() == 1) {
            return context.getPlayer().getHand().get(0);
        }

        for (Card c : context.getPlayer().getHand()) {
            if(c.equals(Cards.curse)) {
                return c;
            }
        }
        
        for (Card c : context.getPlayer().getHand()) {
            if(   isTrashCard(c)
               /*trashing copper doesn't help because you have to take a new one*/
               && (!c.equals(Cards.copper) || context.getPlayer().getHand().contains(Cards.marketSquare))) {
                return c;
            }
        }
        
        /*dead code???*/
        for (Card c : context.getPlayer().getHand()) {
            if(c.is(Type.Victory, context.getPlayer())) {
                continue;
            }
        }
        
        return null;
    }
    
    @Override
    public Card butcher_cardToObtain(MoveContext context, int maxCost, int maxDebt, boolean potion)
    {
        return bestCardInPlay(context, maxCost, false, maxDebt, potion, true);
    }
    
    @Override
    public Card advisor_cardToDiscard(MoveContext context, Card[] cards) 
    {
        return envoy_cardToDiscard(context, cards);
    }
    
    @Override
    public Card journeyman_cardToPick(MoveContext context, List<Card> cardList) 
    {
        // TODO: Implement
        return Cards.estate;
    }
    
    @Override
    public int amountToOverpay(MoveContext context, Card card)
    {
        int availableAmount = context.getCoinAvailableForBuy();
        if (availableAmount <= 0) {
            return 0;
        }
        if (   card.equals(Cards.masterpiece)
            || card.equals(Cards.doctor) ) {
        	return availableAmount;
        }
        if (card.equals(Cards.farrier) && context.getBuysLeft() == 0) {
            return availableAmount;
        }
        if (card.equals(Cards.infirmary) && context.getBuysLeft() == 0) {
            return Math.min(availableAmount, 2);
        }
        // TODO: Implement stonemason, herald
        return 0;
    }
    
    @Override
    public int overpayByPotions(MoveContext context, int availablePotions)
    {
        // TODO: Implement stonemason
        return 0;
    }
    
    @Override
    public Card stonemason_cardToTrash(MoveContext context)
    {
    	Player p = context.getPlayer();
        if (p.getHand().size() == 0) {
            return null;
        }
        
        if (p.getHand().size() == 1) {
            return p.getHand().get(0);
        }

        //trash platinum to get 2 provinces
        for (Card c : p.getHand()) {
        	if(c.getCost(null) > 8 && !c.is(Type.Victory, p)) {
        		return c;
        	}
        }
        
        ArrayList<Card> trashCards = new ArrayList<Card>();
        for(Card c : getTrashCards()) {
        	if (c.getCost(null) == 0) {
        		trashCards.add(c);
        	}
        }
        Card card = pickOutCard(p.getHand(), trashCards.toArray(new Card[0]));
        
        if (card == null) {
        	card = lowestCard(context, p.getHand(), false);
        }
        
        return card;
    }
    
    @Override
    public Card stonemason_cardToGain(MoveContext context, int maxCost, int maxDebt, boolean potion)
    {
        return bestCardInPlay(context, maxCost, false, maxDebt, potion, false, true, true, true, null);
    }
    
    @Override
    public Card stonemason_cardToGainOverpay(MoveContext context, int overpayAmount, boolean potion)
    {
        return bestCardInPlay(context, overpayAmount, true, potion, true);
    }
    
    @Override
    public Card doctor_cardToPick(MoveContext context, List<Card> cardList) 
    {
    	if (cardList != null) {
    		if (cardList.contains(Cards.curse)) {
    			return Cards.curse;    		
    		}
	    	if (cardList.contains(Cards.estate)) {
	            return Cards.estate;    		
	    	}
    	}
        return Cards.copper;
    }
    
    @Override
    public ArrayList<Card> doctor_cardsForDeck(MoveContext context, ArrayList<Card> cards)
    {
        return cards;
    }
    
    @Override
    public DoctorOverpayOption doctor_chooseOption(MoveContext context, Card card) 
    {
        DoctorOverpayOption doo = DoctorOverpayOption.PutItBack;
        
        if (shouldDiscard(card, context)) {
            doo = DoctorOverpayOption.DiscardIt;        
        }
            
        for (Card trashCard : getTrashCards())
        {
            if (trashCard.equals(card))
            {
                doo = DoctorOverpayOption.TrashIt;
            }
        }

        if (card.equals(Cards.fortress) && context.getActions() > 0) {
            doo = DoctorOverpayOption.TrashIt;
        }
        
        return doo;
    }
    
    public Card herald_cardTopDeck(MoveContext context, Card[] cardList)
    {
        Card cardToReturn = null;
        
        if (cardList.length > 0)
        {
            cardToReturn = cardList[0];
        }
        
        for (Card c : cardList)
        {
            if (!shouldDiscard(c, context) && !c.equals(Cards.copper))
            {
                cardToReturn = c;
                break;
            }
        }
        
        return cardToReturn;
    }

    /*Adventures*/
    @Override
    public AmuletOption amulet_chooseOption(MoveContext context) {
        if (getCoinEstimate(context) + 1 >= Cards.province.getCost(context)) {
            return AmuletOption.AddGold;
        }
        int num = Math.min(1, context.getPlayer().getHand().size());
        if (num > 0) {
            Card[] cards = pickOutCards(context.getPlayer().getHand(), num, getTrashCards());
            if (cards != null && cards.length >= num) {
                return AmuletOption.TrashCard;        
            }
        }
        return AmuletOption.GainSilver;
    }

    @Override
    public Card amulet_cardToTrash(MoveContext context) {
        return pickOutCard(context.getPlayer().getHand(), getTrashCards());
    }

    @Override
    public Card[] artificer_cardsToDiscard(MoveContext context) {
        return pickOutCards(context.getPlayer().getHand(), context.getPlayer().getHand().size(), getTrashCards());
    }

    public Card artificer_cardToObtain(MoveContext context, int cost) {
        return bestCardInPlay(context, cost, true, 0, false, false);
    }
    
    public Card call_whenGainCardToCall(MoveContext context, Card gainedCard, Card[] possibleCards) {
    	// only possible card to call here is Duplicate
    	for (Card c : possibleCards) {
    		if (!(c == null || c.equals(Cards.duplicate)))
    			return c;
    	}
    	// Don't call if we can't gain a copy 
    	if (!Cards.isSupplyCard(gainedCard)) return null;
    	CardPile pile = context.game.getPile(gainedCard);
    	if (game.isPileEmpty(gainedCard) || !gainedCard.equals(pile.topCard())) {
    		return null;
    	}
    	
    	//don't duplicate trash
    	for (Card c : getTrashCards()) {
    		if (c.equals(gainedCard))
    			return null;
    	}
    	//TODO: duplicate only good stuff
    	if (possibleCards.length > 0)
    		return possibleCards[0];
    	return null;
    }
    
    public Card call_whenActionResolveCardToCall(MoveContext context, Card resolvedAction, Card[] possibleCards) {
    	// Check coin of the Realm first
    	boolean hasMoreActionsLeft = false;
    	for (Card c : getHand()) {
    		if (c.is(Type.Action, context.getPlayer())) {
    			hasMoreActionsLeft = true;
    		}
    	}
    	for (Card c : possibleCards) {
    		if (c == null) continue;
    		if (c.equals(Cards.coinOfTheRealm) && context.getActions() == 0 && hasMoreActionsLeft) {
    			return c;
    		}
    	}
    	// Royal Carriage our strongest action card
    	Card bestAction = getBestActionCard(getHand(), context);
    	if (bestAction != null) {
	    	for (Card c : possibleCards) {
	    		if (c == null) continue;
	    		if (c.equals(Cards.royalCarriage) && resolvedAction.equals(bestAction)) {
	        		return c;
	        	}
	    	}
    	}
    	return null;
    }
    
    @Override
    public Card call_whenTurnStartCardToCall(MoveContext context, Card[] possibleCards) {
    	CardList hand = context.getPlayer().getHand();
    	int coins = getCoinEstimate(context);
    	for (Card c : possibleCards) {
    		if (c == null) continue;
    		if (c.equals(Cards.ratcatcher) &&
    				pickOutCard(hand, getTrashCards()) != null) {
    			return c;
    		} else if (c.equals(Cards.teacher)) {
    			if (!getUnplacedTokens(context).isEmpty()) {
    				return c;
    			}
    		} else if (c.equals(Cards.transmogrify)) {
    			//TODO: when to call Transmogrify - currently always
    			return c;
    		}
    	}
    	
    	// Guide logic - want to call Guide after any Ratcatchers
    	for (Card c : possibleCards) {
    		if (c == null) continue;
    		if (c.equals(Cards.guide)) {
    			if (coins < Cards.gold.getCost(context) && hand.contains(Cards.tunnel)) {
    				return c;
    			}
    			
    			//use guide to cycle faster if have Travellers in deck
    			boolean handHasTraveller = false;
    			for (Card handCard : hand) {
    				if (handCard.is(Type.Traveller, context.getPlayer())) {
    					handHasTraveller = true;
    					break;
    				}
    			}
    			if (!handHasTraveller) {
    				for (Card card : context.getPlayer().getDistinctCards()) {
    					if (card.is(Type.Traveller, context.getPlayer())) {
    						return c;
    					}
    				}
    			}
    			
    			//use guide if have bad hand
    			//TODO: better rules around what constitutes a bad hand
    			if (coins < 4 || hand.size() < 5) {
    				return c;
    			}
    		}
    	}
    	
    	//Transmogrify - always call after Guide
    	for (Card c : possibleCards) {
    		if (c == null) continue;
    		if (c.equals(Cards.transmogrify)) {
    			//TODO: when to call Transmogrify - currently always
    			return c;
    		}
    	}
    	
    	return null;
    }

    private Card getBestActionCard(CardList hand, MoveContext context) {
    	int highestCost = -1;
    	Card bestCard = null;
		for (Card c : getDistinctCards()) {
			if (c.is(Type.Action, context.getPlayer())) {
				int cost = c.getCost(context);
				if (cost > highestCost) {
					highestCost = cost;
					bestCard = c;
				}
			}
		}
		return bestCard;
	}
    
    @Override
    public Card disciple_cardToPlay(MoveContext context) {
    	//TODO better logic
        for (Card c : context.getPlayer().getHand()) {
            if(c.is(Type.Action, context.getPlayer())) {
                return c;
            }
        }
        return null;
    }
    
    @Override
    public Card fugitive_cardToDiscard(MoveContext context) {
    	return lowestCard(context, context.getPlayer().getHand(), true);
    }

	@Override
    public Card[] gear_cardsToSetAside(MoveContext context) {
        ArrayList<Card> cards = new ArrayList<Card>();
        for (Card card : context.getPlayer().getHand()) {
            if (context.getActionsLeft() == 0 && card.is(Type.Action, context.getPlayer())) {
                cards.add(card);
            }
        }

        return cards.toArray(new Card[0]);
    }
	
	@Override
	public Card hero_treasureToObtain(MoveContext context) {
		Card newCard = null;
        float highestUtility = -1;
        float potionUtility = 2.5f;
        for (Card card : context.getCardsInGame(GetCardsInGameOptions.TopOfPiles, true, Type.Treasure)) {
        	float utility = card.getCost(context) + (card.costPotion() ? potionUtility : 0);
            if (Cards.isSupplyCard(card) 
            		&& context.isCardOnTop(card)
            		&& utility >= highestUtility) {
                newCard = card;
                highestUtility = utility;
            }
        }
        return newCard;
	}
    
    public Card messenger_cardToObtain(MoveContext context) {
    	return bestCardInPlay(context, 4, true);
    }
    
    public boolean messenger_shouldDiscardDeck(MoveContext context) {
    	return true;
    }

    @Override
    public boolean miser_shouldTakeTreasure(MoveContext context) {
        if (getMiserTreasure() == 0) {
            return false;
        }
        
        if (!hand.contains(Cards.copper)) {
            return true;
        }

        if (getCoinEstimate(context) >= 9) {//one copper goes to the tavern mat
            return false;
        }
        
        if (getCoinEstimate(context) + getMiserTreasure() >= 8) {
            return true;
        }
        return false;
    }
    
    @Override
    public Card ratcatcher_cardToTrash(MoveContext context) {
    	Card toTrash = pickOutCard(context.getPlayer().getHand(), getTrashCards());
    	if (toTrash == null) {
    		toTrash = lowestCard(context, getHand(), false);
    	}
    	return toTrash;
    }
    
    @Override
    public boolean raze_shouldTrashRazePlayed(MoveContext context, Card responsible) {
    	if (getHand().size() == 0) {
    		return true;
    	}
    	int numLowCostTrashCards = 0;
    	for(Card c : getHand()) {
	    	for(Card trash : getTrashCards()) {
	            if(trash.equals(c) && (c.getCost(context) >= Cards.raze.getCost(context))) {
	                return false;
	            }
	            numLowCostTrashCards++;
	        }
    	}    	
    	//Currently favors keeping the Raze around if we have anything trashy to trash in hand that would
    	// get at least as many cards than Raze
    	return numLowCostTrashCards == 0;
    }
    
    @Override
    public Card raze_cardToTrash(MoveContext context) {
    	ArrayList<Card> lowTrashCards = new ArrayList<Card>();
    	for(Card c : getHand()) {
	    	for(Card trash : getTrashCards()) {
	            if(trash.equals(c) && (c.getCost(context) >= Cards.raze.getCost(context))) {
	                return c;
	            }
	            lowTrashCards.add(c);
	        }
    	}
    	if (!lowTrashCards.isEmpty()) {
    		return lowTrashCards.get(0);
    	}
    	return lowestCard(context, getHand(), false);
    }
    
    @Override
    public Card raze_cardToKeep(MoveContext context, Card[] cards) {
    	Card cardToKeep = null;

		ArrayList<Card> goodCards = new ArrayList<Card>();
    	for (Card c : cards)
    		if (c.is(Type.Treasure, context.getPlayer(), context) || c.is(Type.Action, context.getPlayer()))
    			goodCards.add(c);

    	if (goodCards.size() > 0) {
        	cardToKeep = Util.getMostExpensiveCard(goodCards.toArray(new Card[0]));
		}

    	if (cardToKeep == null) {
			cardToKeep = Util.randomCard(cards);
		}
		
		return cardToKeep;
    }
    
    @Override
    public Card soldier_cardToDiscard(MoveContext context) {
    	return lowestCard(context, context.getPlayer().getHand(), true);
    }
    
    @Override
    public PlayerSupplyToken teacher_tokenTypeToMove(MoveContext context) {
    	//get a token that hasn't been used yet if possible
    	List<PlayerSupplyToken> validTokens = getUnplacedTokens(context);
    	if (validTokens.size() > 0)
    		return validTokens.get(0);
    	return PlayerSupplyToken.PlusOneCard;
    }
    
    private List<PlayerSupplyToken> getUnplacedTokens(MoveContext context) {
    	ArrayList<PlayerSupplyToken> validTokens = new ArrayList<PlayerSupplyToken>();
    	ArrayList<PlayerSupplyToken> unavailableTokens = new ArrayList<PlayerSupplyToken>();
    	validTokens.add(PlayerSupplyToken.PlusOneCard);
    	validTokens.add(PlayerSupplyToken.PlusOneAction);
    	validTokens.add(PlayerSupplyToken.PlusOneCoin);
    	validTokens.add(PlayerSupplyToken.PlusOneBuy);
    	
    	for (PlayerSupplyToken token : validTokens) {
    		for (Card c : context.game.getCardsInGame(GetCardsInGameOptions.Placeholders)) {
    			if (context.game.isPlayerSupplyTokenOnPile(c, context.getPlayer(), token))
    				unavailableTokens.add(token);
    		}
    	}
    	
    	for (PlayerSupplyToken token : unavailableTokens)
    		validTokens.remove(token);
    	return validTokens;
    }
    
    @Override
    public Card teacher_actionCardPileToHaveToken(MoveContext context, PlayerSupplyToken token) {
    	// TODO: better logic based on token type and how many cards we have or want to have of the augmented card
    	Card[] cards = context.game.getCardsInGame(GetCardsInGameOptions.Placeholders, true, Type.Action);
		Arrays.sort(cards, new Util.CardCostComparatorDesc()); 
    	for (Card c : cards) {
    		if (game.getPlayerSupplyTokens(c, this).size() == 0)
    			return c;
    	}
    	return null;
    }
    
    @Override
    public Card transmogrify_cardToTrash(MoveContext context) {
    	CardList hand = context.getPlayer().getHand();
    	
    	//when-trash trash cards that benefit us
    	Card bestCard = pickOutCard(hand, getEasyWhenTrashCards());
    	if (bestCard != null)
    		return bestCard;
    	
    	if (getAttackCardsLeft().size() > 0 && hand.contains(Cards.squire)) {
    		return Cards.squire;
    	}
    	
    	//find best card on the table costing 1 more than the cards we have in hand - trash card from hand
    	bestCard = null;
    	int bestUpgradedCost = -1;
    	for (Card c : hand) {
    		int newCost = c.getCost(context) + 1;
    		Card supplyCard = bestCardInPlay(context, newCost, true, c.costPotion(), false, true, false);
    		if (supplyCard != null && newCost > bestUpgradedCost) {
    			bestCard = c;
    			bestUpgradedCost = newCost;
    		}
    	}
    	if (bestCard != null) {
    		return bestCard;
    	}
    	
    	//if not any, trash a curse, ruins or copper
    	if (hand.contains(Cards.curse)) return Cards.curse;
    	
    	if (!context.game.cardInGame(Cards.poorHouse)) {
    		for (Card c : hand) {
        		if (c.is(Type.Ruins, context.getPlayer()))
        			return c;
        	}
    		if (hand.contains(Cards.copper)) return Cards.copper;
    	}
    		
    	return Util.randomCard(context.getPlayer().getHand());
    }
    
    @Override
    public Card transmogrify_cardToObtain(MoveContext context, int maxCost, int maxDebtCost, boolean potion) {
    	return bestCardInPlay(context, maxCost, false, maxDebtCost, potion, true);
    }

	@Override
	public boolean traveller_shouldExchange(MoveContext context, Card traveller, Card exchange)
	{
    	if (exchange.equals(Cards.champion) && context.getPlayer().championEffects > 0) {
    		return false;
    	}
		return true;
	}
	
    @Override
    public int cleanup_wineMerchantToDiscard(MoveContext context, int wineMerchantTotal) {
        return wineMerchantTotal;
    }

    @Override
    public Card alms_cardToObtain(MoveContext context) {
    	return bestCardInPlay(context, 4, true);
    }
    @Override
    public Card ball_cardToObtain(MoveContext context) {
    	return bestCardInPlay(context, 4, true);
    }
    
    public Card[] bonfire_cardsToTrash(MoveContext context) {
        return pickOutCards(context.getPlayer().playedCards, 2, getTrashCards());
    }
    
    @Override
    public Card ferry_actionCardPileToHaveToken(MoveContext context) {
    	return bestCardInPlay(context, COST_MAX, false, COST_MAX, true, true, true, false, true, null, GetCardsInGameOptions.Placeholders);
    }
    
    @Override
    public Card inheritance_actionCardTosetAside(MoveContext context) {
    	//TODO: favor cantrips
    	return bestCardInPlay(context, 4, false, 0, false, true, true, true, true, null, GetCardsInGameOptions.TopOfPiles, true, false);
    }
    
    @Override
    public Card lostArts_actionCardPileToHaveToken(MoveContext context) {
    	//TODO: favor terminal draw / terminals
    	return bestCardInPlay(context, COST_MAX, false, COST_MAX, true, true, true, false, true, null, GetCardsInGameOptions.Placeholders);
    }
        
    public ExtraTurnOption extraTurn_chooseOption(MoveContext context, ExtraTurnOption[] options) {
    	for (ExtraTurnOption option : options) {
    		if (option == ExtraTurnOption.OutpostFirst) {
    			return option;
    		}
    	}
    	return options[0]; //don't much about extra turn order as long as Outpost turn check happens first
    }
    
    @Override
    public Card pathfinding_actionCardPileToHaveToken(MoveContext context) {
    	return bestCardInPlay(context, COST_MAX, false, COST_MAX, true, true, true, false, true, null, GetCardsInGameOptions.Placeholders);
    }
    
    @Override
    public Card[] pilgrimage_cardsToGain(MoveContext context) {
    	HashSet<Card> cardsToMatch = new HashSet<Card>();
		for(Card card : context.getPlayer().playedCards) {
			if(Cards.isSupplyCard(card) && context.isCardOnTop(card)) {
				boolean good = true;
				for(Card trash : getTrashCards()) {
					if(card.equals(trash)) {
						good = false;
						break;
					}
				}
				if(good) {
					cardsToMatch.add(card);
				}
			}
		}
    	ArrayList<Card> sorted = new ArrayList<Card>();
    	sorted.addAll(cardsToMatch);
    	Collections.sort(sorted, new Util.CardCostComparatorDesc());
    	CardList s = new CardList(context.getPlayer(), context.getPlayer().getPlayerName());
    	for(Card c : sorted)
    		s.add(c);
    	return pickOutCards(s, 3, s.toArray());
	}
    
    @Override
    public Card plan_actionCardPileToHaveToken(MoveContext context) {
    	//TODO: favor lower cards we'd want a lot of (e.g. villages, cantrips)
    	return bestCardInPlay(context, COST_MAX, false, COST_MAX, true, true, true, false, true, null, GetCardsInGameOptions.Placeholders);
    }
    
    @Override
    public QuestOption quest_chooseOption(MoveContext context) {
    	Card[] curses = new Card[]{Cards.curse, Cards.curse};
    	if (Util.areCardsInHand(curses, context)) {
    		return QuestOption.DiscardTwoCurses;
    	}
    	if (context.getPlayer().getHand().size() >= 6) {
    		return QuestOption.DiscardSixCards;
    	}
    	return QuestOption.DiscardAttack;
    }
    
    @Override
    public Card quest_attackCardToDiscard(MoveContext context, Card[] attacks) {
    	return attacks[0];
    }
    
    @Override
    public Card[] quest_cardsToDiscard(MoveContext context) {
    	Card[] result = new Card[6];
    	for (int i = 0; i < 6; ++i) {
    		result[i] = context.getPlayer().getHand().get(i);
    	}
    	return result;
    }
    
    @Override
    public Card save_cardToSetAside(MoveContext context) {
    	Card bestCard = null;
    	float highestUtility = -3;
    	float potionUtility = 2.5f;
    	for (Card c : context.getPlayer().getHand()) {
    		float utility = c.getCost(context) + (c.costPotion() ? potionUtility : 0);
    		if (isOnlyVictory(c, context.getPlayer()))
    			utility = -2;
    		if (c.equals(Cards.curse))
    			utility = -1;
    		if (utility > highestUtility) {
    			highestUtility = utility;
    			bestCard = c;
    		}
    	}
    	return bestCard;
    }

    @Override
    public Card scoutingParty_cardToDiscard(MoveContext context,  Card[] cards) {
        CardList cl = new CardList(context.getPlayer(), context.getPlayer().getPlayerName());
        for(Card c : cards)
            cl.add(c);
        Card toDiscard = pickOutCard(cl, getTrashCards());
        if (toDiscard == null)
        	toDiscard = lowestCard(context, cl, true);
        return toDiscard;
    }
    
    @Override
    public Card seaway_cardToObtain(MoveContext context) {
    	return bestCardInPlay(context, 4, false, false, true, true, true);
    }
    
    @Override
    public Card summon_cardToObtain(MoveContext context) {
    	return bestCardInPlay(context, 4, false, false, true, true, true);
    }
    
    public Card[] trade_cardsToTrash(MoveContext context) {
    	return pickOutCards(context.getPlayer().getHand(), 2, getTrashCards());
    }
    
    @Override
    public Card training_actionCardPileToHaveToken(MoveContext context) {
    	return bestCardInPlay(context, COST_MAX, false, COST_MAX, true, true, true, false, true, null, GetCardsInGameOptions.Placeholders);
    }
    
    @Override
    public Card trashingToken_cardToTrash(MoveContext context) {
    	return pickOutCard(context.getPlayer().getHand(), getTrashCards());
    }
    
    @Override
    public Card advance_actionToTrash(MoveContext context) {
    	ArrayList<Card> actionCards = new ArrayList<Card>();
    	for (Card c : context.player.hand) {
    		if (c.is(Type.Action, context.player)) {
				actionCards.add(c);
			}
		}
        Collections.sort(actionCards, new Util.CardCostComparator());
    	if (actionCards.get(0).getCost(context) <= 6) {
    		return actionCards.get(0); 
    	}
    	return null;
    }
    
    @Override
    public Card advance_cardToObtain(MoveContext context) {
    	return bestCardInPlay(context, 6, false, false, true, true, true);
    }
    
    @Override
    public Card annex_cardToKeepInDiscard(MoveContext context, Card[] cards, int cardsLeft) {
    	for (Card c : cards) {
    		if (arrayContains(EARLY_TRASH_CARDS, c) || isOnlyVictory(c, context.getPlayer())) {
    			return c;
    		}
    	}
    	return null;
    }
    
    private boolean arrayContains(Card[] cardArray, Card card) {
		for (Card c : cardArray) {
			if (card.equals(c)) {
				return true;
			}
		}
		return false;
	}

	@Override
    public Card archive_cardIntoHand(MoveContext context, Card[] cards) {
    	//TODO: pick best card for this hand, whatever that means
    	return cards[0];
    }
    
    @Override
    public Card arena_cardToDiscard(MoveContext context) {
    	for (Card c : context.getPlayer().getHand()) {
    		if (c.is(Type.Action, context.getPlayer()) && !c.is(Type.Treasure, context.getPlayer(), context)) {
    			return c;
    		}
    	}
    	return null;
    }
    
    @Override
    public Card banquet_cardToObtain(MoveContext context) {
    	return bestCardInPlay(context, 5, false, false, false, false, true);
    }
        
    @Override
    public boolean bustlingVillage_settlersIntoHand(MoveContext context, int coppers, int settlers) {
    	return true;
    }

    @Override
    public Card catapult_cardToTrash(MoveContext context) {
    	Card c = pickOutCard(context.getPlayer().getHand(), CATAPULT_AMMO_CARDS);
    	if (c == null) {
    		//TODO: avoid cards we want to trash here (e.g. province) - favor low cost actions costing 3
            c = Util.randomCard(context.getPlayer().getHand());
        }
    	return c;
    }
    
    @Override
    public Card[] catapult_attack_cardsToKeep(MoveContext context) {
    	return militia_attack_cardsToKeep(context);
    }
    
    @Override
    public CharmOption charm_chooseOption(MoveContext context) {
    	//TODO: make sure there is a differently named card we want before choosing second option
    	return (context.getCoins() > 5) ? CharmOption.OneBuyTwoCoins : CharmOption.NextBuyGainDifferentWithSameCost;
    }
    
    @Override
    public Card charm_cardToObtain(MoveContext context, Card boughtCard) {
    	return bestCardInPlay(context,boughtCard.getCost(context), true, boughtCard.getDebtCost(context), boughtCard.costPotion(), false, true, false, false, boughtCard);
    }
    
    @Override
    public Card crown_actionToPlay(MoveContext context) {
    	return disciple_cardToPlay(context);
    }
    
    @Override
    public Card crown_treasureToPlay(MoveContext context) {
    	Player player = context.getPlayer();
    	int highestValue = -1;
    	Card highestValueCard = null;
    	for (Card c : player.getHand()) {
    		if (c.is(Type.Treasure, player, context)) {
    			int value = c.getAddGold();
    			value *= 2;
    			switch (c.getKind()) {
    			case FoolsGold:
    				value = context.foolsGoldPlayed == 0 ? 5 : 8;
    				break;
    			case PhilosophersStone:
    				value = (player.deck.size() + player.discard.size()) * 2;
    				break;
    			case Contraband:
    				value = 4; // Not true value, but extra can't buy card is bad
    				break;
    			case Venture:
    				value = 5; // Just a guess - could be more or less
    				break;
    			case HornofPlenty:
    				value = 0; // TODO: Depends on number of unique cards in play
    				break;
    			case Counterfeit:
    				//TODO: depends on number of treasures in hand we want to trash
    				break;
    			case Plunder:
    				value = 7; // Not true value, but VP tokens are worth a lot
    				break;
    			case Charm:
    				value = 5; // Not true value, but worth at least 4 coins
    				break;
    			case Bank:
    				value = (context.countTreasureCardsInPlay() + 2) * 2;
    				break;
    			case Fortune:
    				value = 0; // Only worth it for the extra buy in certain cases
    				break;
    			case Diadem:
    				value = 4 + (2 * context.getActions());
    				break;
    			default:
    				break;
    			}
    			
    			if (value > highestValue) {
    				highestValue = value;
    				highestValueCard = c;
    			}
    		}
    	}
    	
    	return highestValueCard;
    }
    
    @Override
    public Card[] donate_cardsToTrash(MoveContext context) {
    	ArrayList<Card> result = new ArrayList<Card>();
    	for (Card c : context.getPlayer().getHand()) {
    		for(Card trash : getTrashCards()) {
				if(c.equals(trash)) {
					result.add(c);
					break;
				}
			}
    	}
    	return result.isEmpty() ? null : result.toArray(new Card[0]);
    }
    
    @Override
    public EncampmentOption encampment_chooseOption(MoveContext context, EncampmentOption[] options) {
    	return options[0];
    }
    
    @Override
    public Card engineer_cardToObtain(MoveContext context) {
    	return bestCardInPlay(context, 4, true);
    }
    
    @Override
    public boolean engineer_shouldTrashEngineerPlayed(MoveContext context) {
    	return turnCount <= midGame;
    }
    
    @Override
    public Card[] hauntedCastle_gain_cardsToPutBackOnDeck(MoveContext context) {
    	Card[] cards = new Card[2];
    	cards[0] = context.player.getHand().get(0);
    	cards[1] = context.player.getHand().get(1);
        return cards;
    }
    
    @Override
    public Card gladiator_revealedCard(MoveContext context) {
    	// TODO Make AI analyze next players deck composition to determine the least likely card they wouldn't have in hand that you do
    	Card bestCard = null;
    	int highestCost = -1;
    	for (Card c : context.getPlayer().getHand()) {
    		//TODO: always reveal a card bought from the black market deck
    		if (c.is(Type.Prize, context.getPlayer()) || c.is(Type.Castle, context.getPlayer())) return c;
    		int cost = c.getCost(context);
    		if (cost > highestCost) {
    			highestCost = cost;
    			bestCard = c;
    		}
    	}
    	return bestCard;
    }
    
    @Override
    public boolean gladiator_revealCopy(MoveContext context, Player revealingPlayer, Card card) {
    	return true;
    }
    
    @Override
    public boolean legionary_revealGold(MoveContext context) {
    	return true;
    }
    
    @Override
    public Card[] legionary_attack_cardsToKeep(MoveContext context) {
    	return discardAttackCardsToKeep(context, 2);
    }
    
    @Override
    public int mountainPass_getBid(MoveContext context, Player highestBidder, int highestBid, int playersLeftToBid) {
    	//TODO: better bidding logic
    	if (playersLeftToBid > 0 && highestBid == 0) {
    		return 12;
    	}
    	if (highestBid > 20) { 
    		return 0;
    	}
    	return highestBid + 1;
    }
    
    @Override
    public Card[] opulentCastle_cardsToDiscard(MoveContext context) {
    	List<Card> result = new ArrayList<Card>();
    	Player p = context.getPlayer();
    	for (Card c : p.getHand()) {
    		if (c.is(Type.Victory, p)) {
    			result.add(c);
    		}
    	}
    	return result.toArray(new Card[0]);
    }
    
    @Override
    public Card overlord_actionCardToImpersonate(MoveContext context) {
    	if (context.getPlayer().getHand().contains(Cards.treasureMap) 
    			&& !game.isPileEmpty(Cards.treasureMap)
    			&& Cards.treasureMap.getCost(context) <= 5) {
    		return Cards.treasureMap;
    	}
    	return bestCardInPlay(context, 5, false, 0, false, true, true, true, true, null, GetCardsInGameOptions.TopOfPiles, true, false);
    }
    
    @Override
    public Card ritual_cardToTrash(MoveContext context) {
    	//TODO: better logic - needs to be more situational - maybe prefer non-VP high cards
    	return highestCard(context, context.getPlayer().getHand());
    }
    
    @Override
    public Card sacrifice_cardToTrash(MoveContext context) {
    	Card c = pickOutCard(context.getPlayer().getHand(), EARLY_TRASH_CARDS);
    	if (c == null) {
    		//TODO: avoid cards we want to trash here (e.g. province) - action cards when it could continue the chain favorably
            c = Util.randomCard(context.getPlayer().getHand());
        }
    	return c;
    }
    
    @Override
    public Card saltTheEarth_cardToTrash(MoveContext context) {
    	// TODO: more situational logic
    	return context.game.cardInGame(Cards.colony) ? Cards.colony : Cards.province;
    }
    
    @Override
    public boolean settlers_copperIntoHand(MoveContext context, int coppers, int settlers) {
    	return true;
    }
    
    @Override
    public HuntingGroundsOption sprawlingCastle_chooseOption(MoveContext context) {
        boolean getEstates = context.game.piles.get(Cards.duchy.getName()).getCount() == 0    //no duchies left
                || context.player.getInheritance() != null                          //player has inherited card
                || context.player.getAllCards().contains(Cards.baron)               //player has baron
                || context.player.getAllCards().contains(Cards.silkRoad)            //player has silkroad
                || context.player.getAllCards().contains(Cards.gardens)             //player has garden
                || context.player.getAllCards().contains(Cards.opulentCastle);      //player has opulent castle
        if (getEstates) return HuntingGroundsOption.GainEstates;
        return HuntingGroundsOption.GainDuchy;
    }
    
    @Override
    public boolean smallCastle_shouldTrashSmallCastlePlayed(MoveContext context, Card responsible) {
    	for (Card c : context.getPlayer().getHand()) {
    		if (c.equals(Cards.crumblingCastle)) {
    			return true;
    		}
    		if (c.is(Type.Castle, context.getPlayer()) && c.getCost(context) < Cards.smallCastle.getCost(context)) {
    				//TODO: && castle on pile is good enough, whatever that means...
    			return true;
    		}
    	}
    	return false;
    }
    
    @Override
    public Card smallCastle_castleToTrash(MoveContext context) {
    	Card worstCastle = null;
    	for (Card c : context.getPlayer().getHand()) {
    		if (c.equals(Cards.crumblingCastle)) {
    			return c;
    		}
    		if (c.is(Type.Castle, context.getPlayer())) {
    			if (worstCastle == null || c.getCost(context) < worstCastle.getCost(context)) {
    				worstCastle = c;
    			}
    		}
    	}
    	return worstCastle;
    }
    
	@Override
	public Card tax_supplyToTax(MoveContext context) {
		// TODO: provide more situational logic
		// Tax a random card
        Card card;
        ArrayList<Card> cardList = new ArrayList<Card> (Arrays.asList(context.getCardsInGame(GetCardsInGameOptions.Placeholders, true)));
        do {
            card = cardList.remove(rand.nextInt(cardList.size() - 1));
        } while (!game.isValidEmbargoPile(card));
        return card;
	}
    
    @Override
    public Card[] temple_cardsToTrash(MoveContext context) {
    	HashSet<Card> cardsToMatch = new HashSet<Card>();
		for(Card card : context.getPlayer().getHand()) {
			for(Card trash : getTrashCards()) {
				if(card.equals(trash)) {
					cardsToMatch.add(card);
					break;
				}
			}
		}
		if (cardsToMatch.size() == 0) {
			//pick worst card to trash if we have no trash cards left
			ArrayList<Card> cards = new ArrayList<Card>(context.getPlayer().getHand().toArrayList());
			Collections.sort(cards, new Util.CardCostComparator());
			return new Card[]{cards.get(0)};
		}
		Card[] result = new Card[Math.min(3, cardsToMatch.size())];
		Card[] trashCards = cardsToMatch.toArray(new Card[0]);
		for (int i = 0; i < result.length; ++i) {
			result[i] = trashCards[i];
		}
    	return result;
    }
    
    @Override
    public WildHuntOption wildHunt_chooseOption(MoveContext context) {
    	//TODO: more situational logic
    	if (context.game.getPileVpTokens(Cards.wildHunt) >= 3 && !context.game.isPileEmpty(Cards.estate)) {
    		return WildHuntOption.GainEstateAndTokens;
    	}
    	return WildHuntOption.Draw3AndPlaceToken;
    }
    
    @Override
    public Card[] bat_cardsToTrash(MoveContext context) {
    	return pickOutCards(context.getPlayer().getHand(), 2, getTrashCards());
    }
    
    @Override
    public boolean blessedVillage_shouldReceiveNow(MoveContext context, Card boon) {
    	//TODO: this logic could be much better
    	if (context.phase == TurnPhase.Action) {
    		return true;
    	} else {
    		if (boon.equals(Cards.theEarthsGift) ||
    				boon.equals(Cards.theFieldsGift) ||
    				boon.equals(Cards.theForestsGift) ||
    				boon.equals(Cards.theMoonsGift) ||
    				boon.equals(Cards.theSeasGift) ||
    				boon.equals(Cards.theWindsGift)
    				)
    			return true;
    		if (boon.equals(Cards.theFlamesGift)) {
    			for(Card card : getTrashCards()) {
    				if (context.player.hand.contains(card));
    				return true;
    			}
    			return false;
    		}
    		return false;
    	}
    }
    
    @Override
    public Card[] cemetery_cardsToTrash(MoveContext context) {
    	return pickOutCards(context.getPlayer().getHand(), 4, getTrashCards());
    }
    
    @Override
    public Card changeling_cardToGain(MoveContext context, Card[] cards) {
    	HashSet<Card> cardsToMatch = new HashSet<Card>();
		for(Card card : cards) {
			boolean good = true;
			for(Card trash : getTrashCards()) {
				if(card.equals(trash)) {
					good = false;
					break;
				}
			}
			if(good) {
				cardsToMatch.add(card);
			}
		}
    	ArrayList<Card> sorted = new ArrayList<Card>();
    	sorted.addAll(cardsToMatch);
    	Collections.sort(sorted, new Util.CardCostComparatorDesc());
    	return sorted.get(0);
    }
    
    @Override
    public boolean changeling_shouldExchange(MoveContext context, Card card) {
    	if (card.is(Type.Victory, context.player) || wantPlayableCardCopy(context, card)) return false;
    	
    	HashSet<Card> cardsWeWantCopiesOf = new HashSet<Card>();
    	HashSet<Card> cardsWeDontWantCopiesOf = new HashSet<Card>();
    	int numberWanted = 0;
    	int numberNotWanted = 0;
    	for(Card c : context.player.deck) {
    		if (wantPlayableCardCopy(context, c) && context.isCardOnTop(c)) {
    			cardsWeWantCopiesOf.add(c);
    			numberWanted++;
    		} else { 
    			cardsWeDontWantCopiesOf.add(c);
    			numberNotWanted++;
    		}
    	}
    	for(Card c : context.player.discard) {
    		if (wantPlayableCardCopy(context, c) && context.isCardOnTop(c)) {
    			cardsWeWantCopiesOf.add(c);
    			numberWanted++;
    		} else { 
    			cardsWeDontWantCopiesOf.add(c);
    			numberNotWanted++;
    		}
    	}
    	for(Card c : context.player.hand) {
    		if (wantPlayableCardCopy(context, c) && context.isCardOnTop(c)) {
    			cardsWeWantCopiesOf.add(c);
    			numberWanted++;
    		} else { 
    			cardsWeDontWantCopiesOf.add(c);
    			numberNotWanted++;
    		}
    	}
    	for(Card c : context.player.playedCards) {
    		if (wantPlayableCardCopy(context, c) && context.isCardOnTop(c)) {
    			cardsWeWantCopiesOf.add(c);
    			numberWanted++;
    		} else { 
    			cardsWeDontWantCopiesOf.add(c);
    			numberNotWanted++;
    		}
    	}
    	//TODO: better figure out chances of being able to play a card we want and have Changeling in hand
    	boolean cardsShouldLineUp = numberWanted > ((numberWanted + numberNotWanted) / 5);
    	return cardsShouldLineUp;
    }
    
    private boolean wantPlayableCardCopy(MoveContext context, Card c) {
    	boolean isPlayable = c.is(Type.Action, context.player) || c.is(Type.Treasure, context.player, context) || c.is(Type.Night, context.player);
    	boolean costHigh = c.getCost(null) > 5 || c.getDebtCost(null) > 5 || c.costPotion();
    	return isPlayable && costHigh;
    }
    
    @Override
    public Card cobbler_cardToObtain(MoveContext context) {
    	//TODO: get something that will better complement the current hand
    	return bestCardInPlay(context, 4, true);
    }
    
    @Override
    public Card conclave_cardToPlay(MoveContext context) {
    	return imp_cardToPlay(context);
    }
    
    @Override
    public Card[] crypt_cardsToSetAside(MoveContext context) {
    	Player player = context.player;
    	ArrayList<Card> toCrypt = new ArrayList<Card>();
    	ArrayList<Card> inPlay = new ArrayList<Card>();
        for(Card c : player.playedCards) if (c.is(Type.Treasure, player, context)) inPlay.add(c);
        
        toCrypt.add(highestCard(context, inPlay));
        //TODO: may want to add multiple high cost cards if we're not going to shuffle for a while
        
        for (Card c : inPlay) {
        	if (c.getAddGold() == 1 && c.getCost(context) < 4 && !c.equals(Cards.coinOfTheRealm)) {
        		toCrypt.add(c);
        	}
        }
        return toCrypt.toArray(new Card[0]);
    }
    
    @Override
    public Card crypt_cardIntoHand(MoveContext context, Card[] cards) {
    	ArrayList<Card> cardList = new ArrayList<Card>();
    	for(Card c : cards) cardList.add(c);
    	return highestCard(context, cardList);
    }
    
    @Override
    public Card devilsWorkshop_cardToObtain(MoveContext context) {
    	return bestCardInPlay(context, 4, true);
    }
    
    @Override
    public Card druid_pickBoon(MoveContext context) {
    	// TODO better logic for selecting appropriate boon
    	return context.game.druidBoons.get(0);
    }
    
    @Override
    public Card exorcist_cardToTrash(MoveContext context) {
    	//TODO: trash better cards to get the spirits - how to we determine which cards we need less than the spirits?
    	Card card = pickOutCard(context.getPlayer().getHand(), getTrashCards());
    	if (card != null) 
            return card;
        //TODO: trash cards that cost the closest to the spirit we want to obtain
        return context.getPlayer().getHand().get(0);
    }
    
    @Override
    public Card exorcist_cardToObtain(MoveContext context, int maxCost, int maxDebtCost, boolean potion) {
    	int impCost = Cards.imp.getCost(context);
    	boolean hasImp = context.game.getCardsLeftInPile(Cards.imp) > 0;
    	int ghostCost = Cards.ghost.getCost(context);
    	boolean hasGhost = context.game.getCardsLeftInPile(Cards.ghost) > 0;
    	int willOWispCost = Cards.willOWisp.getCost(context);
    	boolean hasWillOWisp = context.game.getCardsLeftInPile(Cards.willOWisp) > 0;
    	if (hasGhost && maxCost > ghostCost) {
    		return Cards.ghost;
    	}
    	if (hasImp && maxCost > impCost) {
    		return Cards.imp; //TODO: need to determine when have too many imps and should prefer will-o'-wisp 
    	}
    	if (hasWillOWisp && maxCost > willOWispCost) {
    		return Cards.willOWisp;
    	}
    	
        return null;
    }
    
    @Override
    public boolean faithfulHound_shouldSetAside(MoveContext context) {
    	return true;
    }
    
    @Override
    public Card fear_cardToDiscard(MoveContext context) {
    	ArrayList<Card> validCards = new ArrayList<Card>();
		for (Card card : context.player.hand) {
			if (card.is(Type.Action, context.player) || card.is(Type.Treasure, context.player, context)) {
				validCards.add(card);
			}
		}
		Card[] cards = lowestCards(context, validCards, 1, true);
		return (cards != null && cards.length > 0) ? cards[0] : validCards.get(0);
    }
    
    @Override
    public Card fool_boonToReceive(MoveContext context, Card[] boons) {
    	//TODO: better logic here?
    	return boons[0];
    }
    
    @Override
    public Card goat_cardToTrash(MoveContext context) {
    	return pickOutCard(context.getPlayer().getHand(), getTrashCards());
    }
    
    @Override
    public Card hauntedMirror_cardToDiscard(MoveContext context) {
    	ArrayList<Card> handCards = context.getPlayer().getActionsInHand(context.getPlayer());
        Collections.sort(handCards, new CardCostComparator());
    	for (Card c : handCards) {
    		if (!c.is(Type.Treasure, context.getPlayer(), context)) {
    			return c;
    		}
    	}
    	return null;
    }
    
    @Override
    public Card haunting_cardToPutBackOnDeck(MoveContext context) {
    	return context.player.getHand().get(0);
    }
    
    @Override
    public Card imp_cardToPlay(MoveContext context) {
    	ArrayList<Card> validCards = new ArrayList<Card>();
		for (Card c : context.player.hand) {
			if (c.is(Type.Action, context.player)) {
				if (!context.player.hasCopyInPlay(c)) {
					validCards.add(c);
				};
			}
		}
    	for (Card c : validCards) {
            if(c.is(Type.Action, context.getPlayer())) {
                return c;
            }
        }
        
        return null;
    }
    
    @Override
    public Card locusts_cardToObtain(MoveContext context, int cost, int debt, boolean potion, Type[] types) {
    	int potionCost = potion ? 1 : 0;
    	ArrayList<Card> validCards = new ArrayList<Card>();
        for (Card card : game.getCardsInGame(GetCardsInGameOptions.TopOfPiles, true)) {
            int gainCardCost = card.getCost(context);
            int gainCardPotionCost = card.costPotion() ? 1 : 0;
            int gainCardDebt = card.getDebtCost(context);
            
            boolean sharesType = false;
            outerType:
            for (Type t : card.getTypes()) {
            	for (Type curType : types) {
            		if (t == curType) {
            			sharesType = true;
            			break outerType;
            		}
            	}
            }
            if (!sharesType)
            	continue;

            if ((gainCardCost < cost || gainCardDebt < debt || gainCardPotionCost < potionCost) && 
            		(gainCardCost <= cost && gainCardDebt <= debt && gainCardPotionCost <= potionCost)) {
                validCards.add(card);
            }
        }
        
        return highestCard(context, validCards);
    }
    
    @Override
    public Card lostInTheWoods_cardToDiscard(MoveContext context) {
    	int idx = context.player.hand.indexOf(Cards.fool);
    	if (idx > 0) {
    		return context.player.hand.get(idx);
    	}
    	
    	//TODO: would be better if we only discard something we don't need for buying what we want 
    	//      or something that we can't trash or something we can't play
    	Card[] cards = pickOutCards(context.getPlayer().getHand(), 1, getTrashCards());
    	if (cards != null && cards.length > 0)
    		return cards[0];
    	return null;
    }
    
    @Override
    public Card monastery_cardToTrash(MoveContext context) {
    	return pickOutCard(context.getPlayer().getHand(), getTrashCards());
    }
    
    @Override
    public boolean monastery_shouldTrashCopperFromPlay(MoveContext context) {
    	return true;
    }
    
    @Override
    public MonasteryOption monastery_chooseOption(MoveContext context) {
    	Card handTrash = pickOutCard(context.getPlayer().getHand(), EARLY_TRASH_CARDS);
    	if (handTrash != null) return MonasteryOption.TrashFromHand;
    	return MonasteryOption.TrashCopperFromPlay;
    	// TODO: When will we want to hang on to the Copper?
    }
    
    @Override
    public Card necromancer_cardToPlay(MoveContext context, Card[] cards) {
    	boolean hasActionInHand = false;
    	for (Card card : context.player.hand) {
    		if (card.is(Type.Action)) {
    			hasActionInHand = true;
    		}
    	}
    	//favor zombie apprentice and then +action cards other than zombie spy if we don't have actions left
    	if (hasActionInHand) {
    		for (Card card : cards) {
        		if (card.equals(Cards.zombieApprentice)) {
        			return card;
        		}
        		if (!card.equals(Cards.zombieSpy) && card.getAddActions() > 0 && context.getActionsLeft() == 0) {
        			return card;
        		}
        	}
        	//play zombie spy if we don't have actions left
        	if (context.getActionsLeft() == 0) {
    	    	for (Card card : cards) {
    	    		if (card.equals(Cards.zombieSpy)) {
    	    			return card;
    	    		}
    	    	}
        	}
    	}
    	//otherwise favor highest cost action
    	ArrayList<Card> cardsList = new ArrayList<Card>();
    	for (Card card : cards) cardsList.add(card);
    	return highestCard(context, cardsList);
    }
    
    @Override
    public Card[] nightWatchman_cardsFromTopOfDeckToDiscard(MoveContext context, Card[] cards) {
    	return cartographer_cardsFromTopOfDeckToDiscard(context, cards);
    }
    
    @Override
    public Card[] nightWatchman_cardOrder(MoveContext context, Card[] cards) {
    	return cards;
    }
    
    @Override
    public boolean pixie_shouldTrashPixie(MoveContext context, Card boon, Card responsible) {
    	//TODO: better logic
    	return true;
    }
    
    @Override
    public Card pooka_treasureToTrash(MoveContext context) {
    	for (Card card : context.getPlayer().getHand()) {
            for(Card trash : getTrashCards()) {
                if(trash.equals(card) && (card.is(Type.Treasure, this, context) && !card.equals(Cards.cursedGold))) {
                    return card;
                }
            }
        }

        return null;
    }
    
    @Override
    public Card[] poverty_attack_cardsToKeep(MoveContext context) {
    	return militia_attack_cardsToKeep(context);
    }
    
    @Override
    public Card raider_cardToDiscard(MoveContext context, Card[] cards) {
    	ArrayList<Card> cardList = new ArrayList<Card>();
    	for(Card c : cards) {
    		cardList.add(c);
    	}
    	Card[] lowCards = lowestCards(context, cardList, 1, true);
    	return (lowCards.length > 0) ? lowCards[0] : null;
    }
    
    @Override
    public boolean sacredGrove_shouldReceiveBoon(MoveContext context, Card boon) {
    	// TODO better logic
    	return true;
    }
    
    @Override
    public Card[] secretCave_cardsToDiscard(MoveContext context) {
    	Card[] cards = lowestCards(context, context.player.getHand(), 3, true);
        if (cards.length != 3) return null;

        //Only discard the cards if
        // -we can buy a gold without them
        // -our total money with them them less than 5
        int goldCost = Cards.gold.getCost(context, context.phase == TurnPhase.Buy);
        
        int discardCoins = 0;
        for (Card c : cards) {
        	discardCoins += context.getActionsLeft() > 0 && c.is(Type.Action) || c.is(Type.Treasure) || c.is(Type.Night) ? c.getAddGold() : 0;
        }
        int handCoins = 0;
        for (Card c : context.player.getHand()) {
        	handCoins += context.getActionsLeft() > 0 && c.is(Type.Action) || c.is(Type.Treasure) || c.is(Type.Night) ? c.getAddGold() : 0;
        }
        
        int buyCoins = context.getCoins() + handCoins;
        
        boolean canBuyGoldWithout = buyCoins - discardCoins >= goldCost;
        
        return canBuyGoldWithout || handCoins < 5 ? cards : null;
    }
    
    @Override
    public Card theEarthsGift_treasureToDiscard(MoveContext context) {
    	//TODO: if total expected treasure this turn is going to be exactly 5,6, or >8, don't discard
    	return plaza_treasureToDiscard(context);
    }
    
    @Override
    public Card theEarthsGift_cardToObtain(MoveContext context) {
    	return bestCardInPlay(context, 4, true);
    }
    
    @Override
    public Card theFlamesGift_cardToTrash(MoveContext context) {
    	return pickOutCard(context.getPlayer().getHand(), getTrashCards());
    }
    
    @Override
    public Card theMoonsGift_cardToPutBackOnDeck(MoveContext context) {
    	return harbinger_cardToPutBackOnDeck(context);
    }
    
    @Override
    public Card[] theSkysGift_cardsToDiscard(MoveContext context) {
    	Card[] cards = lowestCards(context, context.player.getHand(), 3, true);
        if (cards.length != 3) return null;

        //Only discard two cards if they aren't worth more money than the cost of a Gold or we only have one buy.
        int goldCost = Cards.gold.getCost(context, context.phase == TurnPhase.Buy);
        int provinceCost = Cards.province.getCost(context, context.phase == TurnPhase.Buy);
        int discardCoins = 0;
        for (Card c : cards) {
        	discardCoins += context.getActionsLeft() > 0 && c.is(Type.Action) || c.is(Type.Treasure) || c.is(Type.Night) ? c.getAddGold() : 0;
        }
        int handCoins = 0;
        for (Card c : context.player.getHand()) {
        	discardCoins += context.getActionsLeft() > 0 && c.is(Type.Action) || c.is(Type.Treasure) || c.is(Type.Night) ? c.getAddGold() : 0;
        }
        
        int buyCoins = context.getCoins() + handCoins;
        
        boolean canBuyProvinceWithout = buyCoins - discardCoins >= provinceCost;
        
        return canBuyProvinceWithout || discardCoins < goldCost ? cards : null;
    }
    
    @Override
    public Card[] theSunsGift_cardsFromTopOfDeckToDiscard(MoveContext context, Card[] cards) {
    	return cartographer_cardsFromTopOfDeckToDiscard(context, cards);
    }
    
    @Override
    public Card[] theSunsGift_cardOrder(MoveContext context, Card[] cards) {
    	return cards;
    }
    
    @Override
    public Card tragicHero_treasureToObtain(MoveContext context) {
    	Card newCard = null;
        float highestUtility = -1;
        float potionUtility = 2.5f;
        for (Card card : context.getCardsInGame(GetCardsInGameOptions.TopOfPiles, true, Type.Treasure)) {
        	float utility = card.getCost(context) + (card.costPotion() ? potionUtility : 0);
            if (Cards.isSupplyCard(card) 
            		&& context.isCardOnTop(card)
            		&& utility >= highestUtility) {
                newCard = card;
                highestUtility = utility;
            }
        }
        return newCard;
    }
    
    @Override
    public Card[] shepherd_cardsToDiscard(MoveContext context) {
    	List<Card> result = new ArrayList<Card>();
    	Player p = context.getPlayer();
    	for (Card c : p.getHand()) {
    		if (c.is(Type.Victory, p)) {
    			result.add(c);
    		}
    	}
    	return result.toArray(new Card[0]);
    }
    
    @Override
    public Card vampire_cardToObtain(MoveContext context) {
    	return bestCardInPlay(context, 5, false, 0, false, false, true, false, true, Cards.vampire);
    }
    
    @Override
    public Card wish_cardToObtain(MoveContext context) {
    	return bestCardInPlay(context, 6, true);
    }
    
    @Override
    public Card zombieApprentice_cardToTrash(MoveContext context) {
    	ArrayList<Card> actions = new ArrayList<Card>();
    	for (Card c : context.player.hand) {
			if (c.is(Type.Action, context.player)) {
				actions.add(c);
			}
		}
    	Card[] result = lowestCards(context, actions, 1, false);
    	return (result != null && result.length > 0) ? result[0] : null;
    }
    
    @Override
    public Card zombieMason_cardToObtain(MoveContext context, int maxCost, int maxDebtCost, boolean potion) {
    	return bestCardInPlay(context, maxCost, false, maxDebtCost, potion, false);
    }
    
    @Override
    public boolean zombieSpy_shouldDiscard(MoveContext context, Card card) {
        if (isOnlyVictory(card, context.player)
            || card.equals(Cards.copper)
            || card.equals(Cards.curse)
            || card.is(Type.Shelter, context.player)
            || card.is(Type.Ruins, context.player))
            return true;
        else {
            return false;
        }
    }
    
    @Override
    public boolean spendVillagerForAction(MoveContext context) {
    	return true;
    }
    
    public int numVillagerTokensToSpend(MoveContext context, int villagerTotal) {
    	//TODO: better use cases
    	return 0;
    }
    
    @Override
    public Card borderGuard_cardToKeep(MoveContext context, Card[] cards) {
    	return raze_cardToKeep(context, cards);
    }
    
    @Override
    public boolean borderGuard_shouldTakeLanternOverHorn(MoveContext context) {
    	// better logic here?
    	return context.game.hasState(context.player, Cards.horn);
    }
    
    @Override
    public boolean cargoShip_shouldSetAside(MoveContext context, Card card) {    	
    	return true;
    }
    
    @Override
    public Card cathedral_cardToTrash(MoveContext context) {
    	Card toTrash = pickOutCard(context.getPlayer().getHand(), getTrashCards());
    	if (toTrash == null) {
    		toTrash = lowestCard(context, getHand(), false);
    	}
    	return toTrash;
    }
    
    @Override
    public Card cityGate_cardToPutBackOnDeck(MoveContext context) {
    	//TODO: smarter logic
    	return context.player.getHand().get(0);
    }
    
    @Override
    public Card cropRotation_cardToDiscard(MoveContext context) {
    	Player p = context.getPlayer();
    	for (Card c : p.getHand()) {
    		isOnlyVictory(c, p);
    		return c;
    	}
    	return null;
    }
    
    @Override
    public boolean ducat_shouldTrashCopper(MoveContext context) {
    	return true;
    }
    
    @Override
    public Card hideout_cardToTrash(MoveContext context) {
    	Card toTrash = pickOutCard(context.getPlayer().getHand(), getTrashCards());
    	if (toTrash == null) {
    		toTrash = lowestCard(context, getHand(), false);
    	}
    	return toTrash;
    }
    
    @Override
    public Card improve_cardToTrash(MoveContext context, Card[] cards) {
    	CardList cl = new CardList(context.getPlayer(), context.getPlayer().getPlayerName());
        for(Card c : cards)
            cl.add(c);
        //TODO: favor 4 cost cards?
        return lowestCard(context, cl, false);
    }
    
    @Override
    public Card improve_cardToGain(MoveContext context, int exactCost, int debt, boolean potion) {
    	return bestCardInPlay(context, exactCost, true, debt, potion, false, true, true);
    }
    
    @Override
    public boolean innovation_shouldSetAsideToPlay(MoveContext context, Card card) {
    	//TODO: better logic
    	if (context.phase == TurnPhase.Buy) {
    		// very little point to drawing in buy phase after playing Treasures (unless we need to cycle)
    		if (card.getAddCards() > 0) 
    			return false;
    	}
    	return true;
    }
    
    @Override
    public Card inventor_cardToObtain(MoveContext context) {
    	return bestCardInPlay(context, 4, true);
    }
    
    @Override
    public Card mountainVillage_cardToPutInHand(MoveContext context) {
    	//TODO: favor non-terminals most of the time?
    	ArrayList<Card> localDiscard = Util.copy(discard);
		Iterator<Card> it = localDiscard.iterator();
		while (it.hasNext()) {
			Card c = it.next();
			if (isOnlyVictory(c, this))
				it.remove();
			if (c.equals(Cards.mountainVillage)) {
				return c;
			}
		}
		if (localDiscard.size() == 0) {
			return discard.get(0);
		}
		return highestCard(context, localDiscard);
    }
    
    @Override
    public boolean oldWitch_shouldTrashCurse(MoveContext context) {
    	return true;
    }
    
    @Override
    public boolean pageant_payCoinForCoffers(MoveContext context) {
    	return true;
    }
    
    @Override
    public Card priest_cardToTrash(MoveContext context) {
    	return pickOutCard(context.getPlayer().getHand(), getTrashCards());
    }
    
    @Override
    public Card recruiter_cardToTrash(MoveContext context) {
    	// favor high cost junk
    	Card[] junkCards = pickOutCards(context.getPlayer().getHand(), getTrashCards().length, getTrashCards());
    	if (junkCards != null && junkCards.length > 0) {
    		return highestCard(context, Arrays.asList(junkCards));
    	}
    	
    	return lowestCard(context, context.getPlayer().getHand(), false);
    }
    
    @Override
    public Card research_cardToTrash(MoveContext context) {
    	return recruiter_cardToTrash(context);
    }
    
    @Override
    public boolean scepter_shouldChooseCoinsOverReplay(MoveContext context) {
    	if (context.actionsPlayedThisTurnStillInPlay.size() == 0) return true;
    	//TODO: what actions would be useful to replay/not during current phase?
    	return false;
    }
    
    @Override
    public Card scepter_cardToReplay(MoveContext context, Card[] cards) {
    	//TODO: what actions would be useful to replay during current phase?
    	return highestCard(context, Arrays.asList(cards));
    }
    
    @Override
    public Card sculptor_cardToObtain(MoveContext context) {
    	//TODO: get something that will better complement the current hand
    	return bestCardInPlay(context, 4, true);
    }
    
    @Override
    public Card[] seer_cardOrder(MoveContext context, Card[] cards) {
    	return cards;
    }
    
    @Override
    public Card sewers_cardToTrash(MoveContext context) {
    	return pickOutCard(context.getPlayer().getHand(), getTrashCards());
    }
    
    @Override
    public int silos_numCoppersToDiscard(MoveContext context, int maxCoppers) {
    	//TODO: not always good to discard in beginning of game usually 
    	//       if you don't have anything better
    	return maxCoppers;
    }
    
    @Override
    public boolean sinisterPlot_shouldAddTokenOverDraw(MoveContext context) {
    	//TODO: better logic
    	return context.player.sinisterPlotTokens < 3;
    }
    
    @Override
    public Card starChart_cardForTop(MoveContext context, Card[] cards) {
    	// prefer villages > cantrips > high cost cards
    	Card villageCard = null;
    	int highestVillageCost = Integer.MIN_VALUE;
    	Card cantripCard = null;
    	int highestCantripCost = Integer.MIN_VALUE;
    	Card highestCostNonJunkCard = null;
    	int highestCostNonJunkCardCost = Integer.MIN_VALUE; 
    	for (Card c : cards) {
    		int cost = c.getCost(context);
    		if (c.getAddActions() > 1 && cost > highestVillageCost) {
    			villageCard = c;
    			highestVillageCost = cost;
    		}
    		if (pickOutCard(new Card[]{c}, getTrashCards()) != null)
				continue;
    		if (c.getAddActions() > 0 && c.getAddCards() > 0 && cost > highestCantripCost) {
    			cantripCard = c;
    			highestCantripCost = cost;
    		}
    		if (cost > highestCostNonJunkCardCost) {
    			highestCostNonJunkCard = c;
    			highestCostNonJunkCardCost = cost;
    		}
    	}
    	if (villageCard != null) return villageCard;
    	if (cantripCard != null) return cantripCard;
    	if (highestCostNonJunkCard != null) return highestCostNonJunkCard;
    	return null;
    }
    
    @Override
    public TreasurerOption treasurer_chooseOption(MoveContext context) {
    	// if we would hit province/colony from gaining treasure, do that
    	Card highestTrashTreasure = null;
    	int highestTrashTreasureCoin = Integer.MIN_VALUE;
    	for (Card c : context.game.GetTrashPile()) {
    		if (c.is(Type.Treasure, null, context)) {
    			int coin = c.getAddGold();
    			if (coin > highestTrashTreasureCoin) {
    				highestTrashTreasureCoin = coin;
    				highestTrashTreasure = c;
    			}
    		}
    	}
    	int coins = getCoinEstimate(context);
    	Card targetVictory = context.game.isColonyInGame() ? Cards.colony : Cards.province;
    	int targetVictoryCost = targetVictory.getCost(context);
    	if (highestTrashTreasure != null) {
    		if (coins + highestTrashTreasureCoin >= targetVictoryCost) {
        		return TreasurerOption.GainTreasureFromTrash;
        	}
    	}
    	
    	// if we would get Gold or better from trash, do that
    	for (Card c : context.game.GetTrashPile()) {
    		if (c.is(Type.Treasure, null, context) && c.getAddGold() >= 3) {
    			return TreasurerOption.GainTreasureFromTrash;
    		}
    	}
    	// if we don't have the key, take it
    	if (!context.game.hasState(context.player, Cards.key)) {
    		return TreasurerOption.TakeKey;
    	}
    	// if we would trash treasure while still being able to buy target victory, do that
    	Card trashCard = pickOutCard(context.player.hand, TREASURE_TRASH_CARDS);
    	if (trashCard != null) {
    		int trashCardCost = trashCard.getCost(context);
    		if (coins >= targetVictoryCost) {
    			if (coins - trashCardCost >= targetVictoryCost ) {
    				return TreasurerOption.TrashTreasure;
            	}
    		} else {
    			return TreasurerOption.TrashTreasure;
    		}
    	}
    	
    	// otherwise, take key
    	return TreasurerOption.TakeKey;
    }
    
    @Override
    public Card treasurer_treasureToTrash(MoveContext context) {
    	for(Card card : getHand()) {
            for(Card trash : getTrashCards()) {
                if(trash.equals(card) && (card.is(Type.Treasure, this, context))) {
                    return card;
                }
            }
        }
    	Card lowestCostTreasure = null;
    	int lowestCost = Integer.MAX_VALUE;
    	for (Card c : context.player.getHand()) {
    		int curCost = c.getCost(context);
    		if ((c.is(Type.Treasure, this, context)) && curCost < lowestCost) {
    			lowestCost = curCost;
    			lowestCostTreasure = c;
    		}
    	}
    	return lowestCostTreasure;
    }
    
    @Override
    public Card treasurer_treasureToGainFromTrash(MoveContext context) {
    	Card highestCostTreasure = null;
    	int highestCost = Integer.MIN_VALUE;
    	for (Card c : context.player.getHand()) {
    		int curCost = c.getCost(context);
    		if (c.is(Type.Treasure, null, context) && curCost > highestCost) {
    			highestCost = curCost;
    			highestCostTreasure = c;
    		}
    	}
    	return highestCostTreasure;
    }
    
    @Override
    public Card villain_cardToDiscard(MoveContext context, Card[] cards) {
    	// prioritize victory only cards first
    	for (Card c : cards) {
    		if (isOnlyVictory(c, context.player))
    			return c;
    	}
    	// then junk
    	Card junkCard = pickOutCard(cards, getTrashCards());
    	if (junkCard != null) {
    		return junkCard;
    	}
    	// then lowest cost card
    	ArrayList<Card> cardList = new ArrayList<Card>();
    	for(Card c : cards) {
    		cardList.add(c);
    	}
    	Card[] lowCards = lowestCards(context, cardList, 1, true);
    	return (lowCards.length > 0) ? lowCards[0] : null;
    }
    
    @Override
    public boolean gain_shouldDiscardFromExile(MoveContext context, Card card, int copies) {
    	if (isOnlyVictory(card, this)) {
    		return false;
    	}
    	if (arrayContains(getTrashCards(), card)) {
    		return false;
    	}
    	return true;
    }
    
    @Override
    public Card action_playUsingWay(MoveContext context, Card card) {
    	//TODO: logic for when to use each way
    	return null;
    }
    
    @Override
    public boolean animalFair_shouldPayCost(MoveContext context) {
    	int animalFairCost = Cards.animalFair.getCost(context);
    	for (Card c : context.getPlayer().getHand()) {
    		if (!c.is(Type.Action)) continue;
    		if (getCardCoinCostEquivalent(context, c) < animalFairCost - 2) {
    			return true;
    		}
    	}
    	return false;
    }
    
    @Override
    public Card animalFair_actionToTrash(MoveContext context) {
    	ArrayList<Card> actions = new ArrayList<Card>();
    	for (Card c : context.player.hand) {
			if (c.is(Type.Action, context.player)) {
				actions.add(c);
			}
		}
    	Card[] result = lowestCards(context, actions, 1, false);
    	return (result != null && result.length > 0) ? result[0] : null;
    }

    @Override
    public Card[] banish_cardsToExile(MoveContext context) {
        // Find the trash card that we have the most of in hand and return matches
        //   This won't be optimal in cases where we want to trash fewer Curses for points near the game end
        Map<Card, Integer> trashCounts = new HashMap<>();
        Card mostTrash = null;
        for (Card c : context.getPlayer().getHand()) {
            for(Card trash : getTrashCards()) {
                if(c.equals(trash)) {
                    if (trashCounts.containsKey(c)) {
                        trashCounts.put(c, 1);
                    } else {
                        trashCounts.put(c, trashCounts.get(c) + 1);
                    }
                    if (mostTrash == null || trashCounts.get(c) > trashCounts.get(mostTrash))
                        mostTrash = c;
                }
            }
        }
        if (mostTrash != null) {
            ArrayList<Card> result = new ArrayList<Card>();
            for (Card c : context.getPlayer().getHand()) {
                if (c.equals(mostTrash)) {
                    result.add(c);
                }
            }
            return result.toArray(new Card[0]);
        }

        return null;
    }
    
    @Override
    public Card bargain_cardToObtain(MoveContext context) {
    	return bestCardInPlay(context, 5, false, false, false, false, true);
    }
    
    @Override
    public boolean barge_shouldReceiveNow(MoveContext context) {    	
    	int coinsInHand = getCoinEstimate(context);
    	int goldCost = Cards.gold.getCost(context, context.phase == TurnPhase.Buy);
        int provinceCost = Cards.province.getCost(context, context.phase == TurnPhase.Buy);
        if (context.getActions() > 1) {
        	//TODO: get better estimate of if we can chain
        	return true;
        }
        if (coinsInHand >= provinceCost && coinsInHand < (provinceCost + goldCost)) {
        	return false;
        }
        if (coinsInHand == provinceCost - 1) {
        	return false;
        }
        if (coinsInHand == goldCost - 1) {
        	return false;
        }
        return true;
    }
    
    @Override
    public boolean blackCat_shouldPlay(MoveContext context) {
    	return true;
    }
    
    public Card bountyHunter_cardToExile(MoveContext context) {
    	//TODO: prioritize victory cards that don't have copies on mat,
    	//      then trash cards without copies on mat (but maybe not Curses...)
    	//      then victory only cards
    	//      then low cost cards
    	for (Card card : context.getPlayer().getHand()) {
            if (isOnlyVictory(card, context.getPlayer())) {
                return card;
            }
        }
        return lowestCard(context, context.getPlayer().getHand(), true);
    }
    
    @Override
    public Card camelTrain_cardToExile(MoveContext context) {
    	//TODO: what would be a better card here?
    	return Cards.gold;
    }
    
    @Override
    public Card cardinal_cardToExile(MoveContext context, ArrayList<Card> cards) {
    	return this.lowestCards(context, cards, 1, false)[0];
    }

    @Override
    public Card delay_cardToSetAside(MoveContext context) {
        ArrayList<Card> validCards = new ArrayList<Card>();
        for (Card c : context.player.hand) {
            if (c.is(Type.Action, context.player)) {
                validCards.add(c);
            }
        }
        for (Card c : validCards) {
            return c;
        }
        return null;
    }
    
    @Override
    public Card demand_cardToObtain(MoveContext context) {
    	return bestCardInPlay(context, 4, false, false, false, true, true);
    }
    
    @Override
    public boolean desperation_shouldGainCurse(MoveContext context) {
    	return true;
    }
    
    @Override
    public Card displace_cardToExile(MoveContext context) {
    	return controlPlayer.remodel_cardToTrash(context);
    }
    
    @Override
    public Card displace_cardToObtain(MoveContext context, Card exiled, int maxCost, int maxDebtCost, boolean potion) {
    	return bestCardInPlay(context, maxCost, false, maxDebtCost, potion, false, true, false, true, exiled);
    }
    
    @Override
    public Card enhance_cardToTrash(MoveContext context) {
    	return controlPlayer.remodel_cardToTrash(context);
    }
    
    @Override
    public Card enhance_cardToObtain(MoveContext context, int maxCost, int maxDebtCost, boolean potion) {
    	return bestCardInPlay(context, maxCost, false, maxDebtCost, potion, true);
    }
    
    @Override
    public boolean gamble_shouldPlayCard(MoveContext context, Card card) {
    	return true;
    }
    
    @Override
    public Card falconer_cardToGain(MoveContext context, int maxCost) {
    	return bestCardInPlay(context, maxCost, false, 0, false, true);
    }
    
    @Override
    public boolean falconer_shouldPlay(MoveContext context) {
    	return true;
    }
    
    @Override
    public Card goatherd_cardToTrash(MoveContext context) {
    	return pickOutCard(context.getPlayer().getHand(), getTrashCards());
    }
    
    @Override
    public Card groom_cardToObtain(MoveContext context) {
    	return bestCardInPlay(context, 4, true);
    }
    
    @Override
    public Card[] hostelry_treasuresToDiscard(MoveContext context) {
    	List<Card> result = new ArrayList<Card>();
    	Player p = context.getPlayer();
    	for (Card c : p.getHand()) {
    		if (c.is(Type.Treasure, p)) {
    			result.add(c);
    		}
    	}
    	return result.toArray(new Card[0]);
    }
    
    @Override
    public boolean huntingLodge_shouldDiscardHand(MoveContext context) {
    	int coinsInHand = getCoinEstimate(context);
    	int goldCost = Cards.gold.getCost(context, context.phase == TurnPhase.Buy);
        if (coinsInHand < goldCost) {
        	return true;
        }
        return false;
    }

    @Override
    public Card invest_cardToExile(MoveContext context) {
        return bestCardInPlay(context, Integer.MAX_VALUE, false, false, true, true, true);
    }
    
    @Override
    public boolean kiln_shouldGainCopy(MoveContext context, Card card) {
    	for (Card c : LATE_TRASH_CARDS) {
    		if (c.equals(card))
    			return false;
    	}
    	return true;
    }
    
    @Override
    public Card march_actionToPlay(MoveContext context) {
    	ArrayList<Card> possibles = new ArrayList<Card>();
    	for(Card c : context.player.discard) {
    		if (c.is(Type.Action)) {
    			possibles.add(c);
    		}
    	}
    	return highestCard(context, possibles);
    }
    
    @Override
    public Card mastermind_cardToPlay(MoveContext context) {
    	return kingsCourt_cardToPlay(context);
    }
    
    @Override
    public Card pursue_cardToPick(MoveContext context, List<Card> options) {
    	return highestCard(context, options);
    }
    
    @Override
    public Card sanctuary_cardToExile(MoveContext context) {
    	for (Card card : context.getPlayer().getHand()) {
            if (isOnlyVictory(card, context.getPlayer())) {
                return card;
            }
        }
    	//TODO: avoid exiling Curses if there is a trasher available?
    	return lowestCard(context, context.getPlayer().getHand(), true);
    }
    
    @Override
    public Card scrap_cardToTrash(MoveContext context) {
    	return controlPlayer.remodel_cardToTrash(context);
    }
    
    @Override
    public ScrapOption[] scrap_chooseOptions(MoveContext context, ScrapOption[] options, int numOptions) {
    	ScrapOption[] ret = new ScrapOption[numOptions];
        List<ScrapOption> optionList = new ArrayList<ScrapOption>(Arrays.asList(ScrapOption.values()));
        for (int i = 0; i < numOptions; i++) {
            ret[i] = optionList.remove(rand.nextInt(optionList.size()));
        }
        return ret;
    }
    
    @Override
    public boolean sheepdog_shouldPlay(MoveContext context) {
    	return true;
    }
    
    @Override
    public SleighOption sleigh_discardOption(MoveContext context, Card card) {
    	if ((card.is(Type.Action) && context.phase == TurnPhase.Action && context.getActions() == 0) ||
    			(card.is(Type.Treasure) && context.phase == TurnPhase.Buy && context.totalCardsBoughtInMostRecentBuyPhase > 0))
    		return SleighOption.DiscardForGainedCardToDeck;
    	return SleighOption.DiscardForGainedCardToHand;
    }
    
    public Card toil_cardToPlay(MoveContext context) {
    	ArrayList<Card> validCards = new ArrayList<Card>();
		for (Card c : context.player.hand) {
			if (c.is(Type.Action, context.player)) {
				validCards.add(c);
			}
		}
    	for (Card c : validCards) {
            return c;
        }
        return null;
    }
    
    @Override
    public TransportOption transport_selectChoice(MoveContext context, TransportOption[] options) {
    	Card c = getCostliestActionInExile(context);
    	return c != null ? TransportOption.TopdeckActionFromExile: TransportOption.ExileActionFromSupply;
    }
    
    private Card getCostliestActionInExile(MoveContext context) {
    	Card highestAction = null;
    	int highestActionCost = 0;
    	for(Card c: context.player.exile) {
    		if (c.is(Type.Action, context.player)) {
    			int cost = c.getCost(null);
    			if (cost > highestActionCost) {
    				highestActionCost = cost;
    				highestAction = c;
    			}
    		}
    	}
    	return highestAction;
    }
    
    @Override
    public Card transport_cardToTopdeckFromExile(MoveContext context, Card[] cards) {
    	return getCostliestActionInExile(context);
    }
    
    @Override
    public Card transport_cardToExile(MoveContext context) {
    	return bestCardInPlay(context, Integer.MAX_VALUE, false, false, true, true, true);
    }
    
    @Override
    public boolean wayfarer_shouldGainSilver(MoveContext context) {
    	// TODO how do we determine when an additional Silver will hurt?
    	return true;
    }

    @Override
    public Card wayOfTheButterfly_cardToGain(MoveContext context, int exactCost, int debt, boolean potion) {
        return bestCardInPlay(context, exactCost, true, debt, potion, false, true, true);
    }
    
    @Override
    public Card wayOfTheGoat_cardToTrash(MoveContext context) {
    	Card c = pickOutCard(context.getPlayer().getHand(), getTrashCards());
    	if (c == null) {
    		c = lowestCard(context, context.player.hand, false);
    	}
    	return c;
    }

    @Override
    public Card wayOfTheRat_treasureToDiscard(MoveContext context, Card cardToGain) {
        //TODO: determine if we actually want a copy better than this
        if (cardToGain.getAddActions() > 0 || cardToGain.getAddVillagers() > 1) {
            return plaza_treasureToDiscard(context);
        }
        return null;
    }

    @Override
    public boolean villageGreen_shouldReceiveNow(MoveContext context) {
    	for(Card c : context.player.hand) {
    		if (c.is(Type.Action)) return true;
    	}
    	return false;
    }
    
    @Override
    public boolean villageGreen_shouldPlay(MoveContext context) {
    	return true;
    }

    // ////////////////////////////////////////////
    // Card interactions - 2nd Edition Updates & Marchland (Baseline AI)
    // ////////////////////////////////////////////
    @Override
    public Card blockade_cardToObtain(MoveContext context) {
        return bestCardInPlay(context, 4, true);
    }

    @Override
    public Card pirate_cardToObtain(MoveContext context) {
        ArrayList<Card> treasures = new ArrayList<Card>();
        for (Card c : context.getCardsInGame(GetCardsInGameOptions.TopOfPiles, true)) {
            if (Cards.isSupplyCard(c) && c.is(Type.Treasure, context.getPlayer(), context)
                    && c.getCost(context) <= 6 && c.getDebtCost(context) == 0 && !c.costPotion()
                    && context.isCardOnTop(c) && !c.equals(Cards.curse)) {
                treasures.add(c);
            }
        }
        return highestCard(context, treasures);
    }

    @Override
    public boolean pirate_shouldPlay(MoveContext context) {
        return true;
    }

    @Override
    public boolean sailor_shouldPlayDuration(MoveContext context, Card card) {
        return true;
    }

    @Override
    public Card sailor_cardToTrash(MoveContext context) {
        return pickOutCard(context.getPlayer().getHand(), getTrashCards());
    }

    @Override
    public Card anvil_treasureToDiscard(MoveContext context) {
        Player p = context.getPlayer();
        if (p.hand.contains(Cards.copper)) {
            return Cards.copper;
        }
        if (context.game.cardInGame(Cards.charlatan) && p.hand.contains(Cards.curse)) {
            return Cards.curse;
        }
        return null;
    }

    @Override
    public Card anvil_cardToObtain(MoveContext context) {
        return bestCardInPlay(context, 4, true);
    }

    @Override
    public Card clerk_cardToPutBackOnDeck(MoveContext context) {
        return courtyard_cardToPutBackOnDeck(context);
    }

    @Override
    public boolean clerk_shouldPlay(MoveContext context) {
        return true;
    }

    @Override
    public CrystalBallOption crystalBall_chooseOption(MoveContext context, Card card) {
        Player p = context.getPlayer();
        boolean lateGame = context.game.pileSize(Cards.province) <= 4;
        if (card.equals(Cards.curse) || (card.equals(Cards.estate) && !lateGame)
                || (card.equals(Cards.copper) && getCurrencyTotal(context) > 6)) {
            return CrystalBallOption.Trash;
        }
        if (card.is(Type.Action, p) || card.is(Type.Treasure, p, context)) {
            return CrystalBallOption.Play;
        }
        if (isOnlyVictory(card, p)) {
            return CrystalBallOption.Discard;
        }
        return CrystalBallOption.PutBack;
    }

    @Override
    public Card investment_cardToTrash(MoveContext context) {
        Card c = pickOutCard(context.getPlayer().getHand(), getTrashCards());
        if (c == null) {
            c = lowestCard(context, context.getPlayer().getHand(), false);
        }
        return c;
    }

    @Override
    public InvestmentOption investment_chooseOption(MoveContext context) {
        Player p = context.getPlayer();
        HashSet<String> treasures = new HashSet<String>();
        for (Card c : p.getHand()) {
            if (c.is(Type.Treasure, p, context)) {
                treasures.add(c.getName());
            }
        }
        boolean lateGame = context.game.pileSize(Cards.province) <= 4;
        if (treasures.size() >= 3 || (lateGame && treasures.size() >= 2)) {
            return InvestmentOption.TrashForVP;
        }
        return InvestmentOption.AddCoin;
    }

    @Override
    public Card tiara_treasureToPlay(MoveContext context) {
        return crown_treasureToPlay(context);
    }

    @Override
    public Card warChest_cardToName(MoveContext context) {
        Card best = bestCardInPlay(context, 5, false, false, false, false, true);
        if (best != null) {
            return best;
        }
        return Cards.silver;
    }

    @Override
    public Card warChest_cardToObtain(MoveContext context) {
        ArrayList<Card> candidates = new ArrayList<Card>();
        for (Card c : context.getCardsInGame(GetCardsInGameOptions.TopOfPiles, true)) {
            if (Cards.isSupplyCard(c) && c.getCost(context) <= 5 && c.getDebtCost(context) == 0 && !c.costPotion()
                    && !context.warChestNamedCards.contains(c) && context.isCardOnTop(c) && !c.equals(Cards.curse)) {
                candidates.add(c);
            }
        }
        if (candidates.isEmpty()) {
            for (Card c : context.getCardsInGame(GetCardsInGameOptions.TopOfPiles, true)) {
                if (Cards.isSupplyCard(c) && c.getCost(context) <= 5 && c.getDebtCost(context) == 0 && !c.costPotion()
                        && !context.warChestNamedCards.contains(c) && context.isCardOnTop(c)) {
                    candidates.add(c);
                }
            }
        }
        return highestCard(context, candidates);
    }

    @Override
    public Card berserker_cardToObtain(MoveContext context, int maxCost) {
        return bestCardInPlay(context, maxCost, true);
    }

    @Override
    public Card[] berserker_attack_cardsToKeep(MoveContext context) {
        return militia_attack_cardsToKeep(context);
    }

    @Override
    public Card[] souk_cardsToTrash(MoveContext context) {
        return pickOutCards(context.getPlayer().getHand(), 2, getTrashCards());
    }

    @Override
    public boolean trail_shouldPlay(MoveContext context) {
        return true;
    }

    @Override
    public WeaverOption weaver_chooseOption(MoveContext context) {
        Card best = bestCardInPlay(context, 4, true);
        if (best != null && best.getCost(context) == 4 && !best.equals(Cards.silver)) {
            return WeaverOption.GainCard;
        }
        return WeaverOption.GainTwoSilvers;
    }

    @Override
    public Card weaver_cardToObtain(MoveContext context) {
        return bestCardInPlay(context, 4, true);
    }

    @Override
    public boolean weaver_shouldPlay(MoveContext context) {
        return true;
    }

    @Override
    public Card wheelwright_cardToDiscard(MoveContext context) {
        Player p = context.getPlayer();
        for (Card c : p.getHand()) {
            if (isOnlyVictory(c, p) && c.getCost(context) >= 2) {
                return c;
            }
        }
        if (p.hand.contains(Cards.estate)) {
            return Cards.estate;
        }
        return null;
    }

    @Override
    public Card wheelwright_cardToObtain(MoveContext context, int maxCost, int maxDebtCost, boolean potion) {
        return bestCardInPlay(context, maxCost, false, maxDebtCost, potion, true, false, true);
    }

    @Override
    public Card[] witchsHut_cardsToDiscard(MoveContext context) {
        Player p = context.getPlayer();
        ArrayList<Card> actions = new ArrayList<Card>();
        for (Card c : p.getHand()) {
            if (c.is(Type.Action, p)) {
                actions.add(c);
            }
        }
        if (actions.size() >= 2 && context.game.pileSize(Cards.curse) > 0 && context.getActionsLeft() == 0) {
            Collections.sort(actions, new Util.CardCostComparator());
            return new Card[] { actions.get(0), actions.get(1) };
        }
        return discardMultiple_cardsToDiscard(context, Cards.witchsHut, 2);
    }

    @Override
    public Card farmhands_cardToSetAside(MoveContext context) {
        Player p = context.getPlayer();
        ArrayList<Card> candidates = new ArrayList<Card>();
        for (Card c : p.getHand()) {
            if (c.is(Type.Action, p) || c.is(Type.Treasure, p, context)) {
                candidates.add(c);
            }
        }
        return highestCard(context, candidates);
    }

    @Override
    public Card ferryman_cardToDiscard(MoveContext context) {
        return oasis_cardToDiscard(context);
    }

    @Override
    public boolean joust_shouldSetAsideProvince(MoveContext context) {
        for (Card reward : Cards.rewardCards) {
            if (context.game.pileSize(reward) > 0) {
                return true;
            }
        }
        return false;
    }

    @Override
    public Card joust_chooseReward(MoveContext context, Card[] rewards) {
        Card[] priority = new Card[] { Cards.demesne, Cards.courser, Cards.coronet, Cards.housecarl, Cards.renown, Cards.hugeTurnip };
        for (Card pref : priority) {
            for (Card r : rewards) {
                if (r.equals(pref)) {
                    return r;
                }
            }
        }
        return rewards[0];
    }

    @Override
    public Card shop_actionToPlay(MoveContext context, Card[] playableActions) {
        return highestCard(context, Arrays.asList(playableActions));
    }

    @Override
    public Card coronet_actionToPlay(MoveContext context, Card[] playableActions) {
        return highestCard(context, Arrays.asList(playableActions));
    }

    @Override
    public Card coronet_treasureToPlay(MoveContext context, Card[] playableTreasures) {
        Card best = null;
        int bestVal = -1;
        for (Card c : playableTreasures) {
            int val = c.getAddGold() * 2 + c.getCost(context);
            if (val > bestVal) {
                bestVal = val;
                best = c;
            }
        }
        return best;
    }

    @Override
    public CourserOption[] courser_chooseOptions(MoveContext context) {
        if (context.getActionsLeft() == 0 && getActionCardCount(context.getPlayer().getHand().toArray(), context.getPlayer()) > 0) {
            return new CourserOption[] { CourserOption.AddCards, CourserOption.AddActions };
        }
        return new CourserOption[] { CourserOption.AddCards, CourserOption.AddCoins };
    }

    @Override
    public Card[] footpad_attack_cardsToKeep(MoveContext context) {
        return militia_attack_cardsToKeep(context);
    }

    @Override
    public Card infirmary_cardToTrash(MoveContext context) {
        return pickOutCard(context.getPlayer().getHand(), getTrashCards());
    }

    @Override
    public Card[] marchland_cardsToDiscard(MoveContext context) {
        ArrayList<Card> toDiscard = new ArrayList<Card>();
        Player p = context.getPlayer();
        for (Card c : p.getHand()) {
            if (isOnlyVictory(c, p) || c.equals(Cards.curse) || c.equals(Cards.copper)) {
                toDiscard.add(c);
            }
        }
        return toDiscard.toArray(new Card[0]);
    }

    // ////////////////////////////////////////////
    // Allies AI
    // ////////////////////////////////////////////
    @Override
    public BaubleOption bauble_chooseOption(MoveContext context, BaubleOption[] options) {
        List<BaubleOption> opts = Arrays.asList(options);
        if (opts.contains(BaubleOption.AddGold)) return BaubleOption.AddGold;
        if (opts.contains(BaubleOption.AddFavor)) return BaubleOption.AddFavor;
        if (opts.contains(BaubleOption.AddBuy)) return BaubleOption.AddBuy;
        return options[0];
    }

    @Override
    public boolean bauble_shouldTopdeck(MoveContext context, Card card) {
        return card != null && !card.is(Type.Victory, context.getPlayer()) && !card.equals(Cards.curse) && card.getCost(context) >= 3;
    }

    @Override
    public Card broker_cardToTrash(MoveContext context) {
        Card c = pickOutCard(context.getPlayer().getHand(), getTrashCards());
        if (c == null) c = lowestCard(context, context.getPlayer().getHand(), false);
        return c;
    }

    @Override
    public BrokerOption broker_chooseOption(MoveContext context, BrokerOption[] options, int cost) {
        List<BrokerOption> opts = Arrays.asList(options);
        if (cost >= 2 && opts.contains(BrokerOption.AddCards)) return BrokerOption.AddCards;
        if (opts.contains(BrokerOption.AddGold)) return BrokerOption.AddGold;
        if (opts.contains(BrokerOption.AddFavors)) return BrokerOption.AddFavors;
        return options[0];
    }

    @Override
    public Card carpenter_cardToGain(MoveContext context) {
        return bestCardInPlay(context, 4, true);
    }

    @Override
    public Card carpenter_cardToTrash(MoveContext context) {
        return remodel_cardToTrash(context);
    }

    @Override
    public Card carpenter_cardToGainRemodel(MoveContext context, int maxCost, int maxDebt, boolean potion) {
        return remodel_cardToObtain(context, maxCost, maxDebt, potion);
    }

    @Override
    public Card courier_cardToPlay(MoveContext context, Card[] cards) {
        return highestCard(context, Arrays.asList(cards));
    }

    @Override
    public InnkeeperOption innkeeper_chooseOption(MoveContext context, InnkeeperOption[] options) {
        List<InnkeeperOption> opts = Arrays.asList(options);
        if (opts.contains(InnkeeperOption.DrawThreeDiscardThree)) return InnkeeperOption.DrawThreeDiscardThree;
        if (opts.contains(InnkeeperOption.DrawOne)) return InnkeeperOption.DrawOne;
        return options[0];
    }

    @Override
    public Card modify_cardToTrash(MoveContext context) {
        return remodel_cardToTrash(context);
    }

    @Override
    public ModifyOption modify_chooseOption(MoveContext context, ModifyOption[] options, Card trashed) {
        List<ModifyOption> opts = Arrays.asList(options);
        if (trashed != null && trashed.getCost(context) >= 2 && opts.contains(ModifyOption.GainCard)) {
            return ModifyOption.GainCard;
        }
        if (opts.contains(ModifyOption.DrawAndAction)) return ModifyOption.DrawAndAction;
        return options[0];
    }

    @Override
    public Card modify_cardToGain(MoveContext context, int maxCost, int maxDebt, boolean potion) {
        return remodel_cardToObtain(context, maxCost, maxDebt, potion);
    }

    @Override
    public Card royalGalley_cardToPlay(MoveContext context) {
        ArrayList<Card> valid = new ArrayList<Card>();
        for (Card c : context.getPlayer().getHand()) {
            if (c.is(Type.Action, context.getPlayer()) && !c.is(Type.Duration, context.getPlayer())) {
                valid.add(c);
            }
        }
        return valid.isEmpty() ? null : highestCard(context, valid);
    }

    @Override
    public Card[] sentinel_cardsToTrash(MoveContext context, Card[] cards) {
        ArrayList<Card> toTrash = new ArrayList<Card>();
        for (Card c : cards) {
            if (toTrash.size() >= 2) break;
            if (c.equals(Cards.curse) || c.equals(Cards.copper) || (c.equals(Cards.estate) && turnCount < 10)) {
                toTrash.add(c);
            }
        }
        return toTrash.toArray(new Card[0]);
    }

    @Override
    public TownOption town_chooseOption(MoveContext context, TownOption[] options) {
        List<TownOption> opts = Arrays.asList(options);
        if (getActionCardCount(context.getPlayer().getHand().toArray(), context.getPlayer()) > 0 && opts.contains(TownOption.DrawAndActions)) {
            return TownOption.DrawAndActions;
        }
        if (opts.contains(TownOption.BuyAndGold)) return TownOption.BuyAndGold;
        return options[0];
    }

    @Override
    public Card barbarian_cardToGain(MoveContext context, Card trashedCard) {
        Card best = null;
        int bestCost = -1;
        Player p = context.getPlayer();
        int maxCost = trashedCard.getCost(context) - 1;
        int maxDebt = trashedCard.getDebtCost(context);
        boolean potion = trashedCard.costPotion();
        for (Card c : context.game.getCardsInGame(GetCardsInGameOptions.TopOfPiles, true)) {
            if (context.game.pileSize(c) > 0 && Cards.isSupplyCard(c)
                    && c.getCost(context) <= maxCost && c.getDebtCost(context) <= maxDebt
                    && (!c.costPotion() || potion) && CardImplAllies.sharesType(trashedCard, c, p)) {
                if (c.getCost(context) > bestCost) {
                    bestCost = c.getCost(context);
                    best = c;
                }
            }
        }
        return best;
    }

    @Override
    public boolean capitalCity_shouldDiscard(MoveContext context) {
        int junk = 0;
        for (Card c : context.getPlayer().getHand()) {
            if (isOnlyVictory(c, context.getPlayer()) || c.equals(Cards.curse) || c.equals(Cards.copper)) {
                junk++;
            }
        }
        return junk >= 2;
    }

    @Override
    public boolean capitalCity_shouldPayForCards(MoveContext context) {
        return context.getCoins() >= 2 && context.getActionsLeft() > 0;
    }

    @Override
    public Card contract_cardToSetAside(MoveContext context) {
        ArrayList<Card> actions = new ArrayList<Card>();
        for (Card c : context.getPlayer().getHand()) {
            if (c.is(Type.Action, context.getPlayer())) actions.add(c);
        }
        return actions.isEmpty() ? null : highestCard(context, actions);
    }

    @Override
    public Card hunter_cardToPutInHand(MoveContext context, Card[] candidates, Type type) {
        return highestCard(context, Arrays.asList(candidates));
    }

    @Override
    public Card importer_cardToGain(MoveContext context) {
        return bestCardInPlay(context, 5, true);
    }

    @Override
    public Card[] skirmisher_attack_cardsToKeep(MoveContext context) {
        return militia_attack_cardsToKeep(context);
    }

    @Override
    public Card specialist_cardToPlay(MoveContext context) {
        ArrayList<Card> eligible = new ArrayList<Card>();
        for (Card c : context.getPlayer().getHand()) {
            if (c.is(Type.Action, context.getPlayer()) || c.is(Type.Treasure, context.getPlayer(), context)) {
                eligible.add(c);
            }
        }
        return eligible.isEmpty() ? null : highestCard(context, eligible);
    }

    @Override
    public SpecialistOption specialist_chooseOption(MoveContext context, SpecialistOption[] options, Card played) {
        List<SpecialistOption> opts = Arrays.asList(options);
        if (played != null && played.getCost(context) >= 5 && context.game.pileSize(played) > 0 && opts.contains(SpecialistOption.GainCopy)) {
            return SpecialistOption.GainCopy;
        }
        if (opts.contains(SpecialistOption.PlayAgain)) return SpecialistOption.PlayAgain;
        return options[0];
    }

    @Override
    public Card swap_cardToReturn(MoveContext context) {
        Card lowest = null;
        int lowCost = 99;
        for (Card c : context.getPlayer().getHand()) {
            if (c.is(Type.Action, context.getPlayer()) && context.game.getPile(c) != null && c.getCost(context) < lowCost) {
                lowCost = c.getCost(context);
                lowest = c;
            }
        }
        return (lowCost <= 3) ? lowest : null;
    }

    @Override
    public Card swap_cardToGain(MoveContext context, Card returnedCard) {
        Card best = null;
        int bestCost = -1;
        for (Card c : context.game.getCardsInGame(GetCardsInGameOptions.TopOfPiles, true, Type.Action)) {
            if (context.game.pileSize(c) > 0 && !c.equals(returnedCard)
                    && c.getCost(context) <= 5 && c.getDebtCost(context) == 0 && !c.costPotion()) {
                if (c.getCost(context) > bestCost) {
                    bestCost = c.getCost(context);
                    best = c;
                }
            }
        }
        return best;
    }

    @Override
    public boolean rotate_shouldRotate(MoveContext context, Card pilePlaceholder) {
        CardPile pile = context.game.getPile(pilePlaceholder);
        if (pile == null || pile.isEmpty()) return false;
        return pile.topCard().getCost(context) <= 3 && turnCount >= 3;
    }

    @Override
    public Card herbGatherer_cardToPlay(MoveContext context, Card[] treasures) {
        return highestCard(context, Arrays.asList(treasures));
    }

    @Override
    public Card acolyte_cardToTrash(MoveContext context) {
        for (Card c : context.getPlayer().getHand()) {
            if (c.equals(Cards.estate)) return c;
        }
        return null;
    }

    @Override
    public boolean acolyte_shouldTrashSelf(MoveContext context) {
        CardPile augurs = context.game.getPile(Cards.virtualAugurs);
        return augurs != null && !augurs.isEmpty() && augurs.topCard().getCost(context) >= 5;
    }

    @Override
    public Card sorceress_cardToName(MoveContext context) {
        return wishingWell_cardGuess(context, null);
    }

    @Override
    public Card sibyl_cardToTopdeck(MoveContext context) {
        return highestCard(context, context.getPlayer().getHand().toArrayList());
    }

    @Override
    public Card sibyl_cardToBottomdeck(MoveContext context) {
        return lowestCard(context, context.getPlayer().getHand(), false);
    }

    @Override
    public Card battlePlan_cardToReveal(MoveContext context) {
        for (Card c : context.getPlayer().getHand()) {
            if (c.is(Type.Attack, context.getPlayer())) return c;
        }
        return null;
    }

    @Override
    public Card battlePlan_pileToRotate(MoveContext context, Card[] piles) {
        for (Card c : piles) {
            if (c.getCost(context) <= 3) return c;
        }
        return null;
    }

    @Override
    public Card archer_cardToHide(MoveContext context) {
        return highestCard(context, context.getPlayer().getHand().toArrayList());
    }

    @Override
    public Card archer_cardToDiscard(MoveContext context, Player target, Card[] revealed) {
        return highestCard(context, Arrays.asList(revealed));
    }

    @Override
    public Card hillFort_cardToGain(MoveContext context) {
        return bestCardInPlay(context, 4, true);
    }

    @Override
    public HillFortOption hillFort_chooseOption(MoveContext context, HillFortOption[] options, Card gained) {
        List<HillFortOption> opts = Arrays.asList(options);
        if (opts.contains(HillFortOption.DrawAndAction)) return HillFortOption.DrawAndAction;
        return options[0];
    }

    @Override
    public StrongholdOption stronghold_chooseOption(MoveContext context, StrongholdOption[] options) {
        List<StrongholdOption> opts = Arrays.asList(options);
        if (opts.contains(StrongholdOption.NextTurnCards)) return StrongholdOption.NextTurnCards;
        return options[0];
    }

    @Override
    public Card oldMap_cardToDiscard(MoveContext context) {
        Card c = pickOutCard(context.getPlayer().getHand(), getTrashCards());
        if (c == null) c = lowestCard(context, context.getPlayer().getHand(), false);
        return c;
    }

    @Override
    public Card sunkenTreasure_cardToGain(MoveContext context, Card[] validActions) {
        return highestCard(context, Arrays.asList(validActions));
    }

    @Override
    public TownCrierOption townCrier_chooseOption(MoveContext context, TownCrierOption[] options) {
        List<TownCrierOption> opts = Arrays.asList(options);
        if (turnCount <= 4 && opts.contains(TownCrierOption.GainSilver)) return TownCrierOption.GainSilver;
        if (opts.contains(TownCrierOption.DrawAndAction)) return TownCrierOption.DrawAndAction;
        if (opts.contains(TownCrierOption.AddGold)) return TownCrierOption.AddGold;
        return options[0];
    }

    @Override
    public BlacksmithOption blacksmith_chooseOption(MoveContext context, BlacksmithOption[] options) {
        List<BlacksmithOption> opts = Arrays.asList(options);
        if (context.getPlayer().getHand().size() <= 3 && opts.contains(BlacksmithOption.DrawToSix)) {
            return BlacksmithOption.DrawToSix;
        }
        if (context.getActionsLeft() == 0 && getActionCardCount(context.getPlayer().getHand().toArray(), context.getPlayer()) > 0 && opts.contains(BlacksmithOption.DrawAndAction)) {
            return BlacksmithOption.DrawAndAction;
        }
        if (opts.contains(BlacksmithOption.DrawTwo)) return BlacksmithOption.DrawTwo;
        return options[0];
    }

    @Override
    public Card miller_cardToPutInHand(MoveContext context, Card[] topCards) {
        return highestCard(context, Arrays.asList(topCards));
    }

    @Override
    public Card elder_cardToPlay(MoveContext context) {
        ArrayList<Card> actions = new ArrayList<Card>();
        for (Card c : context.getPlayer().getHand()) {
            if (c.is(Type.Action, context.getPlayer())) actions.add(c);
        }
        return actions.isEmpty() ? null : highestCard(context, actions);
    }

    @Override
    public Card student_cardToTrash(MoveContext context) {
        for (Card c : context.getPlayer().getHand()) {
            if (c.equals(Cards.copper)) return c;
        }
        Card c = pickOutCard(context.getPlayer().getHand(), getTrashCards());
        if (c == null) c = lowestCard(context, context.getPlayer().getHand(), false);
        return c;
    }

    @Override
    public Card conjurer_cardToGain(MoveContext context) {
        return bestCardInPlay(context, 4, true);
    }

    @Override
    public Card sorcerer_cardToName(MoveContext context) {
        return wishingWell_cardGuess(context, null);
    }

    @Override
    public Card lich_cardToGainFromTrash(MoveContext context, Card[] candidates) {
        return highestCard(context, Arrays.asList(candidates));
    }

    // 23 Allies AI
    @Override
    public Card architectsGuild_cardToGain(MoveContext context, Card gainedCard) {
        if (gainedCard == null || gainedCard.getCost(context) <= 3) return null;
        Card best = null;
        int bestCost = -1;
        int maxCost = gainedCard.getCost(context) - 1;
        int maxDebt = gainedCard.getDebtCost(context);
        boolean potion = gainedCard.costPotion();
        for (Card c : context.game.getCardsInGame(GetCardsInGameOptions.TopOfPiles, true)) {
            if (context.game.pileSize(c) > 0 && Cards.isSupplyCard(c) && !c.is(Type.Victory, context.getPlayer())
                    && c.getCost(context) <= maxCost && c.getDebtCost(context) <= maxDebt
                    && (!c.costPotion() || potion)) {
                if (c.getCost(context) > bestCost) {
                    bestCost = c.getCost(context);
                    best = c;
                }
            }
        }
        return best;
    }

    @Override
    public BandOfNomadsOption bandOfNomads_chooseOption(MoveContext context, Card gainedCard) {
        if (context.phase == MoveContext.TurnPhase.Action) {
            return BandOfNomadsOption.AddCard;
        }
        return BandOfNomadsOption.AddBuy;
    }

    @Override
    public Card caveDwellers_cardToDiscard(MoveContext context) {
        for (Card c : context.getPlayer().getHand()) {
            if (c.equals(Cards.curse) || isOnlyVictory(c, context.getPlayer())) {
                return c;
            }
        }
        return null;
    }

    @Override
    public boolean circleOfWitches_shouldSpendFavors(MoveContext context) {
        return context.game.pileSize(Cards.curse) > 0;
    }

    @Override
    public boolean cityState_shouldPlay(MoveContext context, Card gainedAction) {
        return gainedAction != null && gainedAction.getCost(context) >= 4;
    }

    @Override
    public Card[] coastalHaven_cardsToKeep(MoveContext context, int maxKeep) {
        ArrayList<Card> keep = new ArrayList<Card>();
        for (Card c : context.getPlayer().getHand()) {
            if (keep.size() >= maxKeep) break;
            if (c.getCost(context) >= 4 && !isOnlyVictory(c, context.getPlayer())) {
                keep.add(c);
            }
        }
        return keep.toArray(new Card[0]);
    }

    @Override
    public Card craftersGuild_cardToGain(MoveContext context) {
        return bestCardInPlay(context, 4, true);
    }

    @Override
    public boolean desertGuides_shouldSpendFavor(MoveContext context) {
        int goodCards = 0;
        for (Card c : context.getPlayer().getHand()) {
            if (!isOnlyVictory(c, context.getPlayer()) && !c.equals(Cards.curse)) {
                goodCards++;
            }
        }
        return goodCards <= 2;
    }

    @Override
    public Card familyOfInventors_pileToReduce(MoveContext context, Card[] validPiles) {
        Card best = null;
        int bestCost = -1;
        for (Card c : validPiles) {
            if (c.getCost(context) >= 4 && c.getCost(context) > bestCost) {
                bestCost = c.getCost(context);
                best = c;
            }
        }
        return best;
    }

    @Override
    public boolean fellowshipOfScribes_shouldSpendFavor(MoveContext context) {
        return true;
    }

    @Override
    public boolean forestDwellers_shouldSpendFavor(MoveContext context) {
        return context.getPlayer().getFavors() >= 2;
    }

    @Override
    public Card[] forestDwellers_cardsToDiscard(MoveContext context, Card[] topCards) {
        ArrayList<Card> disc = new ArrayList<Card>();
        for (Card c : topCards) {
            if (c.equals(Cards.curse) || isOnlyVictory(c, context.getPlayer())) {
                disc.add(c);
            }
        }
        return disc.toArray(new Card[0]);
    }

    @Override
    public boolean gangOfPickpockets_shouldSpendFavor(MoveContext context) {
        return context.getPlayer().getHand().size() > 4;
    }

    @Override
    public boolean islandFolk_shouldSpendFavors(MoveContext context) {
        return true;
    }

    @Override
    public Card marketTowns_cardToPlay(MoveContext context) {
        ArrayList<Card> valid = new ArrayList<Card>();
        for (Card c : context.getPlayer().getHand()) {
            if (context.game.isValidAction(context, c)) valid.add(c);
        }
        return valid.isEmpty() ? null : highestCard(context, valid);
    }

    @Override
    public boolean mountainFolk_shouldSpendFavors(MoveContext context) {
        return true;
    }

    @Override
    public Card[] orderOfAstrologers_cardsForTop(MoveContext context, Card[] cards, int maxCards) {
        ArrayList<Card> top = new ArrayList<Card>();
        for (Card c : cards) {
            if (top.size() >= maxCards) break;
            if (c.getCost(context) >= 5 && !isOnlyVictory(c, context.getPlayer())) {
                top.add(c);
            }
        }
        return top.toArray(new Card[0]);
    }

    @Override
    public Card[] orderOfMasons_cardsToDiscard(MoveContext context, Card[] cards, int maxCards) {
        ArrayList<Card> disc = new ArrayList<Card>();
        for (Card c : cards) {
            if (disc.size() >= maxCards) break;
            if (c.equals(Cards.curse) || isOnlyVictory(c, context.getPlayer())) {
                disc.add(c);
            }
        }
        return disc.toArray(new Card[0]);
    }

    @Override
    public Card[] peacefulCult_cardsToTrash(MoveContext context, int maxTrash) {
        ArrayList<Card> trash = new ArrayList<Card>();
        for (Card c : context.getPlayer().getHand()) {
            if (trash.size() >= maxTrash) break;
            if (c.equals(Cards.curse) || (c.equals(Cards.estate) && turnCount < 10) || (c.equals(Cards.copper) && getCurrencyTotal(context) > 6)) {
                trash.add(c);
            }
        }
        return trash.toArray(new Card[0]);
    }

    @Override
    public boolean trappersLodge_shouldTopdeck(MoveContext context, Card gainedCard) {
        return gainedCard != null && gainedCard.getCost(context) >= 5 && !isOnlyVictory(gainedCard, context.getPlayer());
    }

    @Override
    public Card woodworkersGuild_cardToTrash(MoveContext context) {
        for (Card c : context.getPlayer().getHand()) {
            if (c.is(Type.Action, context.getPlayer()) && c.getCost(context) <= 3) {
                return c;
            }
        }
        return null;
    }

    @Override
    public Card woodworkersGuild_cardToGain(MoveContext context) {
        Card best = null;
        int bestCost = -1;
        for (Card c : context.game.getCardsInGame(GetCardsInGameOptions.TopOfPiles, true, Type.Action)) {
            if (context.game.pileSize(c) > 0 && c.getCost(context) > bestCost) {
                bestCost = c.getCost(context);
                best = c;
            }
        }
        return best;
    }

    // ---- Plunder Baseline AI ----

    private Card bestSupplyCardUpTo(MoveContext context, int maxCost, Type requiredType) {
        Card best = null;
        int bestScore = -1;
        for (Card c : context.game.getCardsInGame(GetCardsInGameOptions.TopOfPiles, true)) {
            if (!Cards.isSupplyCard(c) || context.game.pileSize(c) <= 0) continue;
            if (c.equals(Cards.curse) || c.costPotion() || c.getDebtCost(context) > 0) continue;
            if (requiredType != null && !c.is(requiredType, context.getPlayer(), context)) continue;
            int cost = c.getCost(context);
            if (cost <= maxCost && cost > bestScore) {
                bestScore = cost;
                best = c;
            }
        }
        return best;
    }

    private Card lowestValueCardInHand(MoveContext context, Type requiredType) {
        Card worst = null;
        int worstCost = Integer.MAX_VALUE;
        for (Card c : context.getPlayer().getHand()) {
            if (requiredType != null && !c.is(requiredType, context.getPlayer(), context)) continue;
            if (c.equals(Cards.curse)) return c;
            int cost = c.getCost(context);
            if (c.equals(Cards.estate) && turnCount < 12) cost = -1;
            if (cost < worstCost) {
                worstCost = cost;
                worst = c;
            }
        }
        return worst;
    }

    private Card optionalTrashFromHand(MoveContext context) {
        for (Card c : context.getPlayer().getHand()) {
            if (c.equals(Cards.curse)) return c;
        }
        for (Card c : context.getPlayer().getHand()) {
            if (c.equals(Cards.estate) && turnCount < 10) return c;
        }
        if (getCurrencyTotal(context) > 6) {
            for (Card c : context.getPlayer().getHand()) {
                if (c.equals(Cards.copper)) return c;
            }
        }
        return null;
    }

    @Override
    public CabinBoyOption cabinBoy_chooseOption(MoveContext context, CabinBoyOption[] options) {
        return CabinBoyOption.AddGold;
    }

    @Override
    public Card cabinBoy_cardToGain(MoveContext context) {
        return bestSupplyCardUpTo(context, 10, Type.Duration);
    }

    @Override
    public Card[] cage_cardsToSetAside(MoveContext context) {
        ArrayList<Card> setAside = new ArrayList<Card>();
        for (Card c : context.getPlayer().getHand()) {
            if (setAside.size() >= 4) break;
            if (c.is(Type.Victory, context.getPlayer()) || c.equals(Cards.curse)) {
                setAside.add(c);
            }
        }
        return setAside.toArray(new Card[0]);
    }

    @Override
    public Card crucible_cardToTrash(MoveContext context) {
        Card c = lowestValueCardInHand(context, null);
        return c != null ? c : (context.getPlayer().getHand().isEmpty() ? null : context.getPlayer().getHand().get(0));
    }

    @Override
    public Card[] cutthroat_attack_cardsToDiscard(MoveContext context, int numToDiscard) {
        return discardAttack_cardsToKeep(context, 3);
    }

    private Card[] discardAttack_cardsToKeep(MoveContext context, int targetHandSize) {
        int toDiscard = context.getPlayer().getHand().size() - targetHandSize;
        if (toDiscard <= 0) return new Card[0];
        ArrayList<Card> copy = new ArrayList<Card>(context.getPlayer().getHand().toArrayList());
        Collections.sort(copy, new Util.CardCostComparator());
        Card[] res = new Card[Math.min(toDiscard, copy.size())];
        for (int i = 0; i < res.length; i++) res[i] = copy.get(i);
        return res;
    }

    @Override
    public Card enlarge_cardToTrash(MoveContext context) {
        return remodel_cardToTrash(context);
    }

    @Override
    public Card enlarge_cardToGain(MoveContext context, int maxCost, int maxDebt, boolean potion) {
        return remodel_cardToObtain(context, maxCost, maxDebt, potion);
    }

    @Override
    public Card figurine_cardToDiscard(MoveContext context) {
        return lowestValueCardInHand(context, Type.Action);
    }

    @Override
    public Card firstMate_cardToPlay(MoveContext context) {
        Card best = null;
        int bestCost = -1;
        for (Card c : context.getPlayer().getHand()) {
            if (c.is(Type.Action, context.getPlayer()) && c.getCost(context) > bestCost) {
                bestCost = c.getCost(context);
                best = c;
            }
        }
        return best;
    }

    @Override
    public Card fortuneHunter_cardToPlay(MoveContext context, Card[] treasures) {
        Card best = null;
        int bestCost = -1;
        for (Card c : treasures) {
            if (c.getCost(context) > bestCost) {
                bestCost = c.getCost(context);
                best = c;
            }
        }
        return best;
    }

    @Override
    public Card[] frigate_cardsToDiscard(MoveContext context, int numToDiscard) {
        return discardAttack_cardsToKeep(context, 4);
    }

    @Override
    public GondolaOption gondola_chooseOption(MoveContext context, GondolaOption[] options) {
        return GondolaOption.Now;
    }

    @Override
    public Card gondola_actionToPlay(MoveContext context) {
        return firstMate_cardToPlay(context);
    }

    @Override
    public Card[] grotto_cardsToSetAside(MoveContext context) {
        ArrayList<Card> res = new ArrayList<Card>();
        for (Card c : context.getPlayer().getHand()) {
            if (res.size() >= 4) break;
            if (c.equals(Cards.curse) || c.is(Type.Victory, context.getPlayer()) || c.equals(Cards.copper)) {
                res.add(c);
            }
        }
        return res.toArray(new Card[0]);
    }

    @Override
    public Card kingsCache_cardToPlay(MoveContext context) {
        Card best = null;
        int bestCost = -1;
        for (Card c : context.getPlayer().getHand()) {
            if (c.is(Type.Treasure, context.getPlayer(), context) && c.getCost(context) > bestCost) {
                bestCost = c.getCost(context);
                best = c;
            }
        }
        return best;
    }

    @Override
    public Card[] mapmaker_cardsToKeep(MoveContext context, Card[] topCards) {
        ArrayList<Card> list = new ArrayList<Card>(Arrays.asList(topCards));
        Collections.sort(list, new Util.CardCostComparatorDesc());
        int n = Math.min(2, list.size());
        return list.subList(0, n).toArray(new Card[0]);
    }

    @Override
    public boolean mapmaker_shouldPlay(MoveContext context) {
        return true;
    }

    @Override
    public Card maroon_cardToTrash(MoveContext context) {
        Card c = lowestValueCardInHand(context, null);
        return c != null ? c : (context.getPlayer().getHand().isEmpty() ? null : context.getPlayer().getHand().get(0));
    }

    @Override
    public boolean miningRoad_shouldPlayTreasure(MoveContext context, Card treasure) {
        return true;
    }

    @Override
    public Card pickaxe_cardToTrash(MoveContext context) {
        for (Card c : context.getPlayer().getHand()) {
            if (c.equals(Cards.silver) || c.getCost(context) == 3) return c;
        }
        return crucible_cardToTrash(context);
    }

    @Override
    public Card pilgrim_cardToPutOnDeck(MoveContext context) {
        return lowestValueCardInHand(context, null);
    }

    @Override
    public QuartermasterOption quartermaster_chooseOption(MoveContext context, QuartermasterOption[] options) {
        for (QuartermasterOption o : options) {
            if (o == QuartermasterOption.TakeToHand && !context.getPlayer().quartermaster.isEmpty() && context.getPlayer().quartermaster.get(0).size() >= 2) {
                return QuartermasterOption.TakeToHand;
            }
        }
        return QuartermasterOption.GainAndSetAside;
    }

    @Override
    public Card quartermaster_cardToGain(MoveContext context) {
        return bestSupplyCardUpTo(context, 4, null);
    }

    @Override
    public Card quartermaster_cardToTake(MoveContext context, Card[] setAside) {
        Card best = setAside[0];
        for (Card c : setAside) {
            if (c.getCost(context) > best.getCost(context)) best = c;
        }
        return best;
    }

    @Override
    public Card rope_cardToTrash(MoveContext context) {
        return optionalTrashFromHand(context);
    }

    @Override
    public Card[] secludedShrine_cardsToTrash(MoveContext context) {
        ArrayList<Card> trash = new ArrayList<Card>();
        for (Card c : context.getPlayer().getHand()) {
            if (trash.size() >= 2) break;
            if (c.equals(Cards.curse) || (c.equals(Cards.estate) && turnCount < 10)) trash.add(c);
        }
        return trash.toArray(new Card[0]);
    }

    @Override
    public Card shaman_cardToTrash(MoveContext context) {
        return optionalTrashFromHand(context);
    }

    @Override
    public Card shaman_cardToGainFromTrash(MoveContext context, Card[] candidates) {
        Card best = candidates[0];
        for (Card c : candidates) {
            if (c.getCost(context) > best.getCost(context) && !c.equals(Cards.curse)) best = c;
        }
        return best;
    }

    @Override
    public Card silverMine_cardToGain(MoveContext context, int maxCost, int maxDebt, boolean potion) {
        return bestSupplyCardUpTo(context, maxCost, Type.Treasure);
    }

    @Override
    public Card siren_actionToTrash(MoveContext context) {
        return lowestValueCardInHand(context, Type.Action);
    }

    @Override
    public boolean stowaway_shouldPlay(MoveContext context) {
        return true;
    }

    @Override
    public Card tools_cardToGain(MoveContext context, Card[] inPlayCards) {
        Card best = inPlayCards[0];
        for (Card c : inPlayCards) {
            if (c.getCost(context) > best.getCost(context)) best = c;
        }
        return best;
    }

    @Override
    public boolean trickster_shouldSetAside(MoveContext context, Card treasure) {
        return treasure != null && treasure.getCost(context) >= 3;
    }

    // ---- Plunder Loot AI ----

    @Override
    public AmphoraOption amphora_chooseOption(MoveContext context, AmphoraOption[] options) {
        return AmphoraOption.Now;
    }

    @Override
    public Card hammer_cardToGain(MoveContext context) {
        return bestSupplyCardUpTo(context, 4, null);
    }

    @Override
    public boolean insignia_shouldTopdeck(MoveContext context, Card gainedCard) {
        return gainedCard != null && gainedCard.getCost(context) >= 5 && !isOnlyVictory(gainedCard, context.getPlayer());
    }

    @Override
    public OrbOption orb_chooseOption(MoveContext context, OrbOption[] options) {
        return OrbOption.BuyAndGold;
    }

    @Override
    public Card orb_cardToPlay(MoveContext context, Card[] discardCards) {
        Card best = null;
        int bestCost = -1;
        for (Card c : discardCards) {
            if (c.getCost(context) > bestCost) {
                bestCost = c.getCost(context);
                best = c;
            }
        }
        return best;
    }

    @Override
    public Card prizeGoat_cardToTrash(MoveContext context) {
        return optionalTrashFromHand(context);
    }

    @Override
    public Card puzzleBox_cardToSetAside(MoveContext context) {
        return firstMate_cardToPlay(context);
    }

    @Override
    public Card[] sextant_cardsToDiscard(MoveContext context, Card[] topCards) {
        ArrayList<Card> disc = new ArrayList<Card>();
        for (Card c : topCards) {
            if (c.equals(Cards.curse) || c.is(Type.Victory, context.getPlayer()) || c.equals(Cards.copper)) {
                disc.add(c);
            }
        }
        return disc.toArray(new Card[0]);
    }

    @Override
    public Card spellScroll_cardToGain(MoveContext context, int maxCost, int maxDebt, boolean potion) {
        return bestSupplyCardUpTo(context, maxCost, null);
    }

    @Override
    public boolean spellScroll_shouldPlay(MoveContext context, Card gained) {
        return gained != null && (gained.is(Type.Treasure, context.getPlayer(), context) || gained.is(Type.Action, context.getPlayer()));
    }

    @Override
    public Card staff_actionToPlay(MoveContext context) {
        return firstMate_cardToPlay(context);
    }

    @Override
    public Card[] sword_attack_cardsToDiscard(MoveContext context, int numToDiscard) {
        return discardAttack_cardsToKeep(context, 4);
    }

    // ---- Plunder Traits AI ----

    @Override
    public FatedOption fated_chooseOption(MoveContext context, Card fatedCard) {
        return FatedOption.Top;
    }

    @Override
    public boolean friendly_shouldDiscardToGain(MoveContext context, Card friendlyCard) {
        return true;
    }

    @Override
    public Card inherited_startingCardToReplace(MoveContext context, Card inheritedCard) {
        return Cards.estate;
    }

    @Override
    public Card inspiring_cardToPlay(MoveContext context) {
        for (Card c : context.getPlayer().getHand()) {
            if (c.is(Type.Action, context.getPlayer()) && context.countCardsInPlayByName(c) == 0) {
                return c;
            }
        }
        return null;
    }

    @Override
    public Card[] patient_cardsToSetAside(MoveContext context, Card[] patientCards) {
        return patientCards;
    }

    @Override
    public Card pious_cardToTrash(MoveContext context) {
        return optionalTrashFromHand(context);
    }

    @Override
    public boolean shy_shouldDiscard(MoveContext context, Card shyCard) {
        return true;
    }

    // ---- Plunder Events AI ----

    @Override
    public Card[] avoid_cardsToDiscard(MoveContext context, Card[] cards) {
        ArrayList<Card> disc = new ArrayList<Card>();
        for (Card c : cards) {
            if (disc.size() >= 3) break;
            if (c.equals(Cards.curse) || c.equals(Cards.estate) || c.equals(Cards.copper)) disc.add(c);
        }
        return disc.toArray(new Card[0]);
    }

    @Override
    public Card bury_cardToBottomdeck(MoveContext context, Card[] discardCards) {
        if (discardCards == null || discardCards.length == 0) return null;
        return discardCards[0];
    }

    @Override
    public Card[] foray_cardsToDiscard(MoveContext context) {
        ArrayList<Card> res = new ArrayList<Card>();
        HashSet<String> names = new HashSet<String>();
        HashSet<Integer> pickedIdx = new HashSet<Integer>();
        CardList hand = context.getPlayer().getHand();
        for (int i = 0; i < hand.size() && res.size() < 3; i++) {
            Card c = hand.get(i);
            if (names.add(c.getName())) {
                res.add(c);
                pickedIdx.add(i);
            }
        }
        for (int i = 0; i < hand.size() && res.size() < 3; i++) {
            if (!pickedIdx.contains(i)) {
                res.add(hand.get(i));
                pickedIdx.add(i);
            }
        }
        return res.toArray(new Card[0]);
    }

    @Override
    public Card invasion_attackToPlay(MoveContext context) {
        for (Card c : context.getPlayer().getHand()) {
            if (c.is(Type.Attack, context.getPlayer())) return c;
        }
        return null;
    }

    @Override
    public Card invasion_actionToGain(MoveContext context) {
        return bestSupplyCardUpTo(context, 10, Type.Action);
    }

    @Override
    public Card[] maelstrom_cardsToTrash(MoveContext context) {
        return discardAttack_cardsToKeep(context, Math.max(0, context.getPlayer().getHand().size() - 3));
    }

    @Override
    public Card maelstrom_otherPlayerCardToTrash(MoveContext context) {
        return crucible_cardToTrash(context);
    }

    @Override
    public Card peril_actionToTrash(MoveContext context) {
        return lowestValueCardInHand(context, Type.Action);
    }

    @Override
    public Card prosper_treasureToGain(MoveContext context, Card[] remainingTreasures) {
        Card best = null;
        int bestCost = -1;
        for (Card c : remainingTreasures) {
            if (c.equals(Cards.copper)) continue;
            if (c.getCost(context) > bestCost) {
                bestCost = c.getCost(context);
                best = c;
            }
        }
        return best;
    }

    @Override
    public ScroungeOption scrounge_chooseOption(MoveContext context, ScroungeOption[] options) {
        for (Card c : context.game.trashPile) {
            if (c.equals(Cards.estate)) return ScroungeOption.GainEstate;
        }
        return ScroungeOption.TrashCard;
    }

    @Override
    public Card scrounge_cardToTrash(MoveContext context) {
        return crucible_cardToTrash(context);
    }

    @Override
    public Card scrounge_cardToGain(MoveContext context) {
        return bestSupplyCardUpTo(context, 5, null);
    }

    // ---- Rising Sun Baseline AI ----

    @Override
    public Card alley_cardToDiscard(MoveContext context) {
        return lowestValueCardInHand(context, null);
    }

    @Override
    public Card change_cardToTrash(MoveContext context) {
        return crucible_cardToTrash(context);
    }

    @Override
    public Card change_cardToGain(MoveContext context, int minCoinCost) {
        Card best = null;
        int bestCost = Integer.MAX_VALUE;
        for (Card c : context.game.getCardsInGame(GetCardsInGameOptions.TopOfPiles, true)) {
            if (!Cards.isSupplyCard(c) || context.game.pileSize(c) <= 0) continue;
            if (c.costPotion() || c.getDebtCost(context) > 0) continue;
            int cost = c.getCost(context);
            if (cost >= minCoinCost && cost < bestCost) {
                bestCost = cost;
                best = c;
            }
        }
        return best;
    }

    @Override
    public Card craftsman_cardToGain(MoveContext context) {
        return bestSupplyCardUpTo(context, 5, null);
    }

    @Override
    public boolean goldMine_shouldGainGold(MoveContext context) {
        return context.getPlayer().getDebtTokenCount() == 0;
    }

    @Override
    public KitsuneOption kitsune_chooseOption(MoveContext context, KitsuneOption[] options) {
        for (KitsuneOption pref : new KitsuneOption[] { KitsuneOption.CurseAttack, KitsuneOption.AddGold, KitsuneOption.GainSilver, KitsuneOption.AddActions }) {
            for (KitsuneOption o : options) {
                if (o == pref) return o;
            }
        }
        return options[0];
    }

    @Override
    public Card mountainShrine_cardToTrash(MoveContext context) {
        return optionalTrashFromHand(context);
    }

    @Override
    public Card[] ninja_attack_cardsToDiscard(MoveContext context, int numToDiscard) {
        return discardAttack_cardsToKeep(context, 3);
    }

    @Override
    public Card riceBroker_cardToTrash(MoveContext context) {
        for (Card c : context.getPlayer().getHand()) {
            if (c.equals(Cards.copper)) return c;
        }
        return crucible_cardToTrash(context);
    }

    @Override
    public Card[] riverShrine_cardsToTrash(MoveContext context) {
        return secludedShrine_cardsToTrash(context);
    }

    @Override
    public Card riverShrine_cardToGain(MoveContext context) {
        return bestSupplyCardUpTo(context, 4, null);
    }

    @Override
    public Card[] rusticVillage_cardsToDiscard(MoveContext context) {
        ArrayList<Card> junk = new ArrayList<Card>();
        for (Card c : context.getPlayer().getHand()) {
            if (junk.size() >= 2) break;
            if (c.equals(Cards.curse) || c.is(Type.Victory, context.getPlayer())) junk.add(c);
        }
        return junk.size() == 2 ? junk.toArray(new Card[0]) : null;
    }

    @Override
    public Card[] samurai_attack_cardsToDiscard(MoveContext context, int numToDiscard) {
        return discardAttack_cardsToKeep(context, 3);
    }

    @Override
    public boolean snakeWitch_shouldReturnForCurse(MoveContext context) {
        return context.game.pileSize(Cards.curse) > 0;
    }

    @Override
    public Card tanuki_cardToTrash(MoveContext context) {
        return remodel_cardToTrash(context);
    }

    @Override
    public Card tanuki_cardToGain(MoveContext context, int maxCost, int maxDebt, boolean potion) {
        return remodel_cardToObtain(context, maxCost, maxDebt, potion);
    }

    // ---- Rising Sun Prophecies AI ----

    @Override
    public Card growth_cardToGain(MoveContext context, int maxCost, int maxDebt, boolean potion) {
        return bestSupplyCardUpTo(context, maxCost, null);
    }

    @Override
    public Card kindEmperor_actionToGain(MoveContext context) {
        return bestSupplyCardUpTo(context, 10, Type.Action);
    }

    @Override
    public SicknessOption sickness_chooseOption(MoveContext context, SicknessOption[] options) {
        return context.getPlayer().getHand().size() >= 4 ? SicknessOption.DiscardThree : SicknessOption.GainCurseOnDeck;
    }

    @Override
    public Card[] sickness_cardsToDiscard(MoveContext context) {
        return discardAttack_cardsToKeep(context, Math.max(0, context.getPlayer().getHand().size() - 3));
    }

    // ---- Rising Sun Events AI ----

    @Override
    public Card amass_actionToGain(MoveContext context) {
        return bestSupplyCardUpTo(context, 5, Type.Action);
    }

    @Override
    public int asceticism_coinsToPay(MoveContext context, int maxPay) {
        int junk = 0;
        for (Card c : context.getPlayer().getHand()) {
            if (c.equals(Cards.curse) || c.equals(Cards.estate)) junk++;
        }
        return Math.min(maxPay, junk);
    }

    @Override
    public Card[] asceticism_cardsToTrash(MoveContext context, int count) {
        return discardAttack_cardsToKeep(context, Math.max(0, context.getPlayer().getHand().size() - count));
    }

    @Override
    public Card continue_actionToGain(MoveContext context) {
        Card best = null;
        int bestCost = -1;
        for (Card c : context.game.getCardsInGame(GetCardsInGameOptions.TopOfPiles, true)) {
            if (!Cards.isSupplyCard(c) || context.game.pileSize(c) <= 0) continue;
            if (!c.is(Type.Action, context.getPlayer()) || c.is(Type.Attack, context.getPlayer())) continue;
            if (c.costPotion() || c.getDebtCost(context) > 0) continue;
            int cost = c.getCost(context);
            if (cost <= 4 && cost > bestCost) {
                bestCost = cost;
                best = c;
            }
        }
        return best;
    }

    @Override
    public Card credit_cardToGain(MoveContext context) {
        Card best = null;
        int bestCost = -1;
        for (Card c : context.game.getCardsInGame(GetCardsInGameOptions.TopOfPiles, true)) {
            if (!Cards.isSupplyCard(c) || context.game.pileSize(c) <= 0) continue;
            if (!(c.is(Type.Action, context.getPlayer()) || c.is(Type.Treasure, context.getPlayer(), context))) continue;
            if (c.costPotion() || c.getDebtCost(context) > 0) continue;
            int cost = c.getCost(context);
            if (cost <= 8 && cost > bestCost) {
                bestCost = cost;
                best = c;
            }
        }
        return best;
    }

    @Override
    public Card gather_cardToGain(MoveContext context, int exactCost) {
        for (Card c : context.game.getCardsInGame(GetCardsInGameOptions.TopOfPiles, true)) {
            if (Cards.isSupplyCard(c) && context.game.pileSize(c) > 0
                    && !c.costPotion() && c.getDebtCost(context) == 0 && c.getCost(context) == exactCost) {
                return c;
            }
        }
        return null;
    }

    @Override
    public Card kintsugi_cardToTrash(MoveContext context) {
        return remodel_cardToTrash(context);
    }

    @Override
    public Card kintsugi_cardToGain(MoveContext context, int maxCost, int maxDebt, boolean potion) {
        return remodel_cardToObtain(context, maxCost, maxDebt, potion);
    }

    @Override
    public Card practice_actionToPlay(MoveContext context) {
        return firstMate_cardToPlay(context);
    }

    @Override
    public Card receiveTribute_actionToGain(MoveContext context, Card[] validActions) {
        Card best = null;
        int bestCost = -1;
        for (Card c : validActions) {
            if (c.getCost(context) > bestCost) {
                bestCost = c.getCost(context);
                best = c;
            }
        }
        return best;
    }

    @Override
    public Card[] seaTrade_cardsToTrash(MoveContext context, int maxTrash) {
        ArrayList<Card> trash = new ArrayList<Card>();
        for (Card c : context.getPlayer().getHand()) {
            if (trash.size() >= maxTrash) break;
            if (c.equals(Cards.curse) || (c.equals(Cards.estate) && turnCount < 10)) trash.add(c);
        }
        return trash.toArray(new Card[0]);
    }
}
