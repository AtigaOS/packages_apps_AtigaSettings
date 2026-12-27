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

package id.my.atigaproject.atigasettings.deviceinfo.aboutphone;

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

import id.my.atigaproject.atigasettings.util.MonetController;

public class AboutStatsCardPreference extends PreferenceGroup {

    public AboutStatsCardPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
        setLayoutResource(R.layout.preference_atiga_about_stats_card);
        setSelectable(false);
    }

    @Override
    protected boolean isOnSameScreenAsChildren() {
        return false;
    }

    @Override
    public void onBindViewHolder(PreferenceViewHolder holder) {
        super.onBindViewHolder(holder);

        final LinearLayout rows = (LinearLayout) holder.findViewById(
                R.id.atiga_about_stats_rows);
        if (rows == null) {
            return;
        }
        final MonetController monet = MonetController.get(getContext());
        MonetStyle.styleCard(holder.findViewById(R.id.atiga_about_stats_card_root), rows,
                monet.isThemedIconsEnabled(), monet.getColors()[0]);
        rows.removeAllViews();

        final LayoutInflater inflater = LayoutInflater.from(getContext());
        final int itemGap = getContext().getResources()
                .getDimensionPixelSize(R.dimen.atiga_about_stats_item_gap);

        int shown = 0;
        for (int i = 0; i < getPreferenceCount(); i++) {
            final Preference preference = getPreference(i);
            if (!preference.isVisible()) {
                continue;
            }
            final View item = inflater.inflate(
                    R.layout.preference_atiga_about_stats_item, rows, false);
            if (shown > 0) {
                final LinearLayout.LayoutParams lp =
                        (LinearLayout.LayoutParams) item.getLayoutParams();
                lp.setMarginStart(itemGap);
                item.setLayoutParams(lp);
            }
            bindItem(item, preference);
            rows.addView(item);
            shown++;
        }
    }

    private void bindItem(View item, Preference preference) {
        final MonetController monet = MonetController.get(getContext());
        final boolean themed = monet.isThemedIconsEnabled();
        final int fg = monet.getColors()[1];

        final ImageView iconView = (ImageView) item.findViewById(
                R.id.atiga_about_stats_icon);
        final Drawable icon = preference.getIcon();
        if (icon != null) {
            iconView.setImageDrawable(icon);
            iconView.setVisibility(View.VISIBLE);
        } else {
            iconView.setVisibility(View.GONE);
        }
        MonetStyle.styleIcon(iconView, themed, fg);

        final TextView titleView = (TextView) item.findViewById(
                R.id.atiga_about_stats_title);
        titleView.setText(preference.getTitle());
        MonetStyle.stylePrimaryText(titleView, themed, fg);

        final TextView summaryView = (TextView) item.findViewById(
                R.id.atiga_about_stats_summary);
        final CharSequence summary = preference.getSummary();
        if (TextUtils.isEmpty(summary)) {
            summaryView.setVisibility(View.GONE);
        } else {
            summaryView.setText(summary);
            summaryView.setVisibility(View.VISIBLE);
        }
        MonetStyle.styleSecondaryText(summaryView, themed, fg);
    }

    public void refresh() {
        notifyChanged();
    }
}
