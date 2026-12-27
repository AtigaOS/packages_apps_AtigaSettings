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

package id.my.atigaproject.atigasettings.deviceinfo.aboutphone;

import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

public final class MonetStyle {

    public static final int CARD_OUTER = 0xFF000000;
    public static final int CARD_INNER = 0xFF1A1A1A;
    public static final int TEXT_PRIMARY = 0xFFFFFFFF;
    public static final int TEXT_SECONDARY = 0xB3FFFFFF;

    private MonetStyle() {
    }

    public static void styleCard(View outer, View inner, boolean themed, int bg) {
        setCardColor(outer, themed ? bg : CARD_OUTER);
        setCardColor(inner, themed ? bg : CARD_INNER);
    }

    private static void setCardColor(View view, int color) {
        if (view == null) {
            return;
        }
        final Drawable background = view.getBackground();
        if (background == null) {
            return;
        }
        final Drawable mutated = background.mutate();
        if (mutated instanceof GradientDrawable) {
            ((GradientDrawable) mutated).setColor(color);
        }
        if (mutated != background) {
            view.setBackground(mutated);
        }
    }

    public static void styleIcon(ImageView view, boolean themed, int fg) {
        if (view == null) {
            return;
        }
        if (themed) {
            view.setColorFilter(fg);
        } else {
            view.clearColorFilter();
        }
    }

    public static void stylePrimaryText(TextView view, boolean themed, int fg) {
        if (view == null) {
            return;
        }
        view.setTextColor(themed ? fg : TEXT_PRIMARY);
    }

    public static void styleSecondaryText(TextView view, boolean themed, int fg) {
        if (view == null) {
            return;
        }
        view.setTextColor(themed ? ((fg & 0x00FFFFFF) | 0xB3000000) : TEXT_SECONDARY);
    }
}
