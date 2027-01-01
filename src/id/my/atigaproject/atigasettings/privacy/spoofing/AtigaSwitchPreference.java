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

package id.my.atigaproject.atigasettings.privacy.spoofing;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.Switch;

import androidx.preference.Preference;
import androidx.preference.PreferenceViewHolder;

import com.android.settings.R;

/**
 * Preference row with a switch on the right. The row itself stays clickable
 * (so a fragment can be opened) and only the switch toggles the value.
 */
public class AtigaSwitchPreference extends Preference {

    private Switch mSwitch;
    private boolean mChecked;
    private boolean mSwitchEnabled = true;

    public AtigaSwitchPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
        setWidgetLayoutResource(R.layout.atiga_pref_switch_widget);
    }

    public void setChecked(boolean checked) {
        mChecked = checked;
        notifyChanged();
    }

    public boolean isChecked() {
        return mChecked;
    }

    public void setSwitchEnabled(boolean enabled) {
        mSwitchEnabled = enabled;
        notifyChanged();
    }

    @Override
    public void onBindViewHolder(PreferenceViewHolder holder) {
        super.onBindViewHolder(holder);
        mSwitch = (Switch) holder.itemView.findViewById(R.id.atiga_switch_widget);
        if (mSwitch == null) return;
        mSwitch.setOnCheckedChangeListener(null);
        mSwitch.setChecked(mChecked);
        mSwitch.setEnabled(mSwitchEnabled);
        mSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (callChangeListener(isChecked)) {
                mChecked = isChecked;
            } else {
                buttonView.setChecked(mChecked);
            }
        });
    }
}
