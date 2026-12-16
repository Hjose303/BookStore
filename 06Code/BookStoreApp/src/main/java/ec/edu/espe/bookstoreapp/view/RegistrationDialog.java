package ec.edu.espe.bookstoreapp.view;

import ec.edu.espe.bookstoreapp.controller.FieldSpec;
<<<<<<< HEAD
import ec.edu.espe.bookstoreapp.controller.RecordCrud;
=======
>>>>>>> 362d8fd79eb8893b610ba4584ad9c88a07be73f9
import ec.edu.espe.bookstoreapp.controller.Registry;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;


public final class RegistrationDialog<T> extends JDialog {
    private final Registry<T> registry;
    private final Map<String, JComponent> inputs = new LinkedHashMap<>();
    private final JLabel lblError = new JLabel(" ");
    private final JButton btnSave = new JButton("Guardar");
    private final JButton btnCancel = new JButton("Cancelar");
<<<<<<< HEAD
    private final Integer editingId;
    private T created;
    private boolean saved;

    private RegistrationDialog(Component parent, Registry<T> registry) {
        this(parent, registry, null, null);
    }

    private RegistrationDialog(Component parent, Registry<T> registry, Integer editingId,
            Map<String, String> currentValues) {
        super(SwingUtilities.getWindowAncestor(parent),
                (editingId == null ? "Nuevo " : "Editar ") + registry.singular(), Dialog.ModalityType.APPLICATION_MODAL);
        this.registry = registry;
        this.editingId = editingId;
        buildUi();
        fill(currentValues);
=======
    private T created;

    private RegistrationDialog(Component parent, Registry<T> registry) {
        super(SwingUtilities.getWindowAncestor(parent), "Nuevo " + registry.singular(), Dialog.ModalityType.APPLICATION_MODAL);
        this.registry = registry;
        buildUi();
>>>>>>> 362d8fd79eb8893b610ba4584ad9c88a07be73f9
        pack();
        setMinimumSize(new Dimension(440, getHeight()));
        setLocationRelativeTo(parent);
    }

    
    public static <T> T show(Component parent, Registry<T> registry) {
        RegistrationDialog<T> dialog = new RegistrationDialog<>(parent, registry);
        dialog.setVisible(true);
        return dialog.created;
    }

<<<<<<< HEAD
    /**
     * Abre el formulario con los datos actuales del registro para modificarlo.
     *
     * @return true si los cambios se guardaron en la base de datos
     */
    public static <T> boolean edit(Component parent, Registry<T> registry, int id) {
        Map<String, String> current;
        try {
            current = RecordCrud.load(registry.title(), id);
        } catch (Exception ex) {
            javax.swing.JOptionPane.showMessageDialog(parent,
                    ErrorHandler.userMessage("No se pudo cargar el registro", ex),
                    "Editar " + registry.singular(), javax.swing.JOptionPane.WARNING_MESSAGE);
            return false;
        }
        RegistrationDialog<T> dialog = new RegistrationDialog<>(parent, registry, id, current);
        dialog.setVisible(true);
        return dialog.saved;
    }

    private void fill(Map<String, String> values) {
        if (values == null) {
            return;
        }
        for (Map.Entry<String, JComponent> entry : inputs.entrySet()) {
            String value = values.get(entry.getKey());
            if (value == null) {
                continue;
            }
            if (entry.getValue() instanceof JTextField field) {
                field.setText(value);
            } else if (entry.getValue() instanceof JComboBox<?> combo) {
                combo.setSelectedItem(value);
            }
        }
    }

=======
>>>>>>> 362d8fd79eb8893b610ba4584ad9c88a07be73f9
    private void buildUi() {
        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(BooklyTheme.PANEL);
        root.setBorder(new EmptyBorder(18, 22, 16, 22));

<<<<<<< HEAD
        JLabel title = new JLabel((editingId == null ? "Registrar " : "Editar ") + registry.singular());
=======
        JLabel title = new JLabel("Registrar " + registry.singular());
>>>>>>> 362d8fd79eb8893b610ba4584ad9c88a07be73f9
        UiStyler.styleLabel(title, Font.BOLD, 19, BooklyTheme.TEXT);
        root.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.weightx = 1;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(0, 0, 2, 0);
        int row = 0;
        JComponent first = null;
        for (FieldSpec spec : registry.fields()) {
            JLabel label = new JLabel(spec.label() + (spec.required() ? " *" : ""));
            UiStyler.styleLabel(label, Font.BOLD, 13, BooklyTheme.TEXT_SECONDARY);
            gc.gridy = row++;
            gc.insets = new Insets(row == 1 ? 0 : 10, 0, 3, 0);
            form.add(label, gc);

            JComponent input;
            if (spec.isChoice()) {
                JComboBox<String> combo = new JComboBox<>();
                loadOptions(combo, spec);
                UiStyler.styleComboBox(combo);
                input = combo;
            } else {
                JTextField field = new JTextField(24);
                UiStyler.styleTextField(field);
                field.addActionListener(e -> save());
                input = field;
            }
            inputs.put(spec.key(), input);
            gc.gridy = row++;
            gc.insets = new Insets(0, 0, 0, 0);
            form.add(input, gc);
            if (spec.hint() != null && !spec.hint().isBlank()) {
                JLabel hint = new JLabel(spec.hint());
                UiStyler.styleLabel(hint, Font.PLAIN, 11, BooklyTheme.TEXT_MUTED);
                gc.gridy = row++;
                gc.insets = new Insets(2, 2, 0, 0);
                form.add(hint, gc);
            }
            if (first == null) {
                first = input;
            }
        }
        root.add(form, BorderLayout.CENTER);

        JPanel south = new JPanel(new BorderLayout(0, 8));
        south.setOpaque(false);
        UiStyler.styleLabel(lblError, Font.PLAIN, 12, BooklyTheme.DANGER);
        south.add(lblError, BorderLayout.NORTH);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        UiStyler.styleButton(btnCancel, BooklyTheme.NEUTRAL_BUTTON, 9, 20);
        UiStyler.styleButton(btnSave, BooklyTheme.ACCENT, 9, 24);
        btnCancel.addActionListener(e -> dispose());
        btnSave.addActionListener(e -> save());
        buttons.add(btnCancel);
        buttons.add(btnSave);
        south.add(buttons, BorderLayout.SOUTH);
        root.add(south, BorderLayout.SOUTH);

        setContentPane(root);
        getRootPane().setDefaultButton(btnSave);
        getRootPane().registerKeyboardAction(e -> dispose(), KeyStroke.getKeyStroke("ESCAPE"),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        final JComponent focusTarget = first;
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowOpened(java.awt.event.WindowEvent e) {
                if (focusTarget != null) {
                    focusTarget.requestFocusInWindow();
                }
            }
        });
    }

    private void loadOptions(JComboBox<String> combo, FieldSpec spec) {
        try {
            for (String option : spec.options().get()) {
                combo.addItem(option);
            }
        } catch (RuntimeException ex) {
            lblError.setText(ErrorHandler.userMessage("Error al cargar opciones de " + spec.label(), ex));
        }
    }

    private Map<String, String> collect() {
        Map<String, String> values = new LinkedHashMap<>();
        for (Map.Entry<String, JComponent> entry : inputs.entrySet()) {
            JComponent input = entry.getValue();
            String text = input instanceof JTextField field ? field.getText()
                    : String.valueOf(((JComboBox<?>) input).getSelectedItem());
            values.put(entry.getKey(), text == null || "null".equals(text) ? "" : text.trim());
        }
        return values;
    }

    private void save() {
        if (!btnSave.isEnabled()) {
            return;
        }
        Map<String, String> values = collect();
        List<FieldSpec> fields = registry.fields();
        for (FieldSpec spec : fields) {
            if (spec.required() && values.get(spec.key()).isEmpty()) {
                lblError.setText("Complete el campo obligatorio: " + spec.label() + ".");
                inputs.get(spec.key()).requestFocusInWindow();
                return;
            }
        }
        lblError.setText(" ");
        btnSave.setEnabled(false);
        btnCancel.setEnabled(false);
        btnSave.setText("Guardando...");
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
<<<<<<< HEAD
                if (editingId != null) {
                    RecordCrud.update(registry.title(), editingId, values);
                    return null;
                }
=======
>>>>>>> 362d8fd79eb8893b610ba4584ad9c88a07be73f9
                return registry.creator().create(values);
            }

            @Override
            protected void done() {
                try {
                    created = get();
<<<<<<< HEAD
                    saved = true;
=======
>>>>>>> 362d8fd79eb8893b610ba4584ad9c88a07be73f9
                    dispose();
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    fail("Operacion interrumpida.");
                } catch (ExecutionException ex) {
                    fail(ErrorHandler.userMessage("Error al guardar el registro", ex));
                }
            }
        }.execute();
    }

    private void fail(String message) {
        lblError.setText("<html>" + message.replace("<", "&lt;") + "</html>");
        btnSave.setEnabled(true);
        btnCancel.setEnabled(true);
        btnSave.setText("Guardar");
        pack();
    }
}
