package ec.edu.espe.bookstoreapp.view;

import ec.edu.espe.bookstoreapp.controller.ProductSearch;
import ec.edu.espe.bookstoreapp.controller.Registries;
import ec.edu.espe.bookstoreapp.exception.InvalidValueException;
import ec.edu.espe.bookstoreapp.model.Product;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import java.util.function.ToIntFunction;
import javax.swing.AbstractAction;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

/**
 * Buscador dinamico de libros y revistas para ventas y compras. Filtra mientras se escribe (titulo, autor,
 * editorial, genero, nivel o codigo, sin importar mayusculas ni tildes), agrega con doble clic / Enter / boton y
 * permite registrar un libro o una revista nueva sin salir de la pantalla. Los datos vienen de MongoDB (DataStore).
 */
public class ProductSearchPanel extends JPanel {

    /** Quien recibe el producto elegido: el carrito de ventas o la lista de compras. */
    @FunctionalInterface
    public interface Adder {
        void add(Product product, int quantity, float unitCost) throws InvalidValueException;
    }

    private final Adder adder;
    private final boolean purchaseMode;
    private final ToIntFunction<Product> availability;
    private final JTextField txtSearch = new JTextField();
    private final JComboBox<String> cmbKind = new JComboBox<>(new String[]{"Todos", "Libros", "Revistas"});
    private final JCheckBox chkInStock = new JCheckBox("Solo con stock");
    private final JSpinner spnQuantity = new JSpinner(new SpinnerNumberModel(1, 1, 100000, 1));
    private final JTextField txtCost = new JTextField(6);
    private final JLabel lblStatus = new JLabel(" ");
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Tipo", "Título", "Autor(es)", "Editorial", "Precio", "Stock"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);
    private List<Product> results = new ArrayList<>();

    /**
     * @param purchaseMode  true en compras: pide el costo unitario y no filtra por stock.
     * @param availability  unidades disponibles a mostrar (ventas: stock menos lo ya agregado); null = stock.
     */
    public ProductSearchPanel(boolean purchaseMode, ToIntFunction<Product> availability, Adder adder) {
        super(new BorderLayout(0, 10));
        this.purchaseMode = purchaseMode;
        this.availability = availability != null ? availability : Product::getStock;
        this.adder = adder;
        buildUi();
        reload();
    }

    private void buildUi() {
        setOpaque(false);

        UiStyler.styleTextField(txtSearch);
        txtSearch.setToolTipText("Titulo, autor, editorial, genero, nivel o codigo");
        UiStyler.styleComboBox(cmbKind);
        chkInStock.setOpaque(false);
        chkInStock.setForeground(BooklyTheme.TEXT_SECONDARY);
        chkInStock.setFont(BooklyTheme.font(Font.PLAIN, 13));
        chkInStock.setSelected(!purchaseMode);
        chkInStock.setVisible(!purchaseMode);
        chkInStock.setFocusPainted(false);

        JLabel lblSearch = new JLabel("Buscar producto:");
        UiStyler.styleLabel(lblSearch, Font.BOLD, 13, BooklyTheme.TEXT_SECONDARY);
        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filters.setOpaque(false);
        filters.add(cmbKind);
        filters.add(chkInStock);

        JPanel top = new JPanel(new BorderLayout(0, 6));
        top.setOpaque(false);
        top.add(lblSearch, BorderLayout.NORTH);
        top.add(txtSearch, BorderLayout.CENTER);
        top.add(filters, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        UiStyler.styleTable(table);
        table.setRowHeight(32);
        table.getColumnModel().getColumn(0).setPreferredWidth(60);
        table.getColumnModel().getColumn(1).setPreferredWidth(190);
        table.getColumnModel().getColumn(2).setPreferredWidth(140);
        table.getColumnModel().getColumn(3).setPreferredWidth(110);
        table.getColumnModel().getColumn(4).setPreferredWidth(64);
        table.getColumnModel().getColumn(5).setPreferredWidth(56);
        JScrollPane scroll = new JScrollPane(table);
        UiStyler.styleScrollPane(scroll);
        add(scroll, BorderLayout.CENTER);

        JLabel lblQty = new JLabel("Cantidad:");
        UiStyler.styleLabel(lblQty, Font.BOLD, 13, BooklyTheme.TEXT_SECONDARY);
        UiStyler.styleSpinner(spnQuantity);
        JLabel lblCost = new JLabel("Costo unit. $:");
        UiStyler.styleLabel(lblCost, Font.BOLD, 13, BooklyTheme.TEXT_SECONDARY);
        UiStyler.styleTextField(txtCost);
        lblCost.setVisible(purchaseMode);
        txtCost.setVisible(purchaseMode);
        JButton btnAdd = new JButton(purchaseMode ? "Agregar a la compra" : "Agregar al carrito");
        UiStyler.styleButton(btnAdd, BooklyTheme.ACCENT);
        btnAdd.addActionListener(e -> addSelected());
        JButton btnNewBook = new JButton("+ Libro");
        JButton btnNewJournal = new JButton("+ Revista");
        UiStyler.styleButton(btnNewBook, BooklyTheme.NEUTRAL_BUTTON);
        UiStyler.styleButton(btnNewJournal, BooklyTheme.NEUTRAL_BUTTON);
        btnNewBook.setToolTipText("Registrar un libro nuevo");
        btnNewJournal.setToolTipText("Registrar una revista nueva");
        btnNewBook.addActionListener(e -> registerNew(true));
        btnNewJournal.addActionListener(e -> registerNew(false));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        actions.add(lblQty);
        actions.add(spnQuantity);
        actions.add(lblCost);
        actions.add(txtCost);
        actions.add(btnAdd);
        actions.add(btnNewBook);
        actions.add(btnNewJournal);

        UiStyler.styleLabel(lblStatus, Font.PLAIN, 12, BooklyTheme.TEXT_MUTED);
        JPanel bottom = new JPanel(new BorderLayout(0, 6));
        bottom.setOpaque(false);
        bottom.add(actions, BorderLayout.NORTH);
        bottom.add(lblStatus, BorderLayout.SOUTH);
        add(bottom, BorderLayout.SOUTH);

        // Filtrado en vivo
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                reload();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                reload();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                reload();
            }
        });
        cmbKind.addActionListener(e -> reload());
        chkInStock.addActionListener(e -> reload());

        // Enter en el buscador agrega; flecha abajo baja a la tabla; Enter / doble clic en la tabla agrega
        txtSearch.addActionListener(e -> addSelected());
        txtSearch.getInputMap().put(KeyStroke.getKeyStroke("DOWN"), "toTable");
        txtSearch.getActionMap().put("toTable", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                if (table.getRowCount() > 0) {
                    table.requestFocusInWindow();
                    if (table.getSelectedRow() < 0) {
                        table.setRowSelectionInterval(0, 0);
                    }
                }
            }
        });
        table.getInputMap(WHEN_FOCUSED).put(KeyStroke.getKeyStroke("ENTER"), "addRow");
        table.getActionMap().put("addRow", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                addSelected();
            }
        });
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    addSelected();
                }
            }
        });
    }

    private ProductSearch.Kind kind() {
        return switch (cmbKind.getSelectedIndex()) {
            case 1 -> ProductSearch.Kind.BOOKS;
            case 2 -> ProductSearch.Kind.JOURNALS;
            default -> ProductSearch.Kind.ALL;
        };
    }

    /** Vuelve a filtrar con el texto actual conservando la fila seleccionada. */
    public void reload() {
        Product previous = selectedProduct();
        results = ProductSearch.search(txtSearch.getText(), kind(), chkInStock.isVisible() && chkInStock.isSelected());
        model.setRowCount(0);
        int keep = -1;
        for (int i = 0; i < results.size(); i++) {
            Product p = results.get(i);
            model.addRow(new Object[]{ProductSearch.type(p), p.getTitle(), ProductSearch.authors(p),
                ProductSearch.editorial(p), String.format("$%.2f", p.getPrice()), availability.applyAsInt(p)});
            if (p == previous) {
                keep = i;
            }
        }
        if (keep >= 0) {
            table.setRowSelectionInterval(keep, keep);
        } else if (!results.isEmpty() && !txtSearch.getText().isBlank()) {
            table.setRowSelectionInterval(0, 0); // Enter agrega el primer resultado
        }
        if (results.isEmpty()) {
            say(txtSearch.getText().isBlank() ? "No hay productos registrados. Use \"+ Libro\" o \"+ Revista\"."
                    : "Sin resultados para \"" + txtSearch.getText().trim() + "\". Puede registrarlo con \"+ Libro\" o \"+ Revista\".",
                    BooklyTheme.WARNING);
        }
    }

    private Product selectedProduct() {
        int row = table.getSelectedRow();
        return row < 0 || row >= results.size() ? null : results.get(row);
    }

    private void addSelected() {
        Product product = selectedProduct();
        if (product == null && results.size() == 1) {
            product = results.get(0);
        }
        if (product == null) {
            say("Selecciona un producto de la lista.", BooklyTheme.DANGER);
            return;
        }
        float cost = 0.0f;
        if (purchaseMode) {
            try {
                cost = Float.parseFloat(txtCost.getText().trim().replace(',', '.'));
            } catch (NumberFormatException ex) {
                say("Ingresa el costo unitario (número).", BooklyTheme.DANGER);
                txtCost.requestFocusInWindow();
                return;
            }
        }
        int quantity = (Integer) spnQuantity.getValue();
        try {
            adder.add(product, quantity, cost);
            say("✓ " + quantity + " × " + product.getTitle() + " agregado.", BooklyTheme.SUCCESS);
            spnQuantity.setValue(1);
            if (purchaseMode) {
                txtCost.setText("");
            }
            reload();
            txtSearch.requestFocusInWindow();
            txtSearch.selectAll();
        } catch (InvalidValueException ex) {
            say(ex.getMessage(), BooklyTheme.DANGER);
        }
    }

    private void registerNew(boolean book) {
        Product created = book
                ? RegistrationDialog.show(this, Registries.books())
                : RegistrationDialog.show(this, Registries.journals());
        if (created != null) {
            txtSearch.setText(created.getTitle());
            reload();
            say("✓ \"" + created.getTitle() + "\" registrado. Ya puedes agregarlo.", BooklyTheme.SUCCESS);
        }
    }

    private void say(String message, java.awt.Color color) {
        lblStatus.setForeground(color);
        lblStatus.setText("<html>" + message.replace("<", "&lt;") + "</html>");
    }

    public void focusSearch() {
        txtSearch.requestFocusInWindow();
    }
}
