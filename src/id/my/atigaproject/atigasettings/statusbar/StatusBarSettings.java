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
package id.my.atigaproject.atigasettings.statusbar;

import android.content.ContentResolver;
import android.os.Bundle;
import android.os.UserHandle;
import android.provider.Settings;

import androidx.preference.Preference;
import androidx.preference.SwitchPreference;

import com.android.internal.logging.nano.MetricsProto;
import com.android.settings.R;
import com.android.settings.SettingsPreferenceFragment;

public class StatusBarSettings extends SettingsPreferenceFragment
        implements Preference.OnPreferenceChangeListener {

    private static final String KEY_BATTERY_MONITOR =
            Settings.System.BATTERY_MONITOR_NOTIFICATION;
    private static final String KEY_SIDE_PULLDOWN = Settings.System.STATUS_BAR_SIDE_PULLDOWN;

    private SwitchPreference mBatteryMonitor;
    private SwitchPreference mSidePulldown;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        addPreferencesFromResource(R.xml.top_level_statusbar_settings);

        final ContentResolver resolver = getContentResolver();

        mBatteryMonitor = (SwitchPreference) findPreference(KEY_BATTERY_MONITOR);
        if (mBatteryMonitor != null) {
            mBatteryMonitor.setChecked(Settings.System.getIntForUser(
                    resolver, KEY_BATTERY_MONITOR, 0, UserHandle.USER_CURRENT) != 0);
            mBatteryMonitor.setOnPreferenceChangeListener(this);
        }

        mSidePulldown = (SwitchPreference) findPreference(KEY_SIDE_PULLDOWN);
        if (mSidePulldown != null) {
            mSidePulldown.setChecked(Settings.System.getIntForUser(
                    resolver, KEY_SIDE_PULLDOWN, 0, UserHandle.USER_CURRENT) != 0);
            mSidePulldown.setOnPreferenceChangeListener(this);
        }
    }

    @Override
    public boolean onPreferenceChange(Preference preference, Object newValue) {
        final String key = preference.getKey();
        if (KEY_BATTERY_MONITOR.equals(key) || KEY_SIDE_PULLDOWN.equals(key)) {
            Settings.System.putIntForUser(getContentResolver(), key,
                    (Boolean) newValue ? 1 : 0, UserHandle.USER_CURRENT);
            return true;
        }
        return false;
    }

    @Override
    public int getMetricsCategory() {
        return MetricsProto.MetricsEvent.CUSTOM_SETTINGS;
    }
}
