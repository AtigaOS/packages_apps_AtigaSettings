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

package id.my.atigaproject.atigasettings.util;

import android.app.WallpaperColors;
import android.app.WallpaperManager;
import android.content.ComponentCallbacks;
import android.content.ContentResolver;
import android.content.Context;
import android.content.res.Configuration;
import android.database.ContentObserver;
import android.graphics.Color;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;

import com.android.systemui.monet.MonetPalette;

import java.util.ArrayList;
import java.util.List;

public final class MonetController {

    public static final String THEMED_ICON_KEY = "themed_icon";

    private static final long REFRESH_DEBOUNCE_MS = 500L;

    private static MonetController sInstance;

    private final Context mContext;
    private final ContentResolver mResolver;
    private final WallpaperManager mWallpaperManager;
    private final Handler mHandler = new Handler(Looper.getMainLooper());
    private final List<Runnable> mListeners = new ArrayList<>();

    private volatile boolean mThemedIconsEnabled;
    private volatile int[] mColors;
    private boolean mRefreshPosted;

    private final Runnable mRefreshRunnable = this::refresh;

    public static synchronized MonetController get(Context context) {
        if (sInstance == null) {
            sInstance = new MonetController(context.getApplicationContext());
        }
        return sInstance;
    }

    private MonetController(Context context) {
        mContext = context;
        mResolver = context.getContentResolver();
        mWallpaperManager = context.getSystemService(WallpaperManager.class);

        mThemedIconsEnabled = readThemedIconsEnabled();
        mColors = computeColors();

        mResolver.registerContentObserver(Settings.Secure.getUriFor(THEMED_ICON_KEY), false,
                new ContentObserver(mHandler) {
                    @Override
                    public void onChange(boolean selfChange) {
                        scheduleRefresh();
                    }
                });

        if (mWallpaperManager != null) {
            mWallpaperManager.addOnColorsChangedListener(
                    (colors, which) -> scheduleRefresh(), mHandler);
        }

        mContext.registerComponentCallbacks(new ComponentCallbacks() {
            @Override
            public void onConfigurationChanged(Configuration newConfig) {
                scheduleRefresh();
            }

            @Override
            public void onLowMemory() {
            }
        });
    }

    public boolean isThemedIconsEnabled() {
        return mThemedIconsEnabled;
    }

    public int[] getColors() {
        return mColors.clone();
    }

    public void addListener(Runnable listener) {
        if (listener != null && !mListeners.contains(listener)) {
            mListeners.add(listener);
        }
    }

    public void removeListener(Runnable listener) {
        mListeners.remove(listener);
    }

    private boolean readThemedIconsEnabled() {
        return Settings.Secure.getInt(mResolver, THEMED_ICON_KEY, 0) != 0;
    }

    private boolean isDark() {
        return (mContext.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
    }

    private int[] computeColors() {
        final boolean dark = isDark();
        WallpaperColors wallpaperColors = null;
        if (mWallpaperManager != null) {
            wallpaperColors = mWallpaperManager.getWallpaperColors(WallpaperManager.FLAG_SYSTEM);
            if (wallpaperColors == null) {
                wallpaperColors = mWallpaperManager.getWallpaperColors(WallpaperManager.FLAG_LOCK);
            }
        }
        if (wallpaperColors == null) {
            return dark ? MonetPalette.FALLBACK_DARK : MonetPalette.FALLBACK_LIGHT;
        }
        final Color primary = wallpaperColors.getPrimaryColor();
        final Color secondary = wallpaperColors.getSecondaryColor();
        final Color tertiary = wallpaperColors.getTertiaryColor();
        final int seed = MonetPalette.chooseSeed(
                primary == null ? 0 : primary.toArgb(),
                secondary == null ? 0 : secondary.toArgb(),
                tertiary == null ? 0 : tertiary.toArgb());
        return MonetPalette.getColors(seed, dark);
    }

    private void scheduleRefresh() {
        if (mRefreshPosted) {
            return;
        }
        mRefreshPosted = true;
        mHandler.postDelayed(mRefreshRunnable, REFRESH_DEBOUNCE_MS);
    }

    private void refresh() {
        mRefreshPosted = false;
        final boolean enabled = readThemedIconsEnabled();
        new Thread("MonetController") {
            @Override
            public void run() {
                final int[] colors = computeColors();
                mHandler.post(() -> {
                    final boolean changed = enabled != mThemedIconsEnabled
                            || colors[0] != mColors[0] || colors[1] != mColors[1];
                    mThemedIconsEnabled = enabled;
                    mColors = colors;
                    if (!changed) {
                        return;
                    }
                    for (Runnable listener : new ArrayList<>(mListeners)) {
                        listener.run();
                    }
                });
            }
        }.start();
    }
}
