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

package id.my.atigaproject.atigasettings.deviceinfo;

import android.content.Context;
import android.os.SystemClock;
import android.os.UserHandle;
import android.provider.Settings;

import com.android.settings.R;
import com.android.settings.core.BasePreferenceController;

import java.util.Locale;

public class DeepSleepPreferenceController extends BasePreferenceController {

    public DeepSleepPreferenceController(Context context, String preferenceKey) {
        super(context, preferenceKey);
    }

    @Override
    public int getAvailabilityStatus() {
        return AVAILABLE;
    }

    @Override
    public CharSequence getSummary() {
        final long deepSleepMs = Settings.System.getLongForUser(
                mContext.getContentResolver(),
                Settings.System.BATTERY_MONITOR_DEEP_SLEEP, -1, UserHandle.USER_CURRENT);
        if (deepSleepMs < 0 || deepSleepMs > SystemClock.elapsedRealtime()) {
            return mContext.getString(R.string.device_info_not_available);
        }
        return formatDuration(deepSleepMs);
    }

    private static String formatDuration(long ms) {
        final long totalMinutes = ms / 60000;
        final long hours = totalMinutes / 60;
        final long minutes = totalMinutes % 60;
        if (hours > 0) {
            return String.format(Locale.US, "%dh %02dm", hours, minutes);
        }
        return String.format(Locale.US, "%dm", minutes);
    }
}
