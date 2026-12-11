package ec.edu.espe.bookstoreapp.view;

import java.awt.Color;
import java.awt.Font;

public final class BooklyTheme {
    public static final Color BACKGROUND = new Color(24, 24, 24);
    public static final Color PANEL = new Color(36, 36, 36);
    public static final Color FIELD = new Color(50, 50, 50);
    // Tablas: superficie clara con texto negro (contraste > 15:1) dentro del tema oscuro.
    public static final Color TABLE_HEADER = new Color(214, 219, 226);
    public static final Color TABLE_HEADER_BORDER = new Color(65, 65, 65);
    public static final Color BORDER = new Color(68, 68, 68);
    /** 3.3:1 sobre el fondo del campo (antes 1.5:1, casi invisible). */
    public static final Color FIELD_BORDER = new Color(128, 128, 128);
    public static final Color NEUTRAL_BUTTON = new Color(55, 55, 55);
    public static final Color NEUTRAL_BUTTON_HOVER = new Color(72, 72, 72);
    public static final Color TEXT = new Color(245, 245, 245);
    public static final Color TABLE_TEXT = Color.BLACK;
    public static final Color TABLE_BG = Color.WHITE;
    public static final Color TABLE_SELECTION = new Color(190, 215, 250);
    public static final Color TABLE_GRID = new Color(205, 210, 218);
    public static final Color TEXT_SECONDARY = new Color(170, 170, 170);
    public static final Color TEXT_MUTED = new Color(160, 160, 160);
    /** Fondo de botones y seleccion: texto blanco encima da 6.3:1 (antes 4.4:1). */
    public static final Color ACCENT = new Color(52, 86, 200);
    public static final Color ACCENT_HOVER = new Color(68, 104, 222);
    /** Acento para usar como COLOR DE TEXTO sobre fondos oscuros: 6.2:1 sobre PANEL (el ACCENT anterior daba 3.2:1). */
    public static final Color ACCENT_TEXT = new Color(125, 160, 255);
    public static final Color ROW_ALT = new Color(242, 244, 247);
    public static final Color WARNING = new Color(240, 180, 60);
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
