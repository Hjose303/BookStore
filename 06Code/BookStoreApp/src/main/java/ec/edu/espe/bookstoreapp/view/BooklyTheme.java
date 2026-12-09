package ec.edu.espe.bookstoreapp.view;

import java.awt.Color;
import java.awt.Font;

public final class BooklyTheme {
    public static final Color BACKGROUND = new Color(24, 24, 24);
    public static final Color PANEL = new Color(36, 36, 36);
    public static final Color FIELD = new Color(50, 50, 50);
    public static final Color TABLE_HEADER = new Color(45, 45, 45);
    public static final Color TABLE_HEADER_BORDER = new Color(65, 65, 65);
    public static final Color BORDER = new Color(55, 55, 55);
    public static final Color FIELD_BORDER = new Color(75, 75, 75);
    public static final Color NEUTRAL_BUTTON = new Color(55, 55, 55);
    public static final Color TEXT = new Color(245, 245, 245);
    public static final Color TABLE_TEXT = new Color(230, 230, 230);
    public static final Color TEXT_SECONDARY = new Color(170, 170, 170);
    public static final Color TEXT_MUTED = new Color(145, 145, 145);
    public static final Color ACCENT = new Color(65, 105, 225);
    public static final Color SUCCESS = new Color(80, 200, 120);
    public static final Color DANGER = new Color(235, 100, 100);

    public static final Color SIDEBAR = new Color(15, 15, 15);
    public static final Color SIDEBAR_HOVER = new Color(39, 39, 39);
    public static final Color SIDEBAR_SELECTED = new Color(48, 48, 48);
    public static final Color SIDEBAR_LABEL = new Color(160, 160, 160);

    public static final String FONT_FAMILY = "Segoe UI";
    public static final String SIDEBAR_FONT_FAMILY = "Arial";

    private BooklyTheme() {
    }

    public static Font font(int style, int size) {
        return new Font(FONT_FAMILY, style, size);
    }
}
