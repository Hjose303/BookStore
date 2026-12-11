package ec.edu.espe.bookstoreapp.view;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;

/**
 * Utilidades para formularios escritos a mano: encabezado, secciones con etiqueta sobre el campo en una
 * rejilla de dos columnas, barra de acciones y guardado en segundo plano (la ventana no se congela).
 */
public final class FormLayout {
    private FormLayout() {
    }

    /** Panel raiz: encabezado arriba, contenido al centro (ancho maximo legible) y acciones abajo. */
    public static JPanel page(String title, String subtitle, JComponent content, JComponent actions) {
        JPanel page = new JPanel(new BorderLayout(0, 16));
        page.setBackground(BooklyTheme.BACKGROUND);
        page.setBorder(new EmptyBorder(20, 24, 20, 24));

        JPanel header = new JPanel(new BorderLayout(0, 4));
        header.setOpaque(false);
        JLabel lblTitle = new JLabel(title);
        UiStyler.styleTitle(lblTitle, 22);
        JLabel lblSubtitle = new JLabel(subtitle);
        UiStyler.styleLabel(lblSubtitle, Font.PLAIN, 13, BooklyTheme.TEXT_SECONDARY);
        header.add(lblTitle, BorderLayout.NORTH);
        header.add(lblSubtitle, BorderLayout.SOUTH);

        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.anchor = GridBagConstraints.NORTH;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        c.weighty = 1;
        content.setMaximumSize(new java.awt.Dimension(760, Integer.MAX_VALUE));
        center.add(content, c);

        page.add(header, BorderLayout.NORTH);
        page.add(center, BorderLayout.CENTER);
        page.add(actions, BorderLayout.SOUTH);
        return page;
    }

    /** Contenedor vertical para varias secciones. */
    public static JPanel stack(JComponent... sections) {
        JPanel stack = new JPanel(new GridBagLayout());
        stack.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        c.insets = new Insets(0, 0, 14, 0);
        for (JComponent section : sections) {
            stack.add(section, c);
        }
        return stack;
    }

    /** Seccion con titulo; los campos se agregan con {@link Section#field}. */
    public static final class Section {
        private final JPanel panel = new JPanel(new GridBagLayout());
        private int column;
        private int row = 1;

        public Section(String title) {
            UiStyler.stylePanel(panel);
            panel.setBorder(BorderFactory.createCompoundBorder(UiStyler.panelBorder(), new EmptyBorder(14, 16, 14, 16)));
            JLabel lbl = new JLabel(title);
            UiStyler.styleLabel(lbl, Font.BOLD, 14, BooklyTheme.TEXT);
            GridBagConstraints c = new GridBagConstraints();
            c.gridx = 0;
            c.gridy = 0;
            c.gridwidth = 2;
            c.anchor = GridBagConstraints.WEST;
            c.insets = new Insets(0, 0, 10, 0);
            panel.add(lbl, c);
        }

        /**
         * Agrega etiqueta + campo. {@code wide} ocupa las dos columnas.
         * {@code hint} es un texto breve bajo el campo (puede ser null).
         */
        public Section field(String label, JComponent input, String hint, boolean wide) {
            if (wide && column == 1) {
                row += 1;
                column = 0;
            }
            JPanel cell = new JPanel(new BorderLayout(0, 4));
            cell.setOpaque(false);
            JLabel lbl = new JLabel(label);
            UiStyler.styleLabel(lbl, Font.PLAIN, 13, BooklyTheme.TEXT_SECONDARY);
            lbl.setLabelFor(input);
            cell.add(lbl, BorderLayout.NORTH);
            cell.add(input, BorderLayout.CENTER);
            if (hint != null) {
                JLabel lblHint = new JLabel(hint);
                UiStyler.styleLabel(lblHint, Font.PLAIN, 11, BooklyTheme.TEXT_SECONDARY);
                cell.add(lblHint, BorderLayout.SOUTH);
            }
            GridBagConstraints c = new GridBagConstraints();
            c.gridx = column;
            c.gridy = row;
            c.gridwidth = wide ? 2 : 1;
            c.fill = GridBagConstraints.HORIZONTAL;
            c.anchor = GridBagConstraints.NORTHWEST;
            c.weightx = 1;
            c.insets = new Insets(0, column == 0 ? 0 : 8, 12, column == 0 && !wide ? 8 : 0);
            panel.add(cell, c);
            if (wide || column == 1) {
                row += 1;
                column = 0;
            } else {
                column = 1;
            }
            return this;
        }

        public JPanel panel() {
            return panel;
        }
    }

    /** Campo de texto con boton "Buscar" que abre el selector de FieldPicker (equivale a F2). */
    public static JComponent withPicker(JTextField field) {
        JPanel row = new JPanel(new BorderLayout(6, 0));
        row.setOpaque(false);
        JButton search = new JButton("Buscar");
        UiStyler.styleButton(search, BooklyTheme.NEUTRAL_BUTTON, 6, 12);
        search.setToolTipText("Elegir de la lista o registrar uno nuevo (F2)");
        search.addActionListener(e -> {
            javax.swing.Action pick = field.getActionMap().get("pick");
            if (pick != null) {
                pick.actionPerformed(new java.awt.event.ActionEvent(field, 0, "pick"));
            }
        });
        row.add(field, BorderLayout.CENTER);
        row.add(search, BorderLayout.EAST);
        return row;
    }

    /** Barra de acciones alineada a la derecha. */
    public static JPanel actions(JButton... buttons) {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        bar.setOpaque(false);
        for (JButton button : buttons) {
            bar.add(button);
        }
        return bar;
    }

    /**
     * Ejecuta {@code work} fuera del hilo de la interfaz. Mientras tanto deshabilita {@code trigger} y muestra
     * {@code busyText}; los errores se muestran con ErrorHandler y se registran en el log.
     */
    public static <T> void runInBackground(Component parent, JButton trigger, String busyText, String errorTitle,
            Callable<T> work, Consumer<T> onSuccess) {
        String idleText = trigger.getText();
        trigger.setEnabled(false);
        trigger.setText(busyText);
        parent.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return work.call();
            }

            @Override
            protected void done() {
                trigger.setEnabled(true);
                trigger.setText(idleText);
                parent.setCursor(null);
                try {
                    onSuccess.accept(get());
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (java.util.concurrent.ExecutionException | RuntimeException ex) {
                    ErrorHandler.show(parent, errorTitle, errorTitle, ex);
                }
            }
        }.execute();
    }
}
