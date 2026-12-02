package org.lumtrix.profile.ui;

import android.app.Activity;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.lumtrix.profile.theme.LumtrixPalette;
import org.lumtrix.profile.theme.LumtrixSystemBars;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Native NFT gift gallery foundation.
 *
 * The built-in entries are design placeholders only. This screen deliberately does not
 * infer Telegram ownership, collectible numbers, models, or media from their names.
 * Replace the demo source only when real account gift objects are wired from Telegram.
 */
public final class LumtrixGiftGalleryActivity extends Activity {
    private static final String[][] DEMO_GIFTS = {
            {"PLUSH PEPE", "Telegram gift", "0x9B5CFF", "0x397BFF"},
            {"MONEYPOT", "Telegram gift", "0x263B73", "0x9B5CFF"},
            {"SAKURAFLOWER", "Telegram gift", "0x8B3F77", "0xE98BBE"},
            {"SNOOPCIGAR", "Telegram gift", "0x4A347E", "0xB18BFF"}
    };

    private final List<String[]> visibleGifts = new ArrayList<>();
    private LinearLayout results;
    private TextView count;
    private TextView empty;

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

        root.addView(text("GIFT COLLECTION", 25, LumtrixPalette.TEXT_PRIMARY, true), matchWrap());
        TextView subtitle = text("LUMTRIX PROFILE  /  NFT GALLERY", 11, LumtrixPalette.VIOLET, true);
        LinearLayout.LayoutParams sub = matchWrap();
        sub.topMargin = dp(7);
        root.addView(subtitle, sub);

        TextView note = text(
                "DEMO SHOWCASE  •  NOT CONNECTED TO YOUR TELEGRAM ACCOUNT\n" +
                "Sample designs only. Ownership, collectible numbers, models and original animations are not verified or displayed.",
                12, LumtrixPalette.TEXT_MUTED, false);
        note.setLineSpacing(dp(4), 1f);
        LinearLayout.LayoutParams noteParams = matchWrap();
        noteParams.topMargin = dp(18);
        noteParams.bottomMargin = dp(18);
        root.addView(note, noteParams);

        EditText search = new EditText(this);
        search.setSingleLine(true);
        search.setTextSize(14);
        search.setHint("Search gifts");
        search.setHintTextColor(LumtrixPalette.TEXT_MUTED);
        search.setTextColor(LumtrixPalette.TEXT_PRIMARY);
        search.setPadding(dp(16), 0, dp(16), 0);
        search.setBackground(roundRect(LumtrixPalette.SURFACE_ELEVATED, LumtrixPalette.OUTLINE, 14));
        root.addView(search, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(50)));

        count = text("", 11, LumtrixPalette.TEXT_MUTED, true);
        LinearLayout.LayoutParams countParams = matchWrap();
        countParams.topMargin = dp(16);
        countParams.bottomMargin = dp(10);
        root.addView(count, countParams);

        results = new LinearLayout(this);
        results.setOrientation(LinearLayout.VERTICAL);
        root.addView(results, matchWrap());

        empty = text("No gifts match your search.", 13, LumtrixPalette.TEXT_MUTED, false);
        empty.setGravity(Gravity.CENTER);
        empty.setPadding(dp(12), dp(28), dp(12), dp(28));
        root.addView(empty, matchWrap());

        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                render(s == null ? "" : s.toString());
            }
            @Override public void afterTextChanged(Editable s) { }
        });

        setContentView(scroll);
        render("");
    }

    private void render(String query) {
        visibleGifts.clear();
        String normalized = query.trim().toLowerCase(Locale.ROOT);
        for (String[] gift : DEMO_GIFTS) {
            if (gift[0].toLowerCase(Locale.ROOT).contains(normalized)) {
                visibleGifts.add(gift);
            }
        }

        results.removeAllViews();
        count.setText(visibleGifts.size() + " SAMPLE GIFTS  •  0 VERIFIED");
        empty.setVisibility(visibleGifts.isEmpty() ? View.VISIBLE : View.GONE);

        for (int i = 0; i < visibleGifts.size(); i += 2) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rowParams = matchWrap();
            rowParams.bottomMargin = dp(12);
            results.addView(row, rowParams);

            row.addView(giftCard(visibleGifts.get(i)), new LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            if (i + 1 < visibleGifts.size()) {
                View gap = new View(this);
                row.addView(gap, new LinearLayout.LayoutParams(dp(12), 1));
                row.addView(giftCard(visibleGifts.get(i + 1)), new LinearLayout.LayoutParams(0,
                        LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            } else {
                row.addView(new View(this), new LinearLayout.LayoutParams(dp(12), 1));
                row.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 1f));
            }
        }
    }

    private LinearLayout giftCard(String[] gift) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(12), dp(12), dp(12), dp(14));
        card.setBackground(roundRect(LumtrixPalette.SURFACE, LumtrixPalette.OUTLINE, 18));

        GradientDrawable artwork = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[] { android.graphics.Color.parseColor(gift[2]), android.graphics.Color.parseColor(gift[3]) });
        artwork.setCornerRadius(dp(14));
        TextView art = text("✦", 38, LumtrixPalette.TEXT_PRIMARY, true);
        art.setGravity(Gravity.CENTER);
        art.setBackground(artwork);
        card.addView(art, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(112)));

        TextView name = text(gift[0], 13, LumtrixPalette.TEXT_PRIMARY, true);
        LinearLayout.LayoutParams nameParams = matchWrap();
        nameParams.topMargin = dp(12);
        card.addView(name, nameParams);

        TextView type = text(gift[1], 10, LumtrixPalette.TEXT_MUTED, false);
        LinearLayout.LayoutParams typeParams = matchWrap();
        typeParams.topMargin = dp(3);
        card.addView(type, typeParams);

        TextView status = text("DEMO  •  NOT VERIFIED", 9, LumtrixPalette.WARNING, true);
        LinearLayout.LayoutParams statusParams = matchWrap();
        statusParams.topMargin = dp(10);
        card.addView(status, statusParams);
        return card;
    }

    private GradientDrawable roundRect(int color, int stroke, int radius) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(dp(radius));
        shape.setStroke(dp(1), stroke);
        return shape;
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
        return new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
