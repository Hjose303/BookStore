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
        field.setBorder(fieldBorder(7, 9));
    }

    public static void styleComboBox(JComboBox<?> comboBox) {
        comboBox.setFont(BooklyTheme.font(Font.PLAIN, DEFAULT_FONT_SIZE));
        comboBox.setForeground(BooklyTheme.TEXT);
        comboBox.setBackground(BooklyTheme.FIELD);
        comboBox.setBorder(fieldBorder());
        comboBox.setFocusable(false);
    }

    public static void styleSpinner(JSpinner spinner) {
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
    }

    public static void styleScrollPane(JScrollPane scrollPane) {
        scrollPane.setBorder(new LineBorder(BooklyTheme.BORDER, 1));
        scrollPane.setBackground(BooklyTheme.PANEL);
        scrollPane.getViewport().setBackground(BooklyTheme.PANEL);
    }

    public static void styleTable(JTable table) {
        table.setFont(BooklyTheme.font(Font.PLAIN, DEFAULT_FONT_SIZE));
        table.setForeground(BooklyTheme.TABLE_TEXT);
        table.setBackground(BooklyTheme.PANEL);
        table.setSelectionBackground(BooklyTheme.ACCENT);
        table.setSelectionForeground(Color.WHITE);
        table.setGridColor(BooklyTheme.BORDER);
        table.setRowHeight(34);
        table.setShowGrid(true);
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        table.getTableHeader().setFont(BooklyTheme.font(Font.BOLD, 12));
        table.getTableHeader().setBackground(BooklyTheme.TABLE_HEADER);
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setBorder(BorderFactory.createMatteBorder(
                0, 0, 1, 0, BooklyTheme.TABLE_HEADER_BORDER));

        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer();
        renderer.setBackground(BooklyTheme.PANEL);
        renderer.setForeground(BooklyTheme.TABLE_TEXT);
        renderer.setHorizontalAlignment(SwingConstants.CENTER);

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }
    }
}
