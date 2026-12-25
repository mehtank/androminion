package com.vdom.comms;

import java.io.Serializable;
import java.util.ArrayList;

import com.vdom.api.Card;

public class GameStatus implements Serializable {
    
	private static final long serialVersionUID = -1192478381540599643L;
	
	public enum JourneyTokenState {
		FACE_UP, FACE_DOWN
	}

    public class UpdateCardInfo implements Serializable {

        private static final long serialVersionUID = 2604750358881809284L;

        public UpdateCardInfo(int cardId, Card card, int cost, int debtCost, int count) {
            this.cardId = cardId;
            this.card = card;
            this.cost = cost;
            this.debtCost = debtCost;
            this.count = count;
        }
        public int cardId;
        public Card card;
        public int cost;
        public int debtCost;
        public int count;
    }
	
	public int whoseTurn;
    public String name;
    public String[] realNames;
    public boolean isFinal;
    public boolean isPossessed;
    public boolean isFleetRound;
    public int[] turnCounts;
    public int[] myHand;
    public int[] playedCards;
    public int[] myTavern;
    public int[] myExile;
    public int[] myPrince;
    public int[] myIsland;
    public int[] myVillage;
    public int myInheritance = -1;
    public int[] myArchive;
    public int[] myCrypt;
    public int[] trashPile;
    public int[] blackMarketPile;
    public int[] blackMarketPileShuffled;
    public int[] turnStatus;
    public int[] supplySizes;
    public int[] embargos;
    public int[] pileVpTokens;
    public int[] pileDebtTokens;
    public int[] pileTradeRouteTokens;
    public int[][][] tokens;
    public int[][] perPlayerTokens;
    public int[] costs;
    public int[] deckSizes;
    public boolean[] stashOnDeck;
    public int[] handSizes;
    public int[] stashesInHand;
    public int[] numCards;
    public int[] vp;
    public int[] pirates;
    public int[] victoryTokens;
    public int[] debtTokens;
    public int[] guildsCoinTokens;
    public int[] villagers;
    public int[] favors;
    public JourneyTokenState[] journeyTokens;
    public boolean[] minusOneCoinTokenOn;
    public boolean[] minusOneCardTokenOn;
    public boolean hauntedWoodsAttacks;
    public boolean enchantressAttacks;
    public int swampHagAttacks;
    public boolean gatekeeperAttacks;
    public boolean[] hasDeluded;
    public boolean[] hasEnvious;
    public boolean[] hasLostInTheWoods;
    public boolean[] hasMiserable;
    public boolean[] hasTwiceMiserable;
    public boolean[] hasFlag;
    public boolean[] hasHorn;
    public boolean[] hasKey;
    public boolean[] hasLantern;
    public boolean[] hasTreasureChest;
    public boolean deluded;
    public boolean envious;
    public int cardCostModifier;
    public int potions;
    public int sunTokens = -1;

    public ArrayList<UpdateCardInfo> cardUpdates = new ArrayList<UpdateCardInfo>();

    public GameStatus setFinal(boolean b) {isFinal = b; return this;}
    public GameStatus setPossessed(boolean b) {isPossessed = b; return this;}
    public GameStatus setTurnCounts(int[] is) {turnCounts = is; return this;};
    public GameStatus setIsFleetRound(boolean b) {isFleetRound = b; return this;}
    public GameStatus setRealNames(String[] is) {realNames = is; return this;};
    public GameStatus setCurPlayer(int i) {whoseTurn = i; return this;}
    public GameStatus setCurName(String s) {name = s; return this;}
    public GameStatus setHand(int[] is) {myHand = is; return this;};
    public GameStatus setPlayedCards(int[] is) {playedCards = is; return this;};
    public GameStatus setTavern(int[] is) {myTavern = is; return this;};
    public GameStatus setExile(int[] is) {myExile = is; return this;};
    public GameStatus setPrince(int[] is) {myPrince = is; return this;};
    public GameStatus setIsland(int[] is) {myIsland = is; return this;};
    public GameStatus setVillage(int[] is) {myVillage = is; return this;};
    public GameStatus setInheritance(int is) {myInheritance = is; return this;};
    public GameStatus setArchive(int[] is) {myArchive = is; return this;};
    public GameStatus setCrypt(int[] is) {myCrypt = is; return this;};
    public GameStatus setTurnStatus(int[] is) {turnStatus = is; return this;};
    public GameStatus setSupplySizes(int[] is) {supplySizes = is; return this;};
    public GameStatus setEmbargos(int[] is) {embargos = is; return this;};
    public GameStatus setPileVpTokens(int[] is) {pileVpTokens = is; return this;};
    public GameStatus setPileDebtTokens(int[] is) {pileDebtTokens = is; return this;};
    public GameStatus setPileTradeRouteTokens(int[] is) {pileTradeRouteTokens = is; return this;};
    public GameStatus setTokens(int[][][] is) {tokens = is; return this;};
    public GameStatus setPerPlayerTokens(int[][] is) {perPlayerTokens = is; return this;};
    public GameStatus setCosts(int[] is) {costs = is; return this;};
    public GameStatus setDeckSizes(int[] is) {deckSizes = is; return this;};
    public GameStatus setStashOnDeck(boolean[] is) {stashOnDeck = is; return this;};
    public GameStatus setHandSizes(int[] is) {handSizes = is; return this;};
    public GameStatus setStashesInHand(int[] is) {stashesInHand = is; return this;};
    public GameStatus setNumCards(int[] is) {numCards = is; return this;}
    public GameStatus setVp(int[] is) {vp = is; return this;}
    public GameStatus setPirates(int[] is) {pirates = is; return this;}
    public GameStatus setVictoryTokens(int[] is) {victoryTokens = is; return this;}
    public GameStatus setDebtTokens(int[] is) {debtTokens = is; return this;}
    public GameStatus setGuildsCoinTokens(int[] is) {guildsCoinTokens = is; return this;}
    public GameStatus setVillagers(int[] is) {villagers = is; return this;}
    public GameStatus setFavors(int[] is) {favors = is; return this;}
    public GameStatus setJourneyToken(JourneyTokenState[] is) {journeyTokens = is; return this;}
    public GameStatus setMinusOneCoinToken(boolean[] is) {minusOneCoinTokenOn = is; return this;}
    public GameStatus setMinusOneCardToken(boolean[] is) {minusOneCardTokenOn = is; return this;}
    public GameStatus setHauntedWoodsAttacks(boolean i) {hauntedWoodsAttacks = i; return this;}
    public GameStatus setEnchantressAttacks(boolean i) {enchantressAttacks = i; return this;}
    public GameStatus setSwampHagAttacks(int i) {swampHagAttacks = i; return this;}
    public GameStatus setGatekeeperAttacks(boolean i) {gatekeeperAttacks = i; return this;}
    public GameStatus setHasDeluded(boolean[] is) {hasDeluded = is; return this;}
    public GameStatus setHasEnvious(boolean[] is) {hasEnvious = is; return this;}
    public GameStatus setHasLostInTheWoods(boolean[] is) {hasLostInTheWoods = is; return this;}
    public GameStatus setHasMiserable(boolean[] is) {hasMiserable = is; return this;}
    public GameStatus setHasTwiceMiserable(boolean[] is) {hasTwiceMiserable = is; return this;}
    public GameStatus setDeluded(boolean i) {deluded = i; return this;}
    public GameStatus setEnvious(boolean i) {envious = i; return this;}
    public GameStatus setHasFlag(boolean[] is) {hasFlag = is; return this;}
    public GameStatus setHasHorn(boolean[] is) {hasHorn = is; return this;}
    public GameStatus setHasKey(boolean[] is) {hasKey = is; return this;}
    public GameStatus setHasLantern(boolean[] is) {hasLantern = is; return this;}
    public GameStatus setHasTreasureChest(boolean[] is) {hasTreasureChest = is; return this;}
    public GameStatus setCardCostModifier(int i) {cardCostModifier = i; return this;}
    public GameStatus setPotions(int i) {potions = i; return this;}
    public GameStatus setSunTokens(int i) {sunTokens = i; return this;}
    public GameStatus setTrash(int[] is) {trashPile = is; return this;}
    public GameStatus setBlackMarket(int[] is) {blackMarketPile = is; return this;}

    public GameStatus addUpdatedCard(int cardId, Card card, int cost, int debtCost, int count) {
        cardUpdates.add(new UpdateCardInfo(cardId, card, cost, debtCost, count));
        return this;
    }
    public String toString() {
        String str = name + "(" + whoseTurn + ")";
        return str;
    }
}
