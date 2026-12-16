package ec.edu.espe.bookstoreapp.view;

import ec.edu.espe.bookstoreapp.controller.Registry;
import java.util.function.Function;
import javax.swing.JTextField;


public final class FieldPicker {
    private FieldPicker() {
    }

    
    public static <T> void attach(JTextField field, Registry<T> registry, Function<T, String> text, boolean append) {
        field.setToolTipText("Escribe el nombre o pulsa F2 / doble clic para elegirlo de la lista");
        Runnable open = () -> {
            T chosen = EntityPickerDialog.pick(field, registry);
            if (chosen == null) {
                return;
            }
            String value = text.apply(chosen);
            String current = field.getText().trim();
            field.setText(append && !current.isEmpty() ? current + ", " + value : value);
        };
        field.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    open.run();
                }
            }
        });
        field.getInputMap().put(javax.swing.KeyStroke.getKeyStroke("F2"), "pick");
        field.getActionMap().put("pick", new javax.swing.AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                open.run();
            }
        });
    }
}
