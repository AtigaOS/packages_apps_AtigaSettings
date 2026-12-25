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

import android.content.ClipData;
import android.content.ClipboardManager;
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

public class AboutInfoCardPreference extends PreferenceGroup {

    public AboutInfoCardPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
        setLayoutResource(R.layout.preference_atiga_about_info_card);
        setSelectable(false);
    }

    @Override
    protected boolean isOnSameScreenAsChildren() {
        return false;
    }

    @Override
    public void onBindViewHolder(PreferenceViewHolder holder) {
        super.onBindViewHolder(holder);

        final LinearLayout rows = (LinearLayout) holder.findViewById(R.id.atiga_about_info_rows);
        if (rows == null) {
            return;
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
            final View row = inflater.inflate(R.layout.preference_atiga_info_row, rows, false);
            bindRow(row, preference);
            shown++;
            row.findViewById(R.id.atiga_info_divider)
                    .setVisibility(shown == visibleCount ? View.GONE : View.VISIBLE);
            rows.addView(row);
        }
        rows.setClipToOutline(true);
    }

    private void bindRow(View row, Preference preference) {
        final Drawable icon = preference.getIcon();
        final ImageView iconView = (ImageView) row.findViewById(R.id.atiga_info_icon);
        if (icon != null) {
            iconView.setImageDrawable(icon);
            iconView.setVisibility(View.VISIBLE);
        } else {
            iconView.setVisibility(View.GONE);
        }

        final TextView titleView = (TextView) row.findViewById(R.id.atiga_info_title);
        titleView.setText(preference.getTitle());

        final TextView summaryView = (TextView) row.findViewById(R.id.atiga_info_summary);
        final CharSequence summary = preference.getSummary();
        if (TextUtils.isEmpty(summary)) {
            summaryView.setVisibility(View.GONE);
        } else {
            summaryView.setVisibility(View.VISIBLE);
            summaryView.setText(summary);
        }

        final View content = row.findViewById(R.id.atiga_info_row);
        final boolean clickable = preference.isSelectable() && preference.isEnabled();
        content.setEnabled(preference.isEnabled());
        content.setFocusable(clickable);
        if (clickable) {
            content.setOnClickListener(v -> preference.performClick());
        } else {
            content.setClickable(false);
            content.setOnClickListener(null);
        }

        if (preference.isCopyingEnabled() && !TextUtils.isEmpty(summary)) {
            content.setOnLongClickListener(v -> {
                final ClipboardManager clipboard = (ClipboardManager) getContext()
                        .getSystemService(Context.CLIPBOARD_SERVICE);
                if (clipboard != null) {
                    clipboard.setPrimaryClip(ClipData.newPlainText("Preference", summary));
                }
                return true;
            });
            content.setLongClickable(true);
        } else {
            content.setOnLongClickListener(null);
            content.setLongClickable(false);
        }
    }

    public void refresh() {
        notifyChanged();
    }
}
