package ec.edu.espe.bookstoreapp.view;

import ec.edu.espe.bookstoreapp.controller.UserController;
import ec.edu.espe.bookstoreapp.model.Administrator;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class PnlUsers extends JPanel {
    private static final String[] COLUMNS = {"ID", "Usuario", "Sesión"};

    private final String currentUser;
    private final JLabel lblCount = new JLabel("0");
    private final JLabel lblStatus = new JLabel(" ");
    private final JTable table = new JTable();
    private final DefaultTableModel model = new DefaultTableModel(COLUMNS, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private List<Administrator> users = new ArrayList<>();
    private long ticket;

    public PnlUsers(String currentUser) {
        super(new BorderLayout(0, 12));
        this.currentUser = currentUser == null ? "" : currentUser;
        buildUi();
        reload();
    }

    private void buildUi() {
        setBackground(BooklyTheme.BACKGROUND);
        setBorder(new EmptyBorder(15, 20, 15, 20));

        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setOpaque(false);
        JLabel title = new JLabel("Usuarios del sistema");
        UiStyler.styleLabel(title, Font.BOLD, 22, BooklyTheme.TEXT);
        header.add(title, BorderLayout.WEST);

        UiStyler.styleBadge(lblCount, 15, BooklyTheme.ACCENT_TEXT, 4, 10);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        actions.add(lblCount);
        JButton btnNew = new JButton("+ Nuevo usuario");
        UiStyler.styleButton(btnNew, BooklyTheme.ACCENT);
        btnNew.addActionListener(e -> createUser());
        actions.add(btnNew);
        JButton btnPassword = new JButton("Cambiar contraseña");
        UiStyler.styleButton(btnPassword, BooklyTheme.NEUTRAL_BUTTON);
        btnPassword.addActionListener(e -> changePassword());
        actions.add(btnPassword);
        JButton btnDelete = new JButton("Eliminar");
        UiStyler.styleButton(btnDelete, BooklyTheme.DANGER);
        btnDelete.addActionListener(e -> deleteUser());
        actions.add(btnDelete);
        header.add(actions, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        table.setModel(model);
        UiStyler.styleTable(table);
        table.setAutoCreateRowSorter(true);
        JScrollPane scroll = new JScrollPane(table);
        UiStyler.styleScrollPane(scroll);
        add(scroll, BorderLayout.CENTER);

        UiStyler.styleLabel(lblStatus, Font.PLAIN, 12, BooklyTheme.TEXT_MUTED);
        add(lblStatus, BorderLayout.SOUTH);
    }

    private Administrator selected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            lblStatus.setForeground(BooklyTheme.WARNING);
            lblStatus.setText("Seleccione primero un usuario de la tabla.");
            return null;
        }
        return users.get(table.convertRowIndexToModel(row));
    }

    private void createUser() {
        if (UserDialog.create(this)) {
            reload();
        }
    }

    private void changePassword() {
        Administrator user = selected();
        if (user != null && UserDialog.changePassword(this, user.getUsername())) {
            lblStatus.setForeground(BooklyTheme.TEXT_MUTED);
            lblStatus.setText("Contraseña de \"" + user.getUsername() + "\" actualizada.");
        }
    }

    private void deleteUser() {
        Administrator user = selected();
        if (user == null) {
            return;
        }
        int option = JOptionPane.showConfirmDialog(this,
                "¿Eliminar el usuario \"" + user.getUsername() + "\"?\nEsta acción no se puede deshacer.",
                "Eliminar usuario", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (option != JOptionPane.YES_OPTION) {
            return;
        }
        final String userName = user.getUsername();
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                UserController.delete(userName, currentUser);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    reload();
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    lblStatus.setForeground(BooklyTheme.DANGER);
                    lblStatus.setText("<html>" + ErrorHandler.userMessage("No se pudo eliminar", ex)
                            .replace("<", "&lt;") + "</html>");
                }
            }
        }.execute();
    }

    private void reload() {
        final long mine = ++ticket;
        lblStatus.setForeground(BooklyTheme.TEXT_MUTED);
        lblStatus.setText("Cargando...");
        new SwingWorker<List<Administrator>, Void>() {
            @Override
            protected List<Administrator> doInBackground() {
                return UserController.list();
            }

            @Override
            protected void done() {
                if (mine != ticket) {
                    return;
                }
                try {
                    users = get();
                    model.setRowCount(0);
                    for (Administrator user : users) {
                        model.addRow(new Object[] {user.getIdAdmin(), user.getUsername(),
                            user.getUsername().equals(currentUser) ? "Sesión actual" : ""});
                    }
                    lblCount.setText(String.valueOf(users.size()));
                    lblStatus.setText(" ");
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    lblStatus.setForeground(BooklyTheme.DANGER);
                    lblStatus.setText(ErrorHandler.userMessage("Error al leer los usuarios", ex));
                }
            }
        }.execute();
    }
}
