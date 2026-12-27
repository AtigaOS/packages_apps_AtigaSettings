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
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.preference.Preference;
import androidx.preference.PreferenceViewHolder;

import com.android.settings.R;
import com.android.settingslib.DeviceInfoUtils;

import id.my.atigaproject.atigasettings.util.MonetController;

public class AboutVersionsPreference extends Preference {

    private static final String TAG = "AtigaAboutVersions";
    private static final Uri INTENT_URI_DATA = Uri.parse(
            "https://source.android.com/security/bulletin/");

    public AboutVersionsPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
        setLayoutResource(R.layout.preference_atiga_about_versions);
        setSelectable(false);
    }

    @Override
    public void onBindViewHolder(PreferenceViewHolder holder) {
        super.onBindViewHolder(holder);
        final Context context = getContext();

        final TextView firmwareSummary = (TextView) holder.findViewById(
                R.id.atiga_about_firmware_summary);
        firmwareSummary.setText(Build.VERSION.RELEASE);

        final View securityKey = holder.findViewById(R.id.atiga_about_security_key);
        final TextView securitySummary = (TextView) holder.findViewById(
                R.id.atiga_about_security_summary);
        final String patch = DeviceInfoUtils.getSecurityPatch();
        if (TextUtils.isEmpty(patch)) {
            securityKey.setVisibility(View.GONE);
        } else {
            securityKey.setVisibility(View.VISIBLE);
            securitySummary.setText(patch);
            securityKey.setOnClickListener(v -> {
                final Intent intent = new Intent(Intent.ACTION_VIEW)
                        .setData(INTENT_URI_DATA);
                if (context.getPackageManager().queryIntentActivities(intent, 0).isEmpty()) {
                    Log.w(TAG, "queryIntentActivities() returns empty");
                    return;
                }
                context.startActivity(intent);
            });
        }

        final MonetController monet = MonetController.get(context);
        final boolean themed = monet.isThemedIconsEnabled();
        final int[] colors = monet.getColors();
        final int fg = colors[1];
        MonetStyle.styleCard(holder.findViewById(R.id.atiga_about_versions_root),
                holder.findViewById(R.id.atiga_about_versions_card), themed, colors[0]);
        MonetStyle.styleIcon((ImageView) holder.findViewById(R.id.atiga_about_firmware_icon),
                themed, fg);
        MonetStyle.styleIcon((ImageView) holder.findViewById(R.id.atiga_about_security_icon),
                themed, fg);
        MonetStyle.stylePrimaryText(
                (TextView) holder.findViewById(R.id.atiga_about_firmware_title), themed, fg);
        MonetStyle.stylePrimaryText(
                (TextView) holder.findViewById(R.id.atiga_about_security_title), themed, fg);
        MonetStyle.styleSecondaryText(firmwareSummary, themed, fg);
        MonetStyle.styleSecondaryText(securitySummary, themed, fg);
    }

    public void refresh() {
        notifyChanged();
    }
}
