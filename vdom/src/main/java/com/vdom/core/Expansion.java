package com.vdom.core;

import java.util.ArrayList;
import java.util.List;

import com.vdom.api.Card;

public enum Expansion {
	Base,
	Base2E,
	BaseAll(true),
	Intrigue,
	Intrigue2E,
	IntrigueAll(true),
	Seaside,
	Seaside2E,
	SeasideAll(true),
	Alchemy,
	Prosperity,
	Prosperity2E,
	ProsperityAll(true),
	Cornucopia,
	Cornucopia2E,
	CornucopiaAll(true),
	Hinterlands,
	Hinterlands2E,
	HinterlandsAll(true),
	DarkAges,
	Guilds,
	Guilds2E,
	GuildsAll(true),
	Adventures,
	Empires,
	Nocturne,
	Renaissance,
	Menagerie,
	Allies,
	Plunder,
	RisingSun,
	Promo;
	
	private List<Card> kingdomCards = new ArrayList<Card>(0);
	private List<Card> eventCards = new ArrayList<Card>(0);
	private List<Card> projectCards = new ArrayList<Card>(0);
	private List<Card> landmarkCards = new ArrayList<Card>(0);
	private List<Card> wayCards = new ArrayList<Card>(0);
	private List<Card> allyCards = new ArrayList<Card>(0);
	private List<Card> traitCards = new ArrayList<Card>(0);
	private List<Card> prophecyCards = new ArrayList<Card>(0);
	private final boolean isAggregate;

	private Expansion() {
		isAggregate = false;
	}
	
	private Expansion(boolean isAggregate) {
		this.isAggregate = isAggregate;
	}
	
	public List<Card> getKingdomCards() {
		return kingdomCards;
	}
	
	public void setKingdomCards(List<Card> kingdomCards) {
		this.kingdomCards = kingdomCards;
	}

	public void setEventCards(List<Card> eventCards) {
		this.eventCards = eventCards;
	}

	public void setProjectCards(List<Card> projectCards) {
		this.projectCards = projectCards;
	}

	public void setLandmarkCards(List<Card> landmarkCards) {
		this.landmarkCards = landmarkCards;
	}
	
	public void setWayCards(List<Card> wayCards) {
		this.wayCards = wayCards;
	}

	public void setAllyCards(List<Card> allyCards) {
		this.allyCards = allyCards;
	}

	public void setTraitCards(List<Card> traitCards) {
		this.traitCards = traitCards;
	}

	public void setProphecyCards(List<Card> prophecyCards) {
		this.prophecyCards = prophecyCards;
	}

	public List<Card> getEventCards() {
		return eventCards;
	}
	
	public List<Card> getProjectCards() {
		return projectCards;
	}
	
	public List<Card> getLandmarkCards() {
		return landmarkCards;
	}
	
	public List<Card> getWayCards() {
		return wayCards;
	}

	public List<Card> getAllyCards() {
		return allyCards;
	}

	public List<Card> getTraitCards() {
		return traitCards;
	}

	public List<Card> getProphecyCards() {
		return prophecyCards;
	}
	
	public boolean isAggregate() {
		return isAggregate;
	}
}
