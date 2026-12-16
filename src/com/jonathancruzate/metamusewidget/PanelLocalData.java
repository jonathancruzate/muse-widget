package com.jonathancruzate.metamusewidget;

import android.Manifest;
import android.app.NotificationManager;
import android.content.ContentUris;
import android.content.Context;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.provider.CalendarContract;

import java.io.File;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * Local data for the Muse panel and Launcher Pack tiles.
 *
 * The panel data lane was retired on 2026-11-29 and deleted from
 * the app on 2026-12-15 at Jonathan's order. Everything here is
 * on-device: greeting and date from the clock, Up Next from
 * CalendarContract, and house mode from the Device Assistance
 * context broadcast snapshot in PackPrefs. No endpoint, no feed,
 * no network fetch.
 */
final class PanelLocalData {

    private PanelLocalData() {}

    /**
     * One-time cleanup of state orphaned by the deleted lane:
     * the cached feed file, the stored endpoint preference, and
     * any leave-by notification the deleted feeder posted.
     * Safe to call on every render; each step is a no-op once
     * the state is gone. Remove in a later version once every
     * installed copy has run it.
     */
    static void cleanupLegacyLaneState(Context ctx) {
        try {
            File cache = new File(ctx.getFilesDir(), "panel-cache.json");
            if (cache.exists()) cache.delete();
        } catch (Exception ignored) {
        }
        try {
            ctx.getSharedPreferences("widget_prefs", Context.MODE_PRIVATE)
                    .edit().remove("panel_endpoint_url").apply();
        } catch (Exception ignored) {
        }
        try {
            NotificationManager nm = (NotificationManager)
                    ctx.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm != null) nm.cancel(5101);
        } catch (Exception ignored) {
        }
    }

    // ---- Greeting / date ----

    static String greetingText(Context ctx) {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        int res = hour < 12 ? R.string.muse_companion_greeting_morning
                : hour < 18 ? R.string.muse_companion_greeting_afternoon
                : R.string.muse_companion_greeting_evening;
        return ctx.getString(res);
    }

    static String dateText() {
        return new SimpleDateFormat("EEEE, MMMM d", Locale.getDefault())
                .format(Calendar.getInstance().getTime());
    }

    // ---- House mode (Device Assistance context snapshot) ----

    /** House mode title line, never null. */
    static String houseTitle(Context ctx) {
        String mode = PackPrefs.contextHouseMode(ctx);
        if (mode == null || mode.isEmpty()) {
            return ctx.getString(R.string.panel_house_not_reported);
        }
        long at = PackPrefs.contextHouseModeAt(ctx);
        if (at <= 0) return modeLabel(mode);
        return ctx.getString(R.string.panel_house_recent,
                modeLabel(mode), ageText(ctx, new Date(at)));
    }

    /** One-line house summary for compact surfaces. */
    static String houseOneLine(Context ctx) {
        return houseTitle(ctx);
    }

    private static String modeLabel(String mode) {
        if (mode == null || mode.isEmpty()) return "";
        return mode.substring(0, 1).toUpperCase(Locale.US)
                + mode.substring(1);
    }

    static String ageText(Context ctx, Date when) {
        long mins = Math.max(0L,
                (System.currentTimeMillis() - when.getTime()) / 60000L);
        if (mins < 1) return ctx.getString(R.string.panel_age_now);
        if (mins < 60) {
            return ctx.getString(R.string.panel_age_min, (int) mins);
        }
        if (mins < 24 * 60) {
            return ctx.getString(R.string.panel_age_hours,
                    (int) (mins / 60));
        }
        return ctx.getString(R.string.panel_age_days,
                (int) (mins / (24 * 60)));
    }

    // ---- Up next (CalendarContract) ----

    static boolean hasCalendarPermission(Context ctx) {
        return ctx.checkSelfPermission(Manifest.permission.READ_CALENDAR)
                == PackageManager.PERMISSION_GRANTED;
    }

    /**
     * The next calendar event in 24 hours.
     *
     * @return {title, formatted start, location} or null when
     *         there is none, and null on ANY failure: a widget
     *         degrades silently, it never crashes and never
     *         asks (the panel activity owns the permission ask).
     */
    static String[] queryNextEvent(Context ctx) {
        Cursor cursor = null;
        try {
            long now = System.currentTimeMillis();
            long end = now + 24L * 60L * 60L * 1000L;
            Uri.Builder builder =
                    CalendarContract.Instances.CONTENT_URI.buildUpon();
            ContentUris.appendId(builder, now);
            ContentUris.appendId(builder, end);
            Uri uri = builder.build();
            String[] projection = {
                    CalendarContract.Instances.TITLE,
                    CalendarContract.Instances.BEGIN,
                    CalendarContract.Instances.EVENT_LOCATION,
            };
            cursor = ctx.getContentResolver().query(
                    uri, projection, null, null, null);
            if (cursor == null || !cursor.moveToFirst()) return null;
            String title = cursor.getString(0);
            if (title == null || title.isEmpty()) {
                title = ctx.getString(R.string.nothing_upcoming);
            }
            long begin = cursor.getLong(1);
            String when = DateFormat.getDateTimeInstance(
                    DateFormat.MEDIUM, DateFormat.SHORT,
                    Locale.getDefault()).format(new Date(begin));
            String location = cursor.getString(2);
            return new String[]{title, when, location};
        } catch (Exception e) {
            return null;
        } finally {
            if (cursor != null) cursor.close();
        }
    }
}
