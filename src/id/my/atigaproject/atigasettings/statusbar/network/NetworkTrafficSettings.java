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
package id.my.atigaproject.atigasettings.statusbar.network;

import android.content.ContentResolver;
import android.os.Bundle;
import android.os.UserHandle;
import android.provider.Settings;

import androidx.preference.ListPreference;
import androidx.preference.SwitchPreference;

import com.android.internal.logging.nano.MetricsProto;
import com.android.settings.R;
import com.android.settings.SettingsPreferenceFragment;

public class NetworkTrafficSettings extends SettingsPreferenceFragment {

    private static final String KEY_MODE = NetworkTraffic.SETTINGS_KEY_MODE;
    private static final String KEY_AUTOHIDE = NetworkTraffic.SETTINGS_KEY_AUTOHIDE;
    private static final String KEY_UNITS = NetworkTraffic.SETTINGS_KEY_UNITS;
    private static final String KEY_SHOW_UNITS = NetworkTraffic.SETTINGS_KEY_SHOW_UNITS;

    private ListPreference mMode;
    private SwitchPreference mAutoHide;
    private ListPreference mUnits;
    private SwitchPreference mShowUnits;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        addPreferencesFromResource(R.xml.atiga_network_traffic);

        final ContentResolver resolver = getContentResolver();

        mMode = (ListPreference) findPreference(KEY_MODE);
        final int mode = Settings.Secure.getIntForUser(
                resolver, KEY_MODE, 0, UserHandle.USER_CURRENT);
        mMode.setValue(String.valueOf(mode));
        setSummaryFromValue(mMode, mode);
        mMode.setOnPreferenceChangeListener((preference, newValue) -> {
            final int value = Integer.parseInt((String) newValue);
            Settings.Secure.putIntForUser(resolver, KEY_MODE, value, UserHandle.USER_CURRENT);
            setSummaryFromValue((ListPreference) preference, value);
            return true;
        });

        mAutoHide = (SwitchPreference) findPreference(KEY_AUTOHIDE);
        mAutoHide.setChecked(Settings.Secure.getIntForUser(
                resolver, KEY_AUTOHIDE, 0, UserHandle.USER_CURRENT) == 1);
        mAutoHide.setOnPreferenceChangeListener((preference, newValue) -> {
            Settings.Secure.putIntForUser(resolver, KEY_AUTOHIDE,
                    (Boolean) newValue ? 1 : 0, UserHandle.USER_CURRENT);
            return true;
        });

        mUnits = (ListPreference) findPreference(KEY_UNITS);
        final int units = Settings.Secure.getIntForUser(
                resolver, KEY_UNITS, 1, UserHandle.USER_CURRENT);
        mUnits.setValue(String.valueOf(units));
        setSummaryFromValue(mUnits, units);
        mUnits.setOnPreferenceChangeListener((preference, newValue) -> {
            final int value = Integer.parseInt((String) newValue);
            Settings.Secure.putIntForUser(resolver, KEY_UNITS, value, UserHandle.USER_CURRENT);
            setSummaryFromValue((ListPreference) preference, value);
            return true;
        });

        mShowUnits = (SwitchPreference) findPreference(KEY_SHOW_UNITS);
        mShowUnits.setChecked(Settings.Secure.getIntForUser(
                resolver, KEY_SHOW_UNITS, 1, UserHandle.USER_CURRENT) == 1);
        mShowUnits.setOnPreferenceChangeListener((preference, newValue) -> {
            Settings.Secure.putIntForUser(resolver, KEY_SHOW_UNITS,
                    (Boolean) newValue ? 1 : 0, UserHandle.USER_CURRENT);
            return true;
        });
    }

    private static void setSummaryFromValue(ListPreference preference, int value) {
        final CharSequence[] entries = preference.getEntries();
        if (entries != null && value >= 0 && value < entries.length) {
            preference.setSummary(entries[value]);
        }
    }

    @Override
    public int getMetricsCategory() {
        return MetricsProto.MetricsEvent.CUSTOM_SETTINGS;
    }
}
