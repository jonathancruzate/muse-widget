package com.jonathancruzate.metamusewidget;

import android.content.Context;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Local tile content for the Muse Launcher Pack.
 *
 * The panel data lane was retired on 2026-11-29 and deleted
 * from the app on 2026-12-15 at Jonathan's order, along with
 * the purely feed-driven tile kinds (brief, decide, transit,
 * money, people). Every surviving kind reads an on-device
 * source: Up Next from the calendar, house mode and media
 * from Device Assistance context snapshots, sleep from Health
 * Connect, voice from the pairing state, clock from the
 * clock, setup from the layout drift check.
 */
final class PackData {

    static final class TileContent {
        String value = "";
        String body = "";
        String age = "";
    }

    /** Kinds deleted with the panel data lane, 2026-12-15. */
    static boolean isDeletedKind(String kind) {
        return "brief".equals(kind) || "decide".equals(kind)
                || "transit".equals(kind) || "money".equals(kind)
                || "people".equals(kind);
    }

    /**
     * Map a stored kind to a surviving one. Tiles placed before
     * the lane deletion may carry a deleted kind in PackPrefs;
     * they render as Up Next instead of stranding.
     */
    static String normalizeKind(String kind) {
        if (kind == null || kind.isEmpty() || isDeletedKind(kind)) {
            return "up_next";
        }
        return kind;
    }

    private PackData() {}

    static TileContent contentFor(Context ctx, String kind) {
        TileContent c = new TileContent();
        kind = normalizeKind(kind);
        if ("clock".equals(kind)) {
            c.value = new SimpleDateFormat("h:mm a",
                    Locale.getDefault()).format(new Date());
            c.body = PanelLocalData.dateText();
            return c;
        }
        if ("voice".equals(kind)) {
            c.value = ctx.getString(R.string.pack_voice_value);
            c.body = ctx.getString(PackPrefs.daPaired(ctx)
                    ? R.string.pack_voice_body
                    : R.string.pack_voice_unpaired);
            return c;
        }
        if ("media".equals(kind)) {
            String media = PackPrefs.contextMedia(ctx);
            c.value = media == null
                    ? ctx.getString(R.string.pack_media_idle) : media;
            return c;
        }
        if ("sleep".equals(kind)) {
            String sleep = PackPrefs.sleepSummary(ctx);
            c.value = sleep == null
                    ? ctx.getString(R.string.pack_sleep_none) : sleep;
            return c;
        }
        if ("setup".equals(kind)) {
            boolean ok = PackDrift.layoutMatchesSpec(ctx);
            c.value = ctx.getString(ok
                    ? R.string.pack_setup_ok
                    : R.string.pack_setup_drift);
            return c;
        }
        if ("house".equals(kind)) {
            c.value = PanelLocalData.houseTitle(ctx);
            return c;
        }
        // up_next, and the default for anything unrecognized.
        String[] ev = PanelLocalData.hasCalendarPermission(ctx)
                ? PanelLocalData.queryNextEvent(ctx) : null;
        if (ev != null) {
            c.value = ev[0];
            c.body = ev[1]
                    + (ev[2] != null && !ev[2].isEmpty()
                            ? " \u00b7 " + ev[2] : "");
        } else {
            c.value = ctx.getString(R.string.nothing_upcoming);
        }
        return c;
    }
}
