package ec.edu.espe.bookstoreapp.view;

import com.toedter.calendar.JDateChooser;
import ec.edu.espe.bookstoreapp.controller.ReportController.DateRange;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

/**
 * Ventana para elegir el rango de fechas (Desde / Hasta) de un reporte. Devuelve null si el usuario cancela;
 * un extremo vacío significa "sin límite" y los dos vacíos equivalen a todo el historial.
 */
final class ReportRangeDialog extends JDialog {
    private final JDateChooser jdcFrom = new JDateChooser();
    private final JDateChooser jdcTo = new JDateChooser();
    private DateRange result;

    private ReportRangeDialog(Component parent, String title) {
        super(parent == null ? null : SwingUtilities.getWindowAncestor(parent), title,
                java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        build();
        setResizable(false);
        pack();
        setLocationRelativeTo(parent);
    }

    static DateRange ask(Component parent, String title) {
        ReportRangeDialog dialog = new ReportRangeDialog(parent, title);
        dialog.setVisible(true);
        return dialog.result;
    }

    private void build() {
        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(BooklyTheme.BACKGROUND);
        root.setBorder(new EmptyBorder(18, 22, 16, 22));

        JLabel heading = new JLabel("Selecciona el rango de fechas");
        UiStyler.styleTitle(heading, 18);
        JLabel hint = new JLabel("<html>El reporte incluirá solo los registros de esas fechas (ambas inclusive).<br>"
                + "Deja un campo vacío para no limitar ese extremo.</html>");
        UiStyler.styleLabel(hint, Font.PLAIN, 12, BooklyTheme.TEXT_SECONDARY);
        JPanel top = new JPanel(new BorderLayout(0, 6));
        top.setOpaque(false);
        top.add(heading, BorderLayout.NORTH);
        top.add(hint, BorderLayout.CENTER);
        root.add(top, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(BooklyTheme.PANEL);
        form.setBorder(UiStyler.panelBorder());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 10, 8, 10);
        c.anchor = GridBagConstraints.WEST;

        JLabel lblFrom = new JLabel("Desde:");
        JLabel lblTo = new JLabel("Hasta:");
        UiStyler.styleLabel(lblFrom, Font.BOLD, 13, BooklyTheme.TEXT_SECONDARY);
        UiStyler.styleLabel(lblTo, Font.BOLD, 13, BooklyTheme.TEXT_SECONDARY);
        styleDateChooser(jdcFrom);
        styleDateChooser(jdcTo);

        c.gridx = 0;
        c.gridy = 0;
        form.add(lblFrom, c);
        c.gridx = 1;
        form.add(jdcFrom, c);
        c.gridx = 2;
        form.add(lblTo, c);
        c.gridx = 3;
        form.add(jdcTo, c);

        JPanel presets = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        presets.setOpaque(false);
        presets.add(presetButton("Hoy", () -> setRange(LocalDate.now(), LocalDate.now())));
        presets.add(presetButton("Este mes", () -> setRange(LocalDate.now().withDayOfMonth(1), LocalDate.now())));
        presets.add(presetButton("Este año", () -> setRange(LocalDate.now().withDayOfYear(1), LocalDate.now())));
        presets.add(presetButton("Todo el historial", () -> setRange(null, null)));
        c.gridx = 0;
        c.gridy = 1;
        c.gridwidth = 4;
        form.add(presets, c);

        root.add(form, BorderLayout.CENTER);

        JButton btnGenerate = new JButton("Generar reporte");
        JButton btnCancel = new JButton("Cancelar");
        UiStyler.styleButton(btnGenerate, BooklyTheme.ACCENT, 9, 22);
        UiStyler.styleButton(btnCancel, BooklyTheme.NEUTRAL_BUTTON, 9, 22);
        btnGenerate.addActionListener(e -> accept());
        btnCancel.addActionListener(e -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        buttons.add(btnCancel);
        buttons.add(btnGenerate);
        root.add(buttons, BorderLayout.SOUTH);

        setContentPane(root);
        getRootPane().setDefaultButton(btnGenerate);
        setRange(LocalDate.now().withDayOfMonth(1), LocalDate.now());
    }

    private JButton presetButton(String text, Runnable action) {
        JButton button = new JButton(text);
        UiStyler.styleButton(button, BooklyTheme.NEUTRAL_BUTTON, 5, 12);
        button.addActionListener(e -> action.run());
        return button;
    }

    private void setRange(LocalDate from, LocalDate to) {
        jdcFrom.setDate(toDate(from));
        jdcTo.setDate(toDate(to));
    }

    private void accept() {
        LocalDate from = toLocalDate(jdcFrom.getDate());
        LocalDate to = toLocalDate(jdcTo.getDate());
        if (from != null && to != null && from.isAfter(to)) {
            JOptionPane.showMessageDialog(this, "La fecha \"Desde\" no puede ser posterior a la fecha \"Hasta\".",
                    getTitle(), JOptionPane.WARNING_MESSAGE);
            return;
        }
        result = new DateRange(from, to);
        dispose();
    }

    private static void styleDateChooser(JDateChooser chooser) {
        chooser.setFont(BooklyTheme.font(Font.PLAIN, 13));
        chooser.setBackground(BooklyTheme.FIELD);
        chooser.setForeground(Color.WHITE);
        chooser.setBorder(new LineBorder(BooklyTheme.FIELD_BORDER, 1, true));
        chooser.setDateFormatString("dd/MM/yyyy");
        chooser.setPreferredSize(new java.awt.Dimension(140, 30));
    }

    private static Date toDate(LocalDate date) {
        return date == null ? null : Date.from(date.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    private static LocalDate toLocalDate(Date date) {
        return date == null ? null : date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }
}
