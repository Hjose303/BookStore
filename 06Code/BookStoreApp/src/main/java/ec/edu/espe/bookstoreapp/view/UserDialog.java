package ec.edu.espe.bookstoreapp.view;

import ec.edu.espe.bookstoreapp.controller.UserController;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.concurrent.ExecutionException;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;

public final class UserDialog extends JDialog {
    private final String targetUser;
    private final JTextField txtUser = new JTextField(24);
    private final JPasswordField pwdPassword = new JPasswordField(24);
    private final JPasswordField pwdConfirm = new JPasswordField(24);
    private final JLabel lblError = new JLabel(" ");
    private final JButton btnSave = new JButton("Guardar");
    private final JButton btnCancel = new JButton("Cancelar");
    private boolean saved;

    private UserDialog(Component parent, String targetUser) {
        super(SwingUtilities.getWindowAncestor(parent),
                targetUser == null ? "Nuevo usuario" : "Cambiar contraseña", Dialog.ModalityType.APPLICATION_MODAL);
        this.targetUser = targetUser;
        buildUi();
        pack();
        setMinimumSize(new Dimension(420, getHeight()));
        setLocationRelativeTo(parent);
    }

    public static boolean create(Component parent) {
        UserDialog dialog = new UserDialog(parent, null);
        dialog.setVisible(true);
        return dialog.saved;
    }

    public static boolean changePassword(Component parent, String userName) {
        UserDialog dialog = new UserDialog(parent, userName);
        dialog.setVisible(true);
        return dialog.saved;
    }

    private void buildUi() {
        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(BooklyTheme.PANEL);
        root.setBorder(new EmptyBorder(18, 22, 16, 22));

        String heading = targetUser == null ? "Registrar usuario" : "Cambiar contraseña de " + targetUser;
        JLabel title = new JLabel(heading);
        UiStyler.styleLabel(title, Font.BOLD, 19, BooklyTheme.TEXT);
        root.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.weightx = 1;
        gc.fill = GridBagConstraints.HORIZONTAL;
        int row = 0;
        JComponent first;
        if (targetUser == null) {
            row = addField(form, gc, row, "Usuario *", txtUser);
            first = txtUser;
        } else {
            first = pwdPassword;
        }
        row = addField(form, gc, row, targetUser == null ? "Contraseña *" : "Nueva contraseña *", pwdPassword);
        addField(form, gc, row, "Confirmar contraseña *", pwdConfirm);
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
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowOpened(java.awt.event.WindowEvent e) {
                first.requestFocusInWindow();
            }
        });
    }

    private int addField(JPanel form, GridBagConstraints gc, int row, String text, JTextField input) {
        JLabel label = new JLabel(text);
        UiStyler.styleLabel(label, Font.BOLD, 13, BooklyTheme.TEXT_SECONDARY);
        gc.gridy = row++;
        gc.insets = new Insets(row == 1 ? 0 : 10, 0, 3, 0);
        form.add(label, gc);
        UiStyler.styleTextField(input);
        gc.gridy = row++;
        gc.insets = new Insets(0, 0, 0, 0);
        form.add(input, gc);
        return row;
    }

    private void save() {
        if (!btnSave.isEnabled()) {
            return;
        }
        final String userName = txtUser.getText().trim();
        final String password = new String(pwdPassword.getPassword());
        final String confirm = new String(pwdConfirm.getPassword());
        lblError.setText(" ");
        btnSave.setEnabled(false);
        btnCancel.setEnabled(false);
        btnSave.setText("Guardando...");
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                if (targetUser == null) {
                    UserController.create(userName, password, confirm);
                } else {
                    UserController.changePassword(targetUser, password, confirm);
                }
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    saved = true;
                    dispose();
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    lblError.setText("<html>" + ErrorHandler.userMessage("No se pudo guardar", ex)
                            .replace("<", "&lt;") + "</html>");
                    btnSave.setEnabled(true);
                    btnCancel.setEnabled(true);
                    btnSave.setText("Guardar");
                }
            }
        }.execute();
    }
}
