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

import android.app.ActivityManager;
import android.content.Context;
import android.os.Bundle;
import android.os.SystemProperties;
import android.util.Log;

import androidx.preference.SwitchPreference;

import com.android.internal.logging.nano.MetricsProto;
import com.android.internal.util.atiga.PixelPropsUtils;
import com.android.settings.R;
import com.android.settings.SettingsPreferenceFragment;

public class DeviceSpoofing extends SettingsPreferenceFragment {

    private static final String TAG = DeviceSpoofing.class.getSimpleName();
    private static final String PIXEL_PROPS_PROP = "persist.sys.atiga.pixelprops";
    private static final String KEY_PIXEL_PROPS = "atiga_pixel_props";

    private SwitchPreference mPixelPropsToggle;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        addPreferencesFromResource(R.xml.atiga_privacy_spoofing);

        mPixelPropsToggle = (SwitchPreference) findPreference(KEY_PIXEL_PROPS);
        if (mPixelPropsToggle != null) {
            mPixelPropsToggle.setChecked(
                    SystemProperties.getBoolean(PIXEL_PROPS_PROP, true));
            mPixelPropsToggle.setOnPreferenceChangeListener((preference, newValue) -> {
                SystemProperties.set(PIXEL_PROPS_PROP, (Boolean) newValue ? "1" : "0");
                forceStopSpoofedApps();
                return true;
            });
        }
    }

    private void forceStopSpoofedApps() {
        final Context context = getContext();
        if (context == null) {
            return;
        }
        final ActivityManager am = context.getSystemService(ActivityManager.class);
        if (am == null) {
            return;
        }
        new Thread(() -> {
            for (String pkg : PixelPropsUtils.getSpoofedPackages()) {
                try {
                    am.forceStopPackage(pkg);
                } catch (Exception e) {
                    Log.w(TAG, "Failed to force-stop " + pkg, e);
                }
            }
        }).start();
    }

     @Override
    public int getMetricsCategory() {
        return MetricsProto.MetricsEvent.CUSTOM_SETTINGS;
    }
}
