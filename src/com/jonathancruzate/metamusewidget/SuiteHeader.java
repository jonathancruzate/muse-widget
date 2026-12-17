package com.jonathancruzate.metamusewidget;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Suite header row, Samsung form (Jonathan's correction
 * 2026-12-16): title left at 22sp medium/semibold, real action
 * icons right on the same line, 44dp icon buttons, scrolling
 * with content. Native apps render their own header; the spaces
 * no-title rule exists only because the Muse app bar shows the
 * name, and headerless is a defect.
 */
final class SuiteHeader {

    private SuiteHeader() {}

    static View build(Activity activity, String title,
            View.OnClickListener refreshAction) {
        float density = activity.getResources().getDisplayMetrics().density;
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        TextView titleView = new TextView(activity);
        titleView.setText(title);
        titleView.setTextSize(22);
        titleView.setTextColor(activity.getColor(R.color.foreground));
        if (Build.VERSION.SDK_INT >= 28) {
            titleView.setTypeface(Typeface.create(Typeface.DEFAULT, 600, false));
        } else {
            titleView.setTypeface(Typeface.DEFAULT_BOLD);
        }
        row.addView(titleView, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        if (refreshAction != null) {
            ImageButton refresh = new ImageButton(activity);
            Drawable icon = activity.getDrawable(R.drawable.ic_header_refresh);
            if (icon != null) {
                icon = icon.mutate();
                icon.setTint(activity.getColor(R.color.foreground));
                refresh.setImageDrawable(icon);
            }
            refresh.setBackgroundColor(Color.TRANSPARENT);
            refresh.setContentDescription("Refresh");
            int size = (int) (44 * density);
            refresh.setLayoutParams(new LinearLayout.LayoutParams(size, size));
            refresh.setOnClickListener(refreshAction);
            row.addView(refresh);
        }
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = (int) (12 * density);
        row.setLayoutParams(lp);
        return row;
    }
}
