/*
 * Copyright (C) 2022 The AtigaOS Project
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

package id.my.atigaproject.atigasettings.dashboard.usercard;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * FrameLayout that clips children to asymmetric rounded corners (22dp top, 10dp bottom)
 * matching bg_user_card_top. Android 10 cannot clip to a mixed-radius Outline (MODE_CONVEX_PATH),
 * so clipping is applied via canvas.clipPath in dispatchDraw.
 */
public class UserCardLayout extends FrameLayout {

    private static final float TOP_RADIUS_DP = 22f;
    private static final float BOTTOM_RADIUS_DP = 10f;

    private final Path mClipPath = new Path();
    private final RectF mRect = new RectF();
    private final float[] mRadii;

    public UserCardLayout(@NonNull Context context) {
        this(context, null);
    }

    public UserCardLayout(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public UserCardLayout(@NonNull Context context, @Nullable AttributeSet attrs,
            int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        setClipChildren(true);
        setClipToPadding(true);

        final DisplayMetrics dm = getResources().getDisplayMetrics();
        final float topPx = TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, TOP_RADIUS_DP, dm);
        final float bottomPx = TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, BOTTOM_RADIUS_DP, dm);
        mRadii = new float[] {
                topPx, topPx,
                topPx, topPx,
                bottomPx, bottomPx,
                bottomPx, bottomPx
        };
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        mClipPath.reset();
        if (w > 0 && h > 0) {
            mRect.set(0f, 0f, w, h);
            mClipPath.addRoundRect(mRect, mRadii, Path.Direction.CW);
        }
    }

    @Override
    protected void dispatchDraw(Canvas canvas) {
        if (mClipPath.isEmpty()) {
            super.dispatchDraw(canvas);
            return;
        }
        final int save = canvas.save();
        canvas.clipPath(mClipPath);
        super.dispatchDraw(canvas);
        canvas.restoreToCount(save);
    }
}
