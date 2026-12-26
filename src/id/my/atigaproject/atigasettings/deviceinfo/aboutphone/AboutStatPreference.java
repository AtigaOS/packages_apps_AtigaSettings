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
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.preference.Preference;
import androidx.preference.PreferenceViewHolder;

import com.android.settings.R;

public class AboutStatPreference extends Preference {

    public AboutStatPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
        setLayoutResource(R.layout.preference_atiga_about_stat);
        setSelectable(false);
    }

    @Override
    public void onBindViewHolder(PreferenceViewHolder holder) {
        super.onBindViewHolder(holder);

        final ImageView iconView = (ImageView) holder.findViewById(
                R.id.atiga_about_stat_icon);
        final Drawable icon = getIcon();
        if (icon != null) {
            iconView.setImageDrawable(icon);
            iconView.setVisibility(View.VISIBLE);
        } else {
            iconView.setVisibility(View.GONE);
        }

        final TextView titleView = (TextView) holder.findViewById(
                R.id.atiga_about_stat_title);
        titleView.setText(getTitle());

        final TextView summaryView = (TextView) holder.findViewById(
                R.id.atiga_about_stat_summary);
        final CharSequence summary = getSummary();
        if (TextUtils.isEmpty(summary)) {
            summaryView.setVisibility(View.GONE);
        } else {
            summaryView.setText(summary);
            summaryView.setVisibility(View.VISIBLE);
        }
    }
}
