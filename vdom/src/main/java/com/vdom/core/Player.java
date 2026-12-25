package com.vdom.core;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeMap;

import com.vdom.api.Card;
import com.vdom.api.GameEvent;
import com.vdom.core.Game.PossessionPossessorTokens;

public abstract class Player {

    Random rand = new Random(System.currentTimeMillis());

    public static final String RANDOM_AI = "Random AI";
    public static final String DISTINCT_CARDS = "Distinct Cards";
    public static final String ONE_COPY_CARDS = "One Copy Cards";
    public static final String THREE_PLUS_COPY_ACTION_CARDS = "Three Plus Copy Action Cards";
    public static final String NON_VICTORY_EMPTY_SUPPLY_PILE_CARDS = "Non Victory Empty Supply Pile Cards";
    public static final String SECOND_MOST_COMMON_ACTION_CARDS = "Second Most Common Action Cards";
    public static final String VICTORY_TOKENS = "Victory Tokens";

    // Only used by InteractivePlayer currently
    private String name;
    public int playerNumber;
    public int shuffleCount = 0;
    protected int turnCount = 0;
    public int vps;
    public boolean win = false;
    public int pirateShipTreasure;

    // The number of coin tokens held by the Coffers mat
    private int guildsCoinTokenCount;
    private int villagers;
    private int favors;
    private int debtTokenCount;

    private Card checkLeadCard;
    private int victoryTokens;
    private Map<Card, Integer> victoryTokensSource = new TreeMap<Card, Integer>();
    private boolean journeyTokenFaceUp;
    private boolean minusOneCoinTokenOn;
    private boolean minusOneCardTokenOn;
    protected CardList hand;
    protected CardList deck;
    protected CardList discard;
    protected CardList playedCards;
    protected CardList nextTurnBoons;
    protected CardList playedByPrince;
    protected CardList nativeVillage;
    protected CardList tavern;
    protected CardList exile;
    protected CardList invest;
    protected CardList prince;
    protected CardList summon;
    protected CardList island;
    protected CardList haven;
    protected ArrayList<ArrayList<Card>> gear;
    protected ArrayList<ArrayList<Card>> archive;
    protected CardList horseTraders;
    protected Card inheritance;
    protected Card save;
    protected CardList encampment;
    protected ArrayList<ArrayList<Card>> crypt;
    protected CardList boonsForCleanup;
    protected CardList states;
    protected int theRiversGiftDraw;
    protected CardList faithfulHound;
    protected CardList ghost;
    protected CardList cargoShip;
    protected ArrayList<ArrayList<Card>> research;
    protected int sinisterPlotTokens = 0;
    protected ArrayList<ArrayList<Card>> church;
    protected boolean boughtSeizeTheDay;
    protected CardList delay;
    protected int wayOfTheSquirrelDraw;
    protected CardList reap;
    protected CardList wayOfTheTurtle;
    protected CardList blockade;
    protected CardList farmhands;
    protected CardList joustProvinces;
    protected int farrierDraw;
    protected CardList royalGalley;
    protected CardList contract;
    protected CardList coastalHavenKept;
    protected ArrayList<Integer> garrisonTokens;
    protected int skipTurns;
    // Plunder player-level set-aside / state fields
    protected ArrayList<ArrayList<Card>> grotto;
    protected ArrayList<ArrayList<Card>> cage;
    protected CardList cageReadyForHand;
    protected ArrayList<ArrayList<Card>> quartermaster;
    protected CardList puzzleBox;
    protected CardList deliverCards;
    protected CardList tricksterCards;
    protected ArrayList<ArrayList<Card>> prepareCards;
    protected CardList hastyCards;
    protected CardList patientCards;
    protected CardList tirelessCards;
    // Rising Sun player-level set-aside / state fields
    protected CardList foresightCards;
    protected CardList bidingTimeCards;
    protected CardList rapidExpansionCards;
    protected boolean gainedGoldThisGame = false;
    protected Map<Player, Map<Cards.Kind, Integer>> attackDurationEffectsOnOthers;
    protected List<DurationEffect> startTurnDurationEffects;
    protected int championEffects = 0;
    protected boolean guardianEffect = false;
    protected CardList projectsBought = new CardList(this, "Projects");
    protected Map<Card, Integer> eventsBought = new HashMap<Card, Integer>();
    public Game game;
    public Player controlPlayer = this;
    public boolean controlled = false;
    
    static class DurationEffect {
    	public int numTurnsLeft;
    	public Card effect;
    	public Card sourceCard;
    	public Card emulator;
		public boolean isThronedEffect;
    	
    	public DurationEffect(Card card, int numTurnStarts, boolean isThronedEffect) {
			sourceCard = card;
			effect = card.getTemplateCard();
			numTurnsLeft = numTurnStarts;
			this.isThronedEffect = isThronedEffect;
		}
    }

    public boolean isPossessed() {
        return !controlled && !this.equals(controlPlayer);
    }
    
    public boolean isControlled() {
    	return controlled;
    }
    
    public void stopBeingControlled() {
    	controlPlayer = this;
    	controlled = false;
    }
    
    public void startBeingControlled(Player player) {
    	controlPlayer = player;
    	controlled = true;
    }

    public boolean achievementSingleCardFailed;
    public Card achievementSingleCardFirstKingdomCardBought;

    public void addVictoryTokens(MoveContext context, int vt, Card responsible) {
    	if (vt == 0) return;
        Player p = (Game.errataPossession == PossessionPossessorTokens.ALL && isPossessed()) ? controlPlayer : this;
        p.victoryTokens += vt;

        responsible = responsible.getTemplateCard();
        if (p.victoryTokensSource.containsKey(responsible))
            p.victoryTokensSource.put(responsible, p.victoryTokensSource.get(responsible) + vt);
        else
            p.victoryTokensSource.put(responsible, vt);

        GameEvent event = new GameEvent(GameEvent.EventType.VPTokensObtained, isPossessed() ? new MoveContext(context.game, p) : context);
        event.setAmount(vt);
        context.game.broadcastEvent(event);

    	//How to track vp gained in a turn by possessing player?
    	if (!isPossessed())
    		context.vpsGainedThisTurn += vt;
    }

    public int getTotalCardsBoughtThisTurn(MoveContext context) {
        return context.getTotalCardsBoughtThisTurn();
    }

    public int getTotalEventsBoughtThisTurn(MoveContext context) {
        return context.getTotalEventsBoughtThisTurn();
    }
    
    public int getTotalProjectsBoughtThisTurn(MoveContext context) {
        return context.getTotalProjectsBoughtThisTurn();
    }

    public boolean isAi() {
        return true;
    }

    public void setName(String name) {
        this.name = name.replace("_", " ");
    }

    public int getCurrencyTotal(MoveContext context) {
        int coin = 0;
        for (Card card : getAllCards()) {
            if (card.is(Type.Treasure, context.getPlayer(), context)) {
                coin += card.getAddGold();
                if (card.getKind() == Cards.Kind.Bank) {
                   coin += 1;
                }
            }
        }
        return coin;
    }

    public int getMyCardCount(Card card) {
        if (card.isPlaceholderCard()) {
            int count = 0;
            for (Card template : game.getPile(card).getTemplateCards()) {
                count += Util.getCardCount(getAllCards(), template);
            }
            return count;
        }
        return Util.getCardCount(getAllCards(), card);
    }
    public int getTurnCount() {
        return turnCount;
    }

    public void newTurn() {
        turnCount++;
    }
    
    public void addStartTurnDurationEffect(Card card, int numTurnStarts, boolean isThronedEffect) {
    	startTurnDurationEffects.add(new DurationEffect(card, numTurnStarts, isThronedEffect));
    }
    
    public void addStartTurnDurationEffect(DurationEffect pendingEffect) {
    	// For cards like Cargo Ship where the effect isn't applied until after playing the card
    	startTurnDurationEffects.add(pendingEffect);
    }

    public ArrayList<Card> getActionCards(Card[] cards, Player player) {
        ArrayList<Card> actionCards = new ArrayList<Card>();
        for (Card card : cards) {
            if (card.is(Type.Action, player)) {
                actionCards.add(card);
            }
        }

        return actionCards;
    }

    public int getActionCardCount(Card[] cards, Player player) {
        return getActionCards(cards, player).size();
    }

    public int getMyAddActionCardCount() {
        int addActionsCards = 0;
        for (Card card : getAllCards()) {
            if (card.is(Type.Action, this)) {
                if (card.getAddActions() > 0) {
                    addActionsCards++;
                }
            }
        }

        return addActionsCards;
    }

    public int getMyAddCardCardCount() {
        int addCards = 0;
        for (Card card : getAllCards()) {
            if (card.is(Type.Action, this)) {
                if (card.getAddCards() > 0) {
                    addCards++;
                }
            }
        }

        return addCards;
    }

    public int getMyAddActions() {
        int addActions = 0;
        for (Card card : getAllCards()) {
            if (card.is(Type.Action, this)) {
                addActions += card.getAddActions();
            }
        }

        return addActions;
    }

    public int getMyAddCards() {
        int addCards = 0;
        for (Card card : getAllCards()) {
            if (card.is(Type.Action, this)) {
                addCards += card.getAddCards();
            }
        }

        return addCards;
    }

    public int getMyAddBuys() {
        int addBuys = 0;
        for (Card card : getAllCards()) {
            if (card.is(Type.Action, this)) {
                addBuys += card.getAddBuys();
            }
        }

        return addBuys;
    }

    public boolean inHand(Card card) {
        for (Card thisCard : hand) {
            if (thisCard.equals(card)) {
                return true;
            }
        }

        return false;
    }
        
    public boolean isInPlay(Card card) {
    	return playedCards.indexOf(card.getId()) >= 0;
    }
    
    public boolean hasCopyInPlay(Card card) {
    	for (Card c : playedCards) {
    		String name = c.getName();
    		if (card.getName().equals(name))
    			return true;
    	}
    	return false;
    }
    
    public boolean hasCopyInExile(Card card) {
    	for (Card c : exile) {
    		if (card.getName().equals(c.getName()) && card != c)
    			return true;
    	}
    	return false;
    }
    
    public int countCopiesInExile(Card card) {
    	int count = 0;
    	for (Card c : exile) {
    		if (card.getName().equals(c.getName()))
    			count++;
    	}
    	return count;
    }
    
    public void discardCopiesFromExile(Card card, MoveContext context) {
    	ArrayList<Card> toDiscard = new ArrayList<Card>();
    	Iterator<Card> it = exile.iterator();
    	while (it.hasNext()) {
    		Card c = it.next();
    		if (card.getName().equals(c.getName())) {
    			toDiscard.add(c);
    			it.remove();
    		}
    	}
        it = invest.iterator();
        while (it.hasNext()) {
            Card c = it.next();
            if (card.getName().equals(c.getName())) {
                it.remove();
            }
        }
    	for(Card c : toDiscard)
    		discard(c, null, context);
    }

    public boolean isInCardArray(Card card, Card[] list) {
        for (Card thisCard : list) {
            if (thisCard.equals(card)) {
                return true;
            }
        }

        return false;
    }

    public int mineableCards(Card[] hand) {
        int mineableCards = 0;
        for (Card card : hand) {
            if (card.equals(Cards.potion) || card.equals(Cards.loan) || card.equals(Cards.masterpiece) || card.equals(Cards.illGottenGains) || card.equals(Cards.copper) || card.equals(Cards.silver) || card.equals(Cards.gold)) {
                mineableCards++;
            }
        }

        return mineableCards;
    }

    public int inHandCount(Card card) {
        return Util.getCardCount(getHand(), card);
    }

    public Card fromHand(Card card) {
        for (Card thisCard : getHand()) {
            if (thisCard.equals(card)) {
                return thisCard;
            }
        }

        return null;
    }

    public boolean getWin() {
        return win;
    }

    public void initCards() {
        hand = new CardList(this, "Hand");
        deck = new CardList(this, "Deck");
        discard = new CardList(this, "Discard");
        playedCards = new CardList(this, "InPlay");
        nativeVillage = new CardList(this, "Native Village");
        tavern = new CardList(this, "Tavern");
        exile = new CardList(this, "Exile");
        invest = new CardList(this, "Invested Cards");
        prince = new CardList(this, "Princed Cards");
        summon = new CardList(this, "Summon");
        playedByPrince = new CardList(this, "PlayedByPrince");
        island = new CardList(this, "Island");
        haven = new CardList(this, "Haven");
        gear = new ArrayList<ArrayList<Card>>();
        archive = new ArrayList<ArrayList<Card>>();
        horseTraders = new CardList(this, "Horse Traders");
        inheritance = null;
        encampment = new CardList(this, "Encampment");
        crypt = new ArrayList<ArrayList<Card>>();
        faithfulHound = new CardList(this, "Faithful Hound");
        ghost = new CardList(this, "Ghost");
        cargoShip = new CardList(this, "Cargo Ship");
        research = new ArrayList<ArrayList<Card>>();
        church = new ArrayList<ArrayList<Card>>();
        boonsForCleanup = new CardList(this, "Boons");
        nextTurnBoons = new CardList(this, "Boons");
        states = new CardList(this, "States");
        delay = new CardList(this, "Delay");
        reap = new CardList(this, "Reap");
        wayOfTheTurtle = new CardList(this, "Way of the Turtle");
        blockade = new CardList(this, "Blockade");
        farmhands = new CardList(this, "Farmhands");
        joustProvinces = new CardList(this, "Joust");
        farrierDraw = 0;
        royalGalley = new CardList(this, "Royal Galley");
        contract = new CardList(this, "Contract");
        coastalHavenKept = new CardList(this, "Coastal Haven");
        garrisonTokens = new ArrayList<Integer>();
        skipTurns = 0;
        favors = 0;
        grotto = new ArrayList<ArrayList<Card>>();
        cage = new ArrayList<ArrayList<Card>>();
        cageReadyForHand = new CardList(this, "Cage");
        quartermaster = new ArrayList<ArrayList<Card>>();
        puzzleBox = new CardList(this, "Puzzle Box");
        deliverCards = new CardList(this, "Deliver");
        tricksterCards = new CardList(this, "Trickster");
        prepareCards = new ArrayList<ArrayList<Card>>();
        hastyCards = new CardList(this, "Hasty");
        patientCards = new CardList(this, "Patient");
        tirelessCards = new CardList(this, "Tireless");
        foresightCards = new CardList(this, "Foresight");
        bidingTimeCards = new CardList(this, "Biding Time");
        rapidExpansionCards = new CardList(this, "Rapid Expansion");
        gainedGoldThisGame = false;
        projectsBought = new CardList(this, "Projects");
        startTurnDurationEffects = new ArrayList<Player.DurationEffect>();
        attackDurationEffectsOnOthers = new HashMap<Player,Map<Cards.Kind,Integer>>();
        
        eventsBought = new HashMap<Card, Integer>();
    }

    private List<PutBackOption> getPutBackOptions(MoveContext context, int actionsPlayed) {

        // Determine if criteria were met for certain action cards
        boolean victoryBought = context.getVictoryCardsBoughtThisTurn() > 0;
        boolean potionPlayed   = context.countCardsInPlay(Cards.potion) > 0;
        boolean treasurePlayed = context.countTreasureCardsInPlay() > 0;
        int actionsInPlay = context.countActionCardsInPlay();

        List<PutBackOption> options = new ArrayList<PutBackOption>();

        boolean addedBorderGuardOption = false;
        for (Card c: playedCards) {
            if (c.equals(Cards.treasury) && !victoryBought) {
                options.add(PutBackOption.Treasury);
            } else if (c.equals(Cards.alchemist) && potionPlayed) {
                options.add(PutBackOption.Alchemist);
            } else if (c.equals(Cards.walledVillage) && actionsPlayed <= 2) {
                options.add(PutBackOption.WalledVillage);
            } else if (c.equals(Cards.herbalist) && treasurePlayed) {
                options.add(PutBackOption.Coin);
            } else if (c.equals(Cards.borderGuard) && context.game.hasState(context.player, Cards.horn) && !context.hasTopDeckedBorderGuard && !addedBorderGuardOption) {
            	options.add(PutBackOption.BorderGuard);
            	addedBorderGuardOption = true;
            } else if (c.equals(Cards.merchantCamp)) {
                options.add(PutBackOption.MerchantCamp);
            } else if (c.equals(Cards.tent)) {
                options.add(PutBackOption.Tent);
            }
        }
        if (actionsInPlay > 0) {
            for (int i = 0; i < context.schemesPlayed; i++) {
                options.add(PutBackOption.Action);
            }
        }
        /* check if all options are simple
         * (Alchemist, Treasury, WalledVillage, BorderGuard, MerchantCamp, or Tent) */   
        boolean allSimple = true;
        for (PutBackOption o: options) {
            if (   o.equals(PutBackOption.Alchemist)
                || o.equals(PutBackOption.Treasury)
                || o.equals(PutBackOption.WalledVillage)
                || o.equals(PutBackOption.BorderGuard)
                || o.equals(PutBackOption.MerchantCamp)
                || o.equals(PutBackOption.Tent))
            {
                continue;
            }
            allSimple = false;
            break;
        }
        if (allSimple && options.size() > 1)
        {
            options.add(PutBackOption.All);
        }
        return options;
    }

    private Card findCard(MoveContext context, Card template) {
        for (Card c: playedCards) {
            if (c.equals(template)) {
                return c;
            }
        }
        return null;
    }
    
    protected void cleanupOutOfTurn(MoveContext context) {
    	//So far now, only cards that can happen here are Duplicate 
    	// and Coin of the Realm (when called after playing a Caravan Guard as part of a Reaction)
    	discardCardsFromPlay(context);
    }

    protected void cleanup(MoveContext context) {
        // /////////////////////////////////
        // Discard played cards
        // /////////////////////////////////
    	
    	// return received Boons
    	while (!boonsForCleanup.isEmpty()) {
    		context.game.discardBoon(context, boonsForCleanup.remove(0));
    	}

    	// discard set-aside Joust Provinces
    	while (!joustProvinces.isEmpty()) {
    		discard(joustProvinces.remove(0), null, null, false, true);
    	}
    	
        // Check for return-to-deck options
        List<PutBackOption> putBackOptions;
        ArrayList<Card> putBackCards = new ArrayList<Card>();
        int actionsPlayed = context.countActionCardsInPlay();
        
        //return Encampments
        ArrayList<Card> extraEncampments = new ArrayList<Card>();
        while (!encampment.isEmpty()) {
        	Card toReturn = encampment.removeLastCard();
        	CardPile pile = game.getGamePile(toReturn);
        	if (pile.isSupply) {
        		pile.addCard(toReturn);
        	} else {
        		extraEncampments.add(toReturn);
        	}
        }
        for(Card c: extraEncampments) {
        	encampment.add(c);
        }
        
        if (context.improvesPlayed > 0) {
        	while(context.improvesPlayed > 0) {
        		context.improvesPlayed--;
        		//find eligible actions to improve
        		ArrayList<CardImpl> multiplierCards = new ArrayList<CardImpl>();
                ArrayList<Card> wouldDiscard = new ArrayList<Card>();
                
                CardList tempPlayedCards = new CardList(this, "temp");
                for (Card c : playedCards) {
                	tempPlayedCards.add(c);
                }
                
                DiscardNormalCards:
                for (Card card : tempPlayedCards) {
                	CardImpl actualCard = (CardImpl) card;
                	//keep durations in play that are still doing something
                	for (DurationEffect e : startTurnDurationEffects) {
                    	if (e.sourceCard == card) {
                    		continue DiscardNormalCards;
                    	}
                    }
                    if (actualCard.getMultiplyingCards() != null && actualCard.getMultiplyingCards().size() > 0) {
                    	multiplierCards.add(actualCard);
                    	continue;
                    };
                    wouldDiscard.add(card);
                }
                for (Card card : wouldDiscard) {
                	tempPlayedCards.remove(tempPlayedCards.indexOf(card.getId()));
                }
                //Check if thrones' duration cards would still be in play
                for (CardImpl card : multiplierCards) {
                	boolean keepInPlay = false;
                	for(Card duration : card.getMultiplyingCards()) {
                		if (playedCards.indexOf(duration.getId()) >= 0) {
                			keepInPlay = true;
                			break;
                		}
                	}
                	if (!keepInPlay) {
                		wouldDiscard.add(card);
                	}
                }
                ArrayList<Card> validImproveCards = new ArrayList<Card>();
                for (Card c : wouldDiscard) {
                	if (c.is(Type.Action, this)) {
                		validImproveCards.add(c);
                	}
                }
                Card toImprove = controlPlayer.improve_cardToTrash(context, validImproveCards.toArray(new Card[validImproveCards.size()]));
                if (toImprove == null) return;
                if (!validImproveCards.contains(toImprove)) {
                	Util.playerError(this, "Improve error, selected invalid card, ignoring.");
                	return;
                }
                		
                if (!trashFromPlay(toImprove, Cards.improve, context)) return;
                Card cardToGain = controlPlayer.improve_cardToGain(context, 1 + toImprove.getCost(context), toImprove.getDebtCost(context), toImprove.costPotion());
                if ((cardToGain != null) && (toImprove.getCost(context) + 1) == cardToGain.getCost(context) && 
                		toImprove.getDebtCost(context) == cardToGain.getDebtCost(context) && 
                				toImprove.costPotion() == cardToGain.costPotion()) {
                    gainNewCard(cardToGain, Cards.improve, context);
                }
        	}
        }

        while (!(putBackOptions = controlPlayer.getPutBackOptions(context, actionsPlayed)).isEmpty()) {
            PutBackOption putBackOption = controlPlayer.selectPutBackOption(context, putBackOptions);
            if (putBackOption == PutBackOption.None || (isPossessed() && controlPlayer.isAi())) {
                break;
            } else {
                if (putBackOption == PutBackOption.All) {
                    for (PutBackOption p : putBackOptions) {
                        if (p == PutBackOption.Treasury)
                        {
                            Card treasury = findCard(context, Cards.treasury);
                            playedCards.remove(treasury);
                            putBackCards.add(treasury);
                        }
                        if (p == PutBackOption.Alchemist)
                        {
                            Card alchemist = findCard(context, Cards.alchemist);
                            playedCards.remove(alchemist);
                            putBackCards.add(alchemist);
                        }
                        if (p == PutBackOption.WalledVillage) {
                            Card walledVillage = findCard(context, Cards.walledVillage);
                            playedCards.remove(walledVillage);
                            putBackCards.add(walledVillage);
                        }
                        if (p == PutBackOption.BorderGuard) {
                            Card borderGuard = findCard(context, Cards.borderGuard);
                            playedCards.remove(borderGuard);
                            putBackCards.add(borderGuard);
                            context.hasTopDeckedBorderGuard = true;
                        }
                        if (p == PutBackOption.MerchantCamp) {
                            Card mc = findCard(context, Cards.merchantCamp);
                            if (mc != null) {
                                playedCards.remove(mc);
                                putBackCards.add(mc);
                            }
                        }
                        if (p == PutBackOption.Tent) {
                            Card tent = findCard(context, Cards.tent);
                            if (tent != null) {
                                playedCards.remove(tent);
                                putBackCards.add(tent);
                            }
                        }
                    }
                } else if (putBackOption == PutBackOption.Treasury) {
                    Card treasury = findCard(context, Cards.treasury);
                    playedCards.remove(treasury);
                    putBackCards.add(treasury);
                } else if (putBackOption == PutBackOption.Alchemist) {
                    Card alchemist = findCard(context, Cards.alchemist);
                    playedCards.remove(alchemist);
                    putBackCards.add(alchemist);
                } else if (putBackOption == PutBackOption.WalledVillage) {
                    Card walledVillage = findCard(context, Cards.walledVillage);
                    playedCards.remove(walledVillage);
                    putBackCards.add(walledVillage);
                } else if (putBackOption == PutBackOption.BorderGuard) {
                    Card borderGuard = findCard(context, Cards.borderGuard);
                    playedCards.remove(borderGuard);
                    putBackCards.add(borderGuard);
                    context.hasTopDeckedBorderGuard = true;
                } else if (putBackOption == PutBackOption.MerchantCamp) {
                    Card mc = findCard(context, Cards.merchantCamp);
                    if (mc != null) {
                        playedCards.remove(mc);
                        putBackCards.add(mc);
                    }
                } else if (putBackOption == PutBackOption.Tent) {
                    Card tent = findCard(context, Cards.tent);
                    if (tent != null) {
                        playedCards.remove(tent);
                        putBackCards.add(tent);
                    }
                } else if (putBackOption == PutBackOption.Coin) {
                    Card herbalist = findCard(context, Cards.herbalist);
                    playedCards.remove(herbalist);
                    discard(herbalist, null, null, false, true);
                    ArrayList<Card> treasureCards = new ArrayList<Card>();
                    //TODO: selecting card from right place - now there's a difference between treasures in play
                    //      vs treasures that are in nextTurnCards (and a difference from next turn and permanent ones)
                    for(Card card : playedCards) {
                        if(card.is(Type.Treasure, this, context)) {
                            treasureCards.add(card);
                        }
                    }
                    
                    if(treasureCards.size() > 0) {
                        Card treasureCard = controlPlayer.herbalist_backOnDeck(context, treasureCards.toArray(new Card[0]));
                        if(treasureCard != null && treasureCard.is(Type.Treasure, this, context)) {
                        	if (playedCards.contains(treasureCard)) {
                        		playedCards.remove(treasureCard);
                        		putBackCards.add(treasureCard);
                        	}
                        }
                    }
                } else if (putBackOption == PutBackOption.Action) {
                    context.schemesPlayed --;
                    ArrayList<Card> actions = new ArrayList<Card>();
                    for(Card c : playedCards) {
                        if(c.is(Type.Action, context.player)) {
                        	boolean isDurationInEffect = false;
                        	for (DurationEffect e : startTurnDurationEffects) {
                        		if (e.sourceCard == c) {
                        			isDurationInEffect = true;
                        			break;
                        		}
                        	}
                        	if (!isDurationInEffect)
                        		actions.add(c);
                        }
                    }
                    if(actions.size() == 0) {
                        break;
                    }

                    Card actionToPutBack = controlPlayer.scheme_actionToPutOnTopOfDeck(((MoveContext) context), actions.toArray(new Card[0]));
                    if(actionToPutBack == null) {
                        break;
                    }
                    int index = playedCards.indexOf((Card) actionToPutBack);
                    if(index == -1) {
                        Util.playerError(this, "Scheme returned invalid card to put back on top of deck, ignoring");
                        break;
                    }

                    Card card = playedCards.remove(index);
                    if (card.equals(Cards.hermit) &&
                        (context != null) && 
                        (context.totalCardsBoughtThisTurn == 0)) {
                        controlPlayer.gainNewCard(Cards.madman, card, context);
                    }
                    putBackCards.add(card);
                }
            }
        }

        if (!putBackCards.isEmpty()) {
            if (putBackCards.size() == 1) {
                putOnTopOfDeck(putBackCards.get(0), context, true);
            } else {
                Card[] orderedCards = controlPlayer.topOfDeck_orderCards(context, putBackCards.toArray(new Card[0]));

                for (int i = orderedCards.length - 1; i >= 0; i--) {
                    Card card = orderedCards[i];
                    putOnTopOfDeck(card, context, true);
                }
            }
        }
        
        Collections.sort(playedCards.toArrayList(), new Util.CardTravellerComparator());
        
        // River Shrine (Rising Sun): at start of Clean-up, if you didn't gain any cards in your Buy phase this turn, gain a card costing up to $4
        if (context.riverShrinesPlayed > 0 && context.totalCardsGainedInMostRecentBuyPhase == 0) {
            for (int r = 0; r < context.riverShrinesPlayed; r++) {
                Card toGain = controlPlayer.riverShrine_cardToGain(context);
                if (toGain != null && toGain.getCost(context) <= 4 && toGain.getDebtCost(context) == 0 && !toGain.costPotion()) {
                    gainNewCard(toGain, Cards.riverShrine, context);
                }
            }
        }

        // Friendly (Plunder Trait): at start of Clean-up, may discard a Friendly card from hand to gain a Friendly card
        if (game.cardInGame(Cards.friendly)) {
            Card friendlyPile = game.getTraitPile(Cards.friendly);
            if (friendlyPile != null) {
                Card inHand = null;
                for (Card c : hand) {
                    if (game.hasTrait(c, Cards.friendly)) {
                        inHand = c;
                        break;
                    }
                }
                if (inHand != null && controlPlayer.friendly_shouldDiscardToGain(context, inHand)) {
                    hand.remove(inHand);
                    discard(inHand, Cards.friendly, context);
                    gainNewCard(friendlyPile, Cards.friendly, context);
                }
            }
        }

        // Patient (Plunder Trait): at start of Clean-up, may set aside Patient cards from hand to play at start of next turn
        if (game.cardInGame(Cards.patient) && !hand.isEmpty()) {
            ArrayList<Card> patientInHand = new ArrayList<Card>();
            for (Card c : hand) {
                if (game.hasTrait(c, Cards.patient)) {
                    patientInHand.add(c);
                }
            }
            if (!patientInHand.isEmpty()) {
                Card[] chosen = controlPlayer.patient_cardsToSetAside(context, patientInHand.toArray(new Card[0]));
                if (chosen != null) {
                    for (Card c : chosen) {
                        int idx = hand.indexOf(c);
                        if (idx >= 0 && game.hasTrait(c, Cards.patient)) {
                            patientCards.add(hand.remove(idx, false));
                        }
                    }
                }
            }
        }

        // Biding Time (Rising Sun Prophecy): at start of Clean-up, set aside your hand face down until start of next turn
        if (game.isProphecyActive(Cards.bidingTime)) {
            while (!hand.isEmpty()) {
                bidingTimeCards.add(hand.remove(0, false));
            }
        }

        // Discard cards from play - keep durations that are still doing something and the thrones that played them
        if (!context.journeyBought) {
            discardCardsFromPlay(context);
        }

        // Coastal Haven: keep up to favors cards from hand
        if (game.cardInGame(Cards.coastalHaven) && getHand().size() > 0 && getFavors() > 0) {
            int maxKeep = Math.min(getHand().size(), getFavors());
            Card[] toKeep = controlPlayer.coastalHaven_cardsToKeep(context, maxKeep);
            if (toKeep != null && toKeep.length > 0) {
                int kept = 0;
                for (Card c : toKeep) {
                    if (kept >= maxKeep) break;
                    int idx = hand.indexOf(c);
                    if (idx >= 0) {
                        coastalHavenKept.add(hand.remove(idx, false));
                        kept++;
                    }
                }
                if (kept > 0) {
                    spendFavors(kept, context, Cards.coastalHaven);
                }
            }
        }

        // /////////////////////////////////
        // Discard hand
        // /////////////////////////////////

        while (getHand().size() > 0) {
            discard(hand.remove(0, false), null, null, false, false);
        }

        // /////////////////////////////////
        // Double check that deck/discard/hand all have valid cards.
        // /////////////////////////////////
        checkCardsValid();

    }
    
    private void discardCardsFromPlay(MoveContext context) {
    	ArrayList<CardImpl> multiplierCards = new ArrayList<CardImpl>();
        ArrayList<Card> toDiscard = new ArrayList<Card>();
        
        DiscardNormalCards:
        for (Card card : playedCards) {
        	CardImpl actualCard = (CardImpl) card;
        	//keep durations in play that are still doing something
        	for (DurationEffect e : startTurnDurationEffects) {
            	if (e.sourceCard == card) {
            		continue DiscardNormalCards;
            	}
            }
            if (actualCard.getMultiplyingCards() != null && actualCard.getMultiplyingCards().size() > 0) {
            	multiplierCards.add(actualCard);
            	continue;
            };
            toDiscard.add(card);
        }
        for (Card card : toDiscard) {
        	playedCards.remove(playedCards.indexOf(card.getId()));
        }
        //Check if thrones' duration cards are still in play
        for (CardImpl card : multiplierCards) {
        	boolean keepInPlay = false;
        	for(Card duration : card.getMultiplyingCards()) {
        		if (isInPlay(duration)) {
        			keepInPlay = true;
        			break;
        		}
        	}
        	if (!keepInPlay) {
        		card.clearMultiplyingCards();
        		playedCards.remove(playedCards.indexOf(card.getId()));
        		toDiscard.add(card);
        	}
        }
        for (DurationEffect effect : startTurnDurationEffects) {
        	if (effect.sourceCard == null) continue;
        	if (isInPlay(effect.sourceCard)) continue;
        	effect.sourceCard = null;
        }
        
        for (Card card : toDiscard) {
            // Trickster (Plunder): once this turn, when discarding a Treasure from play, may set aside for hand at end of turn
            if (context.tricksterEffects > 0 && card.is(Type.Treasure, this, context) && controlPlayer.trickster_shouldSetAside(context, card)) {
                context.tricksterEffects--;
                tricksterCards.add(card);
                continue;
            }
            // Reckless (Plunder Trait): when discarding one from play, return it to its pile
            if (game.hasTrait(card, Cards.reckless)) {
                CardPile pile = game.getGamePile(card);
                if (pile != null) {
                    pile.addCard(card);
                    checkForCardsLeftPlay(this, context);
                    continue;
                }
            }
            // Panic (Rising Sun Prophecy): when discarding a Treasure from play, return it to its pile
            if (game.isProphecyActive(Cards.panic) && card.is(Type.Treasure, this, context)) {
                CardPile pile = game.getGamePile(card);
                if (pile != null) {
                    pile.addCard(card);
                    checkForCardsLeftPlay(this, context);
                    continue;
                }
            }
            // Tireless (Plunder Trait): when discarding one from play, set aside to topdeck at end of turn
            if (game.hasTrait(card, Cards.tireless)) {
                tirelessCards.add(card);
                checkForCardsLeftPlay(this, context);
                continue;
            }
        	discard(card, null, context, false, true);
        	// check if any cards left play
        	checkForCardsLeftPlay(this, context);
        }
    }

    public void debug(String msg) {
        Util.debug(this, msg, false);
    }

    public CardList getHand() {
        return hand;
    }
    
    public Card getCardInHand(Card card) {
    	for (Card c : hand) {
    		if (c.equals(card)) {
    			return c;
    		}
    	}
    	return null;
    }
    
    public int getStashesInHand() {
    	if (hand.size() == 0)
    		return 0;
    	int result = 0;
    	for (Card c : hand) {
    		if (c.equals(Cards.stash)) {
    			result++;
    		}
    	}
    	return result;
    }

    public CardList getDiscard() {
        return discard;
    }

    public int getDeckSize() {
        return deck.size();
    }
    
    public boolean isStashOnDeck() {
    	if (deck.size() == 0)
    		return false;
    	return deck.get(0).equals(Cards.stash);
    }

    public int getDiscardSize() {
        return discard.size();
    }

    public CardList getNativeVillage() {
        return nativeVillage;
    }

    public CardList getTavern() {
        return tavern;
    }
    
    public CardList getExile() {
        return exile;
    }

    public CardList getIsland() {
        return island;
    }

    public CardList getPrince() {
        return prince;
    }

    public CardList getSummon() {
        return summon;
    }
    
    public Card getInheritance() {
    	return inheritance;
    }
    
    public CardList getGhost() {
        return ghost;
    }

    public CardList getPlayedByPrince() {
        return playedByPrince;
    }

    public CardList getDelay() {
        return delay;
    }
    
    public CardList getReap() {
        return reap;
    }

    public CardList getWayOfTheTurtle() {
        return wayOfTheTurtle;
    }
    
    public CardList getProjectsBought() {
    	return projectsBought;
    }
    
    public boolean hasProject(Card project) {
    	return projectsBought.contains(project);
    }
    
    public int getPirateShipTreasure() {
        return pirateShipTreasure;
    }

    public int getGuildsCoinTokenCount()
    {
        return guildsCoinTokenCount;
    }
    
    public int getVillagers() {
    	return villagers;
    }

    public int getFavors() {
        return favors;
    }
    
    public int getDebtTokenCount()
    {
        return debtTokenCount;
    }

    public int getMiserTreasure() {
        return  Util.getCardCount(this.tavern, Cards.copper);
    }

    public boolean getMinusOneCoinToken()
    {
        return minusOneCoinTokenOn;
    }
    
    public void setMinusOneCoinToken(boolean state, MoveContext context)
    {
    	if(minusOneCoinTokenOn != state) {
	    	minusOneCoinTokenOn = state;
	        if (context != null) {
	            GameEvent event = new GameEvent(state ? GameEvent.EventType.MinusOneCoinTokenOn : GameEvent.EventType.MinusOneCoinTokenOff , context);
	            context.game.broadcastEvent(event);
	        }
    	}
    }

    public boolean getMinusOneCardToken()
    {
        return minusOneCardTokenOn;
    }
    
    public void setMinusOneCardToken(boolean state, MoveContext context)
    {
    	if(minusOneCardTokenOn != state) {
	    	minusOneCardTokenOn = state;
	        if (context != null) {
	            GameEvent event = new GameEvent(state ? GameEvent.EventType.MinusOneCardTokenOn : GameEvent.EventType.MinusOneCardTokenOff , context);
	            context.game.broadcastEvent(event);
	        }
    	}
    }

    public boolean getJourneyToken()
    {
        return journeyTokenFaceUp;
    }
    
    public boolean flipJourneyToken(MoveContext context)
    {
        journeyTokenFaceUp = !journeyTokenFaceUp;
        if (context != null) {
            GameEvent event = new GameEvent(journeyTokenFaceUp ? GameEvent.EventType.TurnJourneyTokenFaceUp : GameEvent.EventType.TurnJourneyTokenFaceDown , context);
            context.game.broadcastEvent(event);
        }
        return journeyTokenFaceUp;
    }

    public void gainGuildsCoinTokens(int tokenCount, MoveContext context, Card responsible)
    {
    	if (tokenCount == 0) return;
    	if (Game.errataPossession == PossessionPossessorTokens.ALL) {
    		controlPlayer.guildsCoinTokenCount += tokenCount;
    	} else {
    		guildsCoinTokenCount += tokenCount;
    		if (context != null) {
	    		GameEvent event = new GameEvent(GameEvent.EventType.GuildsTokenObtained, context);
	    		event.setAmount(tokenCount);
	    		event.card = responsible;
	            game.broadcastEvent(event);
    		}
    	}
    }
    
    public void spendGuildsCoinTokens(int tokenCount)
    {
        if (tokenCount <= guildsCoinTokenCount)
        {
            guildsCoinTokenCount -= tokenCount;
        }
        else
        {
            Util.playerError(this, "spendGuildsCoinTokens() - Can't spend " + tokenCount + " coin tokens from Coffers, only have " + guildsCoinTokenCount);
        }
    }
    
    public void takeVillagers(int tokenCount, MoveContext context, Card responsible)
    {
    	if (tokenCount == 0) return;
    	if (Game.errataPossession == PossessionPossessorTokens.ALL) {
    		controlPlayer.villagers += tokenCount;
    	} else {
    		villagers += tokenCount;
    		if (context != null) {
	    		GameEvent event = new GameEvent(GameEvent.EventType.VillagersTokensObtained, context);
	    		event.setAmount(tokenCount);
	    		event.card = responsible;
	            game.broadcastEvent(event);
    		}
    	}
    }
    
    public void useVillagers(int tokenCount, MoveContext context, Card responsible)
    {
    	if (tokenCount <= villagers) {
    		villagers -= tokenCount;
    		if (context != null) {
	    		GameEvent event = new GameEvent(GameEvent.EventType.VillagerSpend, context);
	    		event.setAmount(tokenCount);
	    		event.card = responsible;
	            game.broadcastEvent(event);
    		}
    	} else {
    		Util.playerError(this, "useVillagers() - Can't use " + tokenCount + " villagers, only have " + villagers);
    	}
    }

    public void gainFavors(int tokenCount, MoveContext context, Card responsible)
    {
        if (tokenCount <= 0) return;
        if (Game.errataPossession == PossessionPossessorTokens.ALL && isPossessed()) {
            controlPlayer.favors += tokenCount;
        } else {
            favors += tokenCount;
            if (context != null) {
                GameEvent event = new GameEvent(GameEvent.EventType.FavorsObtained, context);
                event.setAmount(tokenCount);
                event.card = responsible;
                game.broadcastEvent(event);
            }
        }
    }

    public void spendFavors(int tokenCount, MoveContext context, Card responsible)
    {
        if (tokenCount <= 0) return;
        if (tokenCount <= favors) {
            favors -= tokenCount;
            if (context != null) {
                GameEvent event = new GameEvent(GameEvent.EventType.FavorsSpend, context);
                event.setAmount(tokenCount);
                event.card = responsible;
                game.broadcastEvent(event);
            }
        } else {
            Util.playerError(this, "spendFavors() - Can't spend " + tokenCount + " favors, only have " + favors);
        }
    }
    
    public void gainDebtTokens(int tokenCount) {
        if (Game.errataPossession == PossessionPossessorTokens.NONE) {
        	debtTokenCount += tokenCount;
        } else {
        	controlPlayer.debtTokenCount += tokenCount;
        }
    }
    
    public void payOffDebtTokens(int tokenCount) {
    	if (tokenCount <= debtTokenCount) {
    		debtTokenCount -= tokenCount;
    	} else {
    		Util.playerError(this, "payOffDebtTokens() - Can't pay off " + tokenCount + " debt tokens, only have " + debtTokenCount);
    	}
    }

    public int getVictoryTokens() {
        return victoryTokens;
    }

    public int getAllCardCount() {
        return this.getAllCards().size();
    }

    public ArrayList<Card> getAllCards() {
        ArrayList<Card> allCards = new ArrayList<Card>();
        for (Card card : playedCards) {
            allCards.add(card);
        }
        for (Card card : hand) {
            allCards.add(card);
        }
        for (Card card : discard) {
            allCards.add(card);
        }
        for (Card card : deck) {
            allCards.add(card);
        }
        for (Card card : nativeVillage) {
            allCards.add(card);
        }
        for (Card card : haven) {
            allCards.add(card);
        }
        for (ArrayList<Card> curGear : gear) {
        	allCards.addAll(curGear);
        }
        for (ArrayList<Card> curArchive : archive) {
        	allCards.addAll(curArchive);
        }
        for (Card card : tavern) {
            allCards.add(card);
        }
        for (Card card : exile) {
            allCards.add(card);
        }
        for (Card card : island) {
            allCards.add(card);
        }
        for (Card card : prince) {
            allCards.add(card);
        }
        for (Card card : summon) {
            allCards.add(card);
        }
        for (Card card : horseTraders) {
            allCards.add(card);
        }
        if (inheritance != null)
        	allCards.add(inheritance);
        for (Card card : encampment) {
            allCards.add(card);
        }
        for (ArrayList<Card> curCrypt : crypt) {
        	allCards.addAll(curCrypt);
        }
        for (Card card : faithfulHound) {
            allCards.add(card);
        }
        for (Card card : ghost) {
            allCards.add(card);
        }
        for (Card card : cargoShip) {
            allCards.add(card);
        }
        for (ArrayList<Card> curResearch : research) {
        	allCards.addAll(curResearch);
        }
        for (ArrayList<Card> curChurch : church) {
        	allCards.addAll(curChurch);
        }
        for (Card card : delay) {
            allCards.add(card);
        }
        for (Card card : reap) {
            allCards.add(card);
        }
        for (Card card : wayOfTheTurtle) {
            allCards.add(card);
        }
        for (Card card : blockade) {
            allCards.add(card);
        }
        for (Card card : farmhands) {
            allCards.add(card);
        }
        for (Card card : joustProvinces) {
            allCards.add(card);
        }
        for (Card card : royalGalley) {
            allCards.add(card);
        }
        for (Card card : contract) {
            allCards.add(card);
        }
        for (Card card : coastalHavenKept) {
            allCards.add(card);
        }
        for (ArrayList<Card> list : grotto) { allCards.addAll(list); }
        for (ArrayList<Card> list : cage) { allCards.addAll(list); }
        for (Card card : cageReadyForHand) { allCards.add(card); }
        for (ArrayList<Card> list : quartermaster) { allCards.addAll(list); }
        for (Card card : puzzleBox) { allCards.add(card); }
        for (Card card : deliverCards) { allCards.add(card); }
        for (Card card : tricksterCards) { allCards.add(card); }
        for (ArrayList<Card> list : prepareCards) { allCards.addAll(list); }
        for (Card card : hastyCards) { allCards.add(card); }
        for (Card card : patientCards) { allCards.add(card); }
        for (Card card : tirelessCards) { allCards.add(card); }
        for (Card card : foresightCards) { allCards.add(card); }
        for (Card card : bidingTimeCards) { allCards.add(card); }
        for (Card card : rapidExpansionCards) { allCards.add(card); }
        if (checkLeadCard != null) {
            allCards.add(checkLeadCard);
        }
        return allCards;
    }

    public Set<Card> getDistinctCards() {
        return new HashSet<Card>(getAllCards());
    }

    public Map<Object, Integer> getVictoryCardCounts() {
        final HashSet<String> distinctCards = new HashSet<String>();
        final Map<Object, Integer> allCardCounts = new HashMap<Object, Integer>();
        final Map<Object, Integer> cardCounts = new HashMap<Object, Integer>();

        // seed counts with all victory cards in play
        for (CardPile pile : this.game.piles.values()) {
        	for(Card card : pile.getTemplateCards()) {
        		if(card.is(Type.Victory, this) || card.is(Type.Curse, this)) {
                    cardCounts.put(card, 0);
                }
        	}
        }

        for(Card card : this.getAllCards()) {
            distinctCards.add(card.getName());
            if (card.is(Type.Victory, this) || card.is(Type.Curse, this)) {
                if(cardCounts.containsKey(card)) {
                    cardCounts.put(card, cardCounts.get(card) + 1);
                } else {
                    cardCounts.put(card, 1);
                }
            }
            if(allCardCounts.containsKey(card)) {
            	allCardCounts.put(card, allCardCounts.get(card) + 1);
            } else {
            	allCardCounts.put(card, 1);
            }
        }
        
        int oneCopyCards = 0;
        for (int copies : allCardCounts.values()) {
        	if (copies == 1)
        		oneCopyCards++;
        }
        
        int threePlusCopyActionCards = 0;
        int highestActionCardCount = 0;
        int secondHighestActionCardCount = 0;
        int nonVictoryEmptySupplyPileCards = 0;
        for (Object o : allCardCounts.keySet()) {
        	if (!(o instanceof Card)) continue;
        	Card c = (Card)o;
        	if (c.is(Type.Action, this)) {
        		int actionCount = allCardCounts.get(c); 
        		if (actionCount >= 3) {
        			threePlusCopyActionCards++;
        		}
			if (actionCount >= highestActionCardCount) {
				secondHighestActionCardCount = highestActionCardCount;
				highestActionCardCount = actionCount;
			} else if (actionCount > secondHighestActionCardCount) {
				secondHighestActionCardCount = actionCount;
			}
        	}
        	if ((!c.is(Type.Victory, this)) && Cards.isSupplyCard(c) && this.game.isPileEmpty(c)) {
        		nonVictoryEmptySupplyPileCards += allCardCounts.get(c);
        	}
        }

        cardCounts.put(DISTINCT_CARDS, distinctCards.size());
        cardCounts.put(ONE_COPY_CARDS, oneCopyCards);
        cardCounts.put(THREE_PLUS_COPY_ACTION_CARDS, threePlusCopyActionCards);
        cardCounts.put(SECOND_MOST_COMMON_ACTION_CARDS, secondHighestActionCardCount);
        cardCounts.put(NON_VICTORY_EMPTY_SUPPLY_PILE_CARDS, nonVictoryEmptySupplyPileCards);

        return cardCounts;
    }

    public Map<Object, Integer> getAllCardCounts() {
        final HashSet<String> distinctCards = new HashSet<String>();
        final Map<Object, Integer> cardCounts = new HashMap<Object, Integer>();

        for(Card card : this.getAllCards()) {
            distinctCards.add(card.getName());
            if(cardCounts.containsKey(card)) {
                cardCounts.put(card, cardCounts.get(card) + 1);
            } else {
                cardCounts.put(card, 1);
            }
        }

        cardCounts.put(DISTINCT_CARDS, distinctCards.size());
        return cardCounts;
    }
    
    public Map<Card, Integer> getTreasureCardCounts() {
    	// Only works for Treasures whose type doesn't depend the player (due to Capitalism/Keep)
    	final Map<Card, Integer> cardCounts = new HashMap<Card, Integer>();
    	for (CardPile pile : this.game.placeholderPiles.values()) {
            for (Card card : pile.getTemplateCards()) {
                if (card.is(Type.Treasure)) {
                    cardCounts.put(card, 0);
                }
            }
        }

        for(Card card : this.getAllCards()) {
            if (card.is(Type.Treasure)) {
                if(cardCounts.containsKey(card)) {
                    cardCounts.put(card, cardCounts.get(card) + 1);
                } else {
                    cardCounts.put(card, 1);
                }
            }
        }
        return cardCounts;
    }

    public int getCardCount(final Type cardType) {
        return this.getCardCount(cardType, getAllCards());
    }

    public int getCardCount(final Type cardType, ArrayList<Card> cards) {
        int cardCount = 0;

        for (Card card : cards) {
            if (card.is(cardType, this)) {
                cardCount++;
            }
        }

        return cardCount;
    }

    public int getActionCardCount(Player player) {
    	return getActionCardCount(getAllCards(), player);
    }

    public int getActionCardCount(ArrayList<Card> cards, Player player) {
    	int cardCount = 0;
        for (Card c : cards) {
            if (c.is(Type.Action, player)) {
                cardCount++;
            }
        }
        return cardCount;
    }

    public int getVictoryCardCount() {
        return this.getCardCount(Type.Victory);
    }

    public int getDistinctCardCount() {
        return getDistinctCardCount(null);
    }

    public int getDistinctCardCount(ArrayList<Card> cards) {
        if (cards==null) cards = this.getAllCards();
        //        int cardCount = 0;

        final HashSet<String> distinctCards = new HashSet<String>();
        for(Card card : cards) {
            distinctCards.add(card.getName());
        }

        return distinctCards.size();
    }
    
    public int getCastleCardCount(Player player) {
    	return getCastleCardCount(getAllCards(), player);
    }
    
    public int getCastleCardCount(ArrayList<Card> cards, Player player) {
    	int cardCount = 0;
        for (Card c : cards) {
            if (c.is(Type.Castle, player)) {
                cardCount++;
            }
        }
        return cardCount;
    }

    public int calculateLead(Card card) {
        checkLeadCard = card;
        int lead = getVPs();
        checkLeadCard = null;
        return lead;
    }

    public int getVPs() {
        return getVPs(null);
    }

    public int getVPs(Map<Card, Integer> totals) {
        if (totals==null) totals = this.getVictoryPointTotals();
        int vp = 0;
        for(Integer total : totals.values())
            vp += total;
        return vp;
    }

    public Map<Card, Integer> getVictoryPointTotals() {
        return getVictoryPointTotals(null);
    }

    public Map<Card, Integer> getVictoryPointTotals(Map<Object, Integer> counts) {
        if (counts == null) counts = this.getVictoryCardCounts();
        Map<Card, Integer> totals = new TreeMap<Card, Integer>();

        for(Map.Entry<Object, Integer> entry : counts.entrySet()) {
            if(entry.getKey() instanceof Card && ((Card)entry.getKey()).is(Type.Victory, this)) {
                Card victoryCard = (Card) entry.getKey();
                totals.put(victoryCard, victoryCard.getVictoryPoints() * entry.getValue());
            } else if((entry.getKey() instanceof Card) && ((Card)entry.getKey()).is(Type.Curse, null)) {
                Card curseCard = (Card) entry.getKey();
                totals.put(curseCard, curseCard.getVictoryPoints() * entry.getValue());
            }
        }
        
        ArrayList<Card> allCards = this.getAllCards();

        if(counts.containsKey(Cards.gardens))
            totals.put(Cards.gardens, counts.get(Cards.gardens) * (allCards.size() / 10));
        if(counts.containsKey(Cards.duke))
            totals.put(Cards.duke, counts.get(Cards.duke) * counts.get(Cards.duchy));
        if(counts.containsKey(Cards.fairgrounds))
            totals.put(Cards.fairgrounds, counts.get(Cards.fairgrounds) * ((counts.get(DISTINCT_CARDS) / 5) * 2));
        if(counts.containsKey(Cards.vineyard))
            totals.put(Cards.vineyard, counts.get(Cards.vineyard) * (this.getActionCardCount(this) / 3));
        if(counts.containsKey(Cards.silkRoad))
            totals.put(Cards.silkRoad, counts.get(Cards.silkRoad) * (this.getVictoryCardCount() / 4));
        if(counts.containsKey(Cards.feodum))
            totals.put(Cards.feodum, counts.get(Cards.feodum) * (Util.getCardCount(allCards, Cards.silver)  / 3));
        if(counts.containsKey(Cards.distantLands)) {
        	// counts only if on tavern
            counts.put(Cards.distantLands, Util.getCardCount(this.tavern, Cards.distantLands));
            totals.put(Cards.distantLands, counts.get(Cards.distantLands) * 4);
        }
        if (counts.containsKey(Cards.humbleCastle))
            totals.put(Cards.humbleCastle, counts.get(Cards.humbleCastle) * this.getCastleCardCount(this));
        if (counts.containsKey(Cards.kingsCastle))
            totals.put(Cards.kingsCastle, counts.get(Cards.kingsCastle) * this.getCastleCardCount(this) * 2);
        if (counts.containsKey(Cards.pasture))
            totals.put(Cards.pasture, counts.get(Cards.pasture) * Util.getCardCount(allCards, Cards.estate));
        if (counts.containsKey(Cards.marchland))
            totals.put(Cards.marchland, counts.get(Cards.marchland) * (this.getVictoryCardCount() / 3));
        if (counts.containsKey(Cards.demesne))
            totals.put(Cards.demesne, counts.get(Cards.demesne) * Util.getCardCount(allCards, Cards.gold));
        if (counts.containsKey(Cards.territory)) {
            Set<String> distinctVictoryNames = new HashSet<String>();
            for (Card c : allCards) {
                if (c.is(Type.Victory, this)) {
                    distinctVictoryNames.add(c.getName());
                }
            }
            totals.put(Cards.territory, counts.get(Cards.territory) * distinctVictoryNames.size());
        }

        // landmarks
        if (this.game.cardInGame(Cards.banditFort)) {
    		totals.put(Cards.banditFort, (Util.getCardCount(allCards, Cards.silver) + Util.getCardCount(allCards, Cards.gold)) * -2);
        }
        if (this.game.cardInGame(Cards.fountain)) {
    		totals.put(Cards.fountain, (Util.getCardCount(allCards, Cards.copper) >= 10) ? 15 : 0);
        }
        if (this.game.cardInGame(Cards.museum)) {
        	totals.put(Cards.museum, counts.get(DISTINCT_CARDS) * 2);
        }
        if (this.game.cardInGame(Cards.obelisk)) {
        	totals.put(Cards.obelisk, game.obeliskCard != null ? Util.countCardsOfSamePile(game, allCards, game.obeliskCard) * 2 : 0);
        }
        if (this.game.cardInGame(Cards.orchard)) {
        	totals.put(Cards.orchard, counts.get(THREE_PLUS_COPY_ACTION_CARDS) * 4);
        }
        if (this.game.cardInGame(Cards.palace)) {
    		totals.put(Cards.palace, (Math.min(Util.getCardCount(allCards, Cards.copper), 
    				Math.min(Util.getCardCount(allCards, Cards.silver), Util.getCardCount(allCards, Cards.gold)))) * 3);
        }
        if (this.game.cardInGame(Cards.tower)) {
        	totals.put(Cards.tower, counts.get(NON_VICTORY_EMPTY_SUPPLY_PILE_CARDS));
        }
        if (this.game.cardInGame(Cards.triumphalArch)) {
        	totals.put(Cards.triumphalArch, counts.get(SECOND_MOST_COMMON_ACTION_CARDS) * 3);
        }
        if (this.game.cardInGame(Cards.wall)) {
        	totals.put(Cards.wall, allCards.size() > 15 ? 15 - allCards.size() : 0);
        }
        if (this.game.cardInGame(Cards.wolfDen)) {
        	totals.put(Cards.wolfDen, counts.get(ONE_COPY_CARDS) * -3);
        }
        if (this.game.cardInGame(Cards.keep)) {
        	Map<Card, Integer> myWinningTreasures = getTreasureCardCounts();
        	for (Iterator<Map.Entry<Card, Integer>> it = myWinningTreasures.entrySet().iterator(); it.hasNext(); ) {
        		if (it.next().getValue() == 0)
        			it.remove();
        	}
        	for(Player p : game.getPlayersInTurnOrder()) {
        		if (p == this || p == null) continue;
        		Map<Card, Integer> otherTreasureCounts = p.getTreasureCardCounts();
        		for (Iterator<Map.Entry<Card, Integer>> it = myWinningTreasures.entrySet().iterator(); it.hasNext(); ) {
        			Map.Entry<Card, Integer> entry = it.next();
        			if (otherTreasureCounts.containsKey(entry.getKey()) && otherTreasureCounts.get(entry.getKey()) > entry.getValue())
            			it.remove();
            	}
        	}
        	totals.put(Cards.keep, myWinningTreasures.size() * 5);
        }

        // Allies scoring
        if (this.game.cardInGame(Cards.plateauShepherds)) {
            int twoCostCards = 0;
            for (Card c : allCards) {
                if (c.getCost(null) == 2 && !c.costPotion() && c.getDebtCost(null) == 0) {
                    twoCostCards++;
                }
            }
            int pairs = Math.min(this.getFavors(), twoCostCards);
            totals.put(Cards.plateauShepherds, pairs * 2);
        }
        
        // states
        if (game.hasState(this, Cards.miserable)) {
        	totals.put(Cards.miserable, -2);
        }
        if (game.hasState(this, Cards.twiceMiserable)) {
        	totals.put(Cards.twiceMiserable, -4);
        }
        
        // victory tokens
        totals.put(Cards.victoryTokens, this.getVictoryTokens());

        return totals;
    }

    public Map<Card, Integer> getVictoryTokensTotals() {
        return victoryTokensSource;
    }

    public void clearDurationEffectsOnOtherPlayers() {
    	attackDurationEffectsOnOthers.clear();
    }
    
    public void addDurationEffectOnOtherPlayer(Player player, Cards.Kind effectType) {
    	if (!attackDurationEffectsOnOthers.containsKey(player)) {
    		attackDurationEffectsOnOthers.put(player, new HashMap<Cards.Kind, Integer>());
    	}
    	Map<Cards.Kind, Integer> otherPlayerEffects = attackDurationEffectsOnOthers.get(player); 
    	if (!otherPlayerEffects.containsKey(effectType)) {
    		otherPlayerEffects.put(effectType, 0);
    	}
    	otherPlayerEffects.put(effectType, otherPlayerEffects.get(effectType) + 1);
    }
    
    public int getDurationEffectsOnOtherPlayer(Player player, Cards.Kind effectType) {
    	if (attackDurationEffectsOnOthers.containsKey(player)
			&& attackDurationEffectsOnOthers.get(player).containsKey(effectType)) {
    		return attackDurationEffectsOnOthers.get(player).get(effectType);
    	}
		return 0;
    }

    public Card peekAtDeckBottom() {
        return deck.get(deck.size() - 1);
    }

    public void removeFromDeckBottom() {
        deck.remove(deck.size() - 1);
    }

    public void putOnTopOfDeck(Card card, MoveContext context, boolean UI) {
        putOnTopOfDeck(card);
        if (UI) {
            GameEvent event = new GameEvent(GameEvent.EventType.CardOnTopOfDeck, context);
            event.card = card;
            event.setPlayer(this);
            context.game.broadcastEvent(event);
        }
    }

    public void putOnTopOfDeck(Card card) {
        deck.add(0, card);
    }

    public void replenishDeck(MoveContext context, Card responsible, int cardsLeftToDraw) {
        shuffleCount++;
        shuffleIntoDeck(context, responsible, discard, cardsLeftToDraw);
    }
    
    private void shuffleIntoDeck(MoveContext context, Card responsible, CardList source, int cardsLeftToDraw) {
    	if (context != null && source.size() > 0) {
            context.emissaryShuffled = true;
        }
    	ArrayList<Card> stashes = new ArrayList<Card>();
    	int positionAll = -1;
    	if (context != null) {
	        int numStashes = 0;
	        for (Card c : source) {
	        	if (c.equals(Cards.stash)) {
	        		numStashes++;
	        	}
	        }
	        boolean shuffleNormally = false;
	        if (source.size() == numStashes) {
	        	shuffleNormally = true;
	        } else if (numStashes > 1) {
	        	int afterCardsToDraw = cardsLeftToDraw;
	        	if (afterCardsToDraw < 1)
	        		afterCardsToDraw = source.size() - numStashes;
	        	positionAll = this.controlPlayer.stash_chooseDeckPosition(context, responsible, source.size() - numStashes, numStashes, afterCardsToDraw);
	        	// -1 -> Pass (shuffle normally)
	        	// -2 or below -> (choose individually)
	        	if (positionAll > source.size() - numStashes)
	        		positionAll = source.size() - numStashes;
	        	if (positionAll == -1) {
	        		shuffleNormally = true;
	        	}
	        }
	        if (!shuffleNormally) {
	        	//pull out the Stash cards
	        	for (int i = 0; i < source.size(); ++i) {
        			if (source.get(i).equals(Cards.stash)) {
        				stashes.add(source.remove(i--));
        			}
	        	}
	        }
        }
    	
    	// shuffle
    	while (source.size() > 0) {
            deck.add(source.remove(Game.rand.nextInt(source.size())));
        }
    	
    	while (stashes.size() > 0) {
    		source.add(stashes.remove(0));
    	}
    	
    	// Pick Star Chart card and add to top
    	if (hasProject(Cards.starChart)) {
    		ArrayList<Card> cards = deck.toArrayListClone();
    		Collections.sort(cards, new Util.CardCostComparatorDesc());
    		Card cardForTop = this.controlPlayer.starChart_cardForTop(context, cards.toArray(new Card[cards.size()]));
    		if (cardForTop != null) {
	    		if (!deck.contains(cardForTop)) {
	    			Util.playerError(this, "Star Chart error, picked card not in deck");
	    		} else {
	    			cardForTop = deck.remove(deck.indexOf(cardForTop));
	    			deck.add(0, cardForTop);
	    		}
    		}
    	}

        // Order of Astrologers: spend 1 Favor per card to put on top
        if (context != null && game.cardInGame(Cards.orderOfAstrologers) && deck.size() > 0 && getFavors() > 0) {
            ArrayList<Card> cards = deck.toArrayListClone();
            Collections.sort(cards, new Util.CardCostComparatorDesc());
            int maxCards = Math.min(cards.size(), getFavors());
            Card[] chosen = this.controlPlayer.orderOfAstrologers_cardsForTop(context, cards.toArray(new Card[cards.size()]), maxCards);
            if (chosen != null && chosen.length > 0) {
                ArrayList<Card> moved = new ArrayList<Card>();
                for (Card c : chosen) {
                    if (moved.size() >= maxCards) break;
                    int idx = deck.indexOf(c);
                    if (idx >= 0) {
                        moved.add(deck.remove(idx));
                    }
                }
                if (!moved.isEmpty()) {
                    spendFavors(moved.size(), context, Cards.orderOfAstrologers);
                    for (int i = moved.size() - 1; i >= 0; i--) {
                        deck.add(0, moved.get(i));
                    }
                }
            }
        }

        // Order of Masons: spend 1 Favor per up to 2 cards to put into discard pile
        if (context != null && game.cardInGame(Cards.orderOfMasons) && deck.size() > 0 && getFavors() > 0) {
            ArrayList<Card> cards = deck.toArrayListClone();
            Collections.sort(cards, new Util.CardCostComparator());
            int maxCards = Math.min(cards.size(), getFavors() * 2);
            Card[] chosen = this.controlPlayer.orderOfMasons_cardsToDiscard(context, cards.toArray(new Card[cards.size()]), maxCards);
            if (chosen != null && chosen.length > 0) {
                ArrayList<Card> moved = new ArrayList<Card>();
                for (Card c : chosen) {
                    if (moved.size() >= maxCards) break;
                    int idx = deck.indexOf(c);
                    if (idx >= 0) {
                        moved.add(deck.remove(idx));
                    }
                }
                if (!moved.isEmpty()) {
                    int favorsToSpend = (moved.size() + 1) / 2;
                    spendFavors(favorsToSpend, context, Cards.orderOfMasons);
                    for (Card c : moved) {
                        discard.add(c);
                    }
                }
            }
        }
    	
        // Avoid (Plunder Event): next time you shuffle this turn, pick up to 3 of those cards to put into discard pile
        if (context != null && context.avoidEffects > 0 && deck.size() > 0) {
            context.avoidEffects--;
            ArrayList<Card> cards = deck.toArrayListClone();
            Collections.sort(cards, new Util.CardCostComparator());
            Card[] chosen = this.controlPlayer.avoid_cardsToDiscard(context, cards.toArray(new Card[cards.size()]));
            if (chosen != null) {
                int movedCount = 0;
                for (Card c : chosen) {
                    if (movedCount >= 3) break;
                    int idx = deck.indexOf(c);
                    if (idx >= 0) {
                        discard.add(deck.remove(idx));
                        movedCount++;
                    }
                }
            }
        }

        // Fated (Plunder Trait): when shuffling, may put Fated cards on top or bottom
        if (context != null && game.cardInGame(Cards.fated) && deck.size() > 0) {
            ArrayList<Card> fatedTop = new ArrayList<Card>();
            ArrayList<Card> fatedBottom = new ArrayList<Card>();
            for (int i = 0; i < deck.size(); i++) {
                Card c = deck.get(i);
                if (game.hasTrait(c, Cards.fated)) {
                    FatedOption opt = this.controlPlayer.fated_chooseOption(context, c);
                    if (opt == FatedOption.Top) {
                        fatedTop.add(deck.remove(i--));
                    } else if (opt == FatedOption.Bottom) {
                        fatedBottom.add(deck.remove(i--));
                    }
                }
            }
            for (Card c : fatedTop) {
                deck.add(0, c);
            }
            for (Card c : fatedBottom) {
                deck.add(c);
            }
        }

        // Shadow cards (Rising Sun): when shuffled, always go to the bottom of the deck
        if (deck.size() > 1) {
            ArrayList<Card> shadows = new ArrayList<Card>();
            for (int i = 0; i < deck.size(); i++) {
                if (deck.get(i).is(Type.Shadow, this)) {
                    shadows.add(deck.remove(i--));
                }
            }
            for (Card s : shadows) {
                deck.add(s);
            }
        }
    	
        // add pulled Stash cards back into deck
    	if (source.size() > 0) {
	    	int numStashes = source.size();
	    	for (int i = 0; i < numStashes; ++i) {
	    		int position;
	    		if (positionAll >= 0) {
	    			position = positionAll;
	    			position = Math.min(position, deck.size());
	    		} else {
	    			int afterCurrentCards = cardsLeftToDraw;
	    			if (cardsLeftToDraw < 1) {
	    				afterCurrentCards = deck.size();
	    			}
	    			position = controlPlayer.stash_chooseDeckPosition(context, responsible, deck.size(), 1, afterCurrentCards);
	    			if (position < 0)
	    				position = Game.rand.nextInt(deck.size() + 1);
	    			position = Math.min(position, deck.size());
	    		}
	    		deck.add(position, source.remove(0));
	    	}
    	}
    }

    public void shuffleDeck(MoveContext context, Card responsible) {
        CardList tempDeck = new CardList(this, name);
        while (deck.size() > 0) {
            tempDeck.add(deck.remove(0));
        }
        shuffleIntoDeck(context, responsible, tempDeck, 0);
    }

    public void checkCardsValid() {
        hand.checkValid();
        discard.checkValid();
        deck.checkValid();
    }

    protected void discardRemainingCardsFromHand(MoveContext context, Card[] cardsToKeep, Card responsibleCard, int keepCardCount) {
        ArrayList<Card> keepCards = new ArrayList<Card>(Arrays.asList(cardsToKeep));

        if (keepCardCount > 0) {
            boolean bad = false;
            if (cardsToKeep == null || cardsToKeep.length != keepCardCount) {
                bad = true;
            } else {
                ArrayList<Card> handCopy = Util.copy(hand);
                for (Card cardToKeep : cardsToKeep) {
                    if (!handCopy.remove(cardToKeep)) {
                        bad = true;
                        break;
                    }
                }
            }

            if (bad) {
                Util.playerError(this, responsibleCard.getName() + " discard error, just keeping first " + keepCardCount);
                cardsToKeep = new Card[keepCardCount];
                for (int i = 0; i < keepCardCount; i++) {
                    cardsToKeep[i] = hand.get(i);
                }
            }


        }

        // Discard remaining cards
        for (int i = hand.size(); i > 0; ) {
            Card card = hand.get(--i);
            if (keepCards.contains(card)) {
                keepCards.remove(card);
            } else {
                hand.remove(i, false);
                discard(card, responsibleCard, context);
            }
        }
    }
    
    public void deckToDiscard(MoveContext context, Card responsible) {
    	Player player = context.player;
        while (player.getDeckSize() > 0) {
        	player.discard(game.draw(context, responsible, 0), responsible, null, false, false);
        }
        GameEvent event = new GameEvent(GameEvent.EventType.DeckPutIntoDiscardPile, (MoveContext) context);
        game.broadcastEvent(event);
    }

    public void discard(Card card, Card responsible, MoveContext context) {
        discard(card, responsible, context, true, false);
    }

    private Card traveller_exchange(MoveContext context, Card card) {
    	Card exchange = null;
    	if (card.equals(Cards.peasant)) exchange = Cards.soldier;
    	if (card.equals(Cards.soldier)) exchange = Cards.fugitive;
    	if (card.equals(Cards.fugitive)) exchange = Cards.disciple;
    	if (card.equals(Cards.disciple)) exchange = Cards.teacher;
    	if (card.equals(Cards.page)) exchange = Cards.treasureHunter;
    	if (card.equals(Cards.treasureHunter)) exchange = Cards.warrior;
    	if (card.equals(Cards.warrior)) exchange = Cards.hero;
    	if (card.equals(Cards.hero)) exchange = Cards.champion;
    	if (!context.isCardOnTop(exchange))
    		exchange = null;
    	if (exchange != null) {
            if(!controlPlayer.traveller_shouldExchange(context, card, exchange))
            	exchange = null;
    	}
    	return exchange;
    }
   
    // TODO make similar way to put cards back on the deck (remove as well?)
    public void discard(Card card, Card responsible, MoveContext context, boolean commandedDiscard, boolean cleanup) { // See rules explanation of Tunnel for what commandedDiscard means.
        boolean willDiscard = false;
        Card exchange = null;
        
        if (card.equals(Cards.hermit)) {
            if (!commandedDiscard && 
                (context != null) && 
                (context.totalCardsBoughtThisTurn == 0))
            {
                trash(card, card, context);
                controlPlayer.gainNewCard(Cards.madman, card, context);
            }
            else
            {
                willDiscard = true;
            }
        }
        else
        {
            willDiscard = true;
        }

        if (willDiscard) {
        	if (!commandedDiscard && cleanup && card.equals(Cards.capital)) {
        		context.getPlayer().gainDebtTokens(6);
            	GameEvent event = new GameEvent(GameEvent.EventType.DebtTokensObtained, context);
            	event.setAmount(6);
                context.game.broadcastEvent(event);
        		context.game.playerPayOffDebt(this, context);
        	}
        	
            if(!commandedDiscard && cleanup && card.is(Type.Traveller, this)) {
                exchange = traveller_exchange(context, card);
                if (exchange != null) {
    				// Return to the pile
    	            game.getPile(card).addCard(card);
    	            discard.add(takeFromPile(exchange));
                }
                else {
                    discard.add(card);
                }
            } else {
                discard.add(card);
            }

            if (!commandedDiscard && context != null && context.frogCards.contains(card)) {
                //TODO: Find way to refactor discarding such that multiple can be discarded at once
                //      so that the cards can be reordered on the deck
                willDiscard = false;
                discard.remove(card);
                context.frogCards.remove(card);
                putOnTopOfDeck(card, context, false);
                GameEvent event = new GameEvent(GameEvent.EventType.CardOnTopOfDeck, context);
                event.card = card;
                event.responsible = Cards.wayOfTheFrog;
                context.game.broadcastEvent(event);
            }
        }
        if (willDiscard) {
        	if(commandedDiscard) {
        		if (card.equals(Cards.tunnel)) {
        			MoveContext tunnelContext = (context.player != this) ? new MoveContext(game, this) : context;
        			if(game.pileSize(Cards.gold) > 0 && controlPlayer.tunnel_shouldReveal(tunnelContext)) {
                        reveal(card, card, tunnelContext);
                        gainNewCard(Cards.gold, card, tunnelContext);
                    }
        		} else if (card.equals(Cards.faithfulHound)) {
        			MoveContext houndContext = (context.player != this) ? new MoveContext(game, this) : context;
                    if(controlPlayer.faithfulHound_shouldSetAside(houndContext)) {
                    	discard.remove(card);
                    	faithfulHound.add(card);
                    	GameEvent event = new GameEvent(GameEvent.EventType.CardSetAsidePrivate, context);
            	        event.card = card;
            	        event.responsible = Cards.faithfulHound;
            	        event.setPrivate(true);
            	        context.game.broadcastEvent(event);
                    }
        		} else if (card.equals(Cards.villageGreen)) {
        			MoveContext villageGreenContext = (context.player != this) ? new MoveContext(game, this) : context;
                    if(controlPlayer.villageGreen_shouldPlay(villageGreenContext)) {
                    	discard.remove(card);
                    	card.play(game, context, false, false, false);
                    }
        		} else if (card.equals(Cards.trail)) {
        			MoveContext trailContext = (context.player != this) ? new MoveContext(game, this) : context;
                    if(controlPlayer.trail_shouldPlay(trailContext)) {
                    	discard.remove(card);
                    	card.play(game, trailContext, false, false, false);
                    }
        		} else if (card.equals(Cards.weaver)) {
        			MoveContext weaverContext = (context.player != this) ? new MoveContext(game, this) : context;
                    if(controlPlayer.weaver_shouldPlay(weaverContext)) {
                    	discard.remove(card);
                    	card.play(game, weaverContext, false, false, false);
                    }
        		}
            }
        }

        // XXX making game slow; is this necessary?  For that matter, are discarded cards public?
        if(context != null && (commandedDiscard || exchange != null)) {
            GameEvent event;
        	if(exchange != null) {
        		event = new GameEvent(GameEvent.EventType.TravellerExchanged, context);
        		event.card = exchange;
        		event.responsible = card;
        	} else {
            	event = new GameEvent(GameEvent.EventType.CardDiscarded, context);
            	event.card = (card);
            	event.responsible = responsible;
        	}
            
            event.setPlayer(this);
            context.game.broadcastEvent(event);
        }
    }

    public Card gainNewCard(Card cardToGain, Card responsible, MoveContext context) {
        Card card = game.takeFromPileCheckGetTop(cardToGain, context);
        if (card != null) {
            GameEvent gainEvent = new GameEvent(GameEvent.EventType.CardObtained, (MoveContext) context);
            gainEvent.card = card;
            gainEvent.responsible = responsible;
            gainEvent.newCard = true;

            // Check if Trader swapped the card, so it can be made responsible, putting the card in the discard
            // pile rather than were it would go otherwise (according to faq)
            if(!cardToGain.equals(card) && card.equals(Cards.silver)) {
                gainEvent.responsible = Cards.trader;
            }

            context.game.broadcastEvent(gainEvent);

            // invoke different actions on gain
            //cardToGain.isGained(context);
        }
        return card;
    }

    public void gainCardAlreadyInPlay(Card card, Card responsible, MoveContext context) {
        if (context != null) {
            GameEvent event = new GameEvent(GameEvent.EventType.CardObtained, context);
            event.card = card;
            event.responsible = responsible;
            event.newCard = false;
            context.game.broadcastEvent(event);
        }
    }

    // test if any cards leaving play for Scepter
    public void checkForCardsLeftPlay(Player currentPlayer, MoveContext context) {
        if (context.actionsPlayedThisTurnStillInPlay.size() > 0) {
        	Iterator<Card> it = context.actionsPlayedThisTurnStillInPlay.iterator();
        	while (it.hasNext()) {
        		Card c = it.next();
        		boolean foundInPlay = false;
        		for(Card playedCard : currentPlayer.playedCards) {
        			if (playedCard == c) {
        				foundInPlay = true;
        				break;
        			}
        		}
        		if (!foundInPlay) {
        			it.remove();
        		}
        	}
        }
    }

    public void broadcastEvent(GameEvent event) {
        game.broadcastEvent(event);
    }

    public Card takeFromPile(Card card) {
        return game.takeFromPile(card);
    }
    
    public boolean trashFromPlay(Card card, Card responsible, MoveContext context) {
    	if (!isInPlay(card)) return false;
    	int idx = playedCards.indexOf(card);
    	playedCards.remove(idx);
    	trash(card, responsible, context);
    	return true;
    }
    
    public boolean trashFromHand(Card card, Card responsible, MoveContext context) {
    	//prefer exact card, otherwise matching card
    	int idx = hand.indexOf(card.getId());
    	if (idx == -1) {
    		card = hand.get(card);
    		hand.remove(card);
    	} else {
    		card = hand.get(idx);
    		hand.remove(idx);
    	}
    	if (card == null) return false;
    	trash(card, responsible, context);
    	return true;
    }
    
    public boolean trashFromSupply(Card card, Card responsible, MoveContext context) {
    	if (card == null) return false;
    	CardPile pile = game.getPile(card);
		 if (pile != null && pile.getCount() > 0 && pile.topCard().equals(card)) {
			 Card toTrash = pile.removeCard();
			 trash(toTrash, responsible, context);
			 return true;
		 }
    	return false;
    }

    public void trash(Card card, Card responsible, MoveContext context) {
        if(context != null) {
            // TODO: Track in main game event listener instead
            context.cardsTrashedThisTurn++;
            context.game.cardsTrashedLastTurn[Game.playersTurn].add(card);
        }
        
        // Add to trash pile
        if (isPossessed()) {
            context.game.possessedTrashPile.add(card);
        } else {
            context.game.trashPile.add(card);
        }
        
        ((CardImpl)card).clearMultiplyingCards();
        
        GameEvent event = new GameEvent(GameEvent.EventType.CardTrashed, context);
        event.card = card;
        event.responsible = responsible;
        context.game.broadcastEvent(event);
        
        //Add VP token if Tomb is in play
        if (context.game.cardInGame(Cards.tomb)) {
        	addVictoryTokens(context, 1, Cards.tomb);
        }
        
        //Add coins/cards from Priest
        if (context.coinsWhenTrash > 0) {
        	context.addCoins(context.coinsWhenTrash);
        }
        if (context.cardsWhenTrash > 0) {
            int addCards = context.cardsWhenTrash;
            for (int i = 0; i < addCards; ++i) {
                game.drawToHand(context, Cards.priest, addCards - i, new PlayContext());
            }
        }

        // Execute special card logic when the trashing occurs
        card.isTrashed(context);

        // Market Square trashing reaction
        boolean hasMarketSquare = context.getPlayer().hand.contains(Cards.marketSquare);
        if (hasMarketSquare) {
            ArrayList<Card> marketSquaresInHand = new ArrayList<Card>();

            for (Card c : hand) {
                if (c.getKind() == Cards.Kind.MarketSquare) {
                    marketSquaresInHand.add(c);
                }
            }

            for (Card c : marketSquaresInHand) {
                if (controlPlayer.marketSquare_shouldDiscard(context, c)) {
                    hand.remove(c);
                    discard(c, card, context);
                    gainNewCard(Cards.gold, Cards.marketSquare, context);
                }
            }
        }
        
        // Sewers trashing reaction
        if (hasProject(Cards.sewers) && (responsible == null || !responsible.equals(Cards.sewers))) {
        	Cards.sewers.followInstructions(game, context, responsible, context.getPlayer(), false);
        }
    }

    public boolean trashSelfFromPlay(Card card, MoveContext context) {
    	int idx = playedCards.indexOf(card.getId());
    	if (idx == -1) return false;
    	card = playedCards.remove(idx); 
    	trash(card, card, context);
    	return true;
    }
    
    public boolean exileFromPlay(Card card, Card responsible, MoveContext context) {
    	if (!isInPlay(card)) return false;
    	int idx = playedCards.indexOf(card);
    	playedCards.remove(idx);
    	exile(card, responsible, context);
    	return true;
    }
    
    public boolean exileFromHand(Card card, Card responsible, MoveContext context) {
    	//prefer exact card, otherwise matching card
    	int idx = hand.indexOf(card.getId());
    	if (idx == -1) {
    		card = hand.get(card);
    		hand.remove(card);
    	} else {
    		card = hand.get(idx);
    		hand.remove(idx);
    	}
    	if (card == null) return false;
    	exile(card, responsible, context);
    	return true;
    }

    public boolean exileFromSupply(Card card, Card responsible, MoveContext context) {
        return exileFromSupply(card, responsible, context, false);
    }
    
    public boolean exileFromSupply(Card card, Card responsible, MoveContext context, boolean invest) {
    	if (card == null) return false;
    	CardPile pile = game.getPile(card);
		 if (pile != null && pile.getCount() > 0 && pile.topCard().equals(card)) {
			 Card toExile = pile.removeCard();
			 exile(toExile, responsible, context, invest);
			 return true;
		 }
    	return false;
    }

    public boolean exileSelfFromPlay(Card card, MoveContext context) {
    	int idx = playedCards.indexOf(card.getId());
    	if (idx == -1) return false;
    	card = playedCards.remove(idx); 
    	exile(card, card, context);
    	return true;
    }

    public void exile(Card card, Card responsible, MoveContext context) {
        exile(card, responsible, context, false);
    }

    public void exile(Card card, Card responsible, MoveContext context, boolean invest) {
        // Add to exile mat
    	this.exile.add(card);
    	if (invest) {
    	    this.invest.add(card);
        }
        
        ((CardImpl)card).clearMultiplyingCards();
        
        GameEvent event = new GameEvent(GameEvent.EventType.CardExiled, context);
        event.card = card;
        event.responsible = responsible;
        event.setPlayer(context.player);
        
        context.game.broadcastEvent(event);

        checkOtherPlayerInvest(context.game, card);
    }

    public void checkOtherPlayerInvest(Game game, Card card) {
        //check invested cards of other players based on card gained/exiled
        for (Player player : game.getPlayersInTurnOrder()) {
            if (player == this) continue;
            if (player.invest.contains(card)) {
                MoveContext otherPlayerContext = new MoveContext(game, player);
                PlayContext drawContext = new PlayContext();
                for(int i=0; i < 2; i++) {
                    game.drawToHand(otherPlayerContext, Cards.invest, 2 - i, drawContext);
                }
            }
        }
    }

    public abstract HuntingGroundsOption huntingGrounds_chooseOption(MoveContext context);

    public abstract Card catacombs_cardToObtain(MoveContext context, int maxCost);

    public void namedCard(Card card, Card responsible, MoveContext context) {
        GameEvent event = new GameEvent(GameEvent.EventType.CardNamed, context);
        event.card = card;
        event.responsible = responsible;
        context.game.broadcastEvent(event);
    }

    public void reveal(Card card, Card responsible, MoveContext context) {
        GameEvent event = new GameEvent(GameEvent.EventType.CardRevealed, context);
        event.card = card;
        event.responsible = responsible;
        context.game.broadcastEvent(event);
        
        if (card.equals(Cards.patron) && context.phase == MoveContext.TurnPhase.Action) {
        	context.player.gainGuildsCoinTokens(1, context, Cards.patron);
        }
    }

    public void attacked(Card card, MoveContext context) {
        context.attackedPlayer = this;
        GameEvent event = new GameEvent(GameEvent.EventType.PlayerAttacking, context);
        event.attackedPlayer = this;
        event.card = card;
        context.game.broadcastEvent(event);
    }
    
    public static enum SentryOption {
    	Trash,
    	Discard,
    	PutBack
    }

    public static enum CourtierOption {
        AddAction,
        AddBuy,
        AddCoins,
        GainGold
    }

    public static enum LurkerOption {
        TrashActionFromSupply,
        GainFromTrash
    }

    public static enum NoblesOption {
        AddCards,
        AddActions
    }

    public static enum TorturerOption {
        TakeCurse,
        DiscardTwoCards
    }

    public static enum MinionOption {
        AddGold,
        RolloverCards
    }

    public static enum PawnOption {
        AddCard,
        AddAction,
        AddBuy,
        AddGold
    }

    public static enum StewardOption {
        AddCards,
        AddGold,
        TrashCards
    }

    public static enum WatchTowerOption {
        TopOfDeck,
        Trash,
        Normal
    }

    public static enum JesterOption {
        GainCopy,
        GiveCopy
    }

    public static enum TournamentOption {
        GainPrize,
        GainDuchy
    }

    public static enum TrustySteedOption {
        AddCards,
        AddActions,
        AddGold,
        GainSilvers
    }

    public static enum SpiceMerchantOption {
        AddCardsAndAction,
        AddGoldAndBuy
    }

    public static enum PutBackOption {
        All,
        Treasury,
        Alchemist,
        WalledVillage,
        BorderGuard,
        MerchantCamp,
        Tent,
        Coin,
        Action,
        None
    }

    public static enum SquireOption {
        AddActions,
        AddBuys,
        GainSilver
    }

    public enum CountFirstOption {
        Discard,
        PutOnDeck,
        GainCopper
    }

    public enum CountSecondOption {
        Coins,
        TrashHand,
        GainDuchy
    }

    public enum GraverobberOption {
        GainFromTrash,
        TrashActionCard
    }

    public enum HuntingGroundsOption {
        GainDuchy, GainEstates
    }

    public enum GovernorOption {
        AddCards,
        GainTreasure,
        Upgrade
    }

    public enum DoctorOverpayOption
    {
        TrashIt,
        DiscardIt,
        PutItBack
    }

    public static enum AmuletOption {
        AddGold,
        TrashCard,
        GainSilver
    }
    
    public static enum ExtraTurnOption {
    	OutpostFirst,
    	MissionFirst,
    	PossessionFirst
	}
    
    public static enum QuestOption {
    	DiscardAttack,
    	DiscardTwoCurses,
    	DiscardSixCards
    }
    
    public static enum CharmOption {
    	OneBuyTwoCoins,
    	NextBuyGainDifferentWithSameCost
    }
    
    public static enum EncampmentOption {
    	RevealGold,
    	RevealPlunder
    }
    
    public static enum WildHuntOption {
    	Draw3AndPlaceToken,
    	GainEstateAndTokens
    }
    
    public static enum MonasteryOption {
    	TrashFromHand,
    	TrashCopperFromPlay,
    	Pass
    }
	
	public static enum FoolsGoldOption {
        TrashForGold,
        Pass,
		PassAll
	}
	
	public static enum TreasurerOption {
        TrashTreasure,
        GainTreasureFromTrash,
        TakeKey
    }
	
	public static enum ScrapOption {
		AddCard,
        AddAction,
        AddBuy,
        AddCoin,
        GainSilver,
        GainHorse
    }
	
	public static enum SleighOption {
		DiscardForGainedCardToHand,
		DiscardForGainedCardToDeck,
		Pass
	}
	
	public static enum TransportOption {
        ExileActionFromSupply,
        TopdeckActionFromExile
    }

    public static enum CrystalBallOption {
        Trash,
        Discard,
        Play,
        PutBack
    }

    public static enum InvestmentOption {
        AddCoin,
        TrashForVP
    }

    public static enum WeaverOption {
        GainTwoSilvers,
        GainCard
    }

    public static enum CourserOption {
        AddCards,
        AddActions,
        AddCoins,
        GainSilvers
    }

    // Context is passed for the player to add a GameEventListener
    // if they want or to see what cards the game has, etc.
    public void newGame(MoveContext context) {
    }

    public ArrayList<Card> getTreasuresInHand(MoveContext context) {
        ArrayList<Card> treasures = new ArrayList<Card>();

        for (Card c : getHand())
            if (c.is(Type.Treasure, this, context))
                treasures.add(c);

        return treasures;
    }

    public ArrayList<Card> getVictoryInHand() {
        ArrayList<Card> victory = new ArrayList<Card>();

        for (Card c : getHand())
            if (c.is(Type.Victory, this))
                victory.add(c);

        return victory;
    }

    public ArrayList<Card> getActionsInHand(Player player) {
        ArrayList<Card> actions = new ArrayList<Card>();

        for (Card c : getHand())
            if (c.is(Type.Action, player))
                actions.add(c);

        return actions;
    }

    public abstract String getPlayerName();
    public abstract String getPlayerName(boolean maskName);

    public abstract Card doAction(MoveContext context);

    public abstract Card[] actionCardsToPlayInOrder(MoveContext context);

    public abstract Card doBuy(MoveContext context);
    
    public abstract Card nightCardToPlay(MoveContext context);
    
    public abstract Card[] nightCardsToPlayInOrder(MoveContext context);

    public abstract Card[] topOfDeck_orderCards(MoveContext context, Card[] cards);

    // ////////////////////////////////////////////
    // Card interactions - cards from the base game
    // ////////////////////////////////////////////
    public abstract Card workshop_cardToObtain(MoveContext context);

    public abstract Card feast_cardToObtain(MoveContext context);

    public abstract Card remodel_cardToTrash(MoveContext context);

    public abstract Card remodel_cardToObtain(MoveContext context, int maxCost, int maxDebtCost, boolean potion);

    public abstract Card[] militia_attack_cardsToKeep(MoveContext context);

    public abstract Card thief_treasureToTrash(MoveContext context, Card[] treasures);

    public abstract Card[] thief_treasuresToGain(MoveContext context, Card[] treasures);

    public abstract boolean chancellor_shouldDiscardDeck(MoveContext context);

    public abstract Card mine_treasureFromHandToUpgrade(MoveContext context);

    public abstract Card mine_treasureToObtain(MoveContext context, int maxCost, int maxDebtCost, boolean potion);
    
    public abstract boolean moneylender_shouldTrashCopper(MoveContext context);

    public abstract Card[] chapel_cardsToTrash(MoveContext context);

    public abstract Card[] cellar_cardsToDiscard(MoveContext context);

    public abstract boolean library_shouldKeepAction(MoveContext context, Card action);

    public abstract boolean spy_shouldDiscard(MoveContext context, Player targetPlayer, Card card);

    public abstract Card bureaucrat_cardToReplace(MoveContext context);
    
    public abstract Card artisan_cardToObtain(MoveContext context);
    
    public abstract Card artisan_cardToReplace(MoveContext context);
    
    public abstract Card bandit_treasureToTrash(MoveContext context, Card[] treasures);
    
    public abstract Card harbinger_cardToPutBackOnDeck(MoveContext context);
    
    public abstract Card[] poacher_cardsToDiscard(MoveContext context, int numToDiscard);
    
    public abstract SentryOption sentry_chooseOption(MoveContext context, Card card, Card[] cards);
    
    public abstract Card[] sentry_cardOrder(MoveContext context, Card[] cards);
    
    public abstract boolean vassal_shouldPlayCard(MoveContext context, Card card);

    // ////////////////////////////////////////////
    // Card interactions - cards from Intrigue
    // ////////////////////////////////////////////
    public abstract Card[] secretChamber_cardsToDiscard(MoveContext context);

    public abstract PawnOption[] pawn_chooseOptions(MoveContext context);

    public abstract TorturerOption torturer_attack_chooseOption(MoveContext context);

    public abstract StewardOption steward_chooseOption(MoveContext context);

    public abstract Card swindler_cardToSwitch(MoveContext context, int cost, int debtCost, boolean potion);

    public abstract Card[] steward_cardsToTrash(MoveContext context);

    public abstract Card[] torturer_attack_cardsToDiscard(MoveContext context);

    public abstract Card courtyard_cardToPutBackOnDeck(MoveContext context);

    public abstract boolean baron_shouldDiscardEstate(MoveContext context);

    public abstract Card ironworks_cardToObtain(MoveContext context);

    public abstract Card masquerade_cardToPass(MoveContext context);

    public abstract Card masquerade_cardToTrash(MoveContext context);

    public abstract boolean miningVillage_shouldTrashMiningVillage(MoveContext context, Card responsible);

    public abstract Card saboteur_cardToObtain(MoveContext context, int maxCost, int maxDebtCost, boolean potion);

    public abstract Card[] scoutPatrol_orderCards(MoveContext context, Card[] cards);

    public abstract Card replace_cardToTrash(MoveContext context);

    public abstract Card replace_cardToObtain(MoveContext context, int maxCost, int maxDebtCost, boolean potion);

    public abstract Card secretPassage_cardToPutInDeck(MoveContext context);

    public abstract int secretPassage_positionToPutCard(MoveContext context, Card card);

    public abstract Card[] mandarin_orderCards(MoveContext context, Card[] cards);

    public abstract NoblesOption nobles_chooseOptions(MoveContext context);

    // Either return two cards, or null if you do not want to trash any cards.
    public abstract Card[] tradingPost_cardsToTrash(MoveContext context);

    public abstract Card wishingWell_cardGuess(MoveContext context, ArrayList<Card> cardList);

    public abstract Card upgrade_cardToTrash(MoveContext context);

    public abstract Card upgrade_cardToObtain(MoveContext context, int exactCost, int debtCost, boolean potion);

    public abstract MinionOption minion_chooseOption(MoveContext context);

    public abstract Card[] secretChamber_cardsToPutOnDeck(MoveContext context);

    public abstract Card courtier_cardToReveal(MoveContext context);

    public abstract CourtierOption[] courtier_chooseOptions(MoveContext context, CourtierOption[] options, int numOptions);

    public abstract Card[] diplomat_cardsToDiscard(MoveContext context);

    public abstract LurkerOption lurker_selectChoice(MoveContext context, LurkerOption[] options);

    public abstract Card lurker_cardToTrash(MoveContext context);

    public abstract Card lurker_cardToGainFromTrash(MoveContext context);

    public abstract Card[] mill_cardsToDiscard(MoveContext context);

    // ////////////////////////////////////////////
    // Card interactions - cards from Seaside
    // ////////////////////////////////////////////
    public abstract Card[] ghostShip_attack_cardsToPutBackOnDeck(MoveContext context);

    public abstract Card salvager_cardToTrash(MoveContext context);

    public abstract Card[] warehouse_cardsToDiscard(MoveContext context);

    public abstract boolean pirateShip_takeTreasure(MoveContext context);

    public abstract Card pirateShip_treasureToTrash(MoveContext context, Card[] treasures);

    public abstract boolean nativeVillage_takeCards(MoveContext context);

    public abstract Card smugglers_cardToObtain(MoveContext context);

    public abstract Card island_cardToSetAside(MoveContext context);

    public abstract Card prince_cardToSetAside(MoveContext context);
    public abstract int duration_cardToPlay(MoveContext context, Object[] cards);
    public abstract Card[] prince_cardCandidates(MoveContext context, ArrayList<Card> cardList, boolean onlyBest);

    public abstract Card blackMarket_chooseCard(MoveContext context, ArrayList<Card> cardList);
    public abstract Card[] blackMarket_orderCards(MoveContext context, Card[] cards);
    
    public abstract Card haven_cardToSetAside(MoveContext context);

    public abstract boolean navigator_shouldDiscardTopCards(MoveContext context, Card[] cards);

    public abstract Card[] navigator_cardOrder(MoveContext context, Card[] cards);

    public abstract Card embargo_supplyToEmbargo(MoveContext context);

    // Will be passed all three cards
    public abstract Card lookout_cardToTrash(MoveContext context, Card[] cards);

    // Will be passed the two cards leftover after trashing one
    public abstract Card lookout_cardToDiscard(MoveContext context, Card[] cards);

    public abstract Card ambassador_revealedCard(MoveContext context);

    public abstract int ambassador_returnToSupplyFromHand(MoveContext context, Card card);

    public abstract boolean pearlDiver_shouldMoveToTop(MoveContext context, Card card);

    public abstract boolean explorer_shouldRevealProvince(MoveContext context);

    // ////////////////////////////////////////////
    // Card interactions - cards from Alchemy
    // ////////////////////////////////////////////

    public abstract Card transmute_cardToTrash(MoveContext context);

    public abstract ArrayList<Card> apothecary_cardsForDeck(MoveContext context, ArrayList<Card> cards);

    public abstract boolean alchemist_backOnDeck(MoveContext context);

    public abstract Card herbalist_backOnDeck(MoveContext context, Card[] cards);

    public abstract Card apprentice_cardToTrash(MoveContext context);

    public abstract Card university_actionCardToObtain(MoveContext context);

    public abstract boolean scryingPool_shouldDiscard(MoveContext context, Player targetPlayer, Card card);

    public abstract Card[] golem_cardOrder(MoveContext context, Card[] cards);

    // ////////////////////////////////////////////
    // Card interactions - cards from Prosperity
    // ////////////////////////////////////////////
    public abstract Card bishop_cardToTrashForVictoryTokens(MoveContext context);

    public abstract Card bishop_cardToTrash(MoveContext context);

    public abstract int countingHouse_coppersIntoHand(MoveContext context, int coppersTotal);
    
    public abstract Card contraband_cardPlayerCantBuy(MoveContext context);

    public abstract Card expand_cardToTrash(MoveContext context);

    public abstract Card expand_cardToObtain(MoveContext context, int maxCost, int maxDebtCost, boolean potion);

    public abstract Card[] forge_cardsToTrash(MoveContext context);

    public abstract Card forge_cardToObtain(MoveContext context, int exactCost);

    public abstract Card[] goons_attack_cardsToKeep(MoveContext context);

    public abstract Card kingsCourt_cardToPlay(MoveContext context);

    public abstract Card throneRoom_cardToPlay(MoveContext context);

    public abstract boolean loan_shouldTrashTreasure(MoveContext context, Card treasure);

    public abstract Card mint_treasureToMint(MoveContext context);

    public abstract boolean mountebank_attack_shouldDiscardCurse(MoveContext context);

    public abstract Card[] rabble_attack_cardOrder(MoveContext context, Card[] cards);

    public abstract boolean royalSealTravellingFairTracker_shouldPutCardOnDeck(MoveContext context, Card responsible, Card card);

    public abstract Card tradeRoute_cardToTrash(MoveContext context);

    public abstract Card[] vault_cardsToDiscardForGold(MoveContext context);

    public abstract Card[] vault_cardsToDiscardForCard(MoveContext context);

    public abstract WatchTowerOption watchTower_chooseOption(MoveContext context, Card card);

    public abstract ArrayList<Card> treasureCardsToPlayInOrder(MoveContext context, int maxCards, Card responsible);

    // ////////////////////////////////////////////
    // Card interactions - cards from Cornucopia
    // ////////////////////////////////////////////
    public abstract Card hamlet_cardToDiscardForAction(MoveContext context);

    public abstract Card hamlet_cardToDiscardForBuy(MoveContext context);

    public abstract Card hornOfPlenty_cardToObtain(MoveContext context, int maxCost);

    public abstract Card[] discardMultiple_cardsToDiscard(MoveContext context, Card responsible, int numToDiscard);

    public abstract JesterOption jester_chooseOption(MoveContext context, Player targetPlayer, Card card);

    public abstract Card remake_cardToTrash(MoveContext context);

    public abstract Card remake_cardToObtain(MoveContext context, int exactCost, int debtCost, boolean potion);

    public abstract boolean tournament_shouldRevealProvince(MoveContext context);

    public abstract TournamentOption tournament_chooseOption(MoveContext context);

    public abstract Card tournament_choosePrize(MoveContext context);

    public abstract Card[] youngWitch_cardsToDiscard(MoveContext context);

    public abstract Card[] followers_attack_cardsToKeep(MoveContext context);

    public abstract TrustySteedOption[] trustySteed_chooseOptions(MoveContext context);

    // ////////////////////////////////////////////
    // Card interactions - cards from Hinterlands
    // ////////////////////////////////////////////
    public abstract Card borderVillage_cardToObtain(MoveContext context, int maxCost);

    public abstract Card farmland_cardToTrash(MoveContext context);

    public abstract Card farmland_cardToObtain(MoveContext context, int cost, int debt, boolean potion);

    public abstract Card stables_treasureToDiscard(MoveContext context);

    public abstract boolean duchess_shouldDiscardCardFromTopOfDeck(MoveContext context, Card card);

    public abstract boolean duchess_shouldGainBecauseOfDuchy(MoveContext context);

    public abstract Card develop_cardToTrash(MoveContext context);

    public abstract Card develop_lowCardToGain(MoveContext context, int cost, int debt, boolean potion);

    public abstract Card develop_highCardToGain(MoveContext context, int cost, int debt, boolean potion);

    public abstract Card[] develop_orderCards(MoveContext context, Card[] cards);

    public abstract Card oasis_cardToDiscard(MoveContext context);

    public abstract FoolsGoldOption foolsGold_chooseOption(MoveContext context);
	
    public abstract Card nobleBrigand_silverOrGoldToTrash(MoveContext context, Card[] silverOrGoldCards);

    public abstract boolean jackOfAllTrades_shouldDiscardCardFromTopOfDeck(MoveContext context, Card card);

    public abstract Card jackOfAllTrades_nonTreasureToTrash(MoveContext context);

    public abstract Card spiceMerchant_treasureToTrash(MoveContext context);

    public abstract SpiceMerchantOption spiceMerchant_chooseOption(MoveContext context);

    public abstract Card[] embassy_cardsToDiscard(MoveContext context);

    public abstract Card[] cartographer_cardsFromTopOfDeckToDiscard(MoveContext context, Card[] cards);

    public abstract Card[] cartographer_cardOrder(MoveContext context, Card[] cards);

    public abstract Card scheme_actionToPutOnTopOfDeck(MoveContext context, Card[] actions);

    public abstract boolean tunnel_shouldReveal(MoveContext context);

    public abstract boolean trader_shouldGainSilverInstead(MoveContext context, Card card);

    public abstract Card trader_cardToTrash(MoveContext context);

    public abstract boolean oracle_shouldDiscard(MoveContext context, Player player, ArrayList<Card> cards);

    public abstract Card[] oracle_orderCards(MoveContext context, Card[] cards);

    public abstract boolean illGottenGains_gainCopper(MoveContext context);

    public abstract Card haggler_cardToObtain(MoveContext context, int maxCost, int maxDebtCost, boolean potion);

    public abstract Card[] inn_cardsToDiscard(MoveContext context);

    public abstract boolean inn_shuffleCardBackIntoDeck(MoveContext context, Card card);

    public abstract Card mandarin_cardToReplace(MoveContext context);

    public abstract Card[] margrave_attack_cardsToKeep(MoveContext context);

    public abstract Card getAttackReaction(MoveContext context, Card responsible, boolean defended, Card lastCard);

    public abstract boolean revealBane(MoveContext context);

    public abstract PutBackOption selectPutBackOption(MoveContext context, List<PutBackOption> options);

    // ////////////////////////////////////////////
    // Card interactions - cards from Dark Ages
    // ////////////////////////////////////////////
    public abstract Card rats_cardToTrash(MoveContext context);

    public abstract SquireOption squire_chooseOption(MoveContext context);

    public abstract Card altar_cardToTrash(MoveContext context);

    public abstract Card altar_cardToObtain(MoveContext context);

    public abstract boolean beggar_shouldDiscard(MoveContext context, Card responsible);

    public abstract Card armory_cardToObtain(MoveContext context);

    public abstract Card squire_cardToObtain(MoveContext context);

    public abstract boolean catacombs_shouldDiscardTopCards(MoveContext context, Card[] array);

    public abstract CountFirstOption count_chooseFirstOption(MoveContext context);

    public abstract CountSecondOption count_chooseSecondOption(MoveContext context);

    public abstract Card[] count_cardsToDiscard(MoveContext context);

    public abstract Card count_cardToPutBackOnDeck(MoveContext context);

    public abstract Card forager_cardToTrash(MoveContext context);

    public abstract GraverobberOption graverobber_chooseOption(MoveContext context);

    public abstract Card graverobber_cardToGainFromTrash(MoveContext context);

    public abstract Card graverobber_cardToTrash(MoveContext context);

    public abstract Card graverobber_cardToReplace(MoveContext context, int maxCost, int maxDebt, boolean potion);

    public abstract boolean ironmonger_shouldDiscard(MoveContext context, Card card);

    public abstract Card junkDealer_cardToTrash(MoveContext context);

    public abstract boolean marketSquare_shouldDiscard(MoveContext context, Card reactionCard);

    public abstract Card mystic_cardGuess(MoveContext context, ArrayList<Card> cardList);

    public abstract boolean scavenger_shouldDiscardDeck(MoveContext context);

    public abstract Card scavenger_cardToPutBackOnDeck(MoveContext context);

    public abstract Card[] storeroom_cardsToDiscardForCards(MoveContext context);

    public abstract Card[] storeroom_cardsToDiscardForCoins(MoveContext context);

    public abstract Card procession_cardToPlay(MoveContext context);

    public abstract Card procession_cardToGain(MoveContext context, int exactCost, int debt, boolean potion);

    public abstract Card rebuild_cardToPick(MoveContext context, ArrayList<Card> cardList);

    public abstract Card rebuild_cardToGain(MoveContext context, int maxCost, int maxDebt, boolean costPotion);

    public abstract Card rogue_cardToGain(MoveContext context);

    public abstract Card rogue_cardToTrash(MoveContext context, ArrayList<Card> canTrash);

    public abstract Card counterfeit_cardToPlay(MoveContext context);

    public abstract Card pillage_opponentCardToDiscard(MoveContext context, ArrayList<Card> handCards);

    public abstract boolean hovel_shouldTrash(MoveContext context);

    public abstract Card deathCart_actionToTrash(MoveContext context);

    public abstract Card[] urchin_attack_cardsToKeep(MoveContext context);

    public abstract boolean urchin_shouldTrashForMercenary(MoveContext context, Card responsible);

    public abstract Card[] mercenary_cardsToTrash(MoveContext context);
    public abstract Card[] mercenary_attack_cardsToKeep(MoveContext context);

    public abstract boolean madman_shouldReturnToPile(MoveContext context);

    public abstract Card hermit_cardToTrash(MoveContext context, ArrayList<Card> cardList, int nonTreasureCountInDiscard);
    public abstract Card hermit_cardToGain(MoveContext context);

    public abstract Card bandOfMisfits_actionCardToPlay(MoveContext context, int maxCost);

    // ////////////////////////////////////////////
    // Card interactions - Guilds Expansion
    // ////////////////////////////////////////////
    public abstract int numGuildsCoinTokensToSpend(MoveContext context, int coinTokenTotal, boolean butcher);
    public abstract int amountToOverpay(MoveContext context, Card card);
    public abstract int overpayByPotions(MoveContext context, int availablePotions);
    public abstract Card taxman_treasureToTrash(MoveContext context);
    public abstract Card taxman_treasureToObtain(MoveContext context, int maxCost, int maxDebt, boolean potion);
    public abstract Card plaza_treasureToDiscard(MoveContext context);
    public abstract Card butcher_cardToTrash(MoveContext context);
    public abstract Card butcher_cardToObtain(MoveContext context, int maxCost, int maxDebt, boolean potion);
    public abstract Card advisor_cardToDiscard(MoveContext context, Card[] cards);
    public abstract Card journeyman_cardToPick(MoveContext context, List<Card> cardList);
    public abstract Card stonemason_cardToTrash(MoveContext context);
    public abstract Card stonemason_cardToGain(MoveContext context, int maxCost, int maxDebt, boolean potion);
    public abstract Card stonemason_cardToGainOverpay(MoveContext context, int overpayAmount, boolean potion);
    public abstract Card doctor_cardToPick(MoveContext context, List<Card> cardList);
    public abstract ArrayList<Card> doctor_cardsForDeck(MoveContext context, ArrayList<Card> cards);
    public abstract DoctorOverpayOption doctor_chooseOption(MoveContext context, Card card);
    public abstract Card herald_cardTopDeck(MoveContext context, Card[] cardList);

    // ////////////////////////////////////////////
    // Card interactions - Adventures Expansion
    // ////////////////////////////////////////////
    
    public abstract AmuletOption amulet_chooseOption(MoveContext context);
    public abstract Card amulet_cardToTrash(MoveContext context);
    public abstract Card[] artificer_cardsToDiscard(MoveContext context);
    public abstract Card artificer_cardToObtain(MoveContext context, int cost);
    public abstract Card call_whenGainCardToCall(MoveContext context, Card gainedCard, Card[] possibleCards);
    public abstract Card call_whenActionResolveCardToCall(MoveContext context, Card resolvedAction, Card[] possibleCards);
    public abstract Card call_whenTurnStartCardToCall(MoveContext context, Card[] possibleCards);
    public abstract Card disciple_cardToPlay(MoveContext context);
    public abstract Card fugitive_cardToDiscard(MoveContext context);
    public abstract Card[] gear_cardsToSetAside(MoveContext context);
    public abstract Card hero_treasureToObtain(MoveContext context);
    public abstract boolean traveller_shouldExchange(MoveContext context, Card traveller, Card exchange);
    public abstract Card messenger_cardToObtain(MoveContext context);
    public abstract boolean messenger_shouldDiscardDeck(MoveContext context);
    public abstract boolean miser_shouldTakeTreasure(MoveContext context);
    public abstract Card ratcatcher_cardToTrash(MoveContext context);
    public abstract boolean raze_shouldTrashRazePlayed(MoveContext context, Card responsible);
    public abstract Card raze_cardToTrash(MoveContext context);
	public abstract Card raze_cardToKeep(MoveContext context, Card[] cards);
	public abstract Card soldier_cardToDiscard(MoveContext context);
	public abstract PlayerSupplyToken teacher_tokenTypeToMove(MoveContext context);
	public abstract Card teacher_actionCardPileToHaveToken(MoveContext context, PlayerSupplyToken token);
	public abstract Card transmogrify_cardToTrash(MoveContext context);
	public abstract Card transmogrify_cardToObtain(MoveContext context, int maxCost, int maxDebtCost, boolean potion);
    public abstract int cleanup_wineMerchantToDiscard(MoveContext context, int wineMerchantTotal);
        
    // ///////////////////////////////////////////////
    // Card interactions - Adventures Expansion Events
    // ///////////////////////////////////////////////
    
    public abstract Card alms_cardToObtain(MoveContext context);
    public abstract Card ball_cardToObtain(MoveContext context);
    public abstract Card[] bonfire_cardsToTrash(MoveContext context);
    public abstract Card ferry_actionCardPileToHaveToken(MoveContext context);
    public abstract Card inheritance_actionCardTosetAside(MoveContext context);
    public abstract Card lostArts_actionCardPileToHaveToken(MoveContext context);
    public abstract Card pathfinding_actionCardPileToHaveToken(MoveContext context);
    public abstract Card[] pilgrimage_cardsToGain(MoveContext context);
    public abstract Card plan_actionCardPileToHaveToken(MoveContext context);
    public abstract QuestOption quest_chooseOption(MoveContext context);
    public abstract Card quest_attackCardToDiscard(MoveContext context, Card[] attacks);
    public abstract Card[] quest_cardsToDiscard(MoveContext context);
    public abstract Card save_cardToSetAside(MoveContext context);
    public abstract Card scoutingParty_cardToDiscard(MoveContext context, Card[] revealedCards);
    public abstract Card seaway_cardToObtain(MoveContext context);
    public abstract Card summon_cardToObtain(MoveContext context);
    public abstract Card training_actionCardPileToHaveToken(MoveContext context);
    public abstract Card trashingToken_cardToTrash(MoveContext context);
    public abstract Card[] trade_cardsToTrash(MoveContext context);
    
    public abstract ExtraTurnOption extraTurn_chooseOption(MoveContext context, ExtraTurnOption[] options);
    

    // ////////////////////////////////////////////
    // Card interactions - Empires Expansion
    // ////////////////////////////////////////////
    public abstract int numDebtTokensToPayOff(MoveContext context);
    public abstract Card advance_actionToTrash(MoveContext context);
    public abstract Card advance_cardToObtain(MoveContext context);
    public abstract Card annex_cardToKeepInDiscard(MoveContext context, Card[] cards, int cardsLeft);
    public abstract Card archive_cardIntoHand(MoveContext context, Card[] cards);
    public abstract Card arena_cardToDiscard(MoveContext context);
    public abstract Card banquet_cardToObtain(MoveContext context);
    public abstract boolean bustlingVillage_settlersIntoHand(MoveContext context, int coppers, int settlers);
    public abstract Card catapult_cardToTrash(MoveContext context);
    public abstract Card[] catapult_attack_cardsToKeep(MoveContext context);
    public abstract CharmOption charm_chooseOption(MoveContext context);
    public abstract Card charm_cardToObtain(MoveContext context, Card boughtCard);
    public abstract Card crown_actionToPlay(MoveContext context);
    public abstract Card crown_treasureToPlay(MoveContext context);
    public abstract Card[] donate_cardsToTrash(MoveContext context);
    public abstract EncampmentOption encampment_chooseOption(MoveContext context, EncampmentOption[] options);
    public abstract Card engineer_cardToObtain(MoveContext context);
    public abstract boolean engineer_shouldTrashEngineerPlayed(MoveContext context);
    public abstract Card[] hauntedCastle_gain_cardsToPutBackOnDeck(MoveContext context);
    public abstract Card gladiator_revealedCard(MoveContext context);
    public abstract boolean gladiator_revealCopy(MoveContext context, Player revealingPlayer, Card card);
    public abstract boolean legionary_revealGold(MoveContext context);
    public abstract Card[] legionary_attack_cardsToKeep(MoveContext context);
    public abstract int mountainPass_getBid(MoveContext context, Player highestBidder, int highestBid, int playersLeftToBid);
    public abstract Card[] opulentCastle_cardsToDiscard(MoveContext context);
    public abstract Card overlord_actionCardToImpersonate(MoveContext context);
    public abstract Card ritual_cardToTrash(MoveContext context);
    public abstract Card sacrifice_cardToTrash(MoveContext context);
    public abstract Card saltTheEarth_cardToTrash(MoveContext context);
    public abstract boolean settlers_copperIntoHand(MoveContext context, int coppers, int settlers);
    public abstract boolean smallCastle_shouldTrashSmallCastlePlayed(MoveContext context, Card responsible);
    public abstract Card smallCastle_castleToTrash(MoveContext context);
    public abstract HuntingGroundsOption sprawlingCastle_chooseOption(MoveContext context);
    public abstract Card tax_supplyToTax(MoveContext context);
    public abstract Card[] temple_cardsToTrash(MoveContext context);
    public abstract WildHuntOption wildHunt_chooseOption(MoveContext context);
    
    // ////////////////////////////////////////////
    // Card interactions - Nocturne Expansion
    // ////////////////////////////////////////////
    public abstract Card[] bat_cardsToTrash(MoveContext context);
    public abstract boolean blessedVillage_shouldReceiveNow(MoveContext context, Card boon);
    public abstract Card[] cemetery_cardsToTrash(MoveContext context);
    public abstract Card changeling_cardToGain(MoveContext context, Card[] cards);
    public abstract boolean changeling_shouldExchange(MoveContext context, Card card);
    public abstract Card cobbler_cardToObtain(MoveContext context);
    public abstract Card conclave_cardToPlay(MoveContext context);
    public abstract Card[] crypt_cardsToSetAside(MoveContext context);
    public abstract Card crypt_cardIntoHand(MoveContext context, Card[] cards);
    public abstract Card devilsWorkshop_cardToObtain(MoveContext context);
    public abstract Card druid_pickBoon(MoveContext context);
    public abstract Card exorcist_cardToTrash(MoveContext context);
    public abstract Card exorcist_cardToObtain(MoveContext context, int maxCost, int maxDebtCost, boolean potion);
    public abstract boolean faithfulHound_shouldSetAside(MoveContext context);
    public abstract Card fear_cardToDiscard(MoveContext context);
    public abstract Card fool_boonToReceive(MoveContext context, Card[] boons);
    public abstract Card goat_cardToTrash(MoveContext context);
    public abstract Card hauntedMirror_cardToDiscard(MoveContext context);
    public abstract Card haunting_cardToPutBackOnDeck(MoveContext context);
    public abstract Card imp_cardToPlay(MoveContext context);
    public abstract Card locusts_cardToObtain(MoveContext context, int cost, int debt, boolean potion, Type[] types);
    public abstract Card lostInTheWoods_cardToDiscard(MoveContext context);
    public abstract Card monastery_cardToTrash(MoveContext context);
    public abstract boolean monastery_shouldTrashCopperFromPlay(MoveContext context);
    public abstract MonasteryOption monastery_chooseOption(MoveContext context);
    public abstract Card necromancer_cardToPlay(MoveContext context, Card[] cards);
    public abstract Card[] nightWatchman_cardsFromTopOfDeckToDiscard(MoveContext context, Card[] cards);
    public abstract Card[] nightWatchman_cardOrder(MoveContext context, Card[] cards);
    public abstract boolean pixie_shouldTrashPixie(MoveContext context, Card boon, Card responsible);
    public abstract Card pooka_treasureToTrash(MoveContext context);
    public abstract Card[] poverty_attack_cardsToKeep(MoveContext context);
    public abstract Card raider_cardToDiscard(MoveContext context, Card[] cards);
    public abstract boolean sacredGrove_shouldReceiveBoon(MoveContext context, Card boon);
    public abstract Card[] secretCave_cardsToDiscard(MoveContext context);
    public abstract Card theEarthsGift_treasureToDiscard(MoveContext context);
    public abstract Card theEarthsGift_cardToObtain(MoveContext context);
    public abstract Card theFlamesGift_cardToTrash(MoveContext context);
    public abstract Card theMoonsGift_cardToPutBackOnDeck(MoveContext context);
    public abstract Card[] theSkysGift_cardsToDiscard(MoveContext context);
    public abstract Card[] theSunsGift_cardsFromTopOfDeckToDiscard(MoveContext context, Card[] cards);
    public abstract Card[] theSunsGift_cardOrder(MoveContext context, Card[] cards);
    public abstract Card tragicHero_treasureToObtain(MoveContext context);
    public abstract Card[] shepherd_cardsToDiscard(MoveContext context);
    public abstract Card vampire_cardToObtain(MoveContext context);
    public abstract Card wish_cardToObtain(MoveContext context);
    public abstract Card zombieApprentice_cardToTrash(MoveContext context);
    public abstract Card zombieMason_cardToObtain(MoveContext context, int maxCost, int maxDebtCost, boolean potion);
    public abstract boolean zombieSpy_shouldDiscard(MoveContext context, Card card);
    
    // ////////////////////////////////////////////
    // Card interactions - Renaissance Expansion
    public abstract boolean spendVillagerForAction(MoveContext context);
    public abstract int numVillagerTokensToSpend(MoveContext context, int villagerTotal);
    public abstract Card borderGuard_cardToKeep(MoveContext context, Card[] cards);
    public abstract boolean borderGuard_shouldTakeLanternOverHorn(MoveContext context);
    public abstract boolean cargoShip_shouldSetAside(MoveContext context, Card card);
    public abstract Card cathedral_cardToTrash(MoveContext context);
    public abstract Card cityGate_cardToPutBackOnDeck(MoveContext context);
    public abstract Card cropRotation_cardToDiscard(MoveContext context);
    public abstract boolean ducat_shouldTrashCopper(MoveContext context);
    public abstract Card hideout_cardToTrash(MoveContext context);
    public abstract Card improve_cardToTrash(MoveContext context, Card[] cards);
    public abstract Card improve_cardToGain(MoveContext context, int exactCost, int debt, boolean potion);
    public abstract boolean innovation_shouldSetAsideToPlay(MoveContext context, Card card);
    public abstract Card inventor_cardToObtain(MoveContext context);
    public abstract Card mountainVillage_cardToPutInHand(MoveContext context);
    public abstract boolean oldWitch_shouldTrashCurse(MoveContext context);
    public abstract boolean pageant_payCoinForCoffers(MoveContext context);
    public abstract Card priest_cardToTrash(MoveContext context);
    public abstract Card recruiter_cardToTrash(MoveContext context);
    public abstract Card research_cardToTrash(MoveContext context);
    public abstract boolean scepter_shouldChooseCoinsOverReplay(MoveContext context);
    public abstract Card scepter_cardToReplay(MoveContext context, Card[] cards);
    public abstract Card sculptor_cardToObtain(MoveContext context);
    public abstract Card[] seer_cardOrder(MoveContext context, Card[] cards);
    public abstract Card sewers_cardToTrash(MoveContext context);
    public abstract int silos_numCoppersToDiscard(MoveContext context, int maxCoppers);
    public abstract boolean sinisterPlot_shouldAddTokenOverDraw(MoveContext context);
    public abstract Card starChart_cardForTop(MoveContext context, Card[] cards);
    public abstract TreasurerOption treasurer_chooseOption(MoveContext context);
    public abstract Card treasurer_treasureToTrash(MoveContext context);
    public abstract Card treasurer_treasureToGainFromTrash(MoveContext context);
    public abstract Card villain_cardToDiscard(MoveContext context, Card[] cards);
    
    // ////////////////////////////////////////////
    // Card interactions - Menagerie Expansion
    // ////////////////////////////////////////////
    public abstract boolean gain_shouldDiscardFromExile(MoveContext context, Card card, int copies);
    public abstract Card action_playUsingWay(MoveContext context, Card card);
    
    public abstract boolean animalFair_shouldPayCost(MoveContext context);
    public abstract Card animalFair_actionToTrash(MoveContext context);
    public abstract Card bargain_cardToObtain(MoveContext context);
    public abstract boolean barge_shouldReceiveNow(MoveContext context);
    public abstract boolean blackCat_shouldPlay(MoveContext context);
    public abstract Card bountyHunter_cardToExile(MoveContext context);
    public abstract Card camelTrain_cardToExile(MoveContext context);
    public abstract Card cardinal_cardToExile(MoveContext context, ArrayList<Card> cards);
    public abstract Card displace_cardToExile(MoveContext context);
    public abstract Card displace_cardToObtain(MoveContext context, Card exiled, int maxCost, int maxDebtCost, boolean potion);
    public abstract Card enhance_cardToTrash(MoveContext context);
    public abstract Card enhance_cardToObtain(MoveContext context, int maxCost, int maxDebtCost, boolean potion);
    public abstract Card falconer_cardToGain(MoveContext context, int maxCost);
    public abstract boolean falconer_shouldPlay(MoveContext context);
    public abstract boolean gamble_shouldPlayCard(MoveContext context, Card card);
    public abstract Card goatherd_cardToTrash(MoveContext context);
    public abstract Card groom_cardToObtain(MoveContext context);
    public abstract Card[] hostelry_treasuresToDiscard(MoveContext context);
    public abstract boolean huntingLodge_shouldDiscardHand(MoveContext context);
    public abstract boolean kiln_shouldGainCopy(MoveContext context, Card card);
    public abstract Card mastermind_cardToPlay(MoveContext context);
    public abstract Card sanctuary_cardToExile(MoveContext context);
    public abstract Card scrap_cardToTrash(MoveContext context);
    public abstract ScrapOption[] scrap_chooseOptions(MoveContext context, ScrapOption[] options, int numOptions);
    public abstract boolean sheepdog_shouldPlay(MoveContext context);
    public abstract SleighOption sleigh_discardOption(MoveContext context, Card card);
    public abstract boolean wayfarer_shouldGainSilver(MoveContext context);
    public abstract boolean villageGreen_shouldReceiveNow(MoveContext context);
    public abstract boolean villageGreen_shouldPlay(MoveContext context);

    public abstract Card[] banish_cardsToExile(MoveContext context);
    public abstract Card demand_cardToObtain(MoveContext context);
    public abstract Card delay_cardToSetAside(MoveContext context);
    public abstract boolean desperation_shouldGainCurse(MoveContext context);
    public abstract Card invest_cardToExile(MoveContext context);
    public abstract Card march_actionToPlay(MoveContext context);
    public abstract Card pursue_cardToPick(MoveContext context, List<Card> options);
    public abstract Card toil_cardToPlay(MoveContext context);
    public abstract TransportOption transport_selectChoice(MoveContext context, TransportOption[] options);
    public abstract Card transport_cardToExile(MoveContext context);
    public abstract Card transport_cardToTopdeckFromExile(MoveContext context, Card[] cards);

    public abstract Card wayOfTheButterfly_cardToGain(MoveContext context, int exactCost, int debt, boolean potion);
    public abstract Card wayOfTheGoat_cardToTrash(MoveContext context);
    public abstract Card wayOfTheRat_treasureToDiscard(MoveContext context, Card cardToGain);

    
    // ////////////////////////////////////////////
    // Card interactions - Promotional Cards
    // ////////////////////////////////////////////
    public abstract GovernorOption governor_chooseOption(MoveContext context);

    public abstract Card governor_cardToTrash(MoveContext context);

    public abstract Card governor_cardToObtain(MoveContext context, int exactCost, int debt, boolean potion);

    public abstract Card envoy_cardToDiscard(MoveContext context, Card[] revealedCards);
    
    public abstract int stash_chooseDeckPosition(MoveContext context, Card responsible, int deckSize, int numStashes, int cardsToDraw);
    
    public abstract boolean sauna_shouldPlayAvanto(MoveContext context);
    
    public abstract Card sauna_cardToTrash(MoveContext context);
    
    public abstract boolean avanto_shouldPlaySauna(MoveContext context);
    
    public abstract Card dismantle_cardToTrash(MoveContext context);
    
    public abstract Card dismantle_cardToObtain(MoveContext context, int maxCost, int maxDebtCost, boolean potion);
    
    public abstract Card captain_cardToPlay(MoveContext context);
    
    public abstract Card[] church_cardsToSetAside(MoveContext context);
    
    public abstract Card church_cardToTrash(MoveContext context);
    
    public abstract boolean survivors_shouldDiscardTopCards(MoveContext context, Card[] array);

    public abstract Card[] survivors_cardOrder(MoveContext context, Card[] array);

    public abstract boolean cultist_shouldPlayNext(MoveContext context);

    public abstract Card[] dameAnna_cardsToTrash(MoveContext context);

    public abstract Card knight_cardToTrash(MoveContext context, ArrayList<Card> canTrash);

    public abstract Card[] sirMichael_attack_cardsToKeep(MoveContext context);

    public abstract Card dameNatalie_cardToObtain(MoveContext context);

    // ////////////////////////////////////////////
    // Card interactions - 2nd Edition Updates & Marchland
    // ////////////////////////////////////////////
    // Seaside 2E
    public abstract Card blockade_cardToObtain(MoveContext context);
    public abstract Card pirate_cardToObtain(MoveContext context);
    public abstract boolean pirate_shouldPlay(MoveContext context);
    public abstract boolean sailor_shouldPlayDuration(MoveContext context, Card card);
    public abstract Card sailor_cardToTrash(MoveContext context);

    // Prosperity 2E
    public abstract Card anvil_treasureToDiscard(MoveContext context);
    public abstract Card anvil_cardToObtain(MoveContext context);
    public abstract Card clerk_cardToPutBackOnDeck(MoveContext context);
    public abstract boolean clerk_shouldPlay(MoveContext context);
    public abstract CrystalBallOption crystalBall_chooseOption(MoveContext context, Card card);
    public abstract Card investment_cardToTrash(MoveContext context);
    public abstract InvestmentOption investment_chooseOption(MoveContext context);
    public abstract Card tiara_treasureToPlay(MoveContext context);
    public abstract Card warChest_cardToName(MoveContext context);
    public abstract Card warChest_cardToObtain(MoveContext context);

    // Hinterlands 2E
    public abstract Card berserker_cardToObtain(MoveContext context, int maxCost);
    public abstract Card[] berserker_attack_cardsToKeep(MoveContext context);
    public abstract Card[] souk_cardsToTrash(MoveContext context);
    public abstract boolean trail_shouldPlay(MoveContext context);
    public abstract WeaverOption weaver_chooseOption(MoveContext context);
    public abstract Card weaver_cardToObtain(MoveContext context);
    public abstract boolean weaver_shouldPlay(MoveContext context);
    public abstract Card wheelwright_cardToDiscard(MoveContext context);
    public abstract Card wheelwright_cardToObtain(MoveContext context, int maxCost, int maxDebtCost, boolean potion);
    public abstract Card[] witchsHut_cardsToDiscard(MoveContext context);

    // Cornucopia & Guilds 2E
    public abstract Card farmhands_cardToSetAside(MoveContext context);
    public abstract Card ferryman_cardToDiscard(MoveContext context);
    public abstract boolean joust_shouldSetAsideProvince(MoveContext context);
    public abstract Card joust_chooseReward(MoveContext context, Card[] rewards);
    public abstract Card shop_actionToPlay(MoveContext context, Card[] playableActions);
    public abstract Card coronet_actionToPlay(MoveContext context, Card[] playableActions);
    public abstract Card coronet_treasureToPlay(MoveContext context, Card[] playableTreasures);
    public abstract CourserOption[] courser_chooseOptions(MoveContext context);
    public abstract Card[] footpad_attack_cardsToKeep(MoveContext context);
    public abstract Card infirmary_cardToTrash(MoveContext context);

    // Promo
    public abstract Card[] marchland_cardsToDiscard(MoveContext context);

    // ////////////////////////////////////////////
    // Card interactions - Allies
    // ////////////////////////////////////////////
    public static enum BaubleOption {
        AddBuy, AddGold, AddFavor, Topdeck
    }
    public static enum BrokerOption {
        AddCards, AddActions, AddGold, AddFavors
    }
    public static enum InnkeeperOption {
        DrawOne, DrawThreeDiscardThree, DrawFiveDiscardSix
    }
    public static enum ModifyOption {
        DrawAndAction, GainCard
    }
    public static enum TownOption {
        DrawAndActions, BuyAndGold
    }
    public static enum SpecialistOption {
        PlayAgain, GainCopy
    }
    public static enum HillFortOption {
        ToHand, DrawAndAction
    }
    public static enum StrongholdOption {
        AddGold, NextTurnCards
    }
    public static enum TownCrierOption {
        AddGold, GainSilver, DrawAndAction
    }
    public static enum BlacksmithOption {
        DrawToSix, DrawTwo, DrawAndAction
    }
    public static enum BandOfNomadsOption {
        None, AddCard, AddAction, AddBuy
    }

    // Allies Kingdom Cards
    public abstract BaubleOption bauble_chooseOption(MoveContext context, BaubleOption[] options);
    public abstract boolean bauble_shouldTopdeck(MoveContext context, Card card);
    public abstract Card broker_cardToTrash(MoveContext context);
    public abstract BrokerOption broker_chooseOption(MoveContext context, BrokerOption[] options, int cost);
    public abstract Card carpenter_cardToGain(MoveContext context);
    public abstract Card carpenter_cardToTrash(MoveContext context);
    public abstract Card carpenter_cardToGainRemodel(MoveContext context, int maxCost, int maxDebt, boolean potion);
    public abstract Card courier_cardToPlay(MoveContext context, Card[] cards);
    public abstract InnkeeperOption innkeeper_chooseOption(MoveContext context, InnkeeperOption[] options);
    public abstract Card modify_cardToTrash(MoveContext context);
    public abstract ModifyOption modify_chooseOption(MoveContext context, ModifyOption[] options, Card trashed);
    public abstract Card modify_cardToGain(MoveContext context, int maxCost, int maxDebt, boolean potion);
    public abstract Card royalGalley_cardToPlay(MoveContext context);
    public abstract Card[] sentinel_cardsToTrash(MoveContext context, Card[] cards);
    public abstract TownOption town_chooseOption(MoveContext context, TownOption[] options);
    public abstract Card barbarian_cardToGain(MoveContext context, Card trashedCard);
    public abstract boolean capitalCity_shouldDiscard(MoveContext context);
    public abstract boolean capitalCity_shouldPayForCards(MoveContext context);
    public abstract Card contract_cardToSetAside(MoveContext context);
    public abstract Card hunter_cardToPutInHand(MoveContext context, Card[] candidates, Type type);
    public abstract Card importer_cardToGain(MoveContext context);
    public abstract Card[] skirmisher_attack_cardsToKeep(MoveContext context);
    public abstract Card specialist_cardToPlay(MoveContext context);
    public abstract SpecialistOption specialist_chooseOption(MoveContext context, SpecialistOption[] options, Card played);
    public abstract Card swap_cardToReturn(MoveContext context);
    public abstract Card swap_cardToGain(MoveContext context, Card returnedCard);

    // Allies Split Piles
    public abstract boolean rotate_shouldRotate(MoveContext context, Card pilePlaceholder);
    public abstract Card herbGatherer_cardToPlay(MoveContext context, Card[] treasures);
    public abstract Card acolyte_cardToTrash(MoveContext context);
    public abstract boolean acolyte_shouldTrashSelf(MoveContext context);
    public abstract Card sorceress_cardToName(MoveContext context);
    public abstract Card sibyl_cardToTopdeck(MoveContext context);
    public abstract Card sibyl_cardToBottomdeck(MoveContext context);
    public abstract Card battlePlan_cardToReveal(MoveContext context);
    public abstract Card battlePlan_pileToRotate(MoveContext context, Card[] piles);
    public abstract Card archer_cardToHide(MoveContext context);
    public abstract Card archer_cardToDiscard(MoveContext context, Player target, Card[] revealed);
    public abstract Card hillFort_cardToGain(MoveContext context);
    public abstract HillFortOption hillFort_chooseOption(MoveContext context, HillFortOption[] options, Card gained);
    public abstract StrongholdOption stronghold_chooseOption(MoveContext context, StrongholdOption[] options);
    public abstract Card oldMap_cardToDiscard(MoveContext context);
    public abstract Card sunkenTreasure_cardToGain(MoveContext context, Card[] validActions);
    public abstract TownCrierOption townCrier_chooseOption(MoveContext context, TownCrierOption[] options);
    public abstract BlacksmithOption blacksmith_chooseOption(MoveContext context, BlacksmithOption[] options);
    public abstract Card miller_cardToPutInHand(MoveContext context, Card[] topCards);
    public abstract Card elder_cardToPlay(MoveContext context);
    public abstract Card student_cardToTrash(MoveContext context);
    public abstract Card conjurer_cardToGain(MoveContext context);
    public abstract Card sorcerer_cardToName(MoveContext context);
    public abstract Card lich_cardToGainFromTrash(MoveContext context, Card[] candidates);

    // Allies Landscape Cards (23 Allies)
    public abstract Card architectsGuild_cardToGain(MoveContext context, Card gainedCard);
    public abstract BandOfNomadsOption bandOfNomads_chooseOption(MoveContext context, Card gainedCard);
    public abstract Card caveDwellers_cardToDiscard(MoveContext context);
    public abstract boolean circleOfWitches_shouldSpendFavors(MoveContext context);
    public abstract boolean cityState_shouldPlay(MoveContext context, Card gainedAction);
    public abstract Card[] coastalHaven_cardsToKeep(MoveContext context, int maxKeep);
    public abstract Card craftersGuild_cardToGain(MoveContext context);
    public abstract boolean desertGuides_shouldSpendFavor(MoveContext context);
    public abstract Card familyOfInventors_pileToReduce(MoveContext context, Card[] validPiles);
    public abstract boolean fellowshipOfScribes_shouldSpendFavor(MoveContext context);
    public abstract boolean forestDwellers_shouldSpendFavor(MoveContext context);
    public abstract Card[] forestDwellers_cardsToDiscard(MoveContext context, Card[] topCards);
    public abstract boolean gangOfPickpockets_shouldSpendFavor(MoveContext context);
    public abstract boolean islandFolk_shouldSpendFavors(MoveContext context);
    public abstract Card marketTowns_cardToPlay(MoveContext context);
    public abstract boolean mountainFolk_shouldSpendFavors(MoveContext context);
    public abstract Card[] orderOfAstrologers_cardsForTop(MoveContext context, Card[] cards, int maxCards);
    public abstract Card[] orderOfMasons_cardsToDiscard(MoveContext context, Card[] cards, int maxCards);
    public abstract Card[] peacefulCult_cardsToTrash(MoveContext context, int maxTrash);
    public abstract boolean trappersLodge_shouldTopdeck(MoveContext context, Card gainedCard);
    public abstract Card woodworkersGuild_cardToTrash(MoveContext context);
    public abstract Card woodworkersGuild_cardToGain(MoveContext context);

    // Plunder Option Enums
    public static enum CabinBoyOption { AddGold, TrashForDuration }
    public static enum GondolaOption { Now, NextTurn }
    public static enum AmphoraOption { Now, NextTurn }
    public static enum QuartermasterOption { GainAndSetAside, TakeToHand }
    public static enum OrbOption { PlayFromDiscard, BuyAndGold }
    public static enum ScroungeOption { TrashCard, GainEstate }
    public static enum FatedOption { Top, Bottom, Shuffle }

    // Rising Sun Option Enums
    public static enum KitsuneOption { AddActions, AddGold, CurseAttack, GainSilver }
    public static enum SicknessOption { GainCurseOnDeck, DiscardThree }

    // Plunder Kingdom Cards
    public abstract CabinBoyOption cabinBoy_chooseOption(MoveContext context, CabinBoyOption[] options);
    public abstract Card cabinBoy_cardToGain(MoveContext context);
    public abstract Card[] cage_cardsToSetAside(MoveContext context);
    public abstract Card crucible_cardToTrash(MoveContext context);
    public abstract Card[] cutthroat_attack_cardsToDiscard(MoveContext context, int numToDiscard);
    public abstract Card enlarge_cardToTrash(MoveContext context);
    public abstract Card enlarge_cardToGain(MoveContext context, int maxCost, int maxDebt, boolean potion);
    public abstract Card figurine_cardToDiscard(MoveContext context);
    public abstract Card firstMate_cardToPlay(MoveContext context);
    public abstract Card fortuneHunter_cardToPlay(MoveContext context, Card[] treasures);
    public abstract Card[] frigate_cardsToDiscard(MoveContext context, int numToDiscard);
    public abstract GondolaOption gondola_chooseOption(MoveContext context, GondolaOption[] options);
    public abstract Card gondola_actionToPlay(MoveContext context);
    public abstract Card[] grotto_cardsToSetAside(MoveContext context);
    public abstract Card kingsCache_cardToPlay(MoveContext context);
    public abstract Card[] mapmaker_cardsToKeep(MoveContext context, Card[] topCards);
    public abstract boolean mapmaker_shouldPlay(MoveContext context);
    public abstract Card maroon_cardToTrash(MoveContext context);
    public abstract boolean miningRoad_shouldPlayTreasure(MoveContext context, Card treasure);
    public abstract Card pickaxe_cardToTrash(MoveContext context);
    public abstract Card pilgrim_cardToPutOnDeck(MoveContext context);
    public abstract QuartermasterOption quartermaster_chooseOption(MoveContext context, QuartermasterOption[] options);
    public abstract Card quartermaster_cardToGain(MoveContext context);
    public abstract Card quartermaster_cardToTake(MoveContext context, Card[] setAside);
    public abstract Card rope_cardToTrash(MoveContext context);
    public abstract Card[] secludedShrine_cardsToTrash(MoveContext context);
    public abstract Card shaman_cardToTrash(MoveContext context);
    public abstract Card shaman_cardToGainFromTrash(MoveContext context, Card[] candidates);
    public abstract Card silverMine_cardToGain(MoveContext context, int maxCost, int maxDebt, boolean potion);
    public abstract Card siren_actionToTrash(MoveContext context);
    public abstract boolean stowaway_shouldPlay(MoveContext context);
    public abstract Card tools_cardToGain(MoveContext context, Card[] inPlayCards);
    public abstract boolean trickster_shouldSetAside(MoveContext context, Card treasure);

    // Plunder Loot Cards
    public abstract AmphoraOption amphora_chooseOption(MoveContext context, AmphoraOption[] options);
    public abstract Card hammer_cardToGain(MoveContext context);
    public abstract boolean insignia_shouldTopdeck(MoveContext context, Card gainedCard);
    public abstract OrbOption orb_chooseOption(MoveContext context, OrbOption[] options);
    public abstract Card orb_cardToPlay(MoveContext context, Card[] discardCards);
    public abstract Card prizeGoat_cardToTrash(MoveContext context);
    public abstract Card puzzleBox_cardToSetAside(MoveContext context);
    public abstract Card[] sextant_cardsToDiscard(MoveContext context, Card[] topCards);
    public abstract Card spellScroll_cardToGain(MoveContext context, int maxCost, int maxDebt, boolean potion);
    public abstract boolean spellScroll_shouldPlay(MoveContext context, Card gained);
    public abstract Card staff_actionToPlay(MoveContext context);
    public abstract Card[] sword_attack_cardsToDiscard(MoveContext context, int numToDiscard);

    // Plunder Traits
    public abstract FatedOption fated_chooseOption(MoveContext context, Card fatedCard);
    public abstract boolean friendly_shouldDiscardToGain(MoveContext context, Card friendlyCard);
    public abstract Card inherited_startingCardToReplace(MoveContext context, Card inheritedCard);
    public abstract Card inspiring_cardToPlay(MoveContext context);
    public abstract Card[] patient_cardsToSetAside(MoveContext context, Card[] patientCards);
    public abstract Card pious_cardToTrash(MoveContext context);
    public abstract boolean shy_shouldDiscard(MoveContext context, Card shyCard);

    // Plunder Events
    public abstract Card[] avoid_cardsToDiscard(MoveContext context, Card[] cards);
    public abstract Card bury_cardToBottomdeck(MoveContext context, Card[] discardCards);
    public abstract Card[] foray_cardsToDiscard(MoveContext context);
    public abstract Card invasion_attackToPlay(MoveContext context);
    public abstract Card invasion_actionToGain(MoveContext context);
    public abstract Card[] maelstrom_cardsToTrash(MoveContext context);
    public abstract Card maelstrom_otherPlayerCardToTrash(MoveContext context);
    public abstract Card peril_actionToTrash(MoveContext context);
    public abstract Card prosper_treasureToGain(MoveContext context, Card[] remainingTreasures);
    public abstract ScroungeOption scrounge_chooseOption(MoveContext context, ScroungeOption[] options);
    public abstract Card scrounge_cardToTrash(MoveContext context);
    public abstract Card scrounge_cardToGain(MoveContext context);

    // Rising Sun Kingdom Cards
    public abstract Card alley_cardToDiscard(MoveContext context);
    public abstract Card change_cardToTrash(MoveContext context);
    public abstract Card change_cardToGain(MoveContext context, int minCoinCost);
    public abstract Card craftsman_cardToGain(MoveContext context);
    public abstract boolean goldMine_shouldGainGold(MoveContext context);
    public abstract KitsuneOption kitsune_chooseOption(MoveContext context, KitsuneOption[] options);
    public abstract Card mountainShrine_cardToTrash(MoveContext context);
    public abstract Card[] ninja_attack_cardsToDiscard(MoveContext context, int numToDiscard);
    public abstract Card riceBroker_cardToTrash(MoveContext context);
    public abstract Card[] riverShrine_cardsToTrash(MoveContext context);
    public abstract Card riverShrine_cardToGain(MoveContext context);
    public abstract Card[] rusticVillage_cardsToDiscard(MoveContext context);
    public abstract Card[] samurai_attack_cardsToDiscard(MoveContext context, int numToDiscard);
    public abstract boolean snakeWitch_shouldReturnForCurse(MoveContext context);
    public abstract Card tanuki_cardToTrash(MoveContext context);
    public abstract Card tanuki_cardToGain(MoveContext context, int maxCost, int maxDebt, boolean potion);

    // Rising Sun Prophecies
    public abstract Card growth_cardToGain(MoveContext context, int maxCost, int maxDebt, boolean potion);
    public abstract Card kindEmperor_actionToGain(MoveContext context);
    public abstract SicknessOption sickness_chooseOption(MoveContext context, SicknessOption[] options);
    public abstract Card[] sickness_cardsToDiscard(MoveContext context);

    // Rising Sun Events
    public abstract Card amass_actionToGain(MoveContext context);
    public abstract int asceticism_coinsToPay(MoveContext context, int maxPay);
    public abstract Card[] asceticism_cardsToTrash(MoveContext context, int count);
    public abstract Card continue_actionToGain(MoveContext context);
    public abstract Card credit_cardToGain(MoveContext context);
    public abstract Card gather_cardToGain(MoveContext context, int exactCost);
    public abstract Card kintsugi_cardToTrash(MoveContext context);
    public abstract Card kintsugi_cardToGain(MoveContext context, int maxCost, int maxDebt, boolean potion);
    public abstract Card practice_actionToPlay(MoveContext context);
    public abstract Card receiveTribute_actionToGain(MoveContext context, Card[] validActions);
    public abstract Card[] seaTrade_cardsToTrash(MoveContext context, int maxTrash);
}
