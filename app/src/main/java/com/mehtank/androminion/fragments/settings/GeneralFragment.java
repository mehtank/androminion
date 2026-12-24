package com.mehtank.androminion.fragments.settings;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;

import androidx.preference.EditTextPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.PreferenceManager;

import com.mehtank.androminion.R;
import com.mehtank.androminion.server.DominionServer;

public class GeneralFragment extends PreferenceFragmentCompat {
    @Override
    public void onCreatePreferences(Bundle bundle, String rootKey) {
        setPreferencesFromResource(R.xml.pref_general, rootKey);
        setupServerPreferences();
    }

    @Override
    public void onResume() {
        super.onResume();
        updateServerAddressSummary();
    }

    private void setupServerPreferences() {
        EditTextPreference portPref = findPreference("server_port");
        if (portPref != null) {
            portPref.setSummaryProvider(preference -> {
                String val = ((EditTextPreference) preference).getText();
                return getString(R.string.server_port_pref_summary) + " (" + (val != null ? val : "1251") + ")";
            });
            portPref.setOnPreferenceChangeListener((preference, newValue) -> {
                int port = parseValidPort(String.valueOf(newValue));
                if (port < 0) {
                    Toast.makeText(getContext(), R.string.server_invalid_port, Toast.LENGTH_SHORT).show();
                    return false;
                }
                restartServerWithNewPort();
                updateServerAddressSummary();
                return true;
            });
        }

        EditTextPreference basePortPref = findPreference("remote_base_port");
        if (basePortPref != null) {
            basePortPref.setSummaryProvider(preference -> {
                String val = ((EditTextPreference) preference).getText();
                return getString(R.string.remote_base_port_pref_summary) + " (" + (val != null ? val : "2255") + ")";
            });
            basePortPref.setOnPreferenceChangeListener((preference, newValue) -> {
                int port = parseValidPort(String.valueOf(newValue));
                if (port < 0) {
                    Toast.makeText(getContext(), R.string.server_invalid_port, Toast.LENGTH_SHORT).show();
                    return false;
                }
                return true;
            });
        }

        updateServerAddressSummary();
    }

    private int parseValidPort(String raw) {
        try {
            int p = Integer.parseInt(raw.trim());
            return (p >= 1024 && p <= 65535) ? p : -1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private void restartServerWithNewPort() {
        if (getContext() != null && DominionServer.isServerRunning()) {
            Intent intent = new Intent(getContext(), DominionServer.class);
            getContext().stopService(intent);
            getContext().startService(intent);
        }
    }

    private void updateServerAddressSummary() {
        Preference infoPref = findPreference("server_address_info");
        if (infoPref == null || getContext() == null) return;
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(getContext());
        int port = DominionServer.getConfiguredPort(getContext());
        String ip = DominionServer.getLocalIpAddressStatic();
        if (ip == null) ip = "localhost";
        if (DominionServer.isServerRunning()) {
            infoPref.setSummary(getString(R.string.server_status_running, ip, DominionServer.getRunningPort()));
        } else {
            infoPref.setSummary(ip + ":" + port + " — " + getString(R.string.server_status_stopped, port));
        }
    }
}