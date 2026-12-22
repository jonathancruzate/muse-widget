package com.jonathancruzate.metamusewidget;

import android.content.ComponentName;
import android.content.Context;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;
import android.os.IBinder;
import android.os.Parcel;
import android.util.Log;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import rikka.shizuku.Shizuku;

/**
 * ShizukuBoost: v5.5.0 optional Shizuku boost tier, suite pattern
 * from Muse Device Assistance v1.57.0
 * (docs/v5.5.0-shizuku-boost-2026-12-22.md).
 *
 * Verdict for this app: detection and status only. Every Launcher
 * Pack action is already an intent, a RemoteViews update, a QS
 * tile, or a user-granted read (calendar, Health Connect sleep).
 * Shell identity gains none of those anything honest: input
 * injection and force-stop are not launcher jobs, and using shell
 * to grant this app its own calendar or health access would
 * bypass the user-grant design those features deliberately use.
 * So the boost surface is the quiet status line in the setup
 * wizard, the one-tap grant REQUEST when Shizuku is installed and
 * running but ungranted, and one narrow ping verb through
 * BoostUserService that proves a granted lane end to end and
 * reports the shell uid. No generic shell passthrough, ever.
 *
 * Optional only: absent Shizuku means a quiet "Boost: off" line,
 * no prompt, no nag, and zero behavior change. The app never
 * grants itself access; the grant is Jonathan's tap in Shizuku
 * (or his ADB grant), the button only requests.
 */
public final class ShizukuBoost {
    private ShizukuBoost() {}

    public static final String SHIZUKU_PKG = "moe.shizuku.privileged.api";
    static final String TAG = "MuseWidgetBoost";

    // ---- detection ----------------------------------------------------

    public static final class State {
        public boolean installed;
        public boolean running;
        public boolean granted;
        public String shizukuVersion = "";
        public int serverVersion = -1;
        public int uid = -1;
        public boolean boostOn() { return installed && running && granted; }
    }

    /** Live detection; never throws, never prompts. */
    public static State state(Context ctx) {
        State s = new State();
        try {
            s.shizukuVersion = ctx.getPackageManager()
                    .getPackageInfo(SHIZUKU_PKG, 0).versionName;
            s.installed = true;
        } catch (PackageManager.NameNotFoundException e) {
            return s;
        } catch (Exception ignored) {
            return s;
        }
        try {
            s.running = Shizuku.pingBinder();
        } catch (Exception ignored) {
            s.running = false;
        }
        if (s.running) {
            try {
                s.granted = Shizuku.checkSelfPermission()
                        == PackageManager.PERMISSION_GRANTED;
            } catch (Exception ignored) {}
            try { s.serverVersion = Shizuku.getVersion(); }
            catch (Exception ignored) {}
            try { s.uid = Shizuku.getUid(); }
            catch (Exception ignored) {}
        }
        return s;
    }

    public static String statusText(Context ctx) {
        State s = state(ctx);
        return "shizuku installed=" + s.installed
                + " running=" + s.running
                + " granted=" + s.granted
                + " boost_on=" + s.boostOn()
                + (s.shizukuVersion.isEmpty() ? ""
                        : " shizuku_version=" + s.shizukuVersion)
                + " server_version=" + s.serverVersion
                + " uid=" + s.uid;
    }

    /** UI text for the setup wizard Boost row. Quiet when absent. */
    public static String uiState(Context ctx) {
        State s = state(ctx);
        if (!s.installed) {
            return "Boost: off (Shizuku not installed, optional, "
                    + "everything works without it)";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Shizuku: installed ").append(s.shizukuVersion).append('\n');
        sb.append("Server: ").append(s.running ? "RUNNING" : "not running")
          .append('\n');
        sb.append("Access for this app: ")
          .append(s.granted ? "GRANTED" : "not granted").append('\n');
        sb.append("Boost: ").append(s.boostOn() ? "ON" : "off");
        if (s.running) {
            sb.append("\nServer version: ").append(s.serverVersion)
              .append(", uid: ").append(s.uid);
        }
        return sb.toString();
    }

    /**
     * One-tap grant REQUEST (the wizard button, shown only when
     * Shizuku is installed and running but ungranted). This only
     * asks; Jonathan approves in Shizuku. The app never grants
     * itself. Returns a typed reason when no request can be made.
     */
    public static String requestPermission(Context ctx) {
        State s = state(ctx);
        if (!s.installed) return "shizuku_not_installed";
        if (!s.running) return "shizuku_not_running";
        if (s.granted) return "already_granted";
        try {
            Shizuku.requestPermission(5501);
            Log.i(TAG, "permission requested from setup wizard");
            return null;
        } catch (Exception e) {
            return "request_failed:" + e.getClass().getSimpleName();
        }
    }

    // ---- ping verb (the whole boosted surface) -------------------------

    private static volatile IBinder serviceBinder;
    private static volatile boolean binding;
    private static CountDownLatch bindLatch;

    private static final ServiceConnection CONNECTION = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            serviceBinder = service;
            binding = false;
            CountDownLatch l = bindLatch;
            if (l != null) l.countDown();
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            serviceBinder = null;
            binding = false;
        }
    };

    private static IBinder service(Context ctx) {
        IBinder b = serviceBinder;
        if (b != null && b.isBinderAlive()) return b;
        serviceBinder = null;
        if (!state(ctx).boostOn()) return null;
        synchronized (ShizukuBoost.class) {
            b = serviceBinder;
            if (b != null && b.isBinderAlive()) return b;
            if (!binding) {
                binding = true;
                bindLatch = new CountDownLatch(1);
                try {
                    Shizuku.bindUserService(
                            new Shizuku.UserServiceArgs(new ComponentName(
                                    ctx.getPackageName(),
                                    BoostUserService.class.getName()))
                                    .daemon(false)
                                    .tag("widget-boost")
                                    .version(1)
                                    .processNameSuffix("boost"),
                            CONNECTION);
                } catch (Exception e) {
                    binding = false;
                    Log.i(TAG, "bind failed: "
                            + e.getClass().getSimpleName());
                    return null;
                }
            }
        }
        try {
            CountDownLatch l = bindLatch;
            if (l != null) l.await(5, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        b = serviceBinder;
        return (b != null && b.isBinderAlive()) ? b : null;
    }

    /**
     * Ping the UserService in Shizuku's shell process. Blocking;
     * call off the main thread. Returns the service detail
     * ("uid=2000 pid=... lane=shizuku") or a typed reason.
     */
    public static String ping(Context ctx) {
        State s = state(ctx);
        if (!s.boostOn()) {
            return "shizuku_unavailable: installed=" + s.installed
                    + " running=" + s.running + " granted=" + s.granted;
        }
        IBinder b = service(ctx);
        if (b == null) return "shizuku_unavailable: user service bind failed";
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            data.writeInterfaceToken(BoostUserService.DESCRIPTOR);
            if (!b.transact(BoostUserService.TX_PING, data, reply, 0)) {
                return "boost_call_failed: transact refused";
            }
            reply.readException();
            boolean ok = reply.readInt() == 1;
            String detail = reply.readString();
            return ok ? detail + " lane=shizuku" : "ping_failed: " + detail;
        } catch (Exception e) {
            serviceBinder = null;
            return "boost_call_failed:" + e.getClass().getSimpleName();
        } finally {
            data.recycle();
            reply.recycle();
        }
    }

    /**
     * Quiet status log for the launcher entry point, so the boost
     * state (and a granted ping) is verifiable over ADB logcat
     * without opening the wizard. No UI, no prompt.
     */
    public static void logStatus(final Context ctx) {
        try {
            Log.i(TAG, statusText(ctx));
            if (state(ctx).boostOn()) {
                final Context app = ctx.getApplicationContext();
                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        Log.i(TAG, "ping " + ping(app));
                    }
                }).start();
            }
        } catch (Exception ignored) {}
    }
}
