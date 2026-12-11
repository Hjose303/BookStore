package ec.edu.espe.bookstoreapp.view;

import ec.edu.espe.bookstoreapp.controller.CatalogService;
import ec.edu.espe.bookstoreapp.controller.DataStore;
import ec.edu.espe.bookstoreapp.controller.NewSaleController;
import ec.edu.espe.bookstoreapp.controller.Registries;
import ec.edu.espe.bookstoreapp.exception.InvalidValueException;
import ec.edu.espe.bookstoreapp.model.Customer;
import ec.edu.espe.bookstoreapp.model.PaymentMethod;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

/**
 * Nueva venta. Izquierda: buscador dinamico de productos. Derecha: cliente (de la coleccion Customers),
 * carrito y cobro. Metodos de pago, clientes y productos se leen de MongoDB.
 */
public class PnlNewSale extends JPanel {
    private final NewSaleController saleController = new NewSaleController();
    private final ProductSearchPanel searchPanel;
    private final JTextField txtCustomer = new JTextField();
    private final JComboBox<String> cmbPayment = new JComboBox<>();
    private final JComboBox<String> cmbSaleType = new JComboBox<>(new String[]{"Factura", "Nota de venta"});
    private final JTextField txtPaid = new JTextField();
    private final JLabel lblTotal = new JLabel("$0.00");
    private final JLabel lblChange = new JLabel("$0.00");
    private final JLabel lblStatus = new JLabel(" ");
    private final JButton btnProcess = new JButton("Registrar venta");
    private final DefaultTableModel cartModel = new DefaultTableModel(
            new String[]{"Tipo", "Producto", "Cant.", "P. unit.", "Subtotal"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }

        @Override
        public Class<?> getColumnClass(int column) {
            return column >= 2 ? Number.class : String.class;
        }
    };
    private final JTable cartTable = new JTable(cartModel);
    private Customer customer; // null = Consumidor Final

    public PnlNewSale() {
        super(new BorderLayout(0, 12));
        searchPanel = new ProductSearchPanel(false, saleController::availableFor, (product, qty, cost) -> {
            NewSaleController.CartLine line = saleController.addToCart(product, qty);
            cartModel.addRow(new Object[]{line.getType(), line.getName(), line.getQuantity(),
                money(line.getUnitPrice()), money(line.getSubtotal())});
            refreshTotals();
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

    private void buildUi() {
        setBackground(BooklyTheme.BACKGROUND);
        setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel title = new JLabel("Nueva venta");
        UiStyler.styleTitle(title, 22);
        add(title, BorderLayout.NORTH);

        // ---- izquierda: buscar y agregar productos
        JPanel left = card("1. Buscar y agregar productos");
        left.add(searchPanel, BorderLayout.CENTER);

        // ---- derecha: cliente + carrito + cobro
        JPanel customerBox = new JPanel(new GridBagLayout());
        customerBox.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(3, 3, 3, 3);
        gc.fill = GridBagConstraints.HORIZONTAL;

        UiStyler.styleTextField(txtCustomer);
        txtCustomer.setEditable(false);
        txtCustomer.setText(CatalogService.CONSUMER_FINAL_NAME);
        JButton btnCustomer = new JButton("Elegir...");
        JButton btnFinal = new JButton("Consumidor final");
        UiStyler.styleButton(btnCustomer, BooklyTheme.ACCENT, 7, 12);
        UiStyler.styleButton(btnFinal, BooklyTheme.NEUTRAL_BUTTON, 7, 12);
        btnCustomer.addActionListener(e -> chooseCustomer());
        btnFinal.addActionListener(e -> setCustomer(null));
        UiStyler.styleComboBox(cmbPayment);
        UiStyler.styleComboBox(cmbSaleType);

        gc.gridx = 0; gc.gridy = 0; gc.weightx = 0; customerBox.add(label("Cliente:"), gc);
        gc.gridx = 1; gc.weightx = 1; customerBox.add(txtCustomer, gc);
        gc.gridx = 2; gc.weightx = 0; customerBox.add(btnCustomer, gc);
        gc.gridx = 3; customerBox.add(btnFinal, gc);
        gc.gridx = 0; gc.gridy = 1; customerBox.add(label("Método de pago:"), gc);
        gc.gridx = 1; gc.weightx = 1; customerBox.add(cmbPayment, gc);
        gc.gridx = 2; gc.weightx = 0; customerBox.add(label("Tipo:"), gc);
        gc.gridx = 3; customerBox.add(cmbSaleType, gc);

        UiStyler.styleTable(cartTable);
        cartTable.setRowHeight(30);
        JScrollPane cartScroll = new JScrollPane(cartTable);
        UiStyler.styleScrollPane(cartScroll);
        JButton btnRemove = new JButton("Quitar");
        UiStyler.styleButton(btnRemove, BooklyTheme.NEUTRAL_BUTTON);
        btnRemove.addActionListener(e -> removeSelected());
        JPanel cartActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        cartActions.setOpaque(false);
        cartActions.add(btnRemove);

        JPanel cartBox = new JPanel(new BorderLayout(0, 8));
        cartBox.setOpaque(false);
        cartBox.add(customerBox, BorderLayout.NORTH);
        cartBox.add(cartScroll, BorderLayout.CENTER);
        cartBox.add(cartActions, BorderLayout.SOUTH);

        UiStyler.styleTextField(txtPaid);
        txtPaid.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                refreshTotals();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                refreshTotals();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                refreshTotals();
            }
        });
        lblTotal.setFont(BooklyTheme.font(Font.BOLD, 24));
        lblTotal.setForeground(BooklyTheme.ACCENT_TEXT);
        lblChange.setFont(BooklyTheme.font(Font.BOLD, 16));
        lblChange.setForeground(BooklyTheme.SUCCESS);
        UiStyler.styleButton(btnProcess, BooklyTheme.ACCENT, 11, 26);
        btnProcess.addActionListener(e -> processSale());

        JPanel pay = new JPanel(new GridBagLayout());
        pay.setOpaque(false);
        gc.gridx = 0; gc.gridy = 0; gc.weightx = 0; pay.add(label("Total:"), gc);
        gc.gridx = 1; gc.weightx = 1; pay.add(lblTotal, gc);
        gc.gridx = 2; gc.weightx = 0; pay.add(label("Monto abonado $:"), gc);
        gc.gridx = 3; gc.weightx = 0.6; pay.add(txtPaid, gc);
        gc.gridx = 0; gc.gridy = 1; gc.weightx = 0; pay.add(label("Cambio:"), gc);
        gc.gridx = 1; gc.weightx = 1; pay.add(lblChange, gc);
        gc.gridx = 2; gc.gridwidth = 2; gc.weightx = 0; gc.fill = GridBagConstraints.NONE;
        gc.anchor = GridBagConstraints.EAST; pay.add(btnProcess, gc);

        UiStyler.styleLabel(lblStatus, Font.PLAIN, 12, BooklyTheme.TEXT_MUTED);
        JPanel payBox = new JPanel(new BorderLayout(0, 4));
        payBox.setOpaque(false);
        payBox.add(pay, BorderLayout.CENTER);
        payBox.add(lblStatus, BorderLayout.SOUTH);

        JPanel right = card("2. Cliente, carrito y cobro");
        JPanel rightBody = new JPanel(new BorderLayout(0, 10));
        rightBody.setOpaque(false);
        rightBody.add(cartBox, BorderLayout.CENTER);
        rightBody.add(payBox, BorderLayout.SOUTH);
        right.add(rightBody, BorderLayout.CENTER);

        JPanel center = new JPanel(new GridLayout(1, 2, 14, 0));
        center.setOpaque(false);
        center.add(left);
        center.add(right);
        add(center, BorderLayout.CENTER);
    }

    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        UiStyler.styleLabel(l, Font.BOLD, 13, BooklyTheme.TEXT_SECONDARY);
        return l;
    }

    /** Lee de MongoDB los productos actualizados y los metodos de pago. */
    private void loadFromDatabase() {
        btnProcess.setEnabled(false);
        say("Cargando datos...", BooklyTheme.TEXT_MUTED);
        new SwingWorker<List<String>, Void>() {
            @Override
            protected List<String> doInBackground() {
                DataStore.refresh();
                List<String> names = new ArrayList<>();
                for (PaymentMethod method : CatalogService.paymentMethodsOrDefaults()) {
                    names.add(method.getNamePaymentMethod());
                }
                return names;
            }

            @Override
            protected void done() {
                try {
                    for (String name : get()) {
                        cmbPayment.addItem(name);
                    }
                    searchPanel.reload();
                    searchPanel.focusSearch();
                    btnProcess.setEnabled(true);
                    say(" ", BooklyTheme.TEXT_MUTED);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    say(ErrorHandler.userMessage("Error al cargar datos de ventas", ex), BooklyTheme.DANGER);
                }
            }
        }.execute();
    }

    private void chooseCustomer() {
        Customer chosen = EntityPickerDialog.pick(this, Registries.customers());
        if (chosen != null) {
            setCustomer(chosen);
        }
    }

    private void setCustomer(Customer value) {
        customer = value;
        txtCustomer.setText(value == null ? CatalogService.CONSUMER_FINAL_NAME : value.getName());
    }

    private void removeSelected() {
        int row = cartTable.getSelectedRow();
        try {
            saleController.removeLine(row);
            cartModel.removeRow(row);
            refreshTotals();
            searchPanel.reload();
        } catch (InvalidValueException ex) {
            say(ex.getMessage(), BooklyTheme.DANGER);
        }
    }

    private void refreshTotals() {
        float total = saleController.getTotal();
        lblTotal.setText(money(total));
        try {
            float paid = Float.parseFloat(txtPaid.getText().trim().replace(',', '.'));
            float diff = paid - total;
            lblChange.setForeground(diff >= 0 ? BooklyTheme.SUCCESS : BooklyTheme.DANGER);
            lblChange.setText(diff >= 0 ? money(diff) : "Faltan " + money(-diff));
        } catch (NumberFormatException ex) {
            lblChange.setForeground(BooklyTheme.SUCCESS);
            lblChange.setText("$0.00");
        }
    }

    private void say(String message, java.awt.Color color) {
        lblStatus.setForeground(color);
        lblStatus.setText("<html>" + message.replace("<", "&lt;") + "</html>");
    }

    private void processSale() {
        btnProcess.setEnabled(false);
        say("Guardando la venta...", BooklyTheme.TEXT_MUTED);
        final Customer buyer = customer;
        final String paid = txtPaid.getText();
        final String type = String.valueOf(cmbSaleType.getSelectedItem());
        final String method = String.valueOf(cmbPayment.getSelectedItem());
        new SwingWorker<NewSaleController.SaleResult, Void>() {
            @Override
            protected NewSaleController.SaleResult doInBackground() throws Exception {
                return saleController.processSale(buyer, paid, type, method);
            }

            @Override
            protected void done() {
                btnProcess.setEnabled(true);
                try {
                    NewSaleController.SaleResult result = get();
                    JOptionPane.showMessageDialog(PnlNewSale.this,
                            String.format("Venta procesada con exito.\nCambio a entregar: $%.2f", result.getChange())
                            + result.getInvoiceInfo());
                    FileSaveHelper.saveCopy(PnlNewSale.this, result.getPdfFile(), "Guardar factura PDF");
                    FileSaveHelper.saveCopy(PnlNewSale.this, result.getCsvFile(), "Guardar factura CSV");
                    cartModel.setRowCount(0);
                    txtPaid.setText("");
                    setCustomer(null);
                    refreshTotals();
                    searchPanel.reload();
                    say(" ", BooklyTheme.TEXT_MUTED);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    say(ErrorHandler.userMessage("Error al registrar la venta", ex), BooklyTheme.DANGER);
                }
            }
        }.execute();
    }
}
