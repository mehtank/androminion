package com.mehtank.androminion.server;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.Enumeration;

import com.mehtank.androminion.ui.Strings;
import com.mehtank.androminion.util.ThemeSetter;
import com.vdom.core.VDomServer;
import com.vdom.players.VDomPlayerChuck;
import com.vdom.players.VDomPlayerDrew;
import com.vdom.players.VDomPlayerEarl;
import com.vdom.players.VDomPlayerGrandmaster;
import com.vdom.players.VDomPlayerMary;
import com.vdom.players.VDomPlayerPatrick;
import com.vdom.players.VDomPlayerSarah;

import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.IBinder;
import android.util.Log;

import androidx.preference.PreferenceManager;

public class DominionServer extends Service {
    private static final String TAG = "DominionServer";

    VDomServer vds;
    private final static String stopped = "Server stopped";

    public static int getConfiguredPort(Context context) {
        if (context == null) return VDomServer.DEFAULT_PORT;
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        try {
            int p = Integer.parseInt(prefs.getString("server_port", String.valueOf(VDomServer.DEFAULT_PORT)).trim());
            if (p >= 1024 && p <= 65535) return p;
        } catch (NumberFormatException ignored) {
        }
        return VDomServer.DEFAULT_PORT;
    }

    public static int getConfiguredBasePort(Context context) {
        if (context == null) return 2255;
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        try {
            int p = Integer.parseInt(prefs.getString("remote_base_port", "2255").trim());
            if (p >= 1024 && p <= 65535) return p;
        } catch (NumberFormatException ignored) {
        }
        return 2255;
    }

    public static boolean isServerRunning() {
        return VDomServer.me != null && VDomServer.me.getPort() > 0;
    }

    public static int getRunningPort() {
        return VDomServer.me != null ? VDomServer.me.getPort() : 0;
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        startOrRestartVDomServer();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        int desiredPort = getConfiguredPort(this);
        if (vds == null || vds.getPort() == 0 || vds.getPort() != desiredPort) {
            startOrRestartVDomServer();
        }
        return START_NOT_STICKY;
    }

    private void startOrRestartVDomServer() {
        int configuredPort = getConfiguredPort(this);
        int configuredBasePort = getConfiguredBasePort(this);

        if (vds != null) {
            if (vds.getPort() == configuredPort) {
                return;
            }
            try {
                vds.quit();
            } catch (Exception ignored) {
            }
            vds = null;
        }

        ThemeSetter.setLanguage(this);
        Strings.initContext(this);

        VDomServer.setServerPort(configuredPort);
        VDomServer.setRemoteBasePort(configuredBasePort);
        VDomServer.main(new String[]{
                "Drew (AI)", VDomPlayerDrew.class.getName(),
                "Earl (AI)", VDomPlayerEarl.class.getName(),
                "Mary (AI)", VDomPlayerMary.class.getName(),
                "Chuck (AI)", VDomPlayerChuck.class.getName(),
                "Sarah (AI)", VDomPlayerSarah.class.getName(),
                "Patrick (AI)", VDomPlayerPatrick.class.getName(),
                "Grandmaster (AI)", VDomPlayerGrandmaster.class.getName(),
                // "-debug"
        });
        vds = VDomServer.me;
    }

    @Override
    public void onDestroy() {
        if (vds != null)
            try {
                vds.quit();
            } catch (NullPointerException e) {
                // whatever.
            }
        vds = null;
        super.onDestroy();
    }

    String test() {
        if (vds == null)
            return stopped;

        int port = vds.getPort();
        if (port == 0)
            return stopped;

        String host = getLocalIpAddress();
        return "Server started on " + (host == null ? "localhost" : host) + ":" + port;
    }

    public String getLocalIpAddress() {
        return getLocalIpAddressStatic();
    }

    public static String getLocalIpAddressStatic() {
        String fallback = null;
        try {
            for (Enumeration<NetworkInterface> en = NetworkInterface.getNetworkInterfaces();
                 en != null && en.hasMoreElements();) {
                NetworkInterface intf = en.nextElement();
                if (!intf.isUp() || intf.isLoopback()) continue;
                String ifName = intf.getName() != null ? intf.getName().toLowerCase() : "";
                for (Enumeration<InetAddress> enumIpAddr = intf.getInetAddresses();
                     enumIpAddr.hasMoreElements();) {
                    InetAddress inetAddress = enumIpAddr.nextElement();
                    if (inetAddress.isLoopbackAddress() || inetAddress.isLinkLocalAddress()) continue;
                    String addr = inetAddress.getHostAddress();
                    if (inetAddress instanceof Inet4Address) {
                        if (ifName.startsWith("wlan") || ifName.startsWith("eth") || ifName.startsWith("ap")) {
                            return addr;
                        }
                        if (fallback == null) {
                            fallback = addr;
                        }
                    }
                }
            }
        } catch (SocketException ex) {
            Log.e(TAG, ex.toString());
        }
        return fallback;
    }

}
