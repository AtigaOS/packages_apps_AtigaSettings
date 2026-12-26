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
package id.my.atigaproject.atigasettings.input;

import android.content.ContentResolver;
import android.os.Bundle;
import android.os.UserHandle;
import android.provider.Settings;

import androidx.preference.Preference;
import androidx.preference.SwitchPreference;

import com.android.internal.logging.nano.MetricsProto;
import com.android.settings.R;
import com.android.settings.SettingsPreferenceFragment;

public class GestureSettings extends SettingsPreferenceFragment
        implements Preference.OnPreferenceChangeListener {

    private static final String KEY_SWIPE_TO_SCREENSHOT =
            Settings.System.SWIPE_TO_SCREENSHOT;

    private SwitchPreference mSwipeToScreenshot;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        addPreferencesFromResource(R.xml.top_level_gesture_settings);

        final ContentResolver resolver = getContentResolver();

        mSwipeToScreenshot = (SwitchPreference) findPreference(KEY_SWIPE_TO_SCREENSHOT);
        if (mSwipeToScreenshot != null) {
            mSwipeToScreenshot.setChecked(Settings.System.getIntForUser(
                    resolver, KEY_SWIPE_TO_SCREENSHOT, 0, UserHandle.USER_CURRENT) != 0);
            mSwipeToScreenshot.setOnPreferenceChangeListener(this);
        }
    }

    @Override
    public boolean onPreferenceChange(Preference preference, Object newValue) {
        if (KEY_SWIPE_TO_SCREENSHOT.equals(preference.getKey())) {
            Settings.System.putIntForUser(getContentResolver(), KEY_SWIPE_TO_SCREENSHOT,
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
