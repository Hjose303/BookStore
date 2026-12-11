package ec.edu.espe.bookstoreapp.view;

import ec.edu.espe.bookstoreapp.controller.DataStore;
import ec.edu.espe.bookstoreapp.controller.Registry;
import java.awt.BorderLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

/**
 * Pantalla generica de un tipo de objeto: lista los registros de su coleccion en MongoDB, busca mientras se
 * escribe y permite registrar uno nuevo. En modo seleccion (pickMode) se usa como selector dentro de un dialogo.
 */
public class PnlRegistry<T> extends JPanel {
    private final Registry<T> registry;
    private final boolean pickMode;
    private final JTextField txtSearch = new JTextField();
    private final JLabel lblCount = new JLabel("0");
    private final JLabel lblStatus = new JLabel(" ");
    private final DefaultTableModel model;
    private final JTable table = new JTable();
    private final Timer debounce;
    private List<T> items = new ArrayList<>();
    private long ticket;
    private boolean refreshFromDatabase;
    private Consumer<T> onPick;

    public PnlRegistry(Registry<T> registry) {
        this(registry, false);
    }

    public PnlRegistry(Registry<T> registry, boolean pickMode) {
        super(new BorderLayout(0, 12));
        this.registry = registry;
        this.pickMode = pickMode;
        this.refreshFromDatabase = !pickMode;
        this.model = new DefaultTableModel(registry.columns(), 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        buildUi();
        debounce = new Timer(220, e -> reload(null));
        debounce.setRepeats(false);
        reload(null);
    }

    public void setOnPick(Consumer<T> onPick) {
        this.onPick = onPick;
    }

    public T selected() {
        int row = table.getSelectedRow();
        return row < 0 || row >= items.size() ? null : items.get(table.convertRowIndexToModel(row));
    }

    private void buildUi() {
        setBackground(BooklyTheme.BACKGROUND);
        setBorder(new EmptyBorder(15, 20, 15, 20));

        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setOpaque(false);
        JLabel title = new JLabel(registry.title());
        UiStyler.styleLabel(title, Font.BOLD, pickMode ? 18 : 22, BooklyTheme.TEXT);
        header.add(title, BorderLayout.WEST);
        UiStyler.styleBadge(lblCount, 15, BooklyTheme.ACCENT_TEXT, 4, 10);
        JPanel right = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);
        right.add(lblCount);
        JButton btnNew = new JButton("+ Nuevo " + registry.singular());
        UiStyler.styleButton(btnNew, BooklyTheme.ACCENT);
        btnNew.addActionListener(e -> register());
        right.add(btnNew);
        header.add(right, BorderLayout.EAST);

        UiStyler.styleTextField(txtSearch);
        txtSearch.setToolTipText("Escriba para filtrar; no distingue mayusculas ni tildes");
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                debounce.restart();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                debounce.restart();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                debounce.restart();
            }
        });
        JLabel lblSearch = new JLabel("Buscar:");
        UiStyler.styleLabel(lblSearch, Font.BOLD, 13, BooklyTheme.TEXT_SECONDARY);
        JPanel searchRow = new JPanel(new BorderLayout(10, 0));
        searchRow.setOpaque(false);
        searchRow.add(lblSearch, BorderLayout.WEST);
        searchRow.add(txtSearch, BorderLayout.CENTER);

        JPanel top = new JPanel(new BorderLayout(0, 12));
        top.setOpaque(false);
        top.add(header, BorderLayout.NORTH);
        top.add(searchRow, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        table.setModel(model);
        UiStyler.styleTable(table);
        table.setAutoCreateRowSorter(true);
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    pick();
                }
            }
        });
        table.getInputMap(WHEN_FOCUSED).put(javax.swing.KeyStroke.getKeyStroke("ENTER"), "pick");
        table.getActionMap().put("pick", new javax.swing.AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                pick();
            }
        });
        JScrollPane scroll = new JScrollPane(table);
        UiStyler.styleScrollPane(scroll);
        add(scroll, BorderLayout.CENTER);

        UiStyler.styleLabel(lblStatus, Font.PLAIN, 12, BooklyTheme.TEXT_MUTED);
        add(lblStatus, BorderLayout.SOUTH);
    }

    private void pick() {
        T value = selected();
        if (pickMode && value != null && onPick != null) {
            onPick.accept(value);
        }
    }

    private void register() {
        T created = RegistrationDialog.show(this, registry);
        if (created != null) {
            reload(created);
            if (pickMode && onPick != null) {
                onPick.accept(created);
            }
        }
    }

    /** Vuelve a consultar los datos (en segundo plano) y, si se indica, deja seleccionado ese objeto. */
    public void reload(T select) {
        final long mine = ++ticket;
        final String query = txtSearch.getText();
        final boolean refresh = refreshFromDatabase;
        lblStatus.setForeground(BooklyTheme.TEXT_MUTED);
        lblStatus.setText("Cargando...");
        new SwingWorker<List<T>, Void>() {
            @Override
            protected List<T> doInBackground() {
                if (refresh) {
                    DataStore.refresh();
                }
                return registry.search().apply(query);
            }

            @Override
            protected void done() {
                if (mine != ticket) {
                    return; // llego una busqueda mas nueva
                }
                try {
                    refreshFromDatabase = false;
                    items = get();
                    model.setRowCount(0);
                    int selectRow = -1;
                    for (int i = 0; i < items.size(); i++) {
                        model.addRow(registry.row().apply(items.get(i)));
                        if (select != null && items.get(i) == select) {
                            selectRow = i;
                        }
                    }
                    lblCount.setText(String.valueOf(items.size()));
                    lblStatus.setText(items.isEmpty()
                            ? "No hay resultados. Use \"+ Nuevo " + registry.singular() + "\" para registrarlo."
                            : " ");
                    if (selectRow >= 0) {
                        int view = table.convertRowIndexToView(selectRow);
                        table.setRowSelectionInterval(view, view);
                        table.scrollRectToVisible(table.getCellRect(view, 0, true));
                    }
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    lblStatus.setForeground(BooklyTheme.DANGER);
                    lblStatus.setText(ErrorHandler.userMessage("Error al leer el registro", ex));
                }
            }
        }.execute();
    }
}
