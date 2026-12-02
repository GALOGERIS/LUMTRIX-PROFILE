package org.lumtrix.profile.ui;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.lumtrix.profile.theme.LumtrixPalette;

/**
 * Lightweight native profile preview card for the LUMTRIX-owned Profile Studio.
 * This is a local presentation component; it does not edit Telegram account data.
 */
public final class LumtrixProfilePreviewView extends LinearLayout {
    private final TextView nameView;
    private final TextView usernameView;
    private final TextView bioView;
    private final TextView badgeView;

    public LumtrixProfilePreviewView(Context context) {
        super(context);
        setOrientation(VERTICAL);
        setPadding(dp(20), dp(20), dp(20), dp(20));
        setBackground(panelBackground());
        setFocusable(true);
        setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);

        TextView eyebrow = text("PROFILE PREVIEW", 11, LumtrixPalette.VIOLET, true);
        eyebrow.setLetterSpacing(0.12f);
        addView(eyebrow, matchWrap());

        nameView = text("Your display name", 23, LumtrixPalette.TEXT_PRIMARY, true);
        LayoutParams nameParams = matchWrap();
        nameParams.topMargin = dp(18);
        addView(nameView, nameParams);

        usernameView = text("@username", 14, LumtrixPalette.TEXT_MUTED, false);
        LayoutParams usernameParams = matchWrap();
        usernameParams.topMargin = dp(4);
        addView(usernameView, usernameParams);

        bioView = text("Your profile bio appears here.", 14, LumtrixPalette.TEXT_PRIMARY, false);
        bioView.setLineSpacing(dp(3), 1f);
        LayoutParams bioParams = matchWrap();
        bioParams.topMargin = dp(14);
        addView(bioView, bioParams);

        badgeView = text("LUMTRIX PROFILE", 11, LumtrixPalette.TEXT_PRIMARY, true);
        badgeView.setGravity(Gravity.CENTER);
        badgeView.setPadding(dp(12), dp(8), dp(12), dp(8));
        badgeView.setBackground(pillBackground());
        LayoutParams badgeParams = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        badgeParams.topMargin = dp(18);
        addView(badgeView, badgeParams);

        setProfile("Your display name", "@username", "Your profile bio appears here.", "LUMTRIX PROFILE");
    }

    /** Updates only the local preview. It does not write to Telegram. */
    public void setProfile(String displayName, String username, String bio, String badge) {
        nameView.setText(nonEmpty(displayName, "Your display name"));
        usernameView.setText(nonEmpty(username, "@username"));
        bioView.setText(nonEmpty(bio, " "));
        badgeView.setText(nonEmpty(badge, "LUMTRIX PROFILE"));
        setContentDescription(
                nameView.getText() + ", " + usernameView.getText() + ". " + bioView.getText()
        );
    }

    private TextView text(String value, int sp, int color, boolean bold) {
        TextView view = new TextView(getContext());
        view.setText(value);
        view.setTextSize(sp);
        view.setTextColor(color);
        view.setTypeface(Typeface.DEFAULT, bold ? Typeface.BOLD : Typeface.NORMAL);
        view.setIncludeFontPadding(true);
        return view;
    }

    private GradientDrawable panelBackground() {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(LumtrixPalette.SURFACE);
        drawable.setCornerRadius(dp(22));
        drawable.setStroke(dp(1), LumtrixPalette.OUTLINE);
        return drawable;
    }

    private GradientDrawable pillBackground() {
        GradientDrawable drawable = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[] { LumtrixPalette.VIOLET, LumtrixPalette.BLUE }
        );
        drawable.setCornerRadius(dp(100));
        return drawable;
    }

    private LayoutParams matchWrap() {
        return new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private String nonEmpty(String value, String fallback) {
        return value == null || value.trim().isEmpty() ? fallback : value;
    }
}
