package org.lumtrix.profile.theme;

import android.app.Activity;
import android.os.Build;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;

/** Applies the dark LUMTRIX chrome to an Activity without changing Telegram screens. */
public final class LumtrixSystemBars {
    private LumtrixSystemBars() {
        throw new AssertionError("No instances");
    }

    public static void apply(Activity activity) {
        if (activity == null) {
            throw new IllegalArgumentException("activity must not be null");
        }

        Window window = activity.getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_NAVIGATION);
        window.setStatusBarColor(LumtrixPalette.BACKGROUND);
        window.setNavigationBarColor(LumtrixPalette.BACKGROUND);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.setNavigationBarDividerColor(LumtrixPalette.OUTLINE);
        }

        View decor = window.getDecorView();
        decor.setSystemUiVisibility(0); // Light icons on the dark system bars.
    }
}
