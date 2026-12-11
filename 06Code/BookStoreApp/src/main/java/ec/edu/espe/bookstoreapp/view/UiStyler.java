package ec.edu.espe.bookstoreapp.view;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.text.JTextComponent;

public final class UiStyler {
    private static final int DEFAULT_FONT_SIZE = 13;

    private UiStyler() {
    }

    public static Border panelBorder() {
        return BorderFactory.createCompoundBorder(
                new LineBorder(BooklyTheme.BORDER, 1, true),
                new EmptyBorder(12, 15, 12, 15));
    }

    public static void stylePanel(JPanel panel) {
        panel.setBackground(BooklyTheme.PANEL);
        panel.setBorder(new EmptyBorder(12, 18, 12, 18));
    }

    public static Border fieldBorder() {
        return new LineBorder(BooklyTheme.FIELD_BORDER, 1, true);
    }

    public static Border fieldBorder(int vertical, int horizontal) {
        return BorderFactory.createCompoundBorder(
                fieldBorder(),
                new EmptyBorder(vertical, horizontal, vertical, horizontal));
    }

    public static void styleLabel(JLabel label, int style, int size, Color color) {
        label.setFont(BooklyTheme.font(style, size));
        label.setForeground(color);
    }

    public static void styleLabels(int style, int size, Color color, JLabel... labels) {
        for (JLabel label : labels) {
            styleLabel(label, style, size, color);
        }
    }

    public static void styleTitle(JLabel label, int size) {
        styleLabel(label, Font.BOLD, size, BooklyTheme.TEXT);
        label.setHorizontalAlignment(SwingConstants.CENTER);
    }

    public static void styleBadge(JLabel label, int size, Color foreground, int vertical, int horizontal) {
        styleLabel(label, Font.BOLD, size, foreground);
        label.setHorizontalAlignment(SwingConstants.CENTER);
        label.setOpaque(true);
        label.setBackground(BooklyTheme.FIELD);
        label.setBorder(fieldBorder(vertical, horizontal));
    }

    public static void styleTextField(JTextComponent field) {
        styleTextField(field, DEFAULT_FONT_SIZE);
    }

    public static void styleTextField(JTextComponent field, int fontSize) {
        field.setFont(BooklyTheme.font(Font.PLAIN, fontSize));
        field.setForeground(BooklyTheme.TEXT);
        field.setBackground(BooklyTheme.FIELD);
        field.setCaretColor(Color.WHITE);
        field.setDisabledTextColor(BooklyTheme.TEXT_MUTED);
        Border normal = fieldBorder(7, 9);
        Border focused = BorderFactory.createCompoundBorder(
                new LineBorder(BooklyTheme.ACCENT_TEXT, 1, true), new EmptyBorder(7, 9, 7, 9));
        field.setBorder(normal);
        field.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                field.setBorder(focused);
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                field.setBorder(normal);
            }
        });
    }

    /**
     * Nimbus ignora setBackground/setForeground en combos y spinners (quedaban letras claras sobre fondo blanco),
     * asi que estos dos controles usan la UI basica de Swing, que respeta los colores del tema.
     */
    @SuppressWarnings("unchecked")
    public static void styleComboBox(JComboBox<?> comboBox) {
        comboBox.setUI(new javax.swing.plaf.basic.BasicComboBoxUI() {
            @Override
            public void paintCurrentValueBackground(java.awt.Graphics g, java.awt.Rectangle bounds, boolean hasFocus) {
                // La UI basica pinta con UIManager "ComboBox.background" (claro) e ignora el color del componente.
                g.setColor(comboBox.getBackground());
                g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
            }

            @Override
            protected JButton createArrowButton() {
                javax.swing.plaf.basic.BasicArrowButton arrow = new javax.swing.plaf.basic.BasicArrowButton(
                        SwingConstants.SOUTH, BooklyTheme.TABLE_HEADER_BORDER, BooklyTheme.TABLE_HEADER_BORDER,
                        BooklyTheme.TEXT, BooklyTheme.TABLE_HEADER_BORDER);
                arrow.setBorder(new EmptyBorder(0, 6, 0, 6));
                return arrow;
            }
        });
        comboBox.setFont(BooklyTheme.font(Font.PLAIN, DEFAULT_FONT_SIZE));
        comboBox.setForeground(BooklyTheme.TEXT);
        comboBox.setBackground(BooklyTheme.FIELD);
        comboBox.setBorder(fieldBorder());
        comboBox.setFocusable(false);
        ((JComboBox<Object>) comboBox).setRenderer(new javax.swing.DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(javax.swing.JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setBorder(new EmptyBorder(6, 9, 6, 9));
                setBackground(isSelected ? BooklyTheme.ACCENT : BooklyTheme.FIELD);
                setForeground(isSelected ? Color.WHITE : BooklyTheme.TEXT);
                return this;
            }
        });
    }

    public static void styleSpinner(JSpinner spinner) {
        spinner.setUI(new javax.swing.plaf.basic.BasicSpinnerUI());
        spinner.setBackground(BooklyTheme.FIELD);
        spinner.setForeground(BooklyTheme.TEXT);
        spinner.setFont(BooklyTheme.font(Font.PLAIN, DEFAULT_FONT_SIZE));
        spinner.setBorder(fieldBorder());

        JComponent editor = spinner.getEditor();
        if (editor instanceof JSpinner.DefaultEditor defaultEditor) {
            JTextComponent textField = defaultEditor.getTextField();
            textField.setBackground(BooklyTheme.FIELD);
            textField.setForeground(BooklyTheme.TEXT);
            textField.setCaretColor(Color.WHITE);
            textField.setFont(BooklyTheme.font(Font.PLAIN, DEFAULT_FONT_SIZE));
            textField.setBorder(new EmptyBorder(5, 8, 5, 8));
        }

        for (Component component : spinner.getComponents()) {
            if (component instanceof JButton) {
                component.setBackground(BooklyTheme.TABLE_HEADER_BORDER);
                component.setForeground(Color.WHITE);
            }
        }
    }

    public static void styleButton(JButton button, Color background) {
        styleButton(button, background, 9, 16);
    }

    public static void styleButton(JButton button, Color background, int vertical, int horizontal) {
        button.setFont(BooklyTheme.font(Font.BOLD, DEFAULT_FONT_SIZE));
        button.setBackground(background);
        button.setForeground(BooklyTheme.TEXT);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(true);
        button.setBorder(new EmptyBorder(vertical, horizontal, vertical, horizontal));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setOpaque(true);
        Color hover = background.equals(BooklyTheme.ACCENT) ? BooklyTheme.ACCENT_HOVER
                : background.equals(BooklyTheme.NEUTRAL_BUTTON) ? BooklyTheme.NEUTRAL_BUTTON_HOVER
                : background.brighter();
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                if (button.isEnabled()) {
                    button.setBackground(hover);
                }
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                button.setBackground(background);
            }
        });
    }

    public static void styleScrollPane(JScrollPane scrollPane) {
        scrollPane.setBorder(new LineBorder(BooklyTheme.BORDER, 1));
        scrollPane.setBackground(BooklyTheme.PANEL);
        scrollPane.getViewport().setBackground(BooklyTheme.PANEL);
    }

    public static void styleTable(JTable table) {
        table.setFont(BooklyTheme.font(Font.PLAIN, DEFAULT_FONT_SIZE));
        table.setForeground(BooklyTheme.TABLE_TEXT);
        table.setBackground(BooklyTheme.TABLE_BG);
        table.setSelectionBackground(BooklyTheme.TABLE_SELECTION);
        table.setSelectionForeground(BooklyTheme.TABLE_TEXT);
        table.setGridColor(BooklyTheme.TABLE_GRID);
        table.setRowHeight(34);
        table.setShowGrid(true);
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        table.getTableHeader().setFont(BooklyTheme.font(Font.BOLD, 12));
        table.getTableHeader().setBackground(BooklyTheme.TABLE_HEADER);
        table.getTableHeader().setForeground(BooklyTheme.TABLE_TEXT);
        table.getTableHeader().setReorderingAllowed(false);
        // Nimbus ignora setBackground/setForeground del encabezado: se usa un renderizador propio.
        table.getTableHeader().setDefaultRenderer(new HeaderRenderer());
        if (table.getParent() instanceof javax.swing.JViewport viewport) {
            viewport.setBackground(BooklyTheme.TABLE_BG);
        }

        table.setIntercellSpacing(new java.awt.Dimension(0, 1));
        table.setDefaultRenderer(Object.class, new ZebraRenderer(SwingConstants.CENTER));
        table.setDefaultRenderer(Number.class, new ZebraRenderer(SwingConstants.RIGHT));
        table.setDefaultRenderer(Integer.class, new ZebraRenderer(SwingConstants.RIGHT));
        table.setDefaultRenderer(Float.class, new ZebraRenderer(SwingConstants.RIGHT));
        table.setDefaultRenderer(Double.class, new ZebraRenderer(SwingConstants.RIGHT));
    }

    /** Filas alternadas y celdas con margen; se registra por tipo de dato, asi no se pierde al cambiar el modelo. */
    private static final class ZebraRenderer extends DefaultTableCellRenderer {
        private final int alignment;

        ZebraRenderer(int alignment) {
            this.alignment = alignment;
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, false, row, column);
            setHorizontalAlignment(alignment);
            setBorder(new EmptyBorder(0, 10, 0, 10));
            setForeground(BooklyTheme.TABLE_TEXT);
            if (isSelected) {
                setBackground(BooklyTheme.TABLE_SELECTION);
            } else {
                setBackground(row % 2 == 0 ? BooklyTheme.TABLE_BG : BooklyTheme.ROW_ALT);
            }
            return c;
        }
    }

    /** Encabezado claro con texto negro en negrita y separadores finos. */
    private static final class HeaderRenderer extends DefaultTableCellRenderer {
        HeaderRenderer() {
            setHorizontalAlignment(SwingConstants.CENTER);
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, false, false, row, column);
            setFont(BooklyTheme.font(Font.BOLD, 12));
            setBackground(BooklyTheme.TABLE_HEADER);
            setForeground(BooklyTheme.TABLE_TEXT);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 1, BooklyTheme.TABLE_GRID),
                    new EmptyBorder(8, 10, 8, 10)));
            return this;
        }
    }
}
