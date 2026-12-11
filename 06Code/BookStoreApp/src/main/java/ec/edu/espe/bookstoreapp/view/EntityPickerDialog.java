package ec.edu.espe.bookstoreapp.view;

import ec.edu.espe.bookstoreapp.controller.Registry;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

/** Selector con busqueda en vivo y boton "+ Nuevo": sirve para elegir cliente, proveedor, editorial, autor, etc. */
public final class EntityPickerDialog<T> extends JDialog {
    private T chosen;

    private EntityPickerDialog(Component parent, Registry<T> registry) {
        super(SwingUtilities.getWindowAncestor(parent), "Seleccionar " + registry.singular(),
                Dialog.ModalityType.APPLICATION_MODAL);
        PnlRegistry<T> panel = new PnlRegistry<>(registry, true);
        panel.setOnPick(value -> {
            chosen = value;
            dispose();
        });

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        footer.setBackground(BooklyTheme.BACKGROUND);
        footer.setBorder(new EmptyBorder(0, 20, 8, 20));
        JButton btnCancel = new JButton("Cancelar");
        JButton btnSelect = new JButton("Seleccionar");
        UiStyler.styleButton(btnCancel, BooklyTheme.NEUTRAL_BUTTON, 9, 20);
        UiStyler.styleButton(btnSelect, BooklyTheme.ACCENT, 9, 24);
        btnCancel.addActionListener(e -> dispose());
        btnSelect.addActionListener(e -> {
            chosen = panel.selected();
            if (chosen != null) {
                dispose();
            }
        });
        footer.add(btnCancel);
        footer.add(btnSelect);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BooklyTheme.BACKGROUND);
        root.add(panel, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);
        setContentPane(root);
        getRootPane().registerKeyboardAction(e -> dispose(), KeyStroke.getKeyStroke("ESCAPE"),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        setPreferredSize(new Dimension(760, 520));
        pack();
        setLocationRelativeTo(parent);
    }

    /** Devuelve el objeto elegido (o recien registrado) o null si se cancelo. */
    public static <T> T pick(Component parent, Registry<T> registry) {
        EntityPickerDialog<T> dialog = new EntityPickerDialog<>(parent, registry);
        dialog.setVisible(true);
        return dialog.chosen;
    }
}
