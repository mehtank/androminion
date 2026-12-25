package com.mehtank.androminion.fragments;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

import android.content.SharedPreferences;
import android.content.res.Resources;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemSelectedListener;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.CompoundButton.OnCheckedChangeListener;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.ToggleButton;

import androidx.fragment.app.Fragment;
import androidx.preference.PreferenceManager;

import com.mehtank.androminion.R;
import com.mehtank.androminion.ui.Strings;
import com.vdom.api.GameType;
import com.vdom.core.CardSet;
import com.vdom.core.Cards;
import com.vdom.core.Expansion;
import com.vdom.core.CardSet.ExpansionAllocation;
import com.vdom.core.Player;

public class StartGameFragment extends Fragment implements OnClickListener, OnItemSelectedListener {
	private static final String TAG = "StartGameFragment";

	private static final String PLAT_COLONY_PREF = "platinumColonyChance";
	private static final String SHELTERS_PREF = "sheltersChance";
	private static final String RANDOM_ALL_CARDS_PREF = "randomAllCards";
	private static final String RANDOM_DEFAULT_NON_KINGDOM_CARDS_PREF = "randomDefaultNonKingdomCards";
	private static final String RANDOM_COMBINE_SIDEWAYS_CARDS_PREF = "randomCombineSidewaysCards";
	private static final int MAX_NUM_MAX_SIDEWAYS_CARDS = 5;
	private static final String RANDOM_NUM_SIDEWAYS_CARDS_PREF = "randomNumSidewaysCards";
	private static final String RANDOM_NUM_EVENTS_PREF = "randomNumberEvents";
	private static final String RANDOM_NUM_PROJECTS_PREF = "randomNumberProjects";
	private static final String RANDOM_NUM_LANDMARKS_PREF = "randomNumberLandmarks";
	private static final String RANDOM_NUM_WAYS_PREF = "randomNumberWays";
	private static final String RANDOM_USE_SET_PREFIX = "randomUse";
	private static final String RANDOM_LIMIT_EXPANSIONS_PREF = "randomLimitExpansions";
	private static final String RANDOM_EXPANSION_ALLOCATION_PREF = "randomExpansionAllocation";
	private static final String RANDOM_SIDEWAYS_CARDS_WITH_EXPANSION_PREF = "randomSidewaysCardsWithExpansion";
	private static final String RANDOM_PLAYERS = "randomPlayers";
	private static final String PROBABILITY_PLAYERS_PREFIX = "probabilityPlayers";
	private static final int DEFAULT_MAX_RANDOM_SIDEWAYS = 2;
	private static final int DEFAULT_MAX_RANDOM_EVENTS = 1;
	private static final int DEFAULT_MAX_RANDOM_PROJECTS = 1;
	private static final int DEFAULT_MAX_RANDOM_LANDMARKS = 1;
	private static final int DEFAULT_MAX_RANDOM_WAYS = 1;
	private static final int MAX_PLAYERS_PROBABILITY_SEEKBAR = 10;

	// Views
	View mView;

	Spinner mCardsetSpinner;
	Spinner mPresetSpinner;
	LinearLayout mRandomOptionsLayout;
	CheckBox mRandomAllCheckbox;
	CheckBox mNonKingdomDefaultCheckbox;
	LinearLayout mNonKingdomCardOptionsLayout;
	CheckBox mCombineMaxSidewaysCardsCheckbox;
	TextView mGameCards;
	LinearLayout mPlatColonyLayout;
	Spinner mPlatColonySpinner;
	LinearLayout mSheltersLayout;
	Spinner mSheltersSpinner;
	LinearLayout mSidewaysCardsAmountLayout;
	LinearLayout mSidewaysCardsAmountsLayout;
	Spinner mRandomSidewaysCardsSpinner;
	Spinner mRandomEventsSpinner;
	Spinner mRandomProjectsSpinner;
	Spinner mRandomLandmarksSpinner;
	Spinner mRandomWaysSpinner;
	CheckBox mKeepSidewaysCardsWithExpansionCheckbox;
	LinearLayout mSelectExpansionLayout;
	ToggleButton mRandomBase;
	ToggleButton mRandomIntrigue;
	ToggleButton mRandomSeaside;
	ToggleButton mRandomAlchemy;
	ToggleButton mRandomProsperity;
	ToggleButton mRandomCornucopia;
	ToggleButton mRandomHinterlands;
	ToggleButton mRandomDarkAges;
	ToggleButton mRandomGuilds;
	ToggleButton mRandomAdventures;
	ToggleButton mRandomEmpires;
	ToggleButton mRandomNocturne;
	ToggleButton mRandomRenaissance;
	ToggleButton mRandomMenagerie;
	ToggleButton mRandomAllies;
	ToggleButton mRandomPlunder;
	ToggleButton mRandomRisingSun;
	Map<Expansion, ToggleButton> completeSets;
	ToggleButton mRandomPromo;
	Spinner mRandomLimitExpansionsSpinner;
	Spinner mRandomExpansionsAllocationSpinner;
	CheckBox mRandomPlayersCheckbox;
	LinearLayout mRandomPlayersLayout;
	SeekBar mProbability_2_players;
	SeekBar mProbability_3_4_players;
	SeekBar mProbability_5_6_players;
	List<LinearLayout> mPlayersLayout;
	Spinner mPlayer2;
	Spinner mPlayer3;
	Spinner mPlayer4;
	Spinner mPlayer5;
	Spinner mPlayer6;

	private static final String CUSTOM_SELECTED_CARDS_PREF = "customSelectedCards";

	Button mStartGame;
	TextView mMultiplayerHostInfo;
	LinearLayout mCustomCardsLayout;
	TextView mCustomCardsSummary;
	Button mChooseCustomCardsButton;
	Button mClearCustomCardsButton;
	CheckBox mFillRemainingRandomCheckbox;

	// Options & Co
	SharedPreferences mPrefs;
	boolean mMultiplayer = true;
	String[] mLastCards;
	String[] mDruidBoons;
	String[] mCardsPassOnStartup;
	java.util.LinkedHashSet<String> mCustomSelectedCards = new java.util.LinkedHashSet<String>();

	// TODO: find a better solution for these
	static final String HUMANPLAYER = "Human Player";
	static final String[] PLAYERTYPES = { HUMANPLAYER, "Grandmaster (AI)", "Drew (AI)", "Earl (AI)", "Mary (AI)", "Chuck (AI)", "Sarah (AI)", "Patrick (AI)", Player.RANDOM_AI, };

	enum TypeOptions {
		RANDOM, PRESET, LAST, CUSTOM, SPECIFIED
	};

	TypeOptions mGameType;

	private static class GameTypeItem {
		private final GameType gameType;
		private final String displayString;

		public GameTypeItem(GameType gameType, String displayString) {
			this.gameType = gameType;
			this.displayString = displayString;
		}

		public GameType getGameType() {
			return gameType;
		}

		public String getDisplayString() {
			return displayString;
		}

		@Override
		public boolean equals(Object o) {
			if (!(o instanceof GameTypeItem))
				return false;
			return gameType.equals(((GameTypeItem) o).getGameType());
		}

		@Override
		public String toString() {
			return displayString;
		}
	}

	@Override
	public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
		com.mehtank.androminion.ui.Strings.initContext(getActivity());

		mView = inflater.inflate(R.layout.fragment_startgame, null);

		mCardsetSpinner = (Spinner) mView.findViewById(R.id.spinnerCardset);
		mCardsetSpinner.setOnItemSelectedListener(this);
		mPresetSpinner = (Spinner) mView.findViewById(R.id.spinnerPreset);

		mRandomOptionsLayout = (LinearLayout) mView.findViewById(R.id.linearLayoutRandomOptions);

		mNonKingdomDefaultCheckbox = (CheckBox) mView.findViewById(R.id.checkboxNonKingdomDefault);
		mNonKingdomCardOptionsLayout = (LinearLayout) mView.findViewById(R.id.linearLayoutNonKingdomCardOptions);
		mPlatColonyLayout = (LinearLayout) mView.findViewById(R.id.linearLayoutPlatinumColony);
		mPlatColonySpinner = (Spinner) mView.findViewById(R.id.spinnerPlatinumColony);
		mSheltersLayout = (LinearLayout) mView.findViewById(R.id.linearLayoutShelters);
		mSheltersSpinner = (Spinner) mView.findViewById(R.id.spinnerShelters);
		mCombineMaxSidewaysCardsCheckbox = (CheckBox) mView.findViewById(R.id.checkboxCombineMaxSidewaysCards);
		mSidewaysCardsAmountLayout = (LinearLayout) mView.findViewById(R.id.linearLayoutSidewaysCardsAmount);
		mSidewaysCardsAmountsLayout = (LinearLayout) mView.findViewById(R.id.linearLayoutSidewaysCardsAmounts);
		mRandomSidewaysCardsSpinner = (Spinner) mView.findViewById(R.id.spinnerRandomSidewaysCards);
		mRandomEventsSpinner = (Spinner) mView.findViewById(R.id.spinnerRandomEvents);
		mRandomProjectsSpinner = (Spinner) mView.findViewById(R.id.spinnerRandomProjects);
		mRandomLandmarksSpinner = (Spinner) mView.findViewById(R.id.spinnerRandomLandmarks);
		mRandomWaysSpinner = (Spinner) mView.findViewById(R.id.spinnerRandomWays);
		mKeepSidewaysCardsWithExpansionCheckbox = (CheckBox) mView.findViewById(R.id.checkboxKeepSidewaysCardsWithExpansion);

		mRandomAllCheckbox = (CheckBox) mView.findViewById(R.id.checkboxRandomAll);
		mSelectExpansionLayout = (LinearLayout) mView.findViewById(R.id.linearLayoutSelectExpansion);
		
		mRandomLimitExpansionsSpinner = (Spinner) mView.findViewById(R.id.spinnerRandomLimitExpansions);
		mRandomExpansionsAllocationSpinner = (Spinner) mView.findViewById(R.id.spinnerRandomExpansionsAllocation);
		
		mGameCards = (TextView) mView.findViewById(R.id.gameCards);
		mCustomCardsLayout = (LinearLayout) mView.findViewById(R.id.linearLayoutCustomCards);
		mCustomCardsSummary = (TextView) mView.findViewById(R.id.txtCustomCardsSummary);
		mChooseCustomCardsButton = (Button) mView.findViewById(R.id.butChooseCustomCards);
		mClearCustomCardsButton = (Button) mView.findViewById(R.id.butClearCustomCards);
		mFillRemainingRandomCheckbox = (CheckBox) mView.findViewById(R.id.checkboxFillRemainingRandom);

		mRandomPlayersCheckbox = (CheckBox) mView.findViewById(R.id.checkboxRandomPlayers);
		mRandomPlayersLayout = (LinearLayout) mView.findViewById(R.id.linearLayoutRandomPlayers);
		mProbability_2_players = (SeekBar) mView.findViewById(R.id.seekBar_2_Players);
		mProbability_3_4_players = (SeekBar) mView.findViewById(R.id.seekBar_3_4_Players);
		mProbability_5_6_players = (SeekBar) mView.findViewById(R.id.seekBar_5_6_Players);
		mPlayersLayout = new ArrayList<LinearLayout>();
		mPlayersLayout.add((LinearLayout) mView.findViewById(R.id.linearLayoutPlayer1));
		mPlayersLayout.add((LinearLayout) mView.findViewById(R.id.linearLayoutPlayer2));
		mPlayersLayout.add((LinearLayout) mView.findViewById(R.id.linearLayoutPlayer3));
		mPlayersLayout.add((LinearLayout) mView.findViewById(R.id.linearLayoutPlayer4));
		mPlayersLayout.add((LinearLayout) mView.findViewById(R.id.linearLayoutPlayer5));
		mPlayersLayout.add((LinearLayout) mView.findViewById(R.id.linearLayoutPlayer6));

		// Init prefs
		mPrefs = PreferenceManager.getDefaultSharedPreferences(getActivity());
		loadCustomSelectedCards();
		mChooseCustomCardsButton.setOnClickListener(v -> showCustomCardPickerDialog());
		mClearCustomCardsButton.setOnClickListener(v -> {
			mCustomSelectedCards.clear();
			saveCustomSelectedCards();
			updateCustomCardsSummary();
		});
		updateCustomCardsSummary();

		completeSets = new HashMap<Expansion, ToggleButton>();
		completeSets.put(getBaseEdition(), mRandomBase = (ToggleButton) mView.findViewById(R.id.toggleButtonBaseSet));
		completeSets.put(getIntrigueEdition(), mRandomIntrigue = (ToggleButton) mView.findViewById(R.id.toggleButtonIntrigue));
		completeSets.put(getSeasideEdition(), mRandomSeaside = (ToggleButton) mView.findViewById(R.id.toggleButtonSeaside));
		completeSets.put(Expansion.Alchemy, mRandomAlchemy = (ToggleButton) mView.findViewById(R.id.toggleButtonAlchemy));
		completeSets.put(getProsperityEdition(), mRandomProsperity = (ToggleButton) mView.findViewById(R.id.toggleButtonProsperity));
		completeSets.put(getCornucopiaEdition(), mRandomCornucopia = (ToggleButton) mView.findViewById(R.id.toggleButtonCornucopia));
		completeSets.put(getHinterlandsEdition(), mRandomHinterlands = (ToggleButton) mView.findViewById(R.id.toggleButtonHinterlands));
		completeSets.put(Expansion.DarkAges, mRandomDarkAges = (ToggleButton) mView.findViewById(R.id.toggleButtonDarkAges));
		completeSets.put(getGuildsEdition(), mRandomGuilds = (ToggleButton) mView.findViewById(R.id.toggleButtonGuilds));
		completeSets.put(Expansion.Adventures, mRandomAdventures = (ToggleButton) mView.findViewById(R.id.toggleButtonAdventures));
		completeSets.put(Expansion.Empires, mRandomEmpires = (ToggleButton) mView.findViewById(R.id.toggleButtonEmpires));
		completeSets.put(Expansion.Nocturne, mRandomNocturne = (ToggleButton) mView.findViewById(R.id.toggleButtonNocturne));
		completeSets.put(Expansion.Renaissance, mRandomRenaissance = (ToggleButton) mView.findViewById(R.id.toggleButtonRenaissance));
		completeSets.put(Expansion.Menagerie, mRandomMenagerie = (ToggleButton) mView.findViewById(R.id.toggleButtonMenagerie));
		completeSets.put(Expansion.Allies, mRandomAllies = (ToggleButton) mView.findViewById(R.id.toggleButtonAllies));
		completeSets.put(Expansion.Plunder, mRandomPlunder = (ToggleButton) mView.findViewById(R.id.toggleButtonPlunder));
		completeSets.put(Expansion.RisingSun, mRandomRisingSun = (ToggleButton) mView.findViewById(R.id.toggleButtonRisingSun));
		mRandomPromo = (ToggleButton) mView.findViewById(R.id.toggleButtonPromo);

		mPlayer2 = (Spinner) mView.findViewById(R.id.spPlayer2);
		mPlayer3 = (Spinner) mView.findViewById(R.id.spPlayer3);
		mPlayer4 = (Spinner) mView.findViewById(R.id.spPlayer4);
		mPlayer5 = (Spinner) mView.findViewById(R.id.spPlayer5);
		mPlayer6 = (Spinner) mView.findViewById(R.id.spPlayer6);

		// TODO: Set listeners for top spinner

		mStartGame = (Button) mView.findViewById(R.id.butStart);
		mStartGame.setOnClickListener(this);

		getLastCards();
		getLastDruidBoons();

		// Fill cardset spinner with values
		ArrayList<String> cardspinnerlist = new ArrayList<String>();
		cardspinnerlist.add(getResources().getString(R.string.game_type_random));
		cardspinnerlist.add(getResources().getString(R.string.game_type_preset));
		cardspinnerlist.add(getResources().getString(R.string.game_type_custom));
		if (mLastCards != null) {
			cardspinnerlist.add(getResources().getString(R.string.game_type_last));
		}
		if (getArguments() != null && getArguments().containsKey("cards")) {
			cardspinnerlist.add(getResources().getString(R.string.game_type_specified));
			mCardsPassOnStartup = getArguments().getStringArray("cards");
			mGameType = TypeOptions.SPECIFIED;
		} else {
			try {
				mGameType = TypeOptions.valueOf(mPrefs.getString("gameType", TypeOptions.PRESET.name()));
			} catch (IllegalArgumentException ex) {
				mGameType = TypeOptions.PRESET;
			}
		}

		ArrayAdapter<String> cardsetAdapter = createArrayAdapter(cardspinnerlist);
		mCardsetSpinner.setAdapter(cardsetAdapter);

		// Change preselected Radio button / spinner value
		switch (mGameType) {
		case RANDOM:
			mCardsetSpinner.setSelection(cardspinnerlist.indexOf(getResources().getString(R.string.game_type_random)));
			break;
		case PRESET:
			mCardsetSpinner.setSelection(cardspinnerlist.indexOf(getResources().getString(R.string.game_type_preset)));
			break;
		case CUSTOM:
			mCardsetSpinner.setSelection(cardspinnerlist.indexOf(getResources().getString(R.string.game_type_custom)));
			break;
		case LAST:
			mCardsetSpinner.setSelection(cardspinnerlist.indexOf(getResources().getString(R.string.game_type_last)));
			break;
		case SPECIFIED:
			mCardsetSpinner.setSelection(cardspinnerlist.indexOf(getResources().getString(R.string.game_type_specified)));
			break;
		}

		// Fill card set spinners
		ArrayList<GameTypeItem> presets = new ArrayList<GameTypeItem>();
		ArrayList<GameTypeItem> randoms = new ArrayList<GameTypeItem>();
		ArrayList<Expansion> blackListedExpansions = new ArrayList<Expansion>();
		switch (getBaseEdition()) {
		case Base:
			blackListedExpansions.add(Expansion.Base2E);
			break;
		case Base2E:
			blackListedExpansions.add(Expansion.Base);
			break;
		default:
			break;
		}
		switch (getIntrigueEdition()) {
		case Intrigue:
			blackListedExpansions.add(Expansion.Intrigue2E);
			break;
		case Intrigue2E:
			blackListedExpansions.add(Expansion.Intrigue);
			break;
		default:
			break;
		}
		switch (getSeasideEdition()) {
		case Seaside:
			blackListedExpansions.add(Expansion.Seaside2E);
			break;
		case Seaside2E:
			blackListedExpansions.add(Expansion.Seaside);
			break;
		default:
			break;
		}
		switch (getProsperityEdition()) {
		case Prosperity:
			blackListedExpansions.add(Expansion.Prosperity2E);
			break;
		case Prosperity2E:
			blackListedExpansions.add(Expansion.Prosperity);
			break;
		default:
			break;
		}
		switch (getCornucopiaEdition()) {
		case Cornucopia:
			blackListedExpansions.add(Expansion.Cornucopia2E);
			break;
		case Cornucopia2E:
			blackListedExpansions.add(Expansion.Cornucopia);
			break;
		default:
			break;
		}
		switch (getHinterlandsEdition()) {
		case Hinterlands:
			blackListedExpansions.add(Expansion.Hinterlands2E);
			break;
		case Hinterlands2E:
			blackListedExpansions.add(Expansion.Hinterlands);
			break;
		default:
			break;
		}
		switch (getGuildsEdition()) {
		case Guilds:
			blackListedExpansions.add(Expansion.Guilds2E);
			break;
		case Guilds2E:
			blackListedExpansions.add(Expansion.Guilds);
			break;
		default:
			break;
		}

		GameTypeLoop: for (GameType type : GameType.values()) {
			if (type == GameType.Specified) {
				continue;
			}
			String typeName = com.mehtank.androminion.ui.Strings.getGameTypeName(type);
			if (type.name().startsWith("Random")) {
				randoms.add(new GameTypeItem(type, typeName));
			} else {
				for (Expansion expansion : type.getExpansions()) {
					if (blackListedExpansions.contains(expansion))
						continue GameTypeLoop;
				}
				String suffix = "";
				if (type.getExpansions().size() > 0) {
					suffix = " (";
					String separator = "";
					for (Expansion expansion : type.getExpansions()) {
						suffix += separator;
						suffix += com.mehtank.androminion.ui.Strings.getExpansionName(expansion);
						separator = ", ";
					}
					suffix += ")";
				}
				presets.add(new GameTypeItem(type, typeName + suffix));
			}
		}

		ArrayAdapter<GameTypeItem> gameTypeAdapter = createArrayAdapter(presets);
		mPresetSpinner.setOnItemSelectedListener(new OnItemSelectedListener() {

			@Override
			public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
				GameType g = ((GameTypeItem) mPresetSpinner.getSelectedItem()).gameType;
				CardSet cardSet = CardSet.getCardSetMap().get(g);
				mGameCards.setText(Strings.format(R.string.card_set_cards, Strings.getCardSetDescription(cardSet)));
			}

			@Override
			public void onNothingSelected(AdapterView<?> parent) {
			}

		});
		mPresetSpinner.setAdapter(gameTypeAdapter);
		String defaultGameType = getBaseEdition().equals(Expansion.Base) ? "FirstGame" : "FirstGame2";
		GameType gameType;
		try {
			gameType = GameType.valueOf(mPrefs.getString("presetPref", defaultGameType));
		} catch (IllegalArgumentException e) {
			gameType = GameType.valueOf(defaultGameType);
		}

		int idx = gameTypeAdapter.getPosition(new GameTypeItem(gameType, ""));
		if (idx == -1)
			idx = 0;
		mPresetSpinner.setSelection(idx);

		// Fill platinum/colony & shelters spinners
		int platColonyChance = mPrefs.getInt(PLAT_COLONY_PREF, -1);
		ArrayList<String> platColonySpinnerList = new ArrayList<String>();
		platColonySpinnerList.add(getResources().getString(R.string.include_cards_random));
		platColonySpinnerList.add(getResources().getString(R.string.include_cards_yes));
		platColonySpinnerList.add(getResources().getString(R.string.include_cards_no));
		platColonySpinnerList.add(String.format(getResources().getString(R.string.include_cards_percent), 25));
		platColonySpinnerList.add(String.format(getResources().getString(R.string.include_cards_percent), 50));
		platColonySpinnerList.add(String.format(getResources().getString(R.string.include_cards_percent), 75));
		ArrayAdapter<String> platColonyAdapter = createArrayAdapter(platColonySpinnerList);
		mPlatColonySpinner.setAdapter(platColonyAdapter);
		mPlatColonySpinner.setSelection(chanceToPos(platColonyChance));

		int sheltersChance = mPrefs.getInt(SHELTERS_PREF, -1);
		ArrayList<String> sheltersSpinnerList = new ArrayList<String>();
		sheltersSpinnerList.add(getResources().getString(R.string.include_cards_random));
		sheltersSpinnerList.add(getResources().getString(R.string.include_cards_yes));
		sheltersSpinnerList.add(getResources().getString(R.string.include_cards_no));
		sheltersSpinnerList.add(String.format(getResources().getString(R.string.include_cards_percent), 25));
		sheltersSpinnerList.add(String.format(getResources().getString(R.string.include_cards_percent), 50));
		sheltersSpinnerList.add(String.format(getResources().getString(R.string.include_cards_percent), 75));
		ArrayAdapter<String> sheltersAdapter = createArrayAdapter(sheltersSpinnerList);
		mSheltersSpinner.setAdapter(sheltersAdapter);
		mSheltersSpinner.setSelection(chanceToPos(sheltersChance));

		// Fill random game options
		mRandomAllCheckbox.setChecked(mPrefs.getBoolean(RANDOM_ALL_CARDS_PREF, true));
		mNonKingdomDefaultCheckbox.setChecked(mPrefs.getBoolean(RANDOM_DEFAULT_NON_KINGDOM_CARDS_PREF, true));
		mCombineMaxSidewaysCardsCheckbox.setChecked(mPrefs.getBoolean(RANDOM_COMBINE_SIDEWAYS_CARDS_PREF, true));
		
		int numEvents = mPrefs.getInt(RANDOM_NUM_EVENTS_PREF, -DEFAULT_MAX_RANDOM_EVENTS);
		int totalEvents = Cards.eventsCards.size();
		numEvents = Math.min(totalEvents, numEvents);
		numEvents = Math.max(numEvents, -MAX_NUM_MAX_SIDEWAYS_CARDS);
		ArrayList<String> eventsSpinnerList = new ArrayList<String>();
		for (int i = MAX_NUM_MAX_SIDEWAYS_CARDS; i > 0; --i) {
			eventsSpinnerList.add(String.format(getResources().getString(R.string.random_sideways_max_x), i));
		}
		eventsSpinnerList.add(getResources().getString(R.string.random_events_none));
		for (int i = 0; i < totalEvents; ++i) {
			eventsSpinnerList.add((i + 1) + "");
		}
		ArrayAdapter<String> numEventsAdapter = createArrayAdapter(eventsSpinnerList);
		mRandomEventsSpinner.setAdapter(numEventsAdapter);
		mRandomEventsSpinner.setSelection(numSidewaysToPos(numEvents));
		
		int numProjects = mPrefs.getInt(RANDOM_NUM_PROJECTS_PREF, -DEFAULT_MAX_RANDOM_PROJECTS);
		int totalProjects = Cards.projectCards.size();
		numProjects = Math.min(totalProjects, numProjects);
		numProjects = Math.max(numProjects, -MAX_NUM_MAX_SIDEWAYS_CARDS);
		ArrayList<String> projectsSpinnerList = new ArrayList<String>();
		for (int i = MAX_NUM_MAX_SIDEWAYS_CARDS; i > 0; --i) {
			projectsSpinnerList.add(String.format(getResources().getString(R.string.random_sideways_max_x), i));
		}
		projectsSpinnerList.add(getResources().getString(R.string.random_projects_none));
		for (int i = 0; i < totalProjects; ++i) {
			projectsSpinnerList.add((i + 1) + "");
		}
		ArrayAdapter<String> numProjectsAdapter = createArrayAdapter(projectsSpinnerList);
		mRandomProjectsSpinner.setAdapter(numProjectsAdapter);
		mRandomProjectsSpinner.setSelection(numSidewaysToPos(numProjects));

		int numLandmarks = mPrefs.getInt(RANDOM_NUM_LANDMARKS_PREF, -DEFAULT_MAX_RANDOM_LANDMARKS);
		int totalLandmarks = Cards.landmarkCards.size();
		numLandmarks = Math.min(totalLandmarks, numLandmarks);
		numLandmarks = Math.max(numLandmarks, -MAX_NUM_MAX_SIDEWAYS_CARDS);
		ArrayList<String> landmarksSpinnerList = new ArrayList<String>();
		for (int i = MAX_NUM_MAX_SIDEWAYS_CARDS; i > 0; --i) {
			landmarksSpinnerList.add(String.format(getResources().getString(R.string.random_sideways_max_x), i));
		}
		landmarksSpinnerList.add(getResources().getString(R.string.random_landmarks_none));
		for (int i = 0; i < totalLandmarks; ++i) {
			landmarksSpinnerList.add((i + 1) + "");
		}
		ArrayAdapter<String> numLandmarksAdapter = createArrayAdapter(landmarksSpinnerList);
		mRandomLandmarksSpinner.setAdapter(numLandmarksAdapter);
		mRandomLandmarksSpinner.setSelection(numSidewaysToPos(numLandmarks));
		
		int numWays = mPrefs.getInt(RANDOM_NUM_WAYS_PREF, -DEFAULT_MAX_RANDOM_WAYS);
		int totalWays = Cards.wayCards.size();
		numWays = Math.min(totalWays, numWays);
		numWays = Math.max(numWays, -MAX_NUM_MAX_SIDEWAYS_CARDS);
		ArrayList<String> waysSpinnerList = new ArrayList<String>();
		for (int i = MAX_NUM_MAX_SIDEWAYS_CARDS; i > 0; --i) {
			waysSpinnerList.add(String.format(getResources().getString(R.string.random_sideways_max_x), i));
		}
		waysSpinnerList.add(getResources().getString(R.string.random_ways_none));
		for (int i = 0; i < totalWays; ++i) {
			waysSpinnerList.add((i + 1) + "");
		}
		ArrayAdapter<String> numWaysAdapter = createArrayAdapter(waysSpinnerList);
		mRandomWaysSpinner.setAdapter(numWaysAdapter);
		mRandomWaysSpinner.setSelection(numSidewaysToPos(numWays));

		int numSideways = mPrefs.getInt(RANDOM_NUM_SIDEWAYS_CARDS_PREF, -DEFAULT_MAX_RANDOM_SIDEWAYS);
		int totalSideways = totalEvents + totalProjects + totalLandmarks + totalWays;
		numSideways = Math.min(totalSideways, numSideways);
		numSideways = Math.max(numSideways, -MAX_NUM_MAX_SIDEWAYS_CARDS);
		ArrayList<String> sidewaysSpinnerList = new ArrayList<String>();
		for (int i = MAX_NUM_MAX_SIDEWAYS_CARDS; i > 0; --i) {
			sidewaysSpinnerList.add(String.format(getResources().getString(R.string.random_sideways_max_x), i));
		}
		sidewaysSpinnerList.add(getResources().getString(R.string.random_sideways_none));
		for (int i = 0; i < totalSideways; ++i) {
			sidewaysSpinnerList.add((i + 1) + "");
		}
		ArrayAdapter<String> numSidewaysAdapter = createArrayAdapter(sidewaysSpinnerList);
		mRandomSidewaysCardsSpinner.setAdapter(numSidewaysAdapter);
		mRandomSidewaysCardsSpinner.setSelection(numSidewaysToPos(numSideways));
		
		mKeepSidewaysCardsWithExpansionCheckbox.setChecked(mPrefs.getBoolean(RANDOM_SIDEWAYS_CARDS_WITH_EXPANSION_PREF, false));
		
		for (Expansion set : completeSets.keySet()) {
			completeSets.get(set).setChecked(mPrefs.getBoolean(RANDOM_USE_SET_PREFIX + set, set == Expansion.Base));
		}
		mRandomPromo.setChecked(mPrefs.getBoolean(RANDOM_USE_SET_PREFIX + Expansion.Promo, false));

		// ensure we always have enough cards selected to make a valid Kingdom
		int numChecked = getNumChecked();
		if (numChecked == 0) {
			mRandomBase.setChecked(true);
			mRandomBase.setEnabled(false);
		} else if (numChecked == 1) {
			disableFirstSelected();
		}
		
		// Expansion selection option
		
		int limitExpansions = mPrefs.getInt(RANDOM_LIMIT_EXPANSIONS_PREF, 0);
		ArrayList<String> limitExpansionsSpinnerList = new ArrayList<String>();
		limitExpansionsSpinnerList.add(getResources().getString(R.string.random_expansions_select_all));
		int numExpansions = Expansion.values().length - 4; // 4 is number of full second edition variants
		for (int i = 1; i <= numExpansions; ++i) {
			limitExpansionsSpinnerList.add(String.format(getResources().getString(R.string.random_expansions_select_x), i));
		}
		ArrayAdapter<String> limitExpansionsAdapter = createArrayAdapter(limitExpansionsSpinnerList);
		mRandomLimitExpansionsSpinner.setAdapter(limitExpansionsAdapter);
		mRandomLimitExpansionsSpinner.setSelection(limitExpansions);
		
		ExpansionAllocation expansionAllocation = 
				ExpansionAllocation.valueOf(mPrefs.getString(RANDOM_EXPANSION_ALLOCATION_PREF, ExpansionAllocation.Random.name()));
		ArrayList<String> expansionAllocationSpinnerList = new ArrayList<String>();
		for (ExpansionAllocation ea : ExpansionAllocation.values()) {
			Resources r = getActivity().getResources();
            int id = r.getIdentifier("random_expansion_allocation_" + ea.toString().toLowerCase(Locale.ENGLISH), "string", getActivity().getPackageName());
			expansionAllocationSpinnerList.add(getResources().getString(id));
		}
		ArrayAdapter<String> expansionAllocationAdapter = createArrayAdapter(expansionAllocationSpinnerList);
		mRandomExpansionsAllocationSpinner.setAdapter(expansionAllocationAdapter);
		mRandomExpansionsAllocationSpinner.setSelection(allocationToPos(expansionAllocation));
		
		mRandomPlayersCheckbox.setChecked(mPrefs.getBoolean(RANDOM_PLAYERS, false));
		mProbability_2_players.setMax(MAX_PLAYERS_PROBABILITY_SEEKBAR);
		mProbability_3_4_players.setMax(MAX_PLAYERS_PROBABILITY_SEEKBAR);
		mProbability_5_6_players.setMax(MAX_PLAYERS_PROBABILITY_SEEKBAR);
		mProbability_2_players.setProgress(mPrefs.getInt(PROBABILITY_PLAYERS_PREFIX + "_2", MAX_PLAYERS_PROBABILITY_SEEKBAR));
		mProbability_3_4_players.setProgress(mPrefs.getInt(PROBABILITY_PLAYERS_PREFIX + "_3_4", MAX_PLAYERS_PROBABILITY_SEEKBAR));
		mProbability_5_6_players.setProgress(mPrefs.getInt(PROBABILITY_PLAYERS_PREFIX + "_5_6", MAX_PLAYERS_PROBABILITY_SEEKBAR));
		
		initListeners();

		// Fill player spinners
		mMultiplayer = mPrefs.getBoolean("enable_multiplayer", true);
		mMultiplayerHostInfo = (TextView) mView.findViewById(R.id.txtMultiplayerHostInfo);
		ArrayList<String> players = new ArrayList<String>(PLAYERTYPES.length + 1);
		for (String s : PLAYERTYPES) {
			players.add(s);
		}
		if (!mMultiplayer) {
			players.remove("Human Player");
		}
		String player = getString(R.string.player);
		ArrayAdapter<String> adapter = createArrayAdapter(players);

		((TextView) mView.findViewById(R.id.txtPlayer1)).setText(player + "1:  ");

		players = new ArrayList<String>(players);
		players.add(getString(R.string.none_game_start));
		adapter = createArrayAdapter(players);

		((TextView) mView.findViewById(R.id.txtPlayer2)).setText(player + "2:  ");
		mPlayer2.setPrompt(player + "2");
		mPlayer2.setAdapter(adapter);
		mPlayer2.setSelection(adapter.getPosition(mPrefs.getString("gamePref2", getString(R.string.none_game_start))));

		((TextView) mView.findViewById(R.id.txtPlayer3)).setText(player + "3:  ");
		mPlayer3.setPrompt(player + "3");
		mPlayer3.setAdapter(adapter);
		mPlayer3.setSelection(adapter.getPosition(mPrefs.getString("gamePref3", getString(R.string.none_game_start))));

		((TextView) mView.findViewById(R.id.txtPlayer4)).setText(player + "4:  ");
		mPlayer4.setPrompt(player + "4");
		mPlayer4.setAdapter(adapter);
		mPlayer4.setSelection(adapter.getPosition(mPrefs.getString("gamePref4", getString(R.string.none_game_start))));

		((TextView) mView.findViewById(R.id.txtPlayer5)).setText(player + "5:  ");
		mPlayer5.setPrompt(player + "5");
		mPlayer5.setAdapter(adapter);
		mPlayer5.setSelection(adapter.getPosition(mPrefs.getString("gamePref5", getString(R.string.none_game_start))));

		((TextView) mView.findViewById(R.id.txtPlayer6)).setText(player + "6:  ");
		mPlayer6.setPrompt(player + "6");
		mPlayer6.setAdapter(adapter);
		mPlayer6.setSelection(adapter.getPosition(mPrefs.getString("gamePref6", getString(R.string.none_game_start))));

		OnItemSelectedListener mpBannerListener = new OnItemSelectedListener() {
			@Override
			public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
				updateMultiplayerBanner();
			}
			@Override
			public void onNothingSelected(AdapterView<?> parent) {
				updateMultiplayerBanner();
			}
		};
		mPlayer2.setOnItemSelectedListener(mpBannerListener);
		mPlayer3.setOnItemSelectedListener(mpBannerListener);
		mPlayer4.setOnItemSelectedListener(mpBannerListener);
		mPlayer5.setOnItemSelectedListener(mpBannerListener);
		mPlayer6.setOnItemSelectedListener(mpBannerListener);

		updateVisibility();
		updatePlayersVisibility();
		updateMultiplayerBanner();

		return mView;
	}

	private void updateMultiplayerBanner() {
		if (mMultiplayerHostInfo == null || getContext() == null) return;
		boolean hasRemoteHuman = !mRandomPlayersCheckbox.isChecked() && (
				HUMANPLAYER.equals(mPlayer2.getSelectedItem())
				|| HUMANPLAYER.equals(mPlayer3.getSelectedItem())
				|| HUMANPLAYER.equals(mPlayer4.getSelectedItem())
				|| HUMANPLAYER.equals(mPlayer5.getSelectedItem())
				|| HUMANPLAYER.equals(mPlayer6.getSelectedItem()));
		if (mMultiplayer && hasRemoteHuman) {
			String ip = com.mehtank.androminion.server.DominionServer.getLocalIpAddressStatic();
			if (ip == null) ip = "localhost";
			int port = com.mehtank.androminion.server.DominionServer.getConfiguredPort(getContext());
			mMultiplayerHostInfo.setText(getString(R.string.server_host_banner, ip, port));
			mMultiplayerHostInfo.setVisibility(View.VISIBLE);
		} else {
			mMultiplayerHostInfo.setVisibility(View.GONE);
		}
	}

	private Expansion getBaseEdition() {
		return Expansion.valueOf(mPrefs.getString("base_set_edition", "BaseAll"));
	}

	private Expansion getIntrigueEdition() {
		return Expansion.valueOf(mPrefs.getString("intrigue_edition", "IntrigueAll"));
	}

	private Expansion getSeasideEdition() {
		return Expansion.valueOf(mPrefs.getString("seaside_edition", "SeasideAll"));
	}

	private Expansion getProsperityEdition() {
		return Expansion.valueOf(mPrefs.getString("prosperity_edition", "ProsperityAll"));
	}

	private Expansion getCornucopiaEdition() {
		return Expansion.valueOf(mPrefs.getString("cornucopia_edition", "CornucopiaAll"));
	}

	private Expansion getHinterlandsEdition() {
		return Expansion.valueOf(mPrefs.getString("hinterlands_edition", "HinterlandsAll"));
	}

	private Expansion getGuildsEdition() {
		return Expansion.valueOf(mPrefs.getString("guilds_edition", "GuildsAll"));
	}

	private void initListeners() {
		mNonKingdomDefaultCheckbox.setOnClickListener(new OnClickListener() {
			@Override
			public void onClick(View v) {
				updateVisibility();
			}
		});
		mCombineMaxSidewaysCardsCheckbox.setOnClickListener(new OnClickListener() {
			@Override
			public void onClick(View v) {
				updateVisibility();
			}
		});
		mRandomAllCheckbox.setOnClickListener(new OnClickListener() {
			@Override
			public void onClick(View v) {
				updateVisibility();
			}
		});
		mRandomPlayersCheckbox.setOnClickListener(new OnClickListener() {
			@Override
			public void onClick(View v) {
				updatePlayersVisibility();
			}
		});
		for (ToggleButton button : completeSets.values()) {
			button.setOnCheckedChangeListener(coreSetsListener);
		}
	}

	private int getNumChecked() {
		int num = 0;
		for (ToggleButton button : completeSets.values()) {
			num += button.isChecked() ? 1 : 0;
		}
		return num;
	}

	private OnCheckedChangeListener coreSetsListener = new OnCheckedChangeListener() {
		@Override
		public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
			if (isChecked) {
				enableAll();
			} else if (getNumChecked() == 1) {
				disableFirstSelected();
			}
		}
	};

	private void enableAll() {
		for (ToggleButton button : completeSets.values()) {
			if (!button.isEnabled()) {
				button.setEnabled(true);
			}
		}
	}

	private void disableFirstSelected() {
		for (ToggleButton button : completeSets.values()) {
			if (button.isChecked()) {
				button.setEnabled(false);
				break;
			}
		}
	}

	private int chanceToPos(int percentChance) {
		switch (percentChance) {
		case -1:
			return 0;
		case 100:
			return 1;
		case 0:
			return 2;
		case 25:
			return 3;
		case 50:
			return 4;
		case 75:
			return 5;
		}
		return 0;
	}

	private int posToChance(int pos) {
		switch (pos) {
		case 0:
			return -1;
		case 1:
			return 100;
		case 2:
			return 0;
		case 3:
			return 25;
		case 4:
			return 50;
		case 5:
			return 75;
		}
		return -1;
	}
	
	private int posToNumSideways(int pos) {
		return pos - MAX_NUM_MAX_SIDEWAYS_CARDS;
	}

	private int numSidewaysToPos(int numSideways) {
		return numSideways + MAX_NUM_MAX_SIDEWAYS_CARDS;
	}
	
	private ExpansionAllocation posToAllocation(int pos) {
		return ExpansionAllocation.values()[pos];
	}
	
	private int allocationToPos(ExpansionAllocation ea) {
		return Arrays.asList(ExpansionAllocation.values()).indexOf(ea);
	}
	
	private void updateVisibility() {
		int randomVisibility = mGameType == TypeOptions.RANDOM ? View.VISIBLE : View.GONE;
		mRandomOptionsLayout.setVisibility(randomVisibility);
		mNonKingdomCardOptionsLayout.setVisibility(mNonKingdomDefaultCheckbox.isChecked() ? View.GONE : View.VISIBLE);
		mSelectExpansionLayout.setVisibility(mRandomAllCheckbox.isChecked() ? View.GONE : View.VISIBLE);
		boolean combineSideways = mCombineMaxSidewaysCardsCheckbox.isChecked();
		mSidewaysCardsAmountLayout.setVisibility(combineSideways ? View.VISIBLE : View.GONE);
		mSidewaysCardsAmountsLayout.setVisibility(combineSideways ? View.GONE : View.VISIBLE);

		int presetVisibility = mGameType == TypeOptions.PRESET ? View.VISIBLE : View.GONE;
		mPresetSpinner.setVisibility(presetVisibility);
		mGameCards.setVisibility(presetVisibility);

		int customVisibility = mGameType == TypeOptions.CUSTOM ? View.VISIBLE : View.GONE;
		if (mCustomCardsLayout != null) {
			mCustomCardsLayout.setVisibility(customVisibility);
		}

		int includeCardsVisibility = mGameType == TypeOptions.PRESET || mGameType == TypeOptions.RANDOM ? View.VISIBLE : View.GONE;
		mPlatColonyLayout.setVisibility(includeCardsVisibility);
		mSheltersLayout.setVisibility(includeCardsVisibility);

	}

	private void updatePlayersVisibility() {
		mRandomPlayersLayout.setVisibility(mRandomPlayersCheckbox.isChecked() ? View.VISIBLE : View.GONE);
		for (LinearLayout layout : mPlayersLayout) {
			layout.setVisibility(!mRandomPlayersCheckbox.isChecked() ? View.VISIBLE : View.GONE);
		}
	}

	private void getLastCards() {
		int count = mPrefs.getInt("LastCardCount", 0);
		if (count > 0) {
			mLastCards = new String[count];
			for (int i = 0; i < count; i++) {
				mLastCards[i] = mPrefs.getString("LastCard" + i, null);
			}
		}
	}

	private void getLastDruidBoons() {
		int count = mPrefs.getInt("LastDruidBoonCount", 0);
		if (count > 0) {
			mDruidBoons = new String[count];
			for (int i = 0; i < count; i++) {
				mDruidBoons[i] = mPrefs.getString("LastDruidBoon" + i, null);
			}
		}
	}

	private <T> ArrayAdapter<T> createArrayAdapter(ArrayList<T> list) {
		ArrayAdapter<T> adapter = new ArrayAdapter<T>(getActivity(), android.R.layout.simple_spinner_item, list);
		adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
		return adapter;
	}

	@Override
	public void onClick(View arg0) {
		SharedPreferences.Editor edit = mPrefs.edit();

		String[] cardsSpecified = null;
		String[] druidBoonsSpecified = null;
		ArrayList<String> strs = new ArrayList<String>();
		GameType g;

		switch (mGameType) {
		case RANDOM:
			edit.putString("gameType", TypeOptions.RANDOM.name());

			g = GameType.Random;
			String gameTypeString = g.toString();
			if (!mRandomAllCheckbox.isChecked()) {
				for (Expansion set : completeSets.keySet()) {
					if (completeSets.get(set).isChecked()) {
						gameTypeString += "-" + set;
					}
				}
				if (mRandomPromo.isChecked()) {
					gameTypeString += "-" + Expansion.Promo;
				}
			}
			strs.add(gameTypeString);
			if (mRandomAllCheckbox.isChecked()) {
				String exclusions = "";
				if (getBaseEdition() == Expansion.Base) {
					exclusions += "-" + Expansion.Base2E + "-" + Expansion.BaseAll;
				} else if (getBaseEdition() == Expansion.Base2E) {
					exclusions += "-" + Expansion.Base + "-" + Expansion.BaseAll;
				} else {
					exclusions += "-" + Expansion.Base + "-" + Expansion.Base2E;
				}
				if (getIntrigueEdition() == Expansion.Intrigue) {
					exclusions += "-" + Expansion.Intrigue2E + "-" + Expansion.IntrigueAll;
				} else if (getIntrigueEdition() == Expansion.Intrigue2E) {
					exclusions += "-" + Expansion.Intrigue + "-" + Expansion.IntrigueAll;
				} else {
					exclusions += "-" + Expansion.Intrigue + "-" + Expansion.Intrigue2E;
				}
				if (getSeasideEdition() == Expansion.Seaside) {
					exclusions += "-" + Expansion.Seaside2E + "-" + Expansion.SeasideAll;
				} else if (getSeasideEdition() == Expansion.Seaside2E) {
					exclusions += "-" + Expansion.Seaside + "-" + Expansion.SeasideAll;
				} else {
					exclusions += "-" + Expansion.Seaside + "-" + Expansion.Seaside2E;
				}
				if (getProsperityEdition() == Expansion.Prosperity) {
					exclusions += "-" + Expansion.Prosperity2E + "-" + Expansion.ProsperityAll;
				} else if (getProsperityEdition() == Expansion.Prosperity2E) {
					exclusions += "-" + Expansion.Prosperity + "-" + Expansion.ProsperityAll;
				} else {
					exclusions += "-" + Expansion.Prosperity + "-" + Expansion.Prosperity2E;
				}
				if (getCornucopiaEdition() == Expansion.Cornucopia) {
					exclusions += "-" + Expansion.Cornucopia2E + "-" + Expansion.CornucopiaAll;
				} else if (getCornucopiaEdition() == Expansion.Cornucopia2E) {
					exclusions += "-" + Expansion.Cornucopia + "-" + Expansion.CornucopiaAll;
				} else {
					exclusions += "-" + Expansion.Cornucopia + "-" + Expansion.Cornucopia2E;
				}
				if (getHinterlandsEdition() == Expansion.Hinterlands) {
					exclusions += "-" + Expansion.Hinterlands2E + "-" + Expansion.HinterlandsAll;
				} else if (getHinterlandsEdition() == Expansion.Hinterlands2E) {
					exclusions += "-" + Expansion.Hinterlands + "-" + Expansion.HinterlandsAll;
				} else {
					exclusions += "-" + Expansion.Hinterlands + "-" + Expansion.Hinterlands2E;
				}
				if (getGuildsEdition() == Expansion.Guilds) {
					exclusions += "-" + Expansion.Guilds2E + "-" + Expansion.GuildsAll;
				} else if (getGuildsEdition() == Expansion.Guilds2E) {
					exclusions += "-" + Expansion.Guilds + "-" + Expansion.GuildsAll;
				} else {
					exclusions += "-" + Expansion.Guilds + "-" + Expansion.Guilds2E;
				}
				if (exclusions.length() > 0) {
					strs.add("-randomexcludes" + exclusions);
				}
			}
			
			boolean defaultNonKingdomCards = mNonKingdomDefaultCheckbox.isChecked();
			edit.putBoolean(RANDOM_DEFAULT_NON_KINGDOM_CARDS_PREF, defaultNonKingdomCards);
			
			if (defaultNonKingdomCards) {
				strs.add("-eventcards" + -DEFAULT_MAX_RANDOM_SIDEWAYS);
			} else {
				int platColonyChance = posToChance(mPlatColonySpinner.getSelectedItemPosition());
				if (platColonyChance != -1) {
					strs.add("-platcolony" + platColonyChance);
				}
				edit.putInt(PLAT_COLONY_PREF, platColonyChance);

				int sheltersChance = posToChance(mSheltersSpinner.getSelectedItemPosition());
				if (sheltersChance != -1) {
					strs.add("-useshelters" + sheltersChance);
				}
				edit.putInt(SHELTERS_PREF, sheltersChance);
				
				edit.putBoolean(RANDOM_COMBINE_SIDEWAYS_CARDS_PREF, mCombineMaxSidewaysCardsCheckbox.isChecked());
				if (mCombineMaxSidewaysCardsCheckbox.isChecked()) {
					int numSideways = posToNumSideways(mRandomSidewaysCardsSpinner.getSelectedItemPosition());
					if (numSideways != 0) {
						strs.add("-eventcards" + numSideways);
					}
					edit.putInt(RANDOM_NUM_SIDEWAYS_CARDS_PREF, numSideways);
				} else {
					strs.add("-splitmaxsidewayscards");
					int numEvents = posToNumSideways(mRandomEventsSpinner.getSelectedItemPosition());
					if (numEvents != 0) {
						strs.add("-eventcards" + numEvents);
					}
					int numProjects = posToNumSideways(mRandomProjectsSpinner.getSelectedItemPosition());
					if (numProjects != 0) {
						strs.add("-projectcards" + numProjects);
					}
					int numLandmarks = posToNumSideways(mRandomLandmarksSpinner.getSelectedItemPosition());
					if (numLandmarks != 0) {
						strs.add("-landmarkcards" + numLandmarks);
					}
					int numWays = posToNumSideways(mRandomWaysSpinner.getSelectedItemPosition());
					if (numWays != 0) {
						strs.add("-waycards" + numWays);
					}
					edit.putInt(RANDOM_NUM_EVENTS_PREF, numEvents);
					edit.putInt(RANDOM_NUM_PROJECTS_PREF, numProjects);
					edit.putInt(RANDOM_NUM_LANDMARKS_PREF, numLandmarks);
					edit.putInt(RANDOM_NUM_WAYS_PREF, numWays);
				}
			
				boolean keepSidewaysWithExpansion = mKeepSidewaysCardsWithExpansionCheckbox.isChecked();
				edit.putBoolean(RANDOM_SIDEWAYS_CARDS_WITH_EXPANSION_PREF, keepSidewaysWithExpansion);
				if (keepSidewaysWithExpansion) {
					strs.add("-sidewayscardswithexpansion");
				}
			}
				
			edit.putBoolean(RANDOM_ALL_CARDS_PREF, mRandomAllCheckbox.isChecked());
			
			
			
			
			for (Expansion set : completeSets.keySet()) {
				edit.putBoolean(RANDOM_USE_SET_PREFIX + set, completeSets.get(set).isChecked());
			}
			edit.putBoolean(RANDOM_USE_SET_PREFIX + Expansion.Promo, mRandomPromo.isChecked());
			
			int limitExpansions = mRandomLimitExpansionsSpinner.getSelectedItemPosition();
			edit.putInt(RANDOM_LIMIT_EXPANSIONS_PREF, limitExpansions);
			if (limitExpansions != 0)
				strs.add("-limitrandom" + limitExpansions);
			
			ExpansionAllocation ea = posToAllocation(mRandomExpansionsAllocationSpinner.getSelectedItemPosition());
			edit.putString(RANDOM_EXPANSION_ALLOCATION_PREF, ea.name());
			if (ea != ExpansionAllocation.Random) {
				strs.add("-randomallocation" + ea.name());
			}
						
			break;
		case PRESET:
			edit.putString("gameType", TypeOptions.PRESET.name());
			g = ((GameTypeItem) mPresetSpinner.getSelectedItem()).getGameType();
			if (g != null)
				strs.add(g.toString());
			edit.putString("presetPref", g.toString());
			break;
		case LAST:
			edit.putString("gameType", TypeOptions.LAST.name());

			cardsSpecified = mLastCards;
			druidBoonsSpecified = mDruidBoons;
			strs.add("Random");
			break;
		case CUSTOM:
			edit.putString("gameType", TypeOptions.CUSTOM.name());
			saveCustomSelectedCards();
			cardsSpecified = buildCustomCardLaunchList();
			druidBoonsSpecified = null;
			strs.add("Random");
			break;
		case SPECIFIED:
			cardsSpecified = mCardsPassOnStartup;
			druidBoonsSpecified = null;
			strs.add("Random");
			break;
		}

		edit.putBoolean(RANDOM_PLAYERS, mRandomPlayersCheckbox.isChecked());
		edit.putInt(PROBABILITY_PLAYERS_PREFIX + "_2", mProbability_2_players.getProgress());
		edit.putInt(PROBABILITY_PLAYERS_PREFIX + "_3_4", mProbability_3_4_players.getProgress());
		edit.putInt(PROBABILITY_PLAYERS_PREFIX + "_5_6", mProbability_5_6_players.getProgress());

		String str = HUMANPLAYER;
		strs.add(str);

		if (mRandomPlayersCheckbox.isChecked()) {
			str = Player.RANDOM_AI;

			Random rn = new Random();
			int max = mProbability_2_players.getProgress() + (2 * mProbability_3_4_players.getProgress()) + (2 * mProbability_5_6_players.getProgress());
			int aiPlayers = 0;
			if (max <= 0) {
				aiPlayers = rn.nextInt(4) + 1;
			} else {
				aiPlayers = 1;
				int value = rn.nextInt(max);

				for (int i = 2; i <= 6; i++) {
					SeekBar seekBar;
					if (i == 2) {
						seekBar = mProbability_2_players;
					} else if (i <= 4) {
						seekBar = mProbability_3_4_players;
					} else {
						seekBar = mProbability_5_6_players;
					}

					if (seekBar.getProgress() == 0) {
						continue;
					}
					if (value < seekBar.getProgress()) {
						aiPlayers = i - 1;
						break;
					}
					value -= seekBar.getProgress();
				}
			}

			for (int i = 1; i <= aiPlayers; i++) {
				strs.add(str);
			}

		} else {
			str = (String) mPlayer2.getSelectedItem();
			strs.add(str);
			edit.putString("gamePref2", str);

			str = (String) mPlayer3.getSelectedItem();
			strs.add(str);
			edit.putString("gamePref3", str);

			str = (String) mPlayer4.getSelectedItem();
			strs.add(str);
			edit.putString("gamePref4", str);

			str = (String) mPlayer5.getSelectedItem();
			strs.add(str);
			edit.putString("gamePref5", str);

			str = (String) mPlayer6.getSelectedItem();
			strs.add(str);
			edit.putString("gamePref6", str);
		}

		strs.add("-blackmarketcount" + mPrefs.getString("black_market_count", "25"));

		if (!mPrefs.getString("bm_split_piles", "None").equals("None")) {
			strs.add("-blackmarketsplitpiles-" + mPrefs.getString("bm_split_piles", "None"));
		}

		if (mPrefs.getBoolean("bmOnlyCardsFromUsedExpansions", false)) {
			strs.add("-blackmarketonlycardsfromusedexpansions");
		}

		if (mPrefs.getBoolean("quick_play", false)) {
			strs.add("-quickplay");
		}

		if (mPrefs.getBoolean("mask_names", false)) {
			strs.add("-masknames");
		}

		if (mPrefs.getBoolean("sort_cards", false)) {
			strs.add("-sortcards");
		}

		if (mPrefs.getBoolean("action_chains", false)) {
			strs.add("-actionchains");
		}

		if (mPrefs.getBoolean("suppress_redundant_reactions", true)) {
			strs.add("-suppressredundantreactions");
		}

		if (mPrefs.getBoolean("equal_start_hands", false)) {
			strs.add("-equalstarthands");
		}

		if (mPrefs.getBoolean("start_guilds_coin_tokens", false)) {
			strs.add("-startguildscointokens");
		}
		if (mPrefs.getBoolean("no_cards", false)) {
			strs.add("-nocards");
		}
		if (mPrefs.getBoolean("less_provinces", false)) {
			strs.add("-lessprovinces");
		}
		if (mPrefs.getBoolean("god_mode", false)) {
			strs.add("-godmode");
		}
		if (mPrefs.getBoolean("disable_ai", false)) {
			strs.add("-disableai");
		}
		if (mPrefs.getBoolean("control_ai", false)) {
			strs.add("-controlai");
		}
		if (mPrefs.getBoolean("vp_counter", false)) {
			strs.add("-vpcounter");
		}
		if (!mPrefs.getBoolean("errata_masquerade", true)) {
			strs.add("-erratamasqueradealwaysaffects");
		}
		if (!mPrefs.getBoolean("errata_mine", true)) {
			strs.add("-erratamineforced");
		}
		if (!mPrefs.getBoolean("errata_moneylender", true)) {
			strs.add("-erratamoneylenderforced");
		}
		if (!mPrefs.getString("errata_possessor_tokens", "Debt").equals("Debt")) {
			strs.add("-erratapossessortakestokens-" + mPrefs.getString("errata_possessor_tokens", "Debt"));
		}
		if (!mPrefs.getBoolean("errata_throneroom", true)) {
			strs.add("-erratathroneroomforced");
		}
		if (!mPrefs.getBoolean("errata_shuffling", true)) {
			strs.add("-erratashuffledeckemptyonly");
		}

		if (cardsSpecified != null) {
			StringBuilder sb = new StringBuilder();
			sb.append("-cards=");
			boolean first = true;
			for (String card : cardsSpecified) {
				if (first)
					first = false;
				else
					sb.append("-");
				sb.append(card);
			}
			if (druidBoonsSpecified != null) {
				for (String card : druidBoonsSpecified) {
					sb.append("-");
					sb.append(card);
				}
			}
			Log.d("Cards specified", sb.toString());
			strs.add(sb.toString());
		}
		edit.commit();

		try {
			((OnStartGameListener) getActivity()).onStartGameClick(strs);
		} catch (ClassCastException e) {
			throw new ClassCastException(getActivity().toString() + " must implement OnStartGameListener");
		}
	}

	@Override
	public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
		Object selected = parent.getItemAtPosition(pos);
		if (getResources().getString(R.string.game_type_random).equals(selected)) {
			mGameType = TypeOptions.RANDOM;
		} else if (getResources().getString(R.string.game_type_preset).equals(selected)) {
			mGameType = TypeOptions.PRESET;
		} else if (getResources().getString(R.string.game_type_custom).equals(selected)) {
			mGameType = TypeOptions.CUSTOM;
		} else if (getResources().getString(R.string.game_type_last).equals(selected)) {
			mGameType = TypeOptions.LAST;
		} else if (getResources().getString(R.string.game_type_specified).equals(selected)) {
			mGameType = TypeOptions.SPECIFIED;
		}
		updateVisibility();
	}

	private void loadCustomSelectedCards() {
		mCustomSelectedCards.clear();
		String saved = mPrefs.getString(CUSTOM_SELECTED_CARDS_PREF, "");
		if (saved != null && !saved.isEmpty()) {
			for (String s : saved.split(",")) {
				String trimmed = s.trim();
				if (!trimmed.isEmpty() && Cards.cardNameToCard.containsKey(trimmed)) {
					mCustomSelectedCards.add(trimmed);
				}
			}
		}
	}

	private void saveCustomSelectedCards() {
		StringBuilder sb = new StringBuilder();
		for (String s : mCustomSelectedCards) {
			if (sb.length() > 0) sb.append(",");
			sb.append(s);
		}
		mPrefs.edit().putString(CUSTOM_SELECTED_CARDS_PREF, sb.toString()).apply();
	}

	private boolean isSidewaysLandscape(com.vdom.api.Card c) {
		return c != null && (c.is(com.vdom.core.Type.Event)
				|| c.is(com.vdom.core.Type.Project)
				|| c.is(com.vdom.core.Type.Landmark)
				|| c.is(com.vdom.core.Type.Way)
				|| c.is(com.vdom.core.Type.Ally)
				|| c.is(com.vdom.core.Type.Trait)
				|| c.is(com.vdom.core.Type.Prophecy));
	}

	private int countSelectedKingdomCards() {
		int count = 0;
		for (String name : mCustomSelectedCards) {
			com.vdom.api.Card c = Cards.cardNameToCard.get(name);
			if (c != null && !isSidewaysLandscape(c)) {
				count++;
			}
		}
		return count;
	}

	private void updateCustomCardsSummary() {
		if (mCustomCardsSummary == null) return;
		if (mCustomSelectedCards.isEmpty()) {
			mCustomCardsSummary.setText(R.string.custom_none_selected);
			return;
		}
		StringBuilder names = new StringBuilder();
		for (String safeName : mCustomSelectedCards) {
			com.vdom.api.Card c = Cards.cardNameToCard.get(safeName);
			if (c != null) {
				if (names.length() > 0) names.append(", ");
				names.append(Strings.getCardName(c));
			}
		}
		mCustomCardsSummary.setText(getString(R.string.custom_selected_summary, countSelectedKingdomCards(), names.toString()));
	}

	private String[] buildCustomCardLaunchList() {
		ArrayList<String> result = new ArrayList<String>();
		java.util.HashSet<com.vdom.api.Card> chosenKingdom = new java.util.HashSet<com.vdom.api.Card>();
		for (String safeName : mCustomSelectedCards) {
			com.vdom.api.Card c = Cards.cardNameToCard.get(safeName);
			if (c != null) {
				result.add(c.getSafeName());
				if (!isSidewaysLandscape(c)) {
					chosenKingdom.add(c);
				}
			}
		}
		boolean fillRandom = mFillRemainingRandomCheckbox == null || mFillRemainingRandomCheckbox.isChecked();
		if (fillRandom && chosenKingdom.size() < 10) {
			ArrayList<com.vdom.api.Card> pool = new ArrayList<com.vdom.api.Card>();
			for (com.vdom.api.Card c : Cards.actionCards) {
				if (!chosenKingdom.contains(c) && !isSidewaysLandscape(c)) {
					pool.add(c);
				}
			}
			java.util.Collections.shuffle(pool);
			for (com.vdom.api.Card c : pool) {
				if (chosenKingdom.size() >= 10) break;
				chosenKingdom.add(c);
				result.add(c.getSafeName());
			}
		}
		return result.toArray(new String[0]);
	}

	private static class ExpansionCardGroup {
		final String title;
		final List<com.vdom.api.Card> allCards;
		final List<com.vdom.api.Card> filteredCards = new ArrayList<com.vdom.api.Card>();
		ExpansionCardGroup(String title, List<com.vdom.api.Card> cards) {
			this.title = title;
			this.allCards = cards;
			this.filteredCards.addAll(cards);
		}
	}

	private void showCustomCardPickerDialog() {
		if (getActivity() == null) return;
		final List<ExpansionCardGroup> allGroups = new ArrayList<ExpansionCardGroup>();

		// Add every non-aggregate expansion as a collapsible submenu containing its kingdom + landscape cards
		for (Expansion exp : Expansion.values()) {
			if (exp.isAggregate()) continue;
			java.util.LinkedHashSet<com.vdom.api.Card> cardsInExp = new java.util.LinkedHashSet<com.vdom.api.Card>();
			cardsInExp.addAll(exp.getKingdomCards());
			cardsInExp.addAll(exp.getEventCards());
			cardsInExp.addAll(exp.getProjectCards());
			cardsInExp.addAll(exp.getLandmarkCards());
			cardsInExp.addAll(exp.getWayCards());
			cardsInExp.addAll(exp.getTraitCards());
			if (exp == Expansion.Allies) {
				cardsInExp.addAll(Cards.allyCards);
			} else if (exp == Expansion.RisingSun) {
				cardsInExp.addAll(Cards.prophecyCards);
			}
			if (cardsInExp.isEmpty()) continue;
			List<com.vdom.api.Card> sorted = new ArrayList<com.vdom.api.Card>(cardsInExp);
			java.util.Collections.sort(sorted, (a, b) -> {
				boolean la = isSidewaysLandscape(a);
				boolean lb = isSidewaysLandscape(b);
				if (la != lb) return la ? 1 : -1;
				return Strings.getCardName(a).compareToIgnoreCase(Strings.getCardName(b));
			});
			allGroups.add(new ExpansionCardGroup(Strings.getExpansionName(exp), sorted));
		}

		final List<ExpansionCardGroup> visibleGroups = new ArrayList<ExpansionCardGroup>(allGroups);

		LinearLayout container = new LinearLayout(getActivity());
		container.setOrientation(LinearLayout.VERTICAL);
		int pad = (int) (10 * getResources().getDisplayMetrics().density);
		container.setPadding(pad, pad / 2, pad, pad / 2);

		final android.widget.EditText searchBox = new android.widget.EditText(getActivity());
		searchBox.setSingleLine();
		searchBox.setHint(R.string.custom_search_hint);
		container.addView(searchBox);

		final android.widget.ExpandableListView expList = new android.widget.ExpandableListView(getActivity());
		LinearLayout.LayoutParams listParams = new LinearLayout.LayoutParams(
				LinearLayout.LayoutParams.MATCH_PARENT,
				(int) (420 * getResources().getDisplayMetrics().density));
		expList.setLayoutParams(listParams);
		container.addView(expList);

		final android.app.AlertDialog dialog = new android.app.AlertDialog.Builder(getActivity())
				.setTitle(getString(R.string.custom_dialog_title, countSelectedKingdomCards()))
				.setView(container)
				.setPositiveButton(android.R.string.ok, (d, w) -> {
					saveCustomSelectedCards();
					updateCustomCardsSummary();
				})
				.setNeutralButton(R.string.custom_clear_cards, (d, w) -> {
					mCustomSelectedCards.clear();
					saveCustomSelectedCards();
					updateCustomCardsSummary();
				})
				.create();

		final android.widget.BaseExpandableListAdapter adapter = new android.widget.BaseExpandableListAdapter() {
			@Override public int getGroupCount() { return visibleGroups.size(); }
			@Override public int getChildrenCount(int groupPos) { return visibleGroups.get(groupPos).filteredCards.size(); }
			@Override public Object getGroup(int groupPos) { return visibleGroups.get(groupPos); }
			@Override public Object getChild(int groupPos, int childPos) { return visibleGroups.get(groupPos).filteredCards.get(childPos); }
			@Override public long getGroupId(int groupPos) { return groupPos; }
			@Override public long getChildId(int groupPos, int childPos) { return childPos; }
			@Override public boolean hasStableIds() { return false; }
			@Override public boolean isChildSelectable(int groupPos, int childPos) { return true; }

			@Override
			public View getGroupView(int groupPos, boolean isExpanded, View convertView, ViewGroup parent) {
				TextView tv = (convertView instanceof TextView) ? (TextView) convertView : new TextView(getActivity());
				ExpansionCardGroup grp = visibleGroups.get(groupPos);
				int selInGroup = 0;
				for (com.vdom.api.Card c : grp.allCards) {
					if (mCustomSelectedCards.contains(c.getSafeName())) selInGroup++;
				}
				String label = grp.title + " (" + grp.filteredCards.size() + ")";
				if (selInGroup > 0) {
					label += "  [" + selInGroup + " ✓]";
				}
				tv.setText(label);
				tv.setTextSize(16);
				tv.setTypeface(null, android.graphics.Typeface.BOLD);
				int leftPad = (int) (36 * getResources().getDisplayMetrics().density);
				int vPad = (int) (10 * getResources().getDisplayMetrics().density);
				tv.setPadding(leftPad, vPad, vPad, vPad);
				return tv;
			}

			@Override
			public View getChildView(int groupPos, int childPos, boolean isLastChild, View convertView, ViewGroup parent) {
				CheckBox cb = (convertView instanceof CheckBox) ? (CheckBox) convertView : new CheckBox(getActivity());
				final com.vdom.api.Card card = visibleGroups.get(groupPos).filteredCards.get(childPos);
				String costText;
				if (isSidewaysLandscape(card)) {
					costText = card.getCost(null) > 0 ? " ($" + card.getCost(null) + ")" : "";
				} else {
					costText = " ($" + card.getCost(null) + (card.costPotion() ? "P" : "") + (card.getDebtCost(null) > 0 ? "+" + card.getDebtCost(null) + "D" : "") + ")";
				}
				cb.setOnCheckedChangeListener(null);
				cb.setText(Strings.getCardName(card) + costText);
				cb.setChecked(mCustomSelectedCards.contains(card.getSafeName()));
				int leftPad = (int) (28 * getResources().getDisplayMetrics().density);
				int vPad = (int) (6 * getResources().getDisplayMetrics().density);
				cb.setPadding(leftPad, vPad, vPad, vPad);
				cb.setOnCheckedChangeListener((btn, isChecked) -> {
					if (isChecked) {
						if (!isSidewaysLandscape(card) && countSelectedKingdomCards() >= 10) {
							btn.setChecked(false);
							android.widget.Toast.makeText(getActivity(), R.string.custom_max_kingdom_toast, android.widget.Toast.LENGTH_SHORT).show();
							return;
						}
						mCustomSelectedCards.add(card.getSafeName());
					} else {
						mCustomSelectedCards.remove(card.getSafeName());
					}
					dialog.setTitle(getString(R.string.custom_dialog_title, countSelectedKingdomCards()));
					notifyDataSetChanged();
				});
				return cb;
			}
		};

		expList.setAdapter(adapter);

		searchBox.addTextChangedListener(new android.text.TextWatcher() {
			@Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
			@Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
			@Override
			public void afterTextChanged(android.text.Editable s) {
				String q = s != null ? s.toString().trim().toLowerCase(Locale.getDefault()) : "";
				visibleGroups.clear();
				for (ExpansionCardGroup grp : allGroups) {
					grp.filteredCards.clear();
					if (q.isEmpty()) {
						grp.filteredCards.addAll(grp.allCards);
					} else {
						boolean groupMatch = grp.title.toLowerCase(Locale.getDefault()).contains(q);
						for (com.vdom.api.Card c : grp.allCards) {
							if (groupMatch
									|| Strings.getCardName(c).toLowerCase(Locale.getDefault()).contains(q)
									|| c.getName().toLowerCase(Locale.US).contains(q)) {
								grp.filteredCards.add(c);
							}
						}
					}
					if (!grp.filteredCards.isEmpty()) {
						visibleGroups.add(grp);
					}
				}
				adapter.notifyDataSetChanged();
				if (!q.isEmpty()) {
					for (int i = 0; i < visibleGroups.size(); i++) {
						expList.expandGroup(i);
					}
				}
			}
		});

		dialog.show();
	}

	@Override
	public void onNothingSelected(AdapterView<?> parent) {
		// Nothing selected - so let's do nothing
	}

	// Container Activity must implement this interface
	public interface OnStartGameListener {
		public void onStartGameClick(ArrayList<String> values);
	}

}
