package ec.edu.espe.bookstoreapp.view;

import ec.edu.espe.bookstoreapp.controller.DataStore;
import ec.edu.espe.bookstoreapp.controller.NewPurchaseController;
import ec.edu.espe.bookstoreapp.controller.Registries;
import ec.edu.espe.bookstoreapp.exception.InvalidValueException;
import ec.edu.espe.bookstoreapp.model.Supplier;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.concurrent.ExecutionException;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Registrar compra. Izquierda: buscador dinamico de productos con costo unitario. Derecha: proveedor
 * (coleccion Suppliers), detalle de la compra y total. Todo se lee y se guarda en MongoDB.
 */
public class PnlPurchase extends JPanel {
    private final NewPurchaseController purchaseController = new NewPurchaseController();
    private final ProductSearchPanel searchPanel;
    private final JTextField txtSupplier = new JTextField();
    private final JLabel lblTotal = new JLabel("$0.00");
    private final JLabel lblStatus = new JLabel(" ");
    private final JButton btnRegister = new JButton("Registrar compra");
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Tipo", "Producto", "Cant.", "Costo unit.", "Subtotal"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }

        @Override
        public Class<?> getColumnClass(int column) {
            return column >= 2 ? Number.class : String.class;
        }
    };
    private final JTable table = new JTable(model);
    private Supplier supplier;

    public PnlPurchase() {
        super(new BorderLayout(0, 12));
        searchPanel = new ProductSearchPanel(true, null, (product, qty, cost) -> {
            NewPurchaseController.PurchaseLine line = purchaseController.addLine(product, qty, cost);
            model.addRow(new Object[]{line.getType(), line.getName(), line.getQuantity(),
                money(line.getUnitCost()), money(line.getSubtotal())});
            refreshTotal();
        });
        buildUi();
        loadFromDatabase();
    }

    private static String money(float value) {
        return String.format("$%.2f", value);
    }

    private JPanel card(String title) {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(BooklyTheme.PANEL);
        panel.setBorder(UiStyler.panelBorder());
        JLabel label = new JLabel(title);
        UiStyler.styleLabel(label, Font.BOLD, 16, BooklyTheme.TEXT);
        panel.add(label, BorderLayout.NORTH);
        return panel;
    }

    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        UiStyler.styleLabel(l, Font.BOLD, 13, BooklyTheme.TEXT_SECONDARY);
        return l;
    }

    private void buildUi() {
        setBackground(BooklyTheme.BACKGROUND);
        setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel title = new JLabel("Registrar compra");
        UiStyler.styleTitle(title, 22);
        add(title, BorderLayout.NORTH);

        JPanel left = card("1. Buscar y agregar productos");
        left.add(searchPanel, BorderLayout.CENTER);

        UiStyler.styleTextField(txtSupplier);
        txtSupplier.setEditable(false);
        txtSupplier.setText("Sin seleccionar");
        JButton btnSupplier = new JButton("Elegir...");
        UiStyler.styleButton(btnSupplier, BooklyTheme.ACCENT, 7, 12);
        btnSupplier.addActionListener(e -> chooseSupplier());
        JPanel supplierRow = new JPanel(new GridBagLayout());
        supplierRow.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(3, 3, 3, 3);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.gridx = 0; supplierRow.add(label("Proveedor:"), gc);
        gc.gridx = 1; gc.weightx = 1; supplierRow.add(txtSupplier, gc);
        gc.gridx = 2; gc.weightx = 0; supplierRow.add(btnSupplier, gc);

        UiStyler.styleTable(table);
        table.setRowHeight(30);
        JScrollPane scroll = new JScrollPane(table);
        UiStyler.styleScrollPane(scroll);
        JButton btnRemove = new JButton("Quitar");
        UiStyler.styleButton(btnRemove, BooklyTheme.NEUTRAL_BUTTON);
        btnRemove.addActionListener(e -> removeSelected());
        JPanel removeRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        removeRow.setOpaque(false);
        removeRow.add(btnRemove);

        lblTotal.setFont(BooklyTheme.font(Font.BOLD, 24));
        lblTotal.setForeground(BooklyTheme.ACCENT_TEXT);
        UiStyler.styleButton(btnRegister, BooklyTheme.ACCENT, 11, 26);
        btnRegister.addActionListener(e -> register());
        UiStyler.styleLabel(lblStatus, Font.PLAIN, 12, BooklyTheme.TEXT_MUTED);
        JPanel totalRow = new JPanel(new BorderLayout(10, 0));
        totalRow.setOpaque(false);
        JPanel totalText = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        totalText.setOpaque(false);
        totalText.add(label("Total:"));
        totalText.add(lblTotal);
        totalRow.add(totalText, BorderLayout.WEST);
        totalRow.add(btnRegister, BorderLayout.EAST);
        JPanel bottom = new JPanel(new BorderLayout(0, 4));
        bottom.setOpaque(false);
        bottom.add(totalRow, BorderLayout.CENTER);
        bottom.add(lblStatus, BorderLayout.SOUTH);

        JPanel middle = new JPanel(new BorderLayout(0, 8));
        middle.setOpaque(false);
        middle.add(scroll, BorderLayout.CENTER);
        middle.add(removeRow, BorderLayout.SOUTH);

        JPanel right = card("2. Proveedor y detalle de la compra");
        JPanel body = new JPanel(new BorderLayout(0, 10));
        body.setOpaque(false);
        body.add(supplierRow, BorderLayout.NORTH);
        body.add(middle, BorderLayout.CENTER);
        body.add(bottom, BorderLayout.SOUTH);
        right.add(body, BorderLayout.CENTER);

        JPanel center = new JPanel(new GridLayout(1, 2, 14, 0));
        center.setOpaque(false);
        center.add(left);
        center.add(right);
        add(center, BorderLayout.CENTER);
    }

    private void loadFromDatabase() {
        btnRegister.setEnabled(false);
        say("Cargando datos...", BooklyTheme.TEXT_MUTED);
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                DataStore.refresh();
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    searchPanel.reload();
                    searchPanel.focusSearch();
                    btnRegister.setEnabled(true);
                    say(" ", BooklyTheme.TEXT_MUTED);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    say(ErrorHandler.userMessage("Error al cargar datos de compras", ex), BooklyTheme.DANGER);
                }
            }
        }.execute();
    }

    private void chooseSupplier() {
        Supplier chosen = EntityPickerDialog.pick(this, Registries.suppliers());
        if (chosen != null) {
            supplier = chosen;
            txtSupplier.setText(chosen.getNameSupplier());
        }
    }

    private void removeSelected() {
        int row = table.getSelectedRow();
        try {
            purchaseController.removeLine(row);
            model.removeRow(row);
            refreshTotal();
        } catch (InvalidValueException ex) {
            say(ex.getMessage(), BooklyTheme.DANGER);
        }
    }

    private void refreshTotal() {
        lblTotal.setText(money(purchaseController.getTotal()));
    }

    private void say(String message, java.awt.Color color) {
        lblStatus.setForeground(color);
        lblStatus.setText("<html>" + message.replace("<", "&lt;") + "</html>");
    }

    private void register() {
        final Supplier selected = supplier;
        btnRegister.setEnabled(false);
        say("Guardando la compra...", BooklyTheme.TEXT_MUTED);
        new SwingWorker<NewPurchaseController.PurchaseResult, Void>() {
            @Override
            protected NewPurchaseController.PurchaseResult doInBackground() throws Exception {
                return purchaseController.registerPurchase(selected);
            }

            @Override
            protected void done() {
                btnRegister.setEnabled(true);
                try {
                    NewPurchaseController.PurchaseResult result = get();
                    JOptionPane.showMessageDialog(PnlPurchase.this,
                            String.format("Compra registrada con exito.\nTotal: $%.2f", result.getTotal()));
                    model.setRowCount(0);
                    supplier = null;
                    txtSupplier.setText("Sin seleccionar");
                    refreshTotal();
                    searchPanel.reload();
                    say(" ", BooklyTheme.TEXT_MUTED);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    say(ErrorHandler.userMessage("Error al registrar la compra", ex), BooklyTheme.DANGER);
                }
            }
        }.execute();
    }
}
