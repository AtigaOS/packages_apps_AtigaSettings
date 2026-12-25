package id.my.atigaproject.atigasettings.dashboard.usercard;

import android.app.WallpaperManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.os.UserManager;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.DrawableRes;
import androidx.preference.Preference;
import androidx.preference.PreferenceViewHolder;

import com.android.settings.R;

import java.util.ArrayList;
import java.util.List;

public class UserCardPreference extends Preference {

    private static class Action {
        final int iconRes;
        final CharSequence desc;
        final View.OnClickListener listener;

        Action(int iconRes, CharSequence desc, View.OnClickListener listener) {
            this.iconRes = iconRes;
            this.desc = desc;
            this.listener = listener;
        }
    }

    private final List<Action> mActions = new ArrayList<>();

    public UserCardPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
        setLayoutResource(R.layout.preference_user_card);
        setSelectable(false);
    }

    @Override
    public void onBindViewHolder(PreferenceViewHolder holder) {
        super.onBindViewHolder(holder);
        final Context ctx = getContext();

        final UserManager userManager = (UserManager) ctx.getSystemService(Context.USER_SERVICE);

        // Oval outline clips cleanly on API 21+; user_card_top uses UserCardTopLayout instead
        // because mixed corner radii produce MODE_CONVEX_PATH (unclippable on API 29).
        ImageView avatar = (ImageView) holder.findViewById(R.id.user_card_avatar);
        if (avatar != null) {
            avatar.setClipToOutline(true);
            final Bitmap icon = userManager == null ? null : userManager.getUserIcon();
            avatar.setImageBitmap(icon);
        }

        ImageView wallpaper = (ImageView) holder.findViewById(R.id.user_card_wallpaper);
        Drawable wp = WallpaperManager.getInstance(ctx).getDrawable();
        if (wp != null) {
            wallpaper.setImageDrawable(wp);
        }

        final TextView nameView = (TextView) holder.findViewById(R.id.user_card_name);
        final String userName = userManager == null ? null : userManager.getUserName();
        if (!TextUtils.isEmpty(userName)) {
            nameView.setText(userName);
        }

        holder.findViewById(R.id.user_card_multiuser).setOnClickListener(v ->
                ctx.startActivity(new Intent(Settings.ACTION_USER_SETTINGS)));

        LinearLayout container = (LinearLayout) holder.findViewById(R.id.user_card_actions);
        container.removeAllViews();
        container.setVisibility(mActions.isEmpty() ? View.GONE : View.VISIBLE);

        LayoutInflater inflater = LayoutInflater.from(ctx);
        int gap = (int) (3 * ctx.getResources().getDisplayMetrics().density);

        for (int i = 0; i < mActions.size(); i++) {
            Action a = mActions.get(i);
            View item = inflater.inflate(R.layout.preference_user_card_action, container, false);

            ((ImageView) item.findViewById(R.id.user_card_action_icon)).setImageResource(a.iconRes);
            item.setContentDescription(a.desc);
            item.setOnClickListener(a.listener);

            LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) item.getLayoutParams();
            lp.setMarginStart(i == 0 ? 0 : gap);
            lp.setMarginEnd(i == mActions.size() - 1 ? 0 : gap);

            container.addView(item);
        }
    }

    public void refresh() {
        notifyChanged();
    }

    public void addAction(@DrawableRes int iconRes, CharSequence desc,
            View.OnClickListener listener) {
        mActions.add(new Action(iconRes, desc, listener));
        notifyChanged();
    }

    public void clearActions() {
        mActions.clear();
        notifyChanged();
    }
}
