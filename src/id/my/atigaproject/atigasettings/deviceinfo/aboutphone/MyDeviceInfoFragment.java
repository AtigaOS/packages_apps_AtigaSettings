/*
 * Copyright (C) 2018 The Android Open Source Project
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

package id.my.atigaproject.atigasettings.deviceinfo.aboutphone;

import android.app.Activity;
import android.app.settings.SettingsEnums;
import android.content.Context;
import android.content.Intent;
import android.content.pm.UserInfo;
import android.os.Bundle;
import android.os.SystemProperties;
import android.os.UserManager;
import android.text.TextUtils;
import android.view.View;
import android.widget.TextView;

import androidx.preference.PreferenceScreen;

import com.android.settings.R;
import com.android.settings.Utils;
import com.android.settings.dashboard.DashboardFragment;
import com.android.settings.deviceinfo.BuildNumberPreferenceController;
import com.android.settings.deviceinfo.DeviceNamePreferenceController;
import com.android.settings.deviceinfo.FccEquipmentIdPreferenceController;
import com.android.settings.deviceinfo.ManualPreferenceController;
import com.android.settings.deviceinfo.RegulatoryInfoPreferenceController;
import com.android.settings.deviceinfo.SafetyInfoPreferenceController;
import com.android.settings.widget.EntityHeaderController;
import com.android.settingslib.core.AbstractPreferenceController;
import com.android.settingslib.core.lifecycle.Lifecycle;
import com.android.settingslib.widget.LayoutPreference;

import id.my.atigaproject.atigasettings.deviceinfo.UptimePreferenceController;
import id.my.atigaproject.atigasettings.deviceinfo.simstatus.SimStatusPreferenceController;
import id.my.atigaproject.atigasettings.util.MonetController;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MyDeviceInfoFragment extends DashboardFragment
        implements DeviceNamePreferenceController.DeviceNamePreferenceHost {

    private static final String LOG_TAG = "AtigaAboutPhone";
    private static final String KEY_MY_DEVICE_INFO_HEADER = "my_device_info_header";
    private static final String KEY_ABOUT_HEADER = "atiga_about_header";
    private static final String KEY_ABOUT_VERSIONS = "atiga_about_versions";
    private static final String KEY_ABOUT_INFO_CARD = "atiga_about_info_card";
    private static final String KEY_ABOUT_STATS_CARD = "atiga_about_stats_card";
    private static final String KEY_ABOUT_LEGAL_CARD = "atiga_about_legal_card";
    private static final String KEY_ABOUT_UPTIME_CARD = "atiga_about_uptime_card";

    private static final String PROP_VERSION = "id.my.atigaos.version";
    private static final String PROP_VERSION_DISPLAY = "id.my.atigaos.version.display";
    private static final Pattern VERSION_RELEASE_PATTERN = Pattern.compile("_r(\\d+)$");

    private BuildNumberPreferenceController mBuildNumberPreferenceController;
    private final Runnable mMonetListener = this::refreshAboutInfoCard;

    @Override
    public int getMetricsCategory() {
        return SettingsEnums.DEVICEINFO;
    }

    @Override
    public int getHelpResource() {
        return R.string.help_uri_about;
    }

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        use(DeviceNamePreferenceController.class).setHost(this /* parent */);
        mBuildNumberPreferenceController = use(BuildNumberPreferenceController.class);
        mBuildNumberPreferenceController.setHost(this /* parent */);
    }

    @Override
    public void onStart() {
        super.onStart();
        initHeader();
        updateAboutHeader();
        MonetController.get(getContext()).addListener(mMonetListener);
    }

    @Override
    public void onStop() {
        if (getContext() != null) {
            MonetController.get(getContext()).removeListener(mMonetListener);
        }
        super.onStop();
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshAboutInfoCard();
    }

    @Override
    protected String getLogTag() {
        return LOG_TAG;
    }

    @Override
    protected int getPreferenceScreenResId() {
        return R.xml.atiga_about_phone;
    }

    @Override
    protected List<AbstractPreferenceController> createPreferenceControllers(Context context) {
        return buildPreferenceControllers(context, this /* fragment */, getSettingsLifecycle());
    }

    private static List<AbstractPreferenceController> buildPreferenceControllers(
            Context context, MyDeviceInfoFragment fragment, Lifecycle lifecycle) {
        final List<AbstractPreferenceController> controllers = new ArrayList<>();
        controllers.add(new SimStatusPreferenceController(context, fragment));
        controllers.add(new RegulatoryInfoPreferenceController(context));
        controllers.add(new SafetyInfoPreferenceController(context));
        controllers.add(new ManualPreferenceController(context));
        controllers.add(new FccEquipmentIdPreferenceController(context));
        controllers.add(new UptimePreferenceController(context, lifecycle));
        return controllers;
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (mBuildNumberPreferenceController.onActivityResult(requestCode, resultCode, data)) {
            return;
        }
        super.onActivityResult(requestCode, resultCode, data);
    }

    private void updateAboutHeader() {
        final PreferenceScreen screen = getPreferenceScreen();
        if (screen == null) {
            return;
        }
        final LayoutPreference header = screen.findPreference(KEY_ABOUT_HEADER);
        if (header == null) {
            return;
        }
        final TextView versionView = header.findViewById(R.id.atiga_version_release);
        if (versionView == null) {
            return;
        }
        final String version = SystemProperties.get(PROP_VERSION, "");
        final String release = parseRelease(SystemProperties.get(PROP_VERSION_DISPLAY, ""));
        final String text;
        if (!TextUtils.isEmpty(version) && !TextUtils.isEmpty(release)) {
            text = version + " " + release;
        } else if (!TextUtils.isEmpty(version)) {
            text = version;
        } else {
            text = release;
        }
        versionView.setText(text);
    }

    private static String parseRelease(String display) {
        if (TextUtils.isEmpty(display)) {
            return "";
        }
        final Matcher matcher = VERSION_RELEASE_PATTERN.matcher(display);
        if (!matcher.find()) {
            return "";
        }
        return "Release " + matcher.group(1);
    }

    private void initHeader() {
        // TODO: Migrate into its own controller.
        final LayoutPreference headerPreference =
                getPreferenceScreen().findPreference(KEY_MY_DEVICE_INFO_HEADER);
        if (headerPreference == null) {
            return;
        }
        final boolean shouldDisplayHeader = getContext().getResources().getBoolean(
                R.bool.config_show_device_header_in_device_info);
        headerPreference.setVisible(shouldDisplayHeader);
        if (!shouldDisplayHeader) {
            return;
        }
        final View headerView = headerPreference.findViewById(R.id.entity_header);
        final Activity context = getActivity();
        final Bundle bundle = getArguments();
        final EntityHeaderController controller = EntityHeaderController
                .newInstance(context, this, headerView)
                .setRecyclerView(getListView(), getSettingsLifecycle())
                .setButtonActions(EntityHeaderController.ActionType.ACTION_NONE,
                        EntityHeaderController.ActionType.ACTION_NONE);

        // TODO: There may be an avatar setting action we can use here.
        final int iconId = bundle == null ? 0 : bundle.getInt("icon_id", 0);
        if (iconId == 0) {
            final UserManager userManager = (UserManager) getActivity().getSystemService(
                    Context.USER_SERVICE);
            final UserInfo info = Utils.getExistingUser(userManager,
                    android.os.Process.myUserHandle());
            controller.setLabel(info.name);
            controller.setIcon(
                    com.android.settingslib.Utils.getUserIcon(getActivity(), userManager, info));
        }

        controller.done(context, true /* rebindActions */);
    }

    @Override
    public void showDeviceNameWarningDialog(String deviceName) {
        DeviceNameWarningDialog.show(this);
    }

    public void onSetDeviceNameConfirm(boolean confirm) {
        final DeviceNamePreferenceController controller = use(DeviceNamePreferenceController.class);
        controller.updateDeviceName(confirm);
        refreshAboutInfoCard();
    }

    private void refreshAboutInfoCard() {
        final PreferenceScreen screen = getPreferenceScreen();
        if (screen == null) {
            return;
        }
        final AboutVersionsPreference versions = screen.findPreference(KEY_ABOUT_VERSIONS);
        if (versions != null) {
            versions.refresh();
        }
        final AboutStatsCardPreference statsCard = screen.findPreference(KEY_ABOUT_STATS_CARD);
        if (statsCard != null) {
            statsCard.refresh();
        }
        final AboutInfoCardPreference infoCard = screen.findPreference(KEY_ABOUT_INFO_CARD);
        if (infoCard != null) {
            infoCard.refresh();
        }
        final AboutInfoCardPreference legalCard = screen.findPreference(KEY_ABOUT_LEGAL_CARD);
        if (legalCard != null) {
            legalCard.refresh();
        }
        final AboutInfoCardPreference uptimeCard = screen.findPreference(KEY_ABOUT_UPTIME_CARD);
        if (uptimeCard != null) {
            uptimeCard.refresh();
        }
    }
}
