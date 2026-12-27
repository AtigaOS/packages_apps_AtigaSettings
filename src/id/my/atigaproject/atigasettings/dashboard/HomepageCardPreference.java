/*
 * Copyright (C) 2023 The AtigaOS Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package id.my.atigaproject.atigasettings.dashboard;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.preference.Preference;
import androidx.preference.PreferenceGroup;
import androidx.preference.PreferenceViewHolder;

import com.android.settings.R;

import id.my.atigaproject.atigasettings.deviceinfo.aboutphone.MonetStyle;
import id.my.atigaproject.atigasettings.util.MonetController;

public class HomepageCardPreference extends PreferenceGroup {

    public HomepageCardPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
        setLayoutResource(R.layout.preference_atiga_home_card);
        setSelectable(false);
    }

    @Override
    protected boolean isOnSameScreenAsChildren() {
        return false;
    }

    @Override
    public void onBindViewHolder(PreferenceViewHolder holder) {
        super.onBindViewHolder(holder);

        final LinearLayout rows = (LinearLayout) holder.findViewById(R.id.atiga_home_card_rows);
        if (rows == null) {
            return;
        }
        final MonetController monet = MonetController.get(getContext());
        final boolean themed = monet.isThemedIconsEnabled();
        final int[] colors = monet.getColors();
        MonetStyle.styleCard(holder.findViewById(R.id.atiga_home_card_root), rows,
                themed, colors[0]);

        final TextView titleView = (TextView) holder.findViewById(R.id.atiga_home_card_title);
        if (titleView != null) {
            titleView.setText(getTitle());
            MonetStyle.stylePrimaryText(titleView, themed, colors[1]);
        }
        rows.removeAllViews();

        int visibleCount = 0;
        for (int i = 0; i < getPreferenceCount(); i++) {
            if (getPreference(i).isVisible()) {
                visibleCount++;
            }
        }

        final LayoutInflater inflater = LayoutInflater.from(getContext());
        int shown = 0;
        for (int i = 0; i < getPreferenceCount(); i++) {
            final Preference preference = getPreference(i);
            if (!preference.isVisible()) {
                continue;
            }
            final View row = inflater.inflate(R.layout.preference_atiga_home_card_row,
                    rows, false);
            bindRow(row, preference, themed, colors[1]);
            shown++;
            row.findViewById(R.id.atiga_home_divider)
                    .setVisibility(shown == visibleCount ? View.GONE : View.VISIBLE);
            rows.addView(row);
        }
        rows.setClipToOutline(true);
    }

    private void bindRow(View row, Preference preference, boolean themed, int fg) {
        final ImageView iconView = (ImageView) row.findViewById(R.id.atiga_home_icon);
        final Drawable icon = preference.getIcon();
        if (icon != null) {
            iconView.setImageDrawable(icon);
            iconView.setVisibility(View.VISIBLE);
        } else {
            iconView.setVisibility(View.GONE);
        }

        final TextView titleView = (TextView) row.findViewById(R.id.atiga_home_title);
        titleView.setText(preference.getTitle());
        MonetStyle.stylePrimaryText(titleView, themed, fg);

        final TextView summaryView = (TextView) row.findViewById(R.id.atiga_home_summary);
        MonetStyle.styleSecondaryText(summaryView, themed, fg);
        final CharSequence summary = preference.getSummary();
        if (TextUtils.isEmpty(summary)) {
            summaryView.setVisibility(View.GONE);
        } else {
            summaryView.setVisibility(View.VISIBLE);
            summaryView.setText(summary);
        }

        final boolean clickable = preference.isSelectable() && preference.isEnabled();
        final ImageView chevronView = (ImageView) row.findViewById(R.id.atiga_home_chevron);
        chevronView.setVisibility(clickable ? View.VISIBLE : View.GONE);
        MonetStyle.styleIcon(chevronView, themed, fg);

        final View divider = row.findViewById(R.id.atiga_home_divider);
        divider.setBackgroundColor(themed
                ? ((fg & 0x00FFFFFF) | 0x1F000000)
                : 0x1FFFFFFF);

        final View content = row.findViewById(R.id.atiga_home_row);
        content.setEnabled(preference.isEnabled());
        content.setFocusable(clickable);
        if (clickable) {
            content.setOnClickListener(v -> preference.performClick());
        } else {
            content.setClickable(false);
            content.setOnClickListener(null);
        }
    }
}
