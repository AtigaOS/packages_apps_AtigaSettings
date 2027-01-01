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
package id.my.atigaproject.atigasettings.privacy.spoofing;

import android.content.ContentResolver;
import android.os.Bundle;
import android.provider.Settings;

import com.android.internal.logging.nano.MetricsProto;
import com.android.settings.R;
import com.android.settings.SettingsPreferenceFragment;

import org.json.JSONObject;

public class DeviceSpoofing extends SettingsPreferenceFragment {

    private static final String PIF_ENABLED = "spoof_pif_enabled";

    private AtigaSwitchPreference mPifSwitch;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        addPreferencesFromResource(R.xml.atiga_privacy_spoofing);

        mPifSwitch = (AtigaSwitchPreference) findPreference("spoof_pif_enabled");
        if (mPifSwitch != null) {
            mPifSwitch.setOnPreferenceChangeListener((p, value) -> {
                Settings.System.putInt(requireContext().getContentResolver(),
                        PIF_ENABLED, Boolean.TRUE.equals(value) ? 1 : 0);
                return true;
            });
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (mPifSwitch == null) return;
        ContentResolver cr = requireContext().getContentResolver();
        mPifSwitch.setChecked(Settings.System.getInt(cr, PIF_ENABLED, 1) != 0);
        JSONObject config = SpoofStore.readPif(cr);
        String model = config.optString("MODEL", "");
        mPifSwitch.setSummary(model.isEmpty()
                ? getString(R.string.atiga_pif_no_config)
                : getString(R.string.atiga_pif_active_model, model));
    }

    @Override
    public int getMetricsCategory() {
        return MetricsProto.MetricsEvent.CUSTOM_SETTINGS;
    }
}
