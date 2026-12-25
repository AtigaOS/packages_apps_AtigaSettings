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

package id.my.atigaproject.atigasettings.dashboard.usercard;

import android.app.settings.SettingsEnums;
import android.content.Context;
import android.content.Intent;

import androidx.preference.Preference;
import androidx.preference.PreferenceScreen;

import com.android.settings.R;
import com.android.settings.core.BasePreferenceController;
import com.android.settings.core.SubSettingLauncher;

import id.my.atigaproject.atigasettings.deviceinfo.aboutphone.MyDeviceInfoFragment;

public class DashboardUserCard extends BasePreferenceController {

    public DashboardUserCard(Context context, String preferenceKey) {
        super(context, preferenceKey);
    }

    @Override
    public int getAvailabilityStatus() {
        return AVAILABLE;
    }

    @Override
    public void displayPreference(PreferenceScreen screen) {
        super.displayPreference(screen);

        final Preference pref = screen.findPreference(getPreferenceKey());
        if (!(pref instanceof UserCardPreference)) {
            return;
        }

        final UserCardPreference card = (UserCardPreference) pref;
        card.clearActions();
        card.addAction(R.drawable.ic_atiga_settings, "Atiga Settings",
                v -> mContext.startActivity(new Intent(mContext,
                        com.android.settings.Settings.AtigaSettingsFragmentActivity.class)));
        card.addAction(R.drawable.ic_about_phone, "About Phone",
                v -> new SubSettingLauncher(mContext)
                        .setDestination(MyDeviceInfoFragment.class.getName())
                        .setTitleRes(R.string.about_settings)
                        .setSourceMetricsCategory(SettingsEnums.DEVICEINFO)
                        .launch());
    }

    @Override
    public void updateState(Preference preference) {
        super.updateState(preference);
        // The owner name and photo can change while away; rebind so the card picks them up.
        if (preference instanceof UserCardPreference) {
            ((UserCardPreference) preference).refresh();
        }
    }
}
