package ru.rescuehub.util;

import java.awt.*;

/** Shared Rescue Hub palette: calm sky blue with soft, readable status accents. */
public final class UIConstants {
    public static final Color BACKGROUND = new Color(238, 245, 255);
    public static final Color CARD_BG = new Color(255, 255, 255);
    public static final Color ACCENT = new Color(43, 139, 226);
    public static final Color ACCENT_DARK = new Color(29, 104, 177);
    public static final Color TEXT_PRIMARY = new Color(25, 48, 86);
    public static final Color TEXT_SECONDARY = new Color(72, 91, 121);
    public static final Color SUCCESS = new Color(32, 174, 127);
    public static final Color WARNING = new Color(235, 164, 35);
    public static final Color DANGER = new Color(231, 91, 105);
    public static final Color INFO = new Color(48, 145, 225);
    public static final Color BORDER = new Color(218, 229, 246);

    public static final Font TITLE_FONT = new Font("SansSerif", Font.BOLD, 22);
    public static final Font HEADER_FONT = new Font("SansSerif", Font.BOLD, 16);
    public static final Font NORMAL_FONT = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font SMALL_FONT = new Font("SansSerif", Font.PLAIN, 12);

    public static final String[] DISTRICTS = {
            "Центральный", "Северный", "Южный", "Восточный", "Западный"
    };

    private UIConstants() {}
}
