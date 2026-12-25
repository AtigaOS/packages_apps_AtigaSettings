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
package id.my.atigaproject.atigasettings.statusbar.batterybar;

import android.content.ContentResolver;
import android.content.Context;
import android.os.Bundle;
import android.os.UserHandle;
import android.provider.Settings;

import androidx.preference.ListPreference;
import androidx.preference.Preference;
import androidx.preference.SwitchPreference;

import com.android.internal.logging.nano.MetricsProto;
import com.android.settings.R;
import com.android.settings.SettingsPreferenceFragment;
import com.android.settings.widget.SeekBarPreference;

public class BatteryBar extends SettingsPreferenceFragment
        implements Preference.OnPreferenceChangeListener {

    private static final String KEY_BATTERY_BAR = Settings.System.STATUSBAR_BATTERY_BAR;
    private static final String KEY_THICKNESS =
            Settings.System.STATUSBAR_BATTERY_BAR_THICKNESS;
    private static final String KEY_STYLE = Settings.System.STATUSBAR_BATTERY_BAR_STYLE;
    private static final String KEY_BLEND_COLOR =
            Settings.System.STATUSBAR_BATTERY_BAR_BLEND_COLOR;
    private static final String KEY_BLEND_COLOR_REVERSE =
            Settings.System.STATUSBAR_BATTERY_BAR_BLEND_COLOR_REVERSE;
    private static final String KEY_COLOR = Settings.System.STATUSBAR_BATTERY_BAR_COLOR;
    private static final String KEY_LOW_COLOR =
            Settings.System.STATUSBAR_BATTERY_BAR_BATTERY_LOW_COLOR;
    private static final String KEY_ANIMATE = Settings.System.STATUSBAR_BATTERY_BAR_ANIMATE;
    private static final String KEY_ENABLE_CHARGING_COLOR =
            Settings.System.STATUSBAR_BATTERY_BAR_ENABLE_CHARGING_COLOR;
    private static final String KEY_CHARGING_COLOR =
            Settings.System.STATUSBAR_BATTERY_BAR_CHARGING_COLOR;

    private static final int DEFAULT_THICKNESS = 2;
    private static final int DEFAULT_STYLE = 0;
    private static final int DEFAULT_COLOR = 0xff76c124;
    private static final int DEFAULT_LOW_COLOR = 0xfff90028;
    private static final int DEFAULT_CHARGING_COLOR = 0xffffc90f;

    private SwitchPreference mBatteryBar;
    private SeekBarPreference mThickness;
    private ListPreference mStyle;
    private SwitchPreference mBlendColor;
    private SwitchPreference mBlendColorReverse;
    private ColorPickerPreference mColor;
    private ColorPickerPreference mLowColor;
    private SwitchPreference mAnimate;
    private SwitchPreference mEnableChargingColor;
    private ColorPickerPreference mChargingColor;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        addPreferencesFromResource(R.xml.atiga_battery_bar);

        final ContentResolver resolver = getContentResolver();

        mBatteryBar = (SwitchPreference) findPreference(KEY_BATTERY_BAR);
        mBatteryBar.setChecked(getInt(resolver, KEY_BATTERY_BAR, 0) != 0);
        mBatteryBar.setOnPreferenceChangeListener(this);

        mThickness = (SeekBarPreference) findPreference(KEY_THICKNESS);
        mThickness.setMax(4);
        mThickness.setMin(1);
        mThickness.setProgress(getInt(resolver, KEY_THICKNESS, DEFAULT_THICKNESS));
        mThickness.setOnPreferenceChangeListener(this);

        mStyle = (ListPreference) findPreference(KEY_STYLE);
        mStyle.setValue(String.valueOf(getInt(resolver, KEY_STYLE, DEFAULT_STYLE)));
        mStyle.setOnPreferenceChangeListener(this);

        mBlendColor = (SwitchPreference) findPreference(KEY_BLEND_COLOR);
        mBlendColor.setChecked(getInt(resolver, KEY_BLEND_COLOR, 1) != 0);
        mBlendColor.setOnPreferenceChangeListener(this);

        mBlendColorReverse = (SwitchPreference) findPreference(KEY_BLEND_COLOR_REVERSE);
        mBlendColorReverse.setChecked(getInt(resolver, KEY_BLEND_COLOR_REVERSE, 0) != 0);
        mBlendColorReverse.setOnPreferenceChangeListener(this);

        mColor = (ColorPickerPreference) findPreference(KEY_COLOR);
        mColor.setColor(getInt(resolver, KEY_COLOR, DEFAULT_COLOR));
        mColor.setOnPreferenceChangeListener(this);

        mLowColor = (ColorPickerPreference) findPreference(KEY_LOW_COLOR);
        mLowColor.setColor(getInt(resolver, KEY_LOW_COLOR, DEFAULT_LOW_COLOR));
        mLowColor.setOnPreferenceChangeListener(this);

        mAnimate = (SwitchPreference) findPreference(KEY_ANIMATE);
        mAnimate.setChecked(getInt(resolver, KEY_ANIMATE, 1) != 0);
        mAnimate.setOnPreferenceChangeListener(this);

        mEnableChargingColor = (SwitchPreference) findPreference(KEY_ENABLE_CHARGING_COLOR);
        mEnableChargingColor.setChecked(getInt(resolver, KEY_ENABLE_CHARGING_COLOR, 1) != 0);
        mEnableChargingColor.setOnPreferenceChangeListener(this);

        mChargingColor = (ColorPickerPreference) findPreference(KEY_CHARGING_COLOR);
        mChargingColor.setColor(getInt(resolver, KEY_CHARGING_COLOR, DEFAULT_CHARGING_COLOR));
        mChargingColor.setOnPreferenceChangeListener(this);
    }

    @Override
    public boolean onPreferenceChange(Preference preference, Object newValue) {
        final ContentResolver resolver = getContentResolver();
        final String key = preference.getKey();

        if (KEY_BATTERY_BAR.equals(key)) {
            putInt(resolver, key, (Boolean) newValue ? 1 : 0);
        } else if (KEY_THICKNESS.equals(key)) {
            putInt(resolver, key, (Integer) newValue);
        } else if (KEY_STYLE.equals(key)) {
            putInt(resolver, key, Integer.parseInt((String) newValue));
        } else if (KEY_BLEND_COLOR.equals(key)
                || KEY_BLEND_COLOR_REVERSE.equals(key)
                || KEY_ANIMATE.equals(key)
                || KEY_ENABLE_CHARGING_COLOR.equals(key)) {
            putInt(resolver, key, (Boolean) newValue ? 1 : 0);
        } else if (KEY_COLOR.equals(key)
                || KEY_LOW_COLOR.equals(key)
                || KEY_CHARGING_COLOR.equals(key)) {
            putInt(resolver, key, (Integer) newValue);
        } else {
            return false;
        }
        return true;
    }

    private static int getInt(ContentResolver resolver, String key, int defaultValue) {
        return Settings.System.getIntForUser(
                resolver, key, defaultValue, UserHandle.USER_CURRENT);
    }

    private static void putInt(ContentResolver resolver, String key, int value) {
        Settings.System.putIntForUser(resolver, key, value, UserHandle.USER_CURRENT);
    }

    public static void reset(Context mContext) {
        final ContentResolver resolver = mContext.getContentResolver();

        putInt(resolver, KEY_BATTERY_BAR, 0);
        putInt(resolver, KEY_COLOR, DEFAULT_COLOR);
        putInt(resolver, KEY_THICKNESS, DEFAULT_THICKNESS);
        putInt(resolver, KEY_STYLE, DEFAULT_STYLE);
        putInt(resolver, KEY_ANIMATE, 1);
        putInt(resolver, KEY_CHARGING_COLOR, DEFAULT_CHARGING_COLOR);
        putInt(resolver, KEY_LOW_COLOR, DEFAULT_LOW_COLOR);
        putInt(resolver, KEY_ENABLE_CHARGING_COLOR, 1);
        putInt(resolver, KEY_BLEND_COLOR, 1);
        putInt(resolver, KEY_BLEND_COLOR_REVERSE, 0);
    }

    @Override
    public int getMetricsCategory() {
        return MetricsProto.MetricsEvent.CUSTOM_SETTINGS;
    }
}
