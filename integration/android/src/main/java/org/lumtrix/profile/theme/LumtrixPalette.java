package org.lumtrix.profile.theme;

import android.graphics.Color;

/** Shared LUMTRIX PROFILE colors. No Telegram account or network data is read here. */
public final class LumtrixPalette {
    public static final int BACKGROUND = Color.rgb(8, 8, 17);
    public static final int SURFACE = Color.rgb(17, 17, 31);
    public static final int SURFACE_ELEVATED = Color.rgb(25, 24, 43);
    public static final int VIOLET = Color.rgb(155, 92, 255);
    public static final int BLUE = Color.rgb(57, 123, 255);
    public static final int TEXT_PRIMARY = Color.rgb(244, 241, 255);
    public static final int TEXT_MUTED = Color.rgb(150, 146, 170);
    public static final int OUTLINE = Color.rgb(48, 38, 74);
    public static final int SUCCESS = Color.rgb(85, 214, 164);
    public static final int WARNING = Color.rgb(255, 190, 105);

    private LumtrixPalette() {
        throw new AssertionError("No instances");
    }
}
