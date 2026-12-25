/*
 * Copyright (C) 2023 The AtigaOS Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package id.my.atigaproject.atigasettings.statusbar.logo;

import android.content.ContentResolver;
import android.os.Bundle;
import android.os.UserHandle;
import android.provider.Settings;

import androidx.preference.SwitchPreference;

import com.android.internal.logging.nano.MetricsProto;
import com.android.settings.R;
import com.android.settings.SettingsPreferenceFragment;

public class StatusBarLogoSettings extends SettingsPreferenceFragment {

    private static final String KEY_STATUS_BAR_LOGO = Settings.System.STATUS_BAR_LOGO;

    private SwitchPreference mStatusBarLogo;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        addPreferencesFromResource(R.xml.atiga_status_bar_logo);

        final ContentResolver resolver = getContentResolver();

        mStatusBarLogo = (SwitchPreference) findPreference(KEY_STATUS_BAR_LOGO);
        if (mStatusBarLogo != null) {
            mStatusBarLogo.setChecked(Settings.System.getIntForUser(
                    resolver, Settings.System.STATUS_BAR_LOGO, 0, UserHandle.USER_CURRENT) != 0);
            mStatusBarLogo.setOnPreferenceChangeListener((preference, newValue) -> {
                Settings.System.putIntForUser(resolver, Settings.System.STATUS_BAR_LOGO,
                        (Boolean) newValue ? 1 : 0, UserHandle.USER_CURRENT);
                return true;
            });
        }
    }

    @Override
    public int getMetricsCategory() {
        return MetricsProto.MetricsEvent.CUSTOM_SETTINGS;
    }
}
