package org.lumtrix.profile.ui;

import android.app.Activity;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.lumtrix.profile.data.LumtrixTelegramGiftSource;
import org.lumtrix.profile.theme.LumtrixPalette;
import org.lumtrix.profile.theme.LumtrixSystemBars;
import org.telegram.messenger.ImageLocation;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.Components.BackupImageView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Native gallery backed by the signed-in Telegram account's saved Star Gifts. */
public final class LumtrixGiftGalleryActivity extends Activity
        implements LumtrixTelegramGiftSource.Listener {
    private final List<LumtrixTelegramGiftSource.GiftRecord> visibleGifts = new ArrayList<>();
    private LumtrixTelegramGiftSource giftSource;
    private LinearLayout results;
    private TextView count;
    private TextView empty;
    private Button moreButton;
    private String query = "";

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
        TextView subtitle = text("LUMTRIX PROFILE  /  TELEGRAM ACCOUNT", 11, LumtrixPalette.VIOLET, true);
        LinearLayout.LayoutParams sub = matchWrap();
        sub.topMargin = dp(7);
        root.addView(subtitle, sub);

        TextView note = text(
                "GIFTS LOADED FROM YOUR SIGNED-IN TELEGRAM ACCOUNT. Unique numbers and model names appear only when Telegram returns those fields. This is not an on-chain ownership check.",
                12, LumtrixPalette.TEXT_MUTED, false);
        note.setLineSpacing(dp(4), 1f);
        LinearLayout.LayoutParams noteParams = matchWrap();
        noteParams.topMargin = dp(16);
        noteParams.bottomMargin = dp(16);
        root.addView(note, noteParams);

        EditText search = new EditText(this);
        search.setSingleLine(true);
        search.setTextSize(14);
        search.setHint("Search gifts and models");
        search.setHintTextColor(LumtrixPalette.TEXT_MUTED);
        search.setTextColor(LumtrixPalette.TEXT_PRIMARY);
        search.setPadding(dp(16), 0, dp(16), 0);
        search.setBackground(roundRect(LumtrixPalette.SURFACE_ELEVATED, LumtrixPalette.OUTLINE, 14));
        root.addView(search, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(50)));

        count = text("Loading your Telegram gifts…", 11, LumtrixPalette.TEXT_MUTED, true);
        LinearLayout.LayoutParams countParams = matchWrap();
        countParams.topMargin = dp(16);
        countParams.bottomMargin = dp(10);
        root.addView(count, countParams);

        results = new LinearLayout(this);
        results.setOrientation(LinearLayout.VERTICAL);
        root.addView(results, matchWrap());

        empty = text("No gifts found.", 13, LumtrixPalette.TEXT_MUTED, false);
        empty.setGravity(Gravity.CENTER);
        empty.setPadding(dp(12), dp(28), dp(12), dp(28));
        root.addView(empty, matchWrap());

        moreButton = new Button(this);
        moreButton.setText("Load more gifts");
        moreButton.setAllCaps(false);
        moreButton.setTextColor(LumtrixPalette.TEXT_PRIMARY);
        moreButton.setBackgroundTintList(android.content.res.ColorStateList.valueOf(LumtrixPalette.SURFACE_ELEVATED));
        moreButton.setOnClickListener(v -> {
            if (giftSource != null) giftSource.loadMore();
        });
        LinearLayout.LayoutParams moreParams = matchWrap();
        moreParams.topMargin = dp(12);
        root.addView(moreButton, moreParams);

        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                query = s == null ? "" : s.toString();
                render();
            }
            @Override public void afterTextChanged(Editable s) { }
        });

        setContentView(scroll);
        giftSource = new LumtrixTelegramGiftSource(this);
    }

    @Override
    public void onGiftsChanged(List<LumtrixTelegramGiftSource.GiftRecord> gifts,
                               int totalCount, boolean loading, boolean endReached) {
        visibleGifts.clear();
        visibleGifts.addAll(gifts);
        count.setText(gifts.size() + " LOADED  /  " + totalCount + " TOTAL");
        moreButton.setVisibility(endReached ? View.GONE : View.VISIBLE);
        moreButton.setEnabled(!loading);
        moreButton.setText(loading ? "Loading…" : "Load more gifts");
        render();
    }

    private void render() {
        if (results == null || count == null) return;
        String normalized = query.trim().toLowerCase(Locale.ROOT);
        ArrayList<LumtrixTelegramGiftSource.GiftRecord> filtered = new ArrayList<>();
        for (LumtrixTelegramGiftSource.GiftRecord gift : visibleGifts) {
            String searchable = (gift.title + " " + gift.modelName + " " + gift.slug).toLowerCase(Locale.ROOT);
            if (searchable.contains(normalized)) filtered.add(gift);
        }

        results.removeAllViews();
        empty.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
        if (filtered.isEmpty()) {
            empty.setText(visibleGifts.isEmpty()
                    ? "No saved Telegram gifts were returned for this account."
                    : "No gifts match your search.");
        }

        for (int i = 0; i < filtered.size(); i += 2) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rowParams = matchWrap();
            rowParams.bottomMargin = dp(12);
            results.addView(row, rowParams);
            row.addView(giftCard(filtered.get(i)), new LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            if (i + 1 < filtered.size()) {
                row.addView(new View(this), new LinearLayout.LayoutParams(dp(12), 1));
                row.addView(giftCard(filtered.get(i + 1)), new LinearLayout.LayoutParams(0,
                        LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            } else {
                row.addView(new View(this), new LinearLayout.LayoutParams(dp(12), 1));
                row.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 1f));
            }
        }
    }

    private LinearLayout giftCard(LumtrixTelegramGiftSource.GiftRecord record) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(12), dp(12), dp(12), dp(14));
        card.setBackground(roundRect(LumtrixPalette.SURFACE, LumtrixPalette.OUTLINE, 18));

        BackupImageView artwork = new BackupImageView(this);
        artwork.setAspectFit(true);
        artwork.setRoundRadius(dp(12));
        artwork.setBackground(roundRect(LumtrixPalette.SURFACE_ELEVATED, LumtrixPalette.OUTLINE, 14));
        TLRPC.Document document = record.gift == null ? null : record.gift.getDocument();
        if (document != null) {
            artwork.setImage(ImageLocation.getForDocument(document), "160_160", null, null, null);
        }
        card.addView(artwork, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(116)));

        TextView name = text(record.title, 13, LumtrixPalette.TEXT_PRIMARY, true);
        LinearLayout.LayoutParams nameParams = matchWrap();
        nameParams.topMargin = dp(12);
        card.addView(name, nameParams);

        if (record.unique && record.collectibleNumber > 0) {
            TextView serial = text("#" + record.collectibleNumber, 12, LumtrixPalette.VIOLET, true);
            LinearLayout.LayoutParams serialParams = matchWrap();
            serialParams.topMargin = dp(4);
            card.addView(serial, serialParams);
        }
        if (!record.modelName.isEmpty()) {
            TextView model = text("MODEL  " + record.modelName, 10, LumtrixPalette.TEXT_MUTED, false);
            LinearLayout.LayoutParams modelParams = matchWrap();
            modelParams.topMargin = dp(5);
            card.addView(model, modelParams);
        }

        TextView status = text(record.unique ? "TELEGRAM COLLECTIBLE" : "TELEGRAM GIFT",
                9, LumtrixPalette.SUCCESS, true);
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

    @Override
    protected void onDestroy() {
        if (giftSource != null) {
            giftSource.close();
            giftSource = null;
        }
        super.onDestroy();
    }
}
