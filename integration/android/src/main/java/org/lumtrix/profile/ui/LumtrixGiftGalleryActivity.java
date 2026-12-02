package org.lumtrix.profile.ui;

import android.app.Activity;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.lumtrix.profile.theme.LumtrixPalette;
import org.lumtrix.profile.theme.LumtrixSystemBars;

/**
 * Native NFT gift gallery shell. Entries are illustrative demo records until backed
 * by Telegram collectible data and verified media; none imply ownership.
 */
public final class LumtrixGiftGalleryActivity extends Activity {
    private static final String[][] GIFTS = {
            {"PLUSH PEPE", "Collectible gift • media pending", "DEMO ITEM", "0x9B5CFF", "0x397BFF"},
            {"MONEYPOT", "Collectible gift • media pending", "DEMO ITEM", "0x263B73", "0x9B5CFF"},
            {"SAKURAFLOWER", "Collectible gift • media pending", "DEMO ITEM", "0x8B3F77", "0xE98BBE"},
            {"SNOOPCIGAR", "Collectible gift • media pending", "DEMO ITEM", "0x4A347E", "0xB18BFF"}
    };

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        LumtrixSystemBars.apply(this);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(LumtrixPalette.BACKGROUND);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(28), dp(20), dp(32));
        scroll.addView(root);

        TextView title = text("GIFT COLLECTION", 24, LumtrixPalette.TEXT_PRIMARY, true);
        root.addView(title, matchWrap());

        TextView subtitle = text("LUMTRIX PROFILE  /  NFT GALLERY", 11, LumtrixPalette.VIOLET, true);
        LinearLayout.LayoutParams sub = matchWrap();
        sub.topMargin = dp(7);
        root.addView(subtitle, sub);

        TextView note = text(
                "DEMO SHOWCASE — these sample cards are not connected to a Telegram account. " +
                "Ownership, collectible numbers and original animations will appear only when verified source data is connected.",
                12, LumtrixPalette.TEXT_MUTED, false);
        note.setLineSpacing(dp(3), 1f);
        LinearLayout.LayoutParams noteParams = matchWrap();
        noteParams.topMargin = dp(18);
        noteParams.bottomMargin = dp(18);
        root.addView(note, noteParams);

        for (String[] gift : GIFTS) {
            root.addView(giftCard(gift), matchWrap());
        }
        setContentView(scroll);
    }

    private LinearLayout giftCard(String[] gift) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(16), dp(16), dp(16));
        GradientDrawable background = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[] { android.graphics.Color.parseColor(gift[3]), android.graphics.Color.parseColor(gift[4]) });
        background.setCornerRadius(dp(22));
        background.setStroke(dp(1), LumtrixPalette.OUTLINE);
        card.setBackground(background);

        TextView art = text("✦", 42, LumtrixPalette.TEXT_PRIMARY, true);
        art.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams artParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(104));
        card.addView(art, artParams);

        TextView name = text(gift[0], 17, LumtrixPalette.TEXT_PRIMARY, true);
        LinearLayout.LayoutParams nameParams = matchWrap();
        nameParams.topMargin = dp(12);
        card.addView(name, nameParams);

        TextView detail = text(gift[1], 12, LumtrixPalette.TEXT_PRIMARY, false);
        LinearLayout.LayoutParams detailParams = matchWrap();
        detailParams.topMargin = dp(4);
        card.addView(detail, detailParams);

        TextView status = text(gift[2] + "  •  NOT VERIFIED", 10, LumtrixPalette.TEXT_PRIMARY, true);
        LinearLayout.LayoutParams statusParams = matchWrap();
        statusParams.topMargin = dp(12);
        card.addView(status, statusParams);

        LinearLayout.LayoutParams outer = matchWrap();
        outer.bottomMargin = dp(14);
        card.setLayoutParams(outer);
        return card;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setTypeface(Typeface.DEFAULT, bold ? Typeface.BOLD : Typeface.NORMAL);
        return view;
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
