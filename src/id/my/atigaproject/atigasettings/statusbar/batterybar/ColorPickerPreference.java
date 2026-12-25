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

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.preference.Preference;

public class ColorPickerPreference extends Preference {

    private int mColor = Color.WHITE;

    public ColorPickerPreference(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public ColorPickerPreference(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public ColorPickerPreference(Context context) {
        this(context, null);
    }

    public void setColor(int color) {
        mColor = color;
        setSummary(formatColor(color));
    }

    public int getColor() {
        return mColor;
    }

    @Override
    protected Object onGetDefaultValue(TypedArray a, int index) {
        return a.getColor(index, Color.WHITE);
    }

    @Override
    protected void onSetInitialValue(boolean restorePersistedValue, Object defaultValue) {
        if (defaultValue instanceof Integer) {
            mColor = (Integer) defaultValue;
        } else if (restorePersistedValue) {
            mColor = getPersistedInt(mColor);
        }
        setColor(mColor);
    }

    @Override
    protected void onClick() {
        super.onClick();

        final Context context = getContext();
        final float density = context.getResources().getDisplayMetrics().density;
        final int padding = (int) (16 * density);

        final float[] hsv = new float[3];
        Color.colorToHSV(mColor, hsv);

        final LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(padding, padding, padding, padding);

        final View preview = new View(context);
        preview.setBackgroundColor(mColor);
        layout.addView(preview, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, (int) (48 * density)));

        final TextView hex = new TextView(context);
        hex.setText(formatColor(mColor));
        hex.setPadding(0, padding, 0, 0);
        layout.addView(hex);

        final int[] maxValues = {360, 100, 100};
        for (int i = 0; i < maxValues.length; i++) {
            final int index = i;
            final SeekBar bar = new SeekBar(context);
            bar.setMax(maxValues[i]);
            bar.setProgress(Math.round(hsv[i]));
            bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                    hsv[index] = progress;
                    final int color = Color.HSVToColor(hsv);
                    preview.setBackgroundColor(color);
                    hex.setText(formatColor(color));
                }

                @Override
                public void onStartTrackingTouch(SeekBar seekBar) {
                }

                @Override
                public void onStopTrackingTouch(SeekBar seekBar) {
                }
            });
            layout.addView(bar);
        }

        new AlertDialog.Builder(context)
                .setTitle(getTitle())
                .setView(layout)
                .setPositiveButton(android.R.string.ok, (dialog, which) -> {
                    final int color = Color.HSVToColor(hsv);
                    if (callChangeListener(color)) {
                        setColor(color);
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private static String formatColor(int color) {
        return String.format("#%08X", color);
    }
}
