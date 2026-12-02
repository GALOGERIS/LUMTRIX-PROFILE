package org.lumtrix.profile.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.lumtrix.profile.theme.LumtrixPalette;
import org.lumtrix.profile.theme.LumtrixSystemBars;

/**
 * Local profile appearance studio. Changes are saved only in this app's private preferences.
 * It does not update Telegram profile fields or claim collectible ownership.
 */
public final class LumtrixProfileStudioActivity extends Activity {
    private static final String PREFS = "lumtrix_profile_studio";
    private static final String KEY_NAME = "display_name";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_BIO = "bio";
    private static final String KEY_BADGE = "badge";

    private LumtrixProfilePreviewView preview;
    private String displayName;
    private String username;
    private String bio;
    private String badge;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        LumtrixSystemBars.apply(this);

        android.content.SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        displayName = prefs.getString(KEY_NAME, "Your display name");
        username = prefs.getString(KEY_USERNAME, "@username");
        bio = prefs.getString(KEY_BIO, "Your profile bio appears here.");
        badge = prefs.getString(KEY_BADGE, "LUMTRIX PROFILE");

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(LumtrixPalette.BACKGROUND);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(28), dp(20), dp(28));
        scroll.addView(root);

        TextView title = label("LUMTRIX PROFILE", 25, LumtrixPalette.TEXT_PRIMARY, true);
        root.addView(title, matchWrap());

        TextView subtitle = label("PROFILE STUDIO  •  LOCAL PREVIEW", 11, LumtrixPalette.VIOLET, true);
        LinearLayout.LayoutParams subtitleParams = matchWrap();
        subtitleParams.topMargin = dp(7);
        root.addView(subtitle, subtitleParams);

        preview = new LumtrixProfilePreviewView(this);
        LinearLayout.LayoutParams previewParams = matchWrap();
        previewParams.topMargin = dp(26);
        root.addView(preview, previewParams);
        refreshPreview();

        addEditor(root, "Display name", () -> edit(KEY_NAME, "Display name", displayName, InputType.TYPE_CLASS_TEXT));
        addEditor(root, "Username label", () -> edit(KEY_USERNAME, "Username label", username, InputType.TYPE_CLASS_TEXT));
        addEditor(root, "Bio", () -> edit(KEY_BIO, "Bio", bio, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE));
        addEditor(root, "Badge text", () -> edit(KEY_BADGE, "Badge text", badge, InputType.TYPE_CLASS_TEXT));
        addEditor(root, "Open NFT Gift Gallery", () -> startActivity(new Intent(this, LumtrixGiftGalleryActivity.class)));

        TextView notice = label(
                "LOCAL PREVIEW ONLY\nThese settings change how your profile is presented inside LUMTRIX. They do not change your Telegram account or prove ownership of NFT gifts.",
                12, LumtrixPalette.TEXT_MUTED, false
        );
        notice.setLineSpacing(dp(4), 1f);
        LinearLayout.LayoutParams noticeParams = matchWrap();
        noticeParams.topMargin = dp(24);
        root.addView(notice, noticeParams);

        setContentView(scroll);
    }

    private void addEditor(LinearLayout root, String text, Runnable action) {
        Button button = new Button(this);
        button.setText(text);
        button.setTextColor(LumtrixPalette.TEXT_PRIMARY);
        button.setAllCaps(false);
        button.setTextSize(15);
        button.setBackgroundTintList(android.content.res.ColorStateList.valueOf(LumtrixPalette.SURFACE_ELEVATED));
        button.setOnClickListener(v -> action.run());
        LinearLayout.LayoutParams params = matchWrap();
        params.topMargin = dp(10);
        root.addView(button, params);
    }

    private void edit(String key, String title, String current, int inputType) {
        EditText input = new EditText(this);
        input.setSingleLine((inputType & InputType.TYPE_TEXT_FLAG_MULTI_LINE) == 0);
        input.setInputType(inputType);
        input.setText(current);
        input.setSelection(input.length());

        new AlertDialog.Builder(this)
                .setTitle(title)
                .setView(input)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", (dialog, which) -> {
                    String value = input.getText().toString().trim();
                    if (key.equals(KEY_NAME)) displayName = value;
                    if (key.equals(KEY_USERNAME)) username = value;
                    if (key.equals(KEY_BIO)) bio = value;
                    if (key.equals(KEY_BADGE)) badge = value;
                    getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                            .putString(KEY_NAME, displayName)
                            .putString(KEY_USERNAME, username)
                            .putString(KEY_BIO, bio)
                            .putString(KEY_BADGE, badge)
                            .apply();
                    refreshPreview();
                })
                .show();
    }

    private void refreshPreview() {
        if (preview != null) {
            preview.setProfile(displayName, username, bio, badge);
        }
    }

    private TextView label(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setGravity(Gravity.START);
        view.setTypeface(android.graphics.Typeface.DEFAULT, bold ? android.graphics.Typeface.BOLD : android.graphics.Typeface.NORMAL);
        return view;
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
