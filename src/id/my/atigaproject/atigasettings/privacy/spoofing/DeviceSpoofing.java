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

import android.app.Activity;
import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.os.SystemProperties;
import android.provider.OpenableColumns;
import android.util.Log;
import android.widget.Toast;

import androidx.preference.Preference;
import androidx.preference.SwitchPreference;

import com.android.internal.logging.nano.MetricsProto;
import com.android.internal.util.atiga.PixelPropsUtils;
import com.android.settings.R;
import com.android.settings.SettingsPreferenceFragment;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;
import java.util.Locale;

public class DeviceSpoofing extends SettingsPreferenceFragment {

    private static final String TAG = DeviceSpoofing.class.getSimpleName();
    private static final String PIXEL_PROPS_PROP = "persist.sys.atiga.pixelprops";
    private static final String PIXEL_PROPS_JSON_PROP = "persist.sys.atiga.pixelprops.json";
    private static final String PROPS_JSON_DIR = "/data/spoofing";
    private static final String PROPS_JSON_DEFAULT = "props.json";
    private static final String KEY_PIXEL_PROPS = "atiga_pixel_props";
    private static final String KEY_PIXEL_PROPS_JSON = "atiga_pixel_props_json";
    private static final int REQUEST_IMPORT_JSON = 1001;

    private SwitchPreference mPixelPropsToggle;
    private Preference mJsonPref;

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

        mJsonPref = findPreference(KEY_PIXEL_PROPS_JSON);
        if (mJsonPref != null) {
            final String selected = SystemProperties.get(
                    PIXEL_PROPS_JSON_PROP, PROPS_JSON_DEFAULT);
            mJsonPref.setSummary(selected);
            mJsonPref.setOnPreferenceClickListener(preference -> {
                final Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("*/*");
                startActivityForResult(intent, REQUEST_IMPORT_JSON);
                return true;
            });
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_IMPORT_JSON && resultCode == Activity.RESULT_OK
                && data != null && data.getData() != null) {
            importJson(data.getData());
        }
    }

    private void importJson(Uri uri) {
        final Context context = getContext();
        if (context == null) {
            return;
        }
        final String fileName = getJsonFileName(context, uri);
        if (fileName == null) {
            Toast.makeText(context, R.string.atiga_pixel_props_json_invalid,
                    Toast.LENGTH_SHORT).show();
            return;
        }
        final Activity activity = getActivity();
        new Thread(() -> {
            boolean success = false;
            try (InputStream in = context.getContentResolver().openInputStream(uri)) {
                if (in != null) {
                    final File dir = new File(PROPS_JSON_DIR);
                    if (!dir.exists()) {
                        dir.mkdirs();
                    }
                    final File target = new File(dir, fileName);
                    try (OutputStream out = new FileOutputStream(target)) {
                        final byte[] buffer = new byte[4096];
                        int read;
                        while ((read = in.read(buffer)) != -1) {
                            out.write(buffer, 0, read);
                        }
                    }
                    success = true;
                }
            } catch (Exception e) {
                Log.w(TAG, "Failed to import JSON file", e);
            }
            final boolean imported = success;
            if (activity != null) {
                activity.runOnUiThread(() -> onJsonImported(fileName, imported));
            }
        }).start();
    }

    private void onJsonImported(String fileName, boolean success) {
        final Context context = getContext();
        if (context == null) {
            return;
        }
        if (!success) {
            Toast.makeText(context, R.string.atiga_pixel_props_json_import_failed,
                    Toast.LENGTH_SHORT).show();
            return;
        }
        SystemProperties.set(PIXEL_PROPS_JSON_PROP, fileName);
        if (mJsonPref != null) {
            mJsonPref.setSummary(fileName);
        }
        forceStopSpoofedApps();
    }

    private static String getJsonFileName(Context context, Uri uri) {
        String name = null;
        try (Cursor cursor = context.getContentResolver().query(uri,
                new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                final int index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (index >= 0) {
                    name = cursor.getString(index);
                }
            }
        } catch (Exception e) {
            Log.w(TAG, "Failed to query display name", e);
        }
        if (name == null) {
            name = uri.getLastPathSegment();
            if (name != null) {
                final int separator = Math.max(name.lastIndexOf('/'), name.lastIndexOf(':'));
                if (separator >= 0) {
                    name = name.substring(separator + 1);
                }
            }
        }
        if (name == null) {
            return null;
        }
        name = new File(name).getName();
        if (name.isEmpty() || !name.toLowerCase(Locale.US).endsWith(".json")) {
            return null;
        }
        return name;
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
