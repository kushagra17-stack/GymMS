package ui.components;

import java.awt.*;

public class Theme {
    // Dark Background Layers
    public static final Color BG_DARKEST   = new Color(0x0D0D0D);
    public static final Color BG_DARK      = new Color(0x141414);
    public static final Color BG_PANEL     = new Color(0x1A1A2E);
    public static final Color BG_CARD      = new Color(0x16213E);
    public static final Color BG_SIDEBAR   = new Color(0x0F3460);
    public static final Color BG_HOVER     = new Color(0x1A4A7A);

    // Accent Colors
    public static final Color ACCENT_PRIMARY   = new Color(0xE94560);
    public static final Color ACCENT_SECONDARY = new Color(0x0F3460);
    public static final Color ACCENT_GREEN     = new Color(0x27AE60);
    public static final Color ACCENT_ORANGE    = new Color(0xF39C12);
    public static final Color ACCENT_CYAN      = new Color(0x00BCD4);
    public static final Color ACCENT_PURPLE    = new Color(0x9B59B6);
    public static final Color ACCENT_RED       = new Color(0xE74C3C);
    public static final Color ACCENT_GOLD      = new Color(0xFFD700);

    // Text Colors
    public static final Color TEXT_PRIMARY   = new Color(0xECF0F1);
    public static final Color TEXT_SECONDARY = new Color(0x95A5A6);
    public static final Color TEXT_MUTED     = new Color(0x636E72);
    public static final Color TEXT_ACCENT    = new Color(0xE94560);

    // Border
    public static final Color BORDER_COLOR = new Color(0x2C3E50);

    // Fonts
    public static Font getFont(int style, float size) {
        return new Font("Segoe UI", style, (int) size);
    }

    public static Font getBoldFont(float size) {
        return getFont(Font.BOLD, size);
    }

    public static Font getPlainFont(float size) {
        return getFont(Font.PLAIN, size);
    }

    public static Font getTitleFont() {
        return getBoldFont(22f);
    }

    public static Font getSubtitleFont() {
        return getPlainFont(13f);
    }

    public static Font getTableFont() {
        return getPlainFont(13f);
    }

    public static Font getHeaderFont() {
        return getBoldFont(13f);
    }
}
