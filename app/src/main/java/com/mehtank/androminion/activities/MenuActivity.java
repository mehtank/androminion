package com.mehtank.androminion.activities;

import java.util.ArrayList;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.SharedPreferences.Editor;
import android.os.Bundle;
import android.text.Html;
import android.text.method.LinkMovementMethod;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.preference.PreferenceManager;

import com.mehtank.androminion.R;
import com.mehtank.androminion.fragments.StartGameFragment;
import com.mehtank.androminion.fragments.StartGameFragment.OnStartGameListener;
import com.mehtank.androminion.util.ThemeSetter;

/**
 * Start screen of the application, showing a menu.
 *
 */
public class MenuActivity extends AppCompatActivity implements
OnStartGameListener {
    private static final String TAG = "MenuActivity";

    private boolean mTwoColums = false; // Two-Column-Layout, possibly tablet
    private int mState = 0;

    ActivityResultLauncher<Intent> activityResultLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK) {
                    Intent data = result.getData();
                    Intent i = new Intent(MenuActivity.this, GameActivity.class);
                    i.putExtras(data);
                    startActivity(i);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeSetter.setTheme(this, true);
        ThemeSetter.setLanguage(this);
        PreferenceManager.setDefaultValues(this, R.xml.pref_general, false);
        PreferenceManager.setDefaultValues(this, R.xml.pref_game_rules, false);
        PreferenceManager.setDefaultValues(this, R.xml.pref_user_interface, false);
        PreferenceManager.setDefaultValues(this, R.xml.pref_logging_testing, false);

        // Fix so Androminion doesn't crash when updating
        SharedPreferences pref = PreferenceManager
                .getDefaultSharedPreferences(this);
        Log.d(TAG,
              "Theme is set to "
              + pref.getString("theme", "androminion-dark"));
        if (pref.getString("theme", getString(R.string.pref_theme_default)).equals("androminion")) {
            // Settings from previous Androminion version exist
            Log.d(TAG, "Resetting theme setting to default value");
            Editor editor = pref.edit();
            editor.remove("theme");
            editor.commit();
        }

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu);

        if (findViewById(R.id.fragment_content) != null) {
            mTwoColums = true;
            if (savedInstanceState == null
                || getSupportFragmentManager().findFragmentById(
                        R.id.fragment_content) == null) {
                getSupportFragmentManager().beginTransaction()
                        .add(R.id.fragment_content, createStartGameFragment())
                        .commit();
                mState = R.id.but_start;
            }
            if (savedInstanceState != null) {
                mState = savedInstanceState.getInt("mState");
            }
        }
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(this);
        if (!prefs.getString("LastVersion", "None").equals(getString(R.string.version))) {
            SharedPreferences.Editor edit = prefs.edit();
            edit.putString("LastVersion", getString(R.string.version));
            edit.commit();

            LayoutInflater inflator = LayoutInflater.from(getApplicationContext());
            View v = inflator.inflate(R.layout.fragment_whatsnew, null);
            TextView tv = (TextView) v.findViewById(R.id.whatsnew);
            tv.setText(Html.fromHtml(getString(R.string.whatsnew)));
            tv.setMovementMethod(LinkMovementMethod.getInstance());

            new AlertDialog.Builder(this)
                    .setView(v)
                    .setPositiveButton(android.R.string.ok, null)
                    .setTitle(R.string.app_name)
                    .create()
                    .show();
        }
    }

    private Fragment createStartGameFragment() {
        Fragment f = new StartGameFragment();
        if (getIntent().hasExtra("cards")) {
            f.setArguments(getIntent().getExtras());
        }
        return f;
    }

    @Override
    protected void onSaveInstanceState(Bundle savedInstanceState) {
        savedInstanceState.putInt("mState", mState);
        super.onSaveInstanceState(savedInstanceState);
    }

    public void onClickStartGame(View view) {
        if (mTwoColums) {
            if (mState != R.id.but_start) {
                mState = R.id.but_start;
                changeFragment(createStartGameFragment());
            }
        } else {
            Intent i = new Intent(this, StartGameActivity.class);
            if (getIntent().hasExtra("cards")) {
                i.putExtras(getIntent());
            }
            activityResultLauncher.launch(i);
        }
    }

    public void onClickStats(View view) {
        startActivity(new Intent(this, StatisticsActivity.class));
    }

    public void onClickSettings(View view) {
        startActivity(new Intent(this, SettingsActivity.class));
    }

    public void onClickAbout(View view) {
        startActivity(new Intent(this, AboutActivity.class));
    }

    public void onClickJoinGame(View view) {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(this);
        int defaultPort = com.mehtank.androminion.server.DominionServer.getConfiguredPort(this);
        LinearLayout vg = new LinearLayout(this);
        vg.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        vg.setPadding(pad, pad / 2, pad, pad / 2);

        final EditText name = new EditText(this);
        name.setSingleLine();
        name.setText(prefs.getString("name", GameActivity.DEFAULT_NAME));
        TextView nameView = new TextView(this);
        nameView.setText(getString(R.string.your_name));
        vg.addView(nameView);
        vg.addView(name);

        final EditText host = new EditText(this);
        host.setSingleLine();
        host.setText(prefs.getString("host", "localhost"));
        TextView hostView = new TextView(this);
        hostView.setText("\n" + getString(R.string.host));
        vg.addView(hostView);
        vg.addView(host);

        final EditText port = new EditText(this);
        port.setSingleLine();
        port.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        port.setText(prefs.getString("last_join_port", String.valueOf(defaultPort)));
        TextView portView = new TextView(this);
        portView.setText("\n" + getString(R.string.port));
        vg.addView(portView);
        vg.addView(port);

        new AlertDialog.Builder(this)
                .setView(vg)
                .setTitle(getString(R.string.enter_host_and_port))
                .setPositiveButton(android.R.string.ok, (dialog, id) -> {
                    String playerName = name.getText().toString().trim();
                    if (playerName.isEmpty()) playerName = GameActivity.DEFAULT_NAME;
                    String hostStr = host.getText().toString().trim();
                    if (hostStr.isEmpty()) hostStr = "localhost";
                    int portNum;
                    try {
                        portNum = Integer.parseInt(port.getText().toString().trim());
                        if (portNum < 1024 || portNum > 65535) throw new NumberFormatException();
                    } catch (NumberFormatException ex) {
                        android.widget.Toast.makeText(MenuActivity.this, R.string.server_invalid_port, android.widget.Toast.LENGTH_SHORT).show();
                        return;
                    }
                    prefs.edit()
                            .putString("name", playerName)
                            .putString("host", hostStr)
                            .putString("last_join_port", String.valueOf(portNum))
                            .apply();

                    Intent i = new Intent(MenuActivity.this, GameActivity.class);
                    i.putExtra("name", playerName);
                    i.putExtra("host", hostStr);
                    i.putExtra("port", portNum);
                    startActivity(i);
                })
                .setNegativeButton(android.R.string.cancel, null)
                .create()
                .show();
    }

    public void onClickServerConfig(View view) {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(this);
        int configuredPort = com.mehtank.androminion.server.DominionServer.getConfiguredPort(this);
        int configuredBasePort = com.mehtank.androminion.server.DominionServer.getConfiguredBasePort(this);
        String localIp = com.mehtank.androminion.server.DominionServer.getLocalIpAddressStatic();
        if (localIp == null) localIp = "localhost";

        LinearLayout vg = new LinearLayout(this);
        vg.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        vg.setPadding(pad, pad / 2, pad, pad / 2);

        TextView statusView = new TextView(this);
        if (com.mehtank.androminion.server.DominionServer.isServerRunning()) {
            statusView.setText(getString(R.string.server_status_running, localIp,
                    com.mehtank.androminion.server.DominionServer.getRunningPort()));
        } else {
            statusView.setText(getString(R.string.server_status_stopped, configuredPort));
        }
        vg.addView(statusView);

        TextView ipView = new TextView(this);
        ipView.setText("\n" + getString(R.string.server_local_ip) + " " + localIp);
        vg.addView(ipView);

        TextView portLabel = new TextView(this);
        portLabel.setText("\n" + getString(R.string.server_port_label));
        vg.addView(portLabel);
        final EditText portInput = new EditText(this);
        portInput.setSingleLine();
        portInput.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        portInput.setText(String.valueOf(configuredPort));
        vg.addView(portInput);

        TextView basePortLabel = new TextView(this);
        basePortLabel.setText("\n" + getString(R.string.server_base_port_label));
        vg.addView(basePortLabel);
        final EditText basePortInput = new EditText(this);
        basePortInput.setSingleLine();
        basePortInput.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        basePortInput.setText(String.valueOf(configuredBasePort));
        vg.addView(basePortInput);

        final android.widget.CheckBox mpCheck = new android.widget.CheckBox(this);
        mpCheck.setText(getString(R.string.server_enable_hosting));
        mpCheck.setChecked(prefs.getBoolean("enable_multiplayer", true));
        vg.addView(mpCheck);

        final String finalLocalIp = localIp;
        AlertDialog.Builder builder = new AlertDialog.Builder(this)
                .setTitle(R.string.server_config_menu)
                .setView(vg)
                .setPositiveButton(R.string.server_start_restart, (dialog, id) -> {
                    int newPort;
                    int newBasePort;
                    try {
                        newPort = Integer.parseInt(portInput.getText().toString().trim());
                        newBasePort = Integer.parseInt(basePortInput.getText().toString().trim());
                        if (newPort < 1024 || newPort > 65535 || newBasePort < 1024 || newBasePort > 65535) {
                            throw new NumberFormatException();
                        }
                    } catch (NumberFormatException ex) {
                        android.widget.Toast.makeText(MenuActivity.this, R.string.server_invalid_port, android.widget.Toast.LENGTH_SHORT).show();
                        return;
                    }
                    prefs.edit()
                            .putString("server_port", String.valueOf(newPort))
                            .putString("remote_base_port", String.valueOf(newBasePort))
                            .putBoolean("enable_multiplayer", mpCheck.isChecked())
                            .apply();

                    Intent srv = new Intent(MenuActivity.this, com.mehtank.androminion.server.DominionServer.class);
                    stopService(srv);
                    startService(srv);
                    android.widget.Toast.makeText(MenuActivity.this,
                            getString(R.string.server_started_toast, finalLocalIp, newPort),
                            android.widget.Toast.LENGTH_LONG).show();
                })
                .setNeutralButton(R.string.server_stop, (dialog, id) -> {
                    stopService(new Intent(MenuActivity.this, com.mehtank.androminion.server.DominionServer.class));
                    android.widget.Toast.makeText(MenuActivity.this, R.string.server_stopped_toast, android.widget.Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(android.R.string.cancel, null);

        builder.create().show();
    }

    private void changeFragment(Fragment newFragment) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_content, newFragment).commit();
    }

    @Override
    public void onStartGameClick(ArrayList<String> values) {
        Intent i = new Intent(this, GameActivity.class);
        i.putStringArrayListExtra("command", values);
        startActivity(i);
    }

    @Override
    public void onResume() {
        super.onResume();
        ThemeSetter.setTheme(this, true);
        ThemeSetter.setLanguage(this);
    }
}
