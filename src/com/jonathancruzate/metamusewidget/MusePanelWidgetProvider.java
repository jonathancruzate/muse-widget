package com.jonathancruzate.metamusewidget;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.SizeF;
import android.view.View;
import android.widget.RemoteViews;

import java.util.HashMap;
import java.util.Map;

/**
 * The Muse panel as a home-screen widget (v4.8.0), rendering
 * local content only since the panel data lane was deleted on
 * 2026-12-15 at Jonathan's order (the lane itself was retired
 * 2026-11-29): greeting and date from the clock, Up Next from
 * the calendar, house mode from the Device Assistance context
 * snapshot, media and sleep lines where they fit. No
 * endpoint, no feed, no network fetch.
 *
 * A provider beside the frozen search-bar widget (that
 * provider, its layout, and its widget-info stay
 * byte-identical; nothing here touches them).
 *
 * <ul>
 *   <li>Refresh lanes: a self-scheduled alarm chain (every
 *       update arms the next refresh about 15 minutes out via
 *       {@code setAndAllowWhileIdle}, so greeting, date, Up
 *       Next and house age stay honest through Doze), the
 *       30-minute {@code updatePeriodMillis} floor as
 *       backstop, the in-widget Refresh affordance (a
 *       broadcast back to this provider), and {@link #poke}
 *       from Device Assistance context broadcasts.</li>
 *   <li>Size-adaptive: on API 31+ the three density layouts
 *       ship as one responsive RemoteViews (SizeF
 *       breakpoints); below 31 the density is picked from the
 *       widget options, and {@code onAppWidgetOptionsChanged}
 *       re-picks on resize.</li>
 *   <li>Styling: One UI focus-block cards with the app palette
 *       by default; on API 31+ the card fill comes from the
 *       Material You system neutral tones (drawable-v31
 *       variants) and the accent tint resolves from the
 *       framework dynamic accent. Below 31 the app palette is
 *       the fallback.</li>
 * </ul>
 *
 * Layout law (the render-guard rule): these layouts contain
 * ONLY RemoteViews-supported view classes, no plain View,
 * ever. Tapping anywhere opens MusePanelActivity; Up Next
 * appears only when the calendar permission is already
 * granted (a widget cannot ask, so it degrades silently
 * without it).
 */
public class MusePanelWidgetProvider extends AppWidgetProvider {

    /** The Refresh affordance's broadcast action. */
    public static final String ACTION_REFRESH =
            "com.jonathancruzate.metamusewidget.action.PANEL_WIDGET_REFRESH";

    private static final long REFRESH_INTERVAL_MS = 15L * 60L * 1000L;
    private static final int REQUEST_REFRESH_ALARM = 6000;

    private static final int DENSITY_COMPACT = 0;
    private static final int DENSITY_MEDIUM = 1;
    private static final int DENSITY_FULL = 2;

    private static final SizeF BP_MEDIUM = new SizeF(170, 120);
    private static final SizeF BP_FULL = new SizeF(250, 240);

    /**
     * Ask for a widget refresh, for example after a Device
     * Assistance house-mode context broadcast. Rides the
     * standard APPWIDGET_UPDATE broadcast so rendering stays
     * on the single path.
     */
    public static void poke(Context ctx) {
        AppWidgetManager mgr = AppWidgetManager.getInstance(ctx);
        int[] ids = mgr.getAppWidgetIds(
                new ComponentName(ctx, MusePanelWidgetProvider.class));
        if (ids.length == 0) return;
        Intent intent = new Intent(ctx, MusePanelWidgetProvider.class);
        intent.setAction(AppWidgetManager.ACTION_APPWIDGET_UPDATE);
        intent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids);
        ctx.sendBroadcast(intent);
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        if (ACTION_REFRESH.equals(intent.getAction())) {
            AppWidgetManager mgr = AppWidgetManager.getInstance(context);
            int[] ids = mgr.getAppWidgetIds(
                    new ComponentName(context, MusePanelWidgetProvider.class));
            if (ids.length > 0) onUpdate(context, mgr, ids);
        }
    }

    /**
     * Arm the next self-scheduled refresh. Every update path
     * funnels through onUpdate, so arming here keeps the chain
     * alive; re-arming with the same PendingIntent replaces
     * the previous alarm rather than stacking a new one.
     */
    private static void scheduleNextRefresh(Context ctx) {
        AlarmManager alarms =
                (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        if (alarms == null) return;
        Intent intent = new Intent(ctx, MusePanelWidgetProvider.class);
        intent.setAction(ACTION_REFRESH);
        PendingIntent pi = PendingIntent.getBroadcast(ctx,
                REQUEST_REFRESH_ALARM, intent,
                PendingIntent.FLAG_UPDATE_CURRENT
                        | PendingIntent.FLAG_IMMUTABLE);
        alarms.setAndAllowWhileIdle(
                AlarmManager.ELAPSED_REALTIME_WAKEUP,
                SystemClock.elapsedRealtime() + REFRESH_INTERVAL_MS, pi);
    }

    /** Stop the refresh chain when the last panel widget goes away. */
    private static void cancelRefresh(Context ctx) {
        AlarmManager alarms =
                (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        if (alarms == null) return;
        Intent intent = new Intent(ctx, MusePanelWidgetProvider.class);
        intent.setAction(ACTION_REFRESH);
        PendingIntent pi = PendingIntent.getBroadcast(ctx,
                REQUEST_REFRESH_ALARM, intent,
                PendingIntent.FLAG_UPDATE_CURRENT
                        | PendingIntent.FLAG_IMMUTABLE);
        alarms.cancel(pi);
    }

    @Override
    public void onEnabled(Context context) {
        scheduleNextRefresh(context);
    }

    @Override
    public void onDisabled(Context context) {
        cancelRefresh(context);
    }

    @Override
    public void onUpdate(Context context, AppWidgetManager manager,
                         int[] appWidgetIds) {
        PanelLocalData.cleanupLegacyLaneState(context);
        scheduleNextRefresh(context);
        for (int id : appWidgetIds) {
            render(context, manager, id);
        }
    }

    @Override
    public void onAppWidgetOptionsChanged(Context context,
                                          AppWidgetManager manager,
                                          int appWidgetId,
                                          Bundle newOptions) {
        scheduleNextRefresh(context);
        render(context, manager, appWidgetId);
    }

    // ---- Rendering ----

    private void render(Context ctx, AppWidgetManager manager, int id) {
        RemoteViews views;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Map<SizeF, RemoteViews> bySize = new HashMap<>();
            bySize.put(new SizeF(0, 0),
                    buildViews(ctx, DENSITY_COMPACT, id));
            bySize.put(BP_MEDIUM, buildViews(ctx, DENSITY_MEDIUM, id));
            bySize.put(BP_FULL, buildViews(ctx, DENSITY_FULL, id));
            views = new RemoteViews(bySize);
        } else {
            views = buildViews(ctx, densityForOptions(manager, id), id);
        }
        manager.updateAppWidget(id, views);
    }

    /** Pre-31 density pick from the widget's current options. */
    private int densityForOptions(AppWidgetManager manager, int id) {
        Bundle opts = manager.getAppWidgetOptions(id);
        int w = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, 0);
        if (w <= 0) {
            w = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0);
        }
        int h = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0);
        if (h <= 0) {
            h = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 0);
        }
        if (w >= BP_FULL.getWidth() && h >= BP_FULL.getHeight()) {
            return DENSITY_FULL;
        }
        if (h >= BP_MEDIUM.getHeight()) return DENSITY_MEDIUM;
        return DENSITY_COMPACT;
    }

    private RemoteViews buildViews(Context ctx, int density, int id) {
        int layout = density == DENSITY_FULL
                ? R.layout.widget_panel_full
                : density == DENSITY_MEDIUM
                        ? R.layout.widget_panel_medium
                        : R.layout.widget_panel_compact;
        RemoteViews views = new RemoteViews(ctx.getPackageName(), layout);

        // The whole widget opens the panel.
        Intent open = new Intent(ctx, MusePanelActivity.class);
        open.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        views.setOnClickPendingIntent(R.id.panel_root,
                PendingIntent.getActivity(ctx, 4000 + id, open,
                        PendingIntent.FLAG_UPDATE_CURRENT
                                | PendingIntent.FLAG_IMMUTABLE));

        String[] event = PanelLocalData.hasCalendarPermission(ctx)
                ? PanelLocalData.queryNextEvent(ctx) : null;
        String headline = event != null ? event[0]
                : PanelLocalData.greetingText(ctx);
        views.setTextViewText(R.id.tv_headline, headline);

        if (density == DENSITY_COMPACT) {
            views.setTextViewText(R.id.tv_house,
                    PanelLocalData.houseOneLine(ctx));
            return views;
        }

        // Medium + full share the date line and Refresh.
        views.setTextViewText(R.id.tv_status, PanelLocalData.dateText());
        Intent refresh = new Intent(ctx, MusePanelWidgetProvider.class);
        refresh.setAction(ACTION_REFRESH);
        views.setOnClickPendingIntent(R.id.tv_refresh,
                PendingIntent.getBroadcast(ctx, 5000 + id, refresh,
                        PendingIntent.FLAG_UPDATE_CURRENT
                                | PendingIntent.FLAG_IMMUTABLE));
        views.setTextColor(R.id.tv_refresh,
                ctx.getColor(R.color.muse_updated));

        if (density == DENSITY_MEDIUM) {
            setTextOrGone(views, R.id.tv_upnext_sub,
                    eventSub(event));
            views.setTextViewText(R.id.tv_house,
                    PanelLocalData.houseOneLine(ctx));
            return views;
        }

        // Full: greeting + date header, house block, Up Next.
        views.setTextViewText(R.id.tv_greeting,
                PanelLocalData.greetingText(ctx));
        views.setTextViewText(R.id.tv_date, PanelLocalData.dateText());
        views.setInt(R.id.iv_logo, "setColorFilter", accentColor(ctx));
        views.setTextViewText(R.id.tv_house_title,
                PanelLocalData.houseTitle(ctx));
        if (!PanelLocalData.hasCalendarPermission(ctx)) {
            views.setViewVisibility(R.id.block_upnext, View.GONE);
        } else {
            views.setViewVisibility(R.id.block_upnext, View.VISIBLE);
            if (event == null) {
                views.setTextViewText(R.id.tv_upnext_title,
                        ctx.getString(R.string.nothing_upcoming));
                views.setViewVisibility(R.id.tv_upnext_sub, View.GONE);
            } else {
                views.setTextViewText(R.id.tv_upnext_title, event[0]);
                setTextOrGone(views, R.id.tv_upnext_sub,
                        eventSub(event));
            }
        }
        return views;
    }

    private String eventSub(String[] event) {
        if (event == null) return null;
        String sub = event[1];
        if (event[2] != null && !event[2].isEmpty()) {
            sub = sub + " \u00b7 " + event[2];
        }
        return sub;
    }

    private void setTextOrGone(RemoteViews views, int viewId,
                               String text) {
        if (text == null || text.isEmpty()) {
            views.setViewVisibility(viewId, View.GONE);
        } else {
            views.setViewVisibility(viewId, View.VISIBLE);
            views.setTextViewText(viewId, text);
        }
    }

    /**
     * The accent for the logo tint: the framework's Material
     * You dynamic accent on API 31+, the app's spec primary
     * below 31.
     */
    private int accentColor(Context ctx) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            try {
                int resId = ctx.getResources().getIdentifier(
                        "system_accent1_600", "color", "android");
                if (resId != 0) return ctx.getColor(resId);
            } catch (Exception ignored) {
                // fall through to the app palette
            }
        }
        return ctx.getColor(R.color.primary);
    }
}
