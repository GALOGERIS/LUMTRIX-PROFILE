package org.lumtrix.profile.data;

import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.UserConfig;
import org.telegram.tgnet.tl.TL_stars;
import org.telegram.ui.Stars.StarsController;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Read-only bridge to the signed-in Telegram account's saved Star Gifts.
 *
 * The data comes from Telegram's own getSavedStarGifts flow through StarsController.
 * This class never fabricates gifts and never changes ownership or account state.
 */
public final class LumtrixTelegramGiftSource implements NotificationCenter.NotificationCenterDelegate {
    public interface Listener {
        void onGiftsChanged(List<GiftRecord> gifts, int totalCount, boolean loading, boolean endReached);
    }

    public static final class GiftRecord {
        public final TL_stars.SavedStarGift savedGift;
        public final TL_stars.StarGift gift;
        public final String title;
        public final String slug;
        public final int collectibleNumber;
        public final String modelName;
        public final boolean unique;

        private GiftRecord(TL_stars.SavedStarGift saved) {
            savedGift = saved;
            gift = saved == null ? null : saved.gift;
            unique = gift instanceof TL_stars.TL_starGiftUnique;
            title = gift == null || gift.title == null || gift.title.isEmpty()
                    ? "Telegram Gift" : gift.title;
            slug = gift == null ? "" : safe(gift.slug);
            collectibleNumber = unique ? gift.num : 0;
            modelName = findModelName(gift);
        }

        private static String findModelName(TL_stars.StarGift gift) {
            if (gift == null || gift.attributes == null) return "";
            for (TL_stars.StarGiftAttribute attribute : gift.attributes) {
                if (attribute instanceof TL_stars.starGiftAttributeModel) {
                    String name = ((TL_stars.starGiftAttributeModel) attribute).name;
                    return safe(name);
                }
            }
            return "";
        }

        private static String safe(String value) {
            return value == null ? "" : value;
        }
    }

    private final int account;
    private final long dialogId;
    private final StarsController.GiftsList giftsList;
    private Listener listener;
    private boolean closed;

    public LumtrixTelegramGiftSource(Listener listener) {
        this.account = UserConfig.selectedAccount;
        this.dialogId = UserConfig.getInstance(account).getClientUserId();
        this.listener = listener;
        this.giftsList = StarsController.getInstance(account).getProfileGiftsList(dialogId);
        NotificationCenter.getInstance(account).addObserver(this, NotificationCenter.starUserGiftsLoaded);
        publish();
    }

    public void loadMore() {
        if (!closed && giftsList != null && !giftsList.loading && !giftsList.endReached) {
            giftsList.load();
        }
        publish();
    }

    public void refresh() {
        if (closed) return;
        giftsList.invalidate(true);
        publish();
    }

    public void close() {
        if (closed) return;
        closed = true;
        NotificationCenter.getInstance(account).removeObserver(this, NotificationCenter.starUserGiftsLoaded);
        listener = null;
    }

    @Override
    public void didReceivedNotification(int id, int account, Object... args) {
        if (closed || account != this.account || id != NotificationCenter.starUserGiftsLoaded || args == null || args.length < 2) return;
        if (!(args[0] instanceof Long) || ((Long) args[0]) != dialogId) return;
        if (args[1] != giftsList) return;
        publish();
    }

    private void publish() {
        if (closed || listener == null || giftsList == null) return;
        ArrayList<GiftRecord> snapshot = new ArrayList<>();
        for (TL_stars.SavedStarGift saved : giftsList.gifts) {
            if (saved != null && saved.gift != null && !saved.refunded && !saved.unsaved) {
                snapshot.add(new GiftRecord(saved));
            }
        }
        listener.onGiftsChanged(Collections.unmodifiableList(snapshot),
                giftsList.getTotalCount(), giftsList.loading, giftsList.endReached);
    }
}
