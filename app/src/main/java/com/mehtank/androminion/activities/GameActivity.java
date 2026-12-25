package com.mehtank.androminion.activities;

import java.io.IOException;
import java.io.StreamCorruptedException;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.text.TextUtils;
import android.util.Log;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.preference.PreferenceManager;

import com.mehtank.androminion.R;
import com.mehtank.androminion.server.DominionServer;
import com.mehtank.androminion.ui.GameTable;
import com.mehtank.androminion.ui.JoinGameDialog;
import com.mehtank.androminion.ui.Strings;
import com.mehtank.androminion.util.HapticFeedback;
import com.mehtank.androminion.util.HapticFeedback.AlertType;
import com.mehtank.androminion.util.ThemeSetter;
import com.vdom.api.Card;
import com.vdom.comms.Comms;
import com.vdom.comms.Event;
import com.vdom.comms.Event.EType;
import com.vdom.comms.Event.EventObject;
import com.vdom.comms.EventHandler;
import com.vdom.comms.GameStatus;
import com.vdom.comms.MyCard;
import com.vdom.comms.NewGame;
import com.vdom.core.Game;

/**
 * How all this works:
 * 
 * if this activity is onCreated without saved instance state and without
 * "command"-"extra", it spawns the startgameactivity, which in turn runs the
 * startgamefragment. the startgamefragment asks the user about parameters of
 * the new game and returns to the startgameactivity, which runs *this* activity
 * again, this time *with* "command".
 * 
 * On creation, we had also created a server intent (DominionServer), which
 * instantiated VDomServer, which started a vdom.comms server and listened on a
 * hardcoded port. when we are run with "command", we send ourselves the
 * STARTGAME event directly, which causes us to connect to the server with the
 * given port, and send it the STARTGAME event. This causes the server to create
 * a thread which contains Game.main() with the arguments we had in this
 * activity's "command" List of Strings. The server sends back a GAMESTATS
 * event.
 * 
 * When the server ran the Game.main(), it gave it a string referencing
 * RemotePlayer.java. RemotePlayer.java is executed by the vdom engine, and it
 * gets all the information that a player would usually get. RemotePlayer also
 * listens on a custom port for someone to connect. This port is reported to us
 * here with the GAMESTATS event. In the function handshake(), we create a class
 * JoinGameDialog, which parses the GAMESTATS and would ask us which position we
 * wanted to join if we had more than one option. We don't, so it uses the
 * option we have and sends us a JOINGAME event. This gives us the port to
 * connect to the RemotePlayer, and the name.
 * 
 * This makes us /disconnect/ from the vdomserver and /connect/ to the
 * RemotePlayer.
 * 
 * We send it a HELLO message, which the RemotePlayer responds to by giving the
 * list of other players and cards. We create a GameTable object, which gives us
 * the game view.
 * 
 * Everything that happens in the game from then on is sent to us as an event,
 * which we handle and respond to. The response contains the information about
 * what we are doing.
 */

public class GameActivity extends AppCompatActivity implements EventHandler {
	private static final String TAG = "GameActivity";

	static final boolean MULTIPLAYER = false;

	private GameActivity top = this;

	private FrameLayout topView;
	private GameTable gt;
	private View splash;
	private TextView miniactionbar;

	private boolean gameRunning = false;
	private long lastBackClick = 0;

	private Comms comm;
	private volatile boolean readyForMessages = true; // This is set to true
														// when we may receive
														// messages.

	private boolean isRemoteClient = false;
	private int lastGamePort = 0;
	private volatile boolean activityPaused = false;
	private volatile boolean pendingReconnect = false;
	private volatile boolean reconnecting = false;
	private int reconnectGeneration = 0;

	private boolean gotQuit = false;

	public static final String DEFAULT_NAME = "You";
	public static final String DEFAULT_HOST = "localhost";
	public static final int DEFAULT_PORT = 1251;

	private String name; // Name the player has in the game
	private String host;
	private int port;

	// // for invites
	// private String serverName;
	// private String serverHost;
	// private int serverPort;

	private final boolean DEBUGGING = false;

	private final ActivityResultLauncher<Intent> activityResultLauncher = registerForActivityResult(
			new ActivityResultContracts.StartActivityForResult(),
			result -> {
				if (result.getResultCode() == Activity.RESULT_OK) {
					Intent data = result.getData();
					if (data!= null && data.hasExtra("command")) {
						ArrayList<String> strs = data.getStringArrayListExtra("command");
						handle(new Event(EType.STARTGAME).setObject(new EventObject(strs.toArray(new String[0]))));
						Toast.makeText(top, top.getString(R.string.toast_starting), Toast.LENGTH_SHORT).show();
					}
				}
			});

	@Override
	public void onCreate(Bundle savedInstanceState) {
		SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(top);
		ThemeSetter.setTheme(this, prefs.getBoolean("show_action_bar", "true".equals(getString(R.string.pref_showactionbar_default))));
		ThemeSetter.setLanguage(this);
		super.onCreate(savedInstanceState);

		topView = (FrameLayout) getLayoutInflater().inflate(R.layout.activity_game, null);
		setContentView(topView);

		ActionBar bar = getSupportActionBar();
		if (bar == null) {
			miniactionbar = (TextView) topView.findViewById(R.id.miniactionbar);
			miniactionbar.setVisibility(TextView.VISIBLE);
		} else {
			bar.setDisplayOptions(0, ActionBar.DISPLAY_SHOW_TITLE);
			bar.setDisplayHomeAsUpEnabled(true);
			bar.setDisplayShowTitleEnabled(true);
			bar.setTitle(R.string.app_name);
		}

		/*
		 * Disable Strict mode (quick fix to make it run with targetSDKversion
		 * 16). Should be properly fixed by putting all network dependent
		 * behavior in a seperate thread.
		 */
		// if (Build.VERSION.SDK_INT >= 11) {
		// StrictMode.ThreadPolicy policy = new
		// StrictMode.ThreadPolicy.Builder().permitAll().build();
		// StrictMode.setThreadPolicy(policy);
		// }

		gt = (GameTable) findViewById(R.id.gameTable);
		splash = findViewById(R.id.splash);

		name = prefs.getString("name", DEFAULT_NAME);

		Bundle extras = getIntent().getExtras();
		if (extras != null) {
			host = extras.getString("host");
			port = extras.getInt("port");
			if (getIntent().hasExtra("name")) {
				name = extras.getString("name");
			}
			if (host != null && port != 0) {
				if ("localhost".equalsIgnoreCase(host) || "127.0.0.1".equals(host)) {
					isRemoteClient = false;
					startServer();
				} else {
					isRemoteClient = true;
				}
				handle(new Event(Event.EType.SETHOST).setString(host).setInteger(port));
				// debug("Wants to connect to dom://" + host + ":" + port);
				return;
			}
		}

		startServer();
		host = DEFAULT_HOST;
		port = DominionServer.getConfiguredPort(this);

		if (!prefs.getString("LastVersion", "None").equals(getString(R.string.version))) {
			SharedPreferences.Editor edit = prefs.edit();
			edit.putString("LastVersion", getString(R.string.version));
			edit.commit();

			// new AboutDialog(this, true);
		}

		// ds = new DominionServer(top);
		// quickstart();

		if (savedInstanceState == null) {
			if (getIntent().hasExtra("command")) {
				ArrayList<String> strs = getIntent().getStringArrayListExtra("command");
				int humanCount = 0;
				if (strs != null) {
					for (String s : strs) {
						if ("Human Player".equals(s)) humanCount++;
					}
				}
				if (humanCount >= 2) {
					String localIp = DominionServer.getLocalIpAddressStatic();
					if (localIp == null) localIp = "localhost";
					Toast.makeText(top, getString(R.string.server_waiting_players, localIp, port), Toast.LENGTH_LONG).show();
				}
				handle(new Event(Event.EType.STARTGAME).setObject(new EventObject(strs.toArray(new String[0]))));
			} else if (getIntent().hasExtra("cards")) {
				Intent i = new Intent(this, StartGameActivity.class);
				i.putExtras(getIntent());
				activityResultLauncher.launch(i);
			}
		}
		if (gameRunning) {
			Game.processUserPrefArgs(getUserPrefs().toArray(new String[0]));
		}
	}

	@Override
	protected void onPause() {
		activityPaused = true;
		super.onPause();
		if (gameRunning)
			gt.pauseGameTimer();
	}

	@Override
	public void onResume() {
		activityPaused = false;
		super.onResume();
		SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(top);
		ThemeSetter.setTheme(this, prefs.getBoolean("show_action_bar", "true".equals(getString(R.string.pref_showactionbar_default))));
		ThemeSetter.setLanguage(this);
		getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);

		WindowInsetsControllerCompat insetsController = ViewCompat.getWindowInsetsController(getWindow().getDecorView().getRootView());
		if (insetsController != null) {
			if (!prefs.getBoolean("show_statusbar", true)) {
				insetsController.hide(WindowInsetsCompat.Type.statusBars());
			} else {
				insetsController.show(WindowInsetsCompat.Type.statusBars());
			}
		}
		if ((pendingReconnect || (lastGamePort > 0 && !gotQuit && !gameRunning && comm == null)) && lastGamePort > 0 && !gotQuit) {
			pendingReconnect = false;
			attemptAutoReconnect();
		} else if (gameRunning) {
			Game.processUserPrefArgs(getUserPrefs().toArray(new String[0]));
			gt.setGameScrollerVisibilityFromPrefs();
			gt.resumeGameTimer();
		}
	}

	boolean getPref(String prefName) {
		SharedPreferences prefs;
		prefs = PreferenceManager.getDefaultSharedPreferences(top);
		return prefs.getBoolean(prefName, false);
	}

	ArrayList<String> getUserPrefs() {
		ArrayList<String> strs = new ArrayList<String>();
		SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(top);

		strs.add("-blackmarketcount" + prefs.getString("black_market_count", "25"));

		if (!prefs.getString("bm_split_piles", "None").equals("None")) {
			strs.add("-blackmarketsplitpiles-" + prefs.getString("bm_split_piles", "None"));
		}

		if (prefs.getBoolean("bmOnlyCardsFromUsedExpansions", false)) {
			strs.add("-blackmarketonlycardsfromusedexpansions");
		}

		if (prefs.getBoolean("quick_play", false)) {
			strs.add("-quickplay");
		}

		if (prefs.getBoolean("mask_names", false)) {
			strs.add("-masknames");
		}

		if (prefs.getBoolean("sort_cards", false)) {
			strs.add("-sortcards");
		}

		if (prefs.getBoolean("action_chains", false)) {
			strs.add("-actionchains");
		}

		if (prefs.getBoolean("suppress_redundant_reactions", true)) {
			strs.add("-suppressredundantreactions");
		}

		if (prefs.getBoolean("equal_start_hands", false)) {
			strs.add("-equalstarthands");
		}

		if (prefs.getBoolean("start_guilds_coin_tokens", false)) {
			strs.add("-startguildscointokens");
		}
		if (prefs.getBoolean("no_cards", false)) {
			strs.add("-nocards");
		}
		if (prefs.getBoolean("less_provinces", false)) {
			strs.add("-lessprovinces");
		}
		if (prefs.getBoolean("god_mode", false)) {
			strs.add("-godmode");
		}
		if (prefs.getBoolean("disable_ai", false)) {
			strs.add("-disableai");
		}
		if (prefs.getBoolean("control_ai", false)) {
			strs.add("-controlai");
		}
		if (!prefs.getBoolean("errata_masquerade", true)) {
			strs.add("-erratamasqueradealwaysaffects");
		}
		if (!prefs.getBoolean("errata_mine", true)) {
			strs.add("-erratamineforced");
		}
		if (!prefs.getBoolean("errata_moneylender", true)) {
			strs.add("-erratamoneylenderforced");
		}
		if (!prefs.getString("errata_possessor_tokens", "Debt").equals("Debt")) {
			strs.add("-erratapossessortakestokens-" + prefs.getString("errata_possessor_tokens", "Debt"));
		}
		if (!prefs.getBoolean("errata_throneroom", true)) {
			strs.add("-erratathroneroomforced");
		}
		if (!prefs.getBoolean("errata_shuffling", true)) {
			strs.add("-erratashuffledeckemptyonly");
		}

		return strs;
	}

	void startServer() {
		startService(new Intent(this, DominionServer.class));
	}

	void stopServer() {
		stopService(new Intent(this, DominionServer.class));
	}

	private void clearReconnectState() {
		reconnectGeneration++;
		lastGamePort = 0;
		pendingReconnect = false;
		reconnecting = false;
	}

	private void ensureLocalServerAndRun(final int targetPort, final Runnable action) {
		if (DominionServer.isServerRunning() && DominionServer.getRunningPort() == targetPort) {
			action.run();
			return;
		}
		startServer();
		new Thread(new Runnable() {
			@Override
			public void run() {
				long deadline = System.currentTimeMillis() + 3000;
				while (System.currentTimeMillis() < deadline) {
					if (DominionServer.isServerRunning() && DominionServer.getRunningPort() == targetPort) {
						break;
					}
					try {
						Thread.sleep(100);
					} catch (InterruptedException ignored) {
						break;
					}
				}
				runOnUiThread(new Runnable() {
					@Override
					public void run() {
						if (!isFinishing()) {
							action.run();
						}
					}
				});
			}
		}, "GameActivity-WaitServer").start();
	}

	public void quickstart() {
		clearReconnectState();
		disconnect();
		gotQuit = true;
		isRemoteClient = false;
		host = DEFAULT_HOST;
		port = DominionServer.getConfiguredPort(this);
		if (!DominionServer.isServerRunning() || DominionServer.getRunningPort() != port) {
			startServer();
		}
		startNewGame(null);
	}

	@Override
	public boolean onCreateOptionsMenu(Menu menu) {
		MenuInflater inflater = getMenuInflater();
		inflater.inflate(R.menu.game_menu, menu);
		return super.onCreateOptionsMenu(menu);
	}

	@Override
	public boolean onPrepareOptionsMenu(Menu menu) {
		if (gameRunning) {
			menu.findItem(R.id.startgame_menu).setVisible(false);
			menu.findItem(R.id.help_menu).setVisible(true);
		} else {
			menu.findItem(R.id.startgame_menu).setVisible(true);
			menu.findItem(R.id.help_menu).setVisible(false);
		}
		return super.onPrepareOptionsMenu(menu);
	}

	@Override
	public boolean onOptionsItemSelected(MenuItem item) {
		super.onOptionsItemSelected(item);
		int id = item.getItemId();
		if (id == android.R.id.home) {
			// Code from somewhere above, redundant
			if (getPref("exitonback") || !getPref("show_action_bar")) {
				long now = System.currentTimeMillis();
				if (now - lastBackClick < 3000) // 3 seconds
					finish();
				else {
					lastBackClick = now;
					Toast.makeText(top, getString(R.string.toast_quitconfirm), Toast.LENGTH_SHORT).show();
				}
				return true;
			} else {
				return false;
			}
		} else if (id == R.id.startgame_menu) {
			quickstart();
			return true;
		} else if (id == R.id.server_info_menu) {
			String localIp = DominionServer.getLocalIpAddressStatic();
			if (localIp == null) localIp = "localhost";
			int srvPort = DominionServer.isServerRunning() ? DominionServer.getRunningPort() : DominionServer.getConfiguredPort(this);
			int basePort = DominionServer.getConfiguredBasePort(this);
			String status = DominionServer.isServerRunning()
					? getString(R.string.server_status_running, localIp, srvPort)
					: getString(R.string.server_status_stopped, srvPort);
			String msg = status + "\n\n"
					+ getString(R.string.server_local_ip) + " " + localIp + "\n"
					+ getString(R.string.port) + " " + srvPort + "\n"
					+ getString(R.string.server_base_port_label) + " " + basePort;
			alert(getString(R.string.server_info_menu), msg);
			return true;
		} else if (id == R.id.rules_menu) {
			gt.showRules();
		} else if (id == R.id.help_menu) {
			gt.showHelp(1);
		} else if (id == R.id.settings_menu) {
			startActivity(new Intent(this, SettingsActivity.class));
			return true;
		} else if (id == R.id.about_menu) {
			startActivity(new Intent(this, AboutActivity.class));
			return true;
		} else if (id == R.id.stats_menu) {
			startActivity(new Intent(this, StatisticsActivity.class));
			return true;
		} else if (id == R.id.quit_menu) {
			finish();
			return true;
		}
		return false;
	}

	protected void invite() {
	}

	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		if (keyCode == KeyEvent.KEYCODE_BACK) {
			if (getPref("exitonback") || !getPref("show_action_bar")) {
				long now = System.currentTimeMillis();
				if (now - lastBackClick < 3000) // 3 seconds
					finish();
				else {
					lastBackClick = now;
					Toast.makeText(top, getString(R.string.toast_quitconfirm), Toast.LENGTH_SHORT).show();
				}
				return true;
			} else {
				return false;
			}
		} else if (keyCode == KeyEvent.KEYCODE_SEARCH) {
			gt.logToggle();
		}
		return super.onKeyDown(keyCode, event);
	}

	@Override
	public void onDestroy() {
		clearReconnectState();
		disconnect();
		if (!isRemoteClient) {
			stopServer();
		}
		super.onDestroy();
		// System.exit(0);
	}

	public void addView(View v) {
		topView.addView(v);
	}

	public void nosplash() {
		if (splash != null)
			splash.setVisibility(View.INVISIBLE);
	}

	public void splash() {
		if (splash != null)
			splash.setVisibility(View.VISIBLE);
	}

	protected void alert(String title, String message) {
		new AlertDialog.Builder(this).setTitle(title).setMessage(message).setPositiveButton(android.R.string.ok, (dialog, whichButton) -> dialog.dismiss()).show();
	}

	static final int MESSAGE_EVENT = 0;
	static final int MESSAGE_LOSTCONNECTION = 1;

	@Override
	public void debug(String s) {
		if (DEBUGGING)
			Log.d("Androminion", s);
	}

	@Override
	public boolean handle(Event e) {
		if (!readyForMessages) { // This if false if we expect to be using
									// doWait or get_ts. Then we must return
									// false here so the message is forwarded
									// there.
			return false;
		}
		Message m = Message.obtain(mHandler, MESSAGE_EVENT, e);
		mHandler.sendMessage(m);
		return true;
	}

	final Handler mHandler = new Handler(Looper.myLooper()) {
		@Override
		public void handleMessage(Message msg) {

			if (msg.what == MESSAGE_LOSTCONNECTION) {
				lostConnection();
				return;
			}
			if (msg.what != MESSAGE_EVENT)
				return;
			Event e = (Event) msg.obj;
			debug("Handling message: " + e.toString());
			boolean ack = false;

			switch (e.t) {
			// FROM RADIO --
			// startup
			case GAMESTATS:
				clearReconnectState();
				splash();
				disconnect();
				handshake(e);
				break;

			case NEWGAME:
				NewGame ng = e.o.ng;
				splash();

				saveLastCards(ng.cards, ng.druidBoons);
				gt.newGame(ng.cards, ng.players, ng.druidBoons, ng.wayOfTheMouseCard);
				gameRunning = true;
				invalidateOptionsMenu();

				// for (int i=0; i < ng.cards.length - 1; i++) {
				// for (int j=i+1; j < ng.cards.length; j++) {
				// if (ng.cards[i].name.compareTo(ng.cards[j].name) > 0) {
				// MyCard mc = ng.cards[j];
				// ng.cards[j] = ng.cards[i];
				// ng.cards[i] = mc;
				// }
				// }
				// }
				/* TODO frr */
				// Event event = new
				// Event(Event.EType.CARDRANKING).setObject(new
				// EventObject(ng));
				// put(event);

				// PreferenceManager.getDefaultSharedPreferences(top).registerOnSharedPreferenceChangeListener(gt);
				break;

			// during game
			case CHAT: // received chat message
				HapticFeedback.vibrate(top, AlertType.CHAT);
				Toast.makeText(top, e.s, Toast.LENGTH_LONG).show();
				break;

			case INFORM: // received inform message
				String s;
				if (e.s != null) {
					s = e.s;
					if (e.s.equals("TRASHED")) {
						s = getString(R.string.trashed);
					}
				} else {
					s = "%1$s";
				}
				String inform = Strings.format(s, Strings.getCardName(e.c));
				Toast.makeText(top, inform, Toast.LENGTH_LONG).show();
				break;

			case CARDOBTAINED: // a player got a card
				setStatus(e.setString(gt.cardObtained(e.i, e.s)));
				// ack = true;
				break;

			case CARDTRASHED: // a player trashed a card
				setStatus(e.setString(gt.cardTrashed(e.i, e.s)));
				// ack = true;
				break;

			case CARDREVEALED: // a player revealed a card
				setStatus(e.setString(gt.cardRevealed(e.i, e.s)));
				// ack = true;
				break;

			case STATUS: // RemotePlayer sent us the current status of the game,
							// which we update
				setStatus(e);
				// ack = true;
				break;

			case GETCARD: // RemotePlayer wants us to choose a card and send an
							// EType.CARD event back
				gt.selectCard(e.o.sco, e.s, e.i, e.b);
				break;

			case GETOPTION: // RemotePlayer wants us to choose an option (like
							// the old GETSTRING, but we have to figure out the
							// strings first)
				gt.selectOption(e);
				break;

			case GETBOOLEAN:
				gt.selectBoolean(e.c, e.o.os);
				break;

			case ORDERCARDS:
				gt.orderCards(e.o.is);
				break;

			// FROM DIALOGS --
			case HELLO: // received from JoinGameDialog; connect to standard
						// port (which would be VDomServer)
				startGame(port);
				break;

			case JOINGAME: // received from JoinGameDialog; connect to received
							// port (would be a RemotePlayer instance)
				name = e.s;
				startGame(e.i);
				break;

			case SETHOST:
				if (e.s != null)
					host = e.s;
				if (e.i > 0)
					port = e.i;
				startGame(port);
				break;

			case STARTGAME: // Sent from GameActivity to itself to connect to
							// VDomServer
				clearReconnectState();
				if (!isRemoteClient) {
					host = DEFAULT_HOST;
					port = DominionServer.getConfiguredPort(top);
					final Event startEvent = e;
					final int targetPort = port;
					ensureLocalServerAndRun(targetPort, new Runnable() {
						@Override
						public void run() {
							if (start(targetPort))
								put(startEvent);
						}
					});
				} else if (start(port)) {
					put(e);
				}
				break;

			// Whenever the user made a choice and sent this to GameTable (or
			// various prompting dialogs), we receive it here.
			// and send it on to RemotePlayer
			case SAY:
			case CARD:
			case CARDORDER:
			case OPTION:
			case BOOLEAN:
				put(e);
				break;

			case ACHIEVEMENT: // got an achievement
				gt.achieved(e.s);
				ack = true;
				break;

			case DEBUG: // write something to debug log
				debug(e.s);
				break;

			case DISCONNECT: // lost connection; sent by Comms
				if (!gotQuit)
					lostConnection();
				break;

			case QUIT: // Server quit us
				gotQuit = true;
				clearReconnectState();
				disconnect();
				invalidateOptionsMenu();
				break;
			case GETNAME:
				break;
			case GETSERVER:
				break;
			case KILLSENDER:
				break;
			case PING:
				break;
			case PONG:
				break;
			case SERVER:
				break;
			case SETNAME:
				break;
			case SLEEP:
				break;
			case Success:
				break;
			default:
				break;
			}
			if (ack)
				put(new Event(EType.Success));
		}

		/**
		 * Could eventually skip setting the bar titles over and over again for
		 * better performance, but works
		 * 
		 * @param e
		 */
		private void setStatus(Event e) {
			GameStatus gs = e.o.gs;
			gt.setStatus(gs, e.o.os, e);
			if (gs != null && gs.isFinal) {
				gotQuit = true;
				clearReconnectState();
				gameRunning = false;
				invalidateOptionsMenu();
			}
			String name = gt.getPlayerAdapter().getItem(gs.whoseTurn).name;
			String subtitle = buildHintString(gs, e.s, e.b);
			ActionBar bar = getSupportActionBar();
			if (bar == null) {
				miniactionbar.setText(name + ": " + subtitle);
			} else {
				bar.setSubtitle(subtitle);
				bar.setTitle(getResources().getString(R.string.currentplayer) + ": " + name);
			}
		}

		/**
		 * This is just a quick try, duplicate to code in TurnView. Should be
		 * fixed sooner or later...
		 * 
		 * @param gs
		 * @param s
		 * @param newTurn
		 * @return
		 */
		private String buildHintString(GameStatus gs, String s, boolean newTurn) {

			String actions;
			if (gs.turnStatus[0] == 1)
				actions = top.getString(R.string.action_single, "" + gs.turnStatus[0]);
			else if (gs.turnStatus[0] == 0)
				actions = top.getString(R.string.action_zero, "" + gs.turnStatus[0]);
			else
				actions = top.getString(R.string.action_multiple, "" + gs.turnStatus[0]);
			String buys;
			if (gs.turnStatus[1] == 1)
				buys = top.getString(R.string.buy_single, "" + gs.turnStatus[1]);
			else if (gs.turnStatus[1] == 0)
				buys = top.getString(R.string.buy_zero, "" + gs.turnStatus[1]);
			else
				buys = top.getString(R.string.buy_multiple, "" + gs.turnStatus[1]);

			String coinStr = "" + gs.turnStatus[2];
			if (gs.potions == 1) {
				coinStr += top.getString(R.string.potion_cost_initial); // "p"
			} else if (gs.potions > 1) {
				coinStr += top.getString(R.string.potion_cost_initial) + gs.potions;
			}

			String coinsStr;
			if (gs.turnStatus[2] == 0)
				coinsStr = top.getString(R.string.coin_zero, "" + coinStr);
			else if (gs.turnStatus[2] == 1)
				coinsStr = top.getString(R.string.coin_single, "" + coinStr);
			else
				coinsStr = top.getString(R.string.coin_multiple, "" + coinStr);

			coinsStr = Strings.replaceCoinsString(coinsStr);

			String baseStr = top.getString(R.string.actions_buys_coins, actions, buys, coinsStr);
			List<String> durationAttacks = new ArrayList<String>();
			List<String> attackStates = new ArrayList<String>();
			List<String> hintStringParts = new ArrayList<String>();
			hintStringParts.add(baseStr);

			if (gs.swampHagAttacks == 1) {
				durationAttacks.add(top.getString(R.string.SwampHagAttacks_single, gs.swampHagAttacks));
			} else if (gs.swampHagAttacks >= 2) {
				durationAttacks.add(top.getString(R.string.SwampHagAttacks_multiple, gs.swampHagAttacks));
			}
			if (gs.hauntedWoodsAttacks) {
				durationAttacks.add(top.getString(R.string.HauntedWoodsAttacks));
			}
			if (gs.enchantressAttacks) {
				durationAttacks.add(top.getString(R.string.EnchantressAttacks));
			}
			if (gs.gatekeeperAttacks) {
				durationAttacks.add(top.getString(R.string.GatekeeperAttacks));
			}
			if (gs.deluded) {
				attackStates.add(top.getString(R.string.DeludedStateEffect));
			}
			if (gs.envious) {
				attackStates.add(top.getString(R.string.EnviousStateEffect));
			}
			if (!durationAttacks.isEmpty())
				hintStringParts.add(TextUtils.join(", ", durationAttacks));
			if (!attackStates.isEmpty())
				hintStringParts.add(TextUtils.join(", ", attackStates));
			return TextUtils.join("\n", hintStringParts);
		}
	};

	private void saveLastCards(MyCard[] cards, List<Card> druidBoons) {
		SharedPreferences prefs;
		prefs = PreferenceManager.getDefaultSharedPreferences(top);
		SharedPreferences.Editor edit = prefs.edit();
		edit.putInt("LastCardCount", cards.length);

		int i = 0;
		for (MyCard c : cards) {
			// TODO: skip non-kingdom cards (but include shelters? &&
			// colony/plat && landmarks && events)
			edit.putString("LastCard" + i++, (c.isBane ? Game.BANE : "") + (c.isWayOfTheMouseCard ? Game.WAY_OF_THE_MOUSE : "") + (c.isObeliskCard ? Game.OBELISK : "") + (c.isBlackMarket ? Game.BLACKMARKET : "") + c.originalSafeName);
		}
		i = 0;
		if (druidBoons != null && druidBoons.size() > 0) {
			edit.putInt("LastDruidBoonCount", druidBoons.size());
			for (Card c : druidBoons) {
				edit.putString("LastDruidBoon" + i++, Game.DRUID_BOON + c.getSafeName());
			}
		} else {
			edit.putInt("LastDruidBoonCount", 0);
		}

		edit.commit();
	}

	private void disconnect() {
		if (comm != null)
			comm.stop();
		comm = null;

		gameRunning = false;
	}

	private boolean connect(int p) {
		disconnect();
		gotQuit = false;

		try {
			comm = new Comms(this, host, p);
			debug("New Comms connected to " + host + " on port " + p);
			return true;
		} catch (StreamCorruptedException e) {
			alert(getString(R.string.connection_failed), getString(R.string.stream_corrupted));
			e.printStackTrace();
		} catch (UnknownHostException e) {
			alert(getString(R.string.connection_failed), getString(R.string.unknown_host));
		} catch (SocketException e) {
			alert(getString(R.string.connection_failed), getString(R.string.network_unreachable));
		} catch (IOException e) {
			alert(getString(R.string.connection_failed), getString(R.string.io_error));
			e.printStackTrace();
		}
		return false;
	}

	private void lostConnection() {
		disconnect();
		if (gotQuit || isFinishing()) {
			return;
		}
		if (lastGamePort > 0) {
			if (activityPaused) {
				pendingReconnect = true;
				return;
			}
			attemptAutoReconnect();
			return;
		}
		showReconnectDialog();
	}

	private void attemptAutoReconnect() {
		if (reconnecting || gotQuit || isFinishing() || lastGamePort <= 0) {
			return;
		}
		reconnecting = true;
		final int gen = ++reconnectGeneration;
		final int targetGamePort = lastGamePort;

		new Thread(new Runnable() {
			@Override
			public void run() {
				// Give RemotePlayer a brief moment to reopen its listener socket after disconnect
				try {
					Thread.sleep(600);
				} catch (InterruptedException ignored) {}
				runOnUiThread(new Runnable() {
					@Override
					public void run() {
						reconnecting = false;
						if (gen != reconnectGeneration || gotQuit || isFinishing() || gameRunning || comm != null || lastGamePort <= 0) {
							return;
						}
						if (activityPaused) {
							pendingReconnect = true;
							return;
						}
						startGame(targetGamePort);
					}
				});
			}
		}, "GameActivity-AutoReconnect").start();
	}

	private void showReconnectDialog() {
		if (isFinishing()) return;
		new AlertDialog.Builder(this)
				.setTitle(R.string.connection_failed)
				.setMessage("Connection lost. Tap OK to reconnect.")
				.setPositiveButton(android.R.string.ok, (dialog, which) -> {
					dialog.dismiss();
					attemptAutoReconnect();
				})
				.setNegativeButton(android.R.string.cancel, (dialog, which) -> dialog.dismiss())
				.show();
	}

	private void put(Event e) {
		/*
		 * The following try/catch block is made obsolete by the addition of
		 * sendErrorHandler to the EventHandler-interface.
		 * 
		 * except it isn't: still getting NullPointerExceptions here [ 8/21/12 ]
		 */

		// maybe this will help?
		if (comm == null) {
			int reconnectPort = (lastGamePort > 0) ? lastGamePort : port;
			if (!connect(reconnectPort)) {
				lostConnection();
				return;
			}
		}
		// try {
		comm.put_ts(e);
		// } catch (Exception e1) {
		// lostConnection();
		// }
	}

	@Override
	public void sendErrorHandler(Exception e) {
		// need to asynchronously tell the UI-thread to call lostConnection().
		Message m = Message.obtain(mHandler, MESSAGE_LOSTCONNECTION);
		mHandler.sendMessage(m);
	}

	private boolean start(int p) {
		if (!connect(p))
			return false;

		return true;
	}

	// private void saveHostPort() {
	// SharedPreferences prefs;
	// prefs = PreferenceManager.getDefaultSharedPreferences(top);
	//
	// SharedPreferences.Editor edit = prefs.edit();
	// edit.putString("host", host);
	// edit.putInt("port", port);
	// edit.commit();
	// }

	/**
	 * Connect to a VDomServer <b>or</b> a RemotePlayer instance.
	 * 
	 * Here we disconnect from wherever we were connected before, connect to
	 * host (host is the class variable) at port p and send it HELLO, on which
	 * RemotePlayer responds (ideally) with NEWGAME, VDomServer with GAMESTATS
	 * 
	 * @param p
	 *            port to connect to
	 */
	private void startGame(int p) {

		try {
			if (!connect(p))
				return;
			// Toast.makeText(top, "Loading game...",
			// Toast.LENGTH_SHORT).show();

			/*
			 * put(new Event(EType.GETSERVER)); Event e = comm.get(); if (e ==
			 * null) throw (new IOException()); if (e.t == EType.SERVER) {
			 * serverName = name; serverHost = e.s; serverPort = e.i; } else
			 * throw (new IOException());
			 */
			// serverName = name;
			// serverHost = getLocalIpAddress();
			// serverPort = DEFAULT_PORT;

			readyForMessages = false; // HACK
			Event e;
			try {
				put(new Event(EType.HELLO).setString(name));
				e = comm.doWait(); // Wait for response within timeout
			} finally {
				readyForMessages = true;
			}

			if (e == null) {
				throw new IOException("No response received. Expected " + EType.GAMESTATS + " or " + EType.NEWGAME);
			}

			if (e.t == EType.GAMESTATS || e.t == EType.NEWGAME) {
				if (e.t == EType.NEWGAME) {
					lastGamePort = p;
				}
				Message m = Message.obtain(mHandler, MESSAGE_EVENT, e);
				mHandler.handleMessage(m);
			} else {
				throw new IOException("Unknown response received. Event was " + e);
			}
			if (comm == null) { // This is the case when we connect to
								// VDomServer
				return;
			}
			while ((e = comm.poll()) != null) {
				handle(e);
			}

		} catch (final IOException e) {
			readyForMessages = true;
			if (lastGamePort > 0 && !gotQuit) {
				showReconnectDialog();
			} else {
				alert("Connection failed!", "Reported error was: " + e.getLocalizedMessage());
			}
		}
	}

	public String getLocalIpAddress() {
		try {
			for (Enumeration<NetworkInterface> en = NetworkInterface.getNetworkInterfaces(); en.hasMoreElements();) {
				NetworkInterface intf = en.nextElement();
				for (Enumeration<InetAddress> enumIpAddr = intf.getInetAddresses(); enumIpAddr.hasMoreElements();) {
					InetAddress inetAddress = enumIpAddr.nextElement();
					if (!inetAddress.isLoopbackAddress()) {
						return inetAddress.getHostAddress().toString();
					}
				}
			}
		} catch (SocketException ex) {
			Log.e("DroidServer", ex.toString());
		}
		return null;
	}

	/**
	 * 
	 * @param e
	 *            GAMESTATS event
	 */
	protected void handshake(Event e) {
		if (e.b) // true if the game is started
			new JoinGameDialog(top, e);
		else
			startNewGame(e);
	}

	protected void startNewGame(Event e) {
		clearReconnectState();
		gotQuit = true;

		Intent i = new Intent(this, StartGameActivity.class);
		if (getIntent().hasExtra("cards")) {
			i.putExtras(getIntent());
		}
		activityResultLauncher.launch(i);
		// new StartGameDialog(top, e, MULTIPLAYER, cardsPassedInExtras);
	}
}
