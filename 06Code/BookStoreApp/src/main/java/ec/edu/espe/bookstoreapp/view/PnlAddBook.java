package ec.edu.espe.bookstoreapp.view;

import ec.edu.espe.bookstoreapp.controller.BookController;
import ec.edu.espe.bookstoreapp.controller.CatalogService;
import ec.edu.espe.bookstoreapp.controller.Registries;
import ec.edu.espe.bookstoreapp.model.Book;
import ec.edu.espe.bookstoreapp.model.EducationalLevel;
import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * Alta de libro. Orden: que libro es (titulo, autores, editorial), como se clasifica (genero, nivel) y con
 * que se ingresa al inventario (estado, precio, stock inicial). Las unidades posteriores entran por Compras.
 * Formulario escrito a mano (ya no usa el diseñador de NetBeans).
 */
public class PnlAddBook extends JPanel {
    private static final String[] DEFAULT_LEVELS = {"Básico", "Bachillerato", "Universitario", "General"};

    private final BookController bookController = new BookController();
    private final JTextField txtTitle = new JTextField();
    private final JTextField txtAuthor = new JTextField();
    private final JTextField txtEditorial = new JTextField();
    private final JTextField txtGenre = new JTextField();
    private final JComboBox<String> cmbLevel = new JComboBox<>(DEFAULT_LEVELS);
    private final JComboBox<String> cmbState = new JComboBox<>(new String[]{"Nuevo", "Usado"});
    private final JTextField txtPrice = new JTextField();
    private final JTextField txtStock = new JTextField("0");
    private final JButton btmSave = new JButton("Guardar libro");
    private final JButton btmClear = new JButton("Limpiar");

    public PnlAddBook() {
        setLayout(new BorderLayout());
        setBackground(BooklyTheme.BACKGROUND);
        for (JTextField field : List.of(txtTitle, txtAuthor, txtEditorial, txtGenre, txtPrice, txtStock)) {
            UiStyler.styleTextField(field);
        }
        UiStyler.styleComboBox(cmbLevel);
        UiStyler.styleComboBox(cmbState);
        UiStyler.styleButton(btmSave, BooklyTheme.ACCENT, 9, 22);
        UiStyler.styleButton(btmClear, BooklyTheme.NEUTRAL_BUTTON, 9, 22);

        FieldPicker.attach(txtAuthor, Registries.authors(), a -> a.getName(), true);
        FieldPicker.attach(txtEditorial, Registries.editorials(), e -> e.getNameEditorial(), false);
        FieldPicker.attach(txtGenre, Registries.genres(), g -> g.getLiteraryGenre(), false);

        FormLayout.Section data = new FormLayout.Section("Datos del libro")
                .field("Título *", txtTitle, null, true)
                .field("Autor(es) *", FormLayout.withPicker(txtAuthor), "Separa varios autores con comas.", true)
                .field("Editorial *", FormLayout.withPicker(txtEditorial), null, false)
                .field("Género *", FormLayout.withPicker(txtGenre), null, false)
                .field("Nivel educativo", cmbLevel, null, false);
        FormLayout.Section stock = new FormLayout.Section("Inventario")
                .field("Estado", cmbState, null, false)
                .field("Precio de venta (USD) *", txtPrice, "Ej.: 12.50", false)
                .field("Stock inicial", txtStock, "Más unidades: regístralas en Compras.", false);

        add(FormLayout.page("Nuevo libro", "Los campos con * son obligatorios.",
                FormLayout.stack(data.panel(), stock.panel()), FormLayout.actions(btmClear, btmSave)),
                BorderLayout.CENTER);

        btmSave.addActionListener(e -> save());
        btmClear.addActionListener(e -> confirmClear());
        loadLevels();
    }

    /** Los niveles se leen de MongoDB en segundo plano; sin conexion quedan los valores por defecto. */
    private void loadLevels() {
        new javax.swing.SwingWorker<List<String>, Void>() {
            @Override
            protected List<String> doInBackground() {
                List<String> names = new ArrayList<>();
                for (EducationalLevel level : CatalogService.levelsOrDefaults()) {
                    names.add(level.getNameEducationalLevel());
                }
                return names;
            }

            @Override
            protected void done() {
                try {
                    List<String> names = get();
                    if (!names.isEmpty()) {
                        cmbLevel.setModel(new DefaultComboBoxModel<>(names.toArray(new String[0])));
                    }
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (java.util.concurrent.ExecutionException ex) {
                    java.util.logging.Logger.getLogger(PnlAddBook.class.getName()).log(java.util.logging.Level.WARNING,
                            "No se pudieron cargar los niveles educativos; se usan los valores por defecto.", ex);
                }
            }
        }.execute();
    }

    private void save() {
        String title = txtTitle.getText();
        String authors = txtAuthor.getText();
        String editorial = txtEditorial.getText();
        String price = txtPrice.getText();
        String stockText = txtStock.getText();
        String state = String.valueOf(cmbState.getSelectedItem());
        String genre = txtGenre.getText();
        String level = String.valueOf(cmbLevel.getSelectedItem());
        FormLayout.runInBackground(this, btmSave, "Guardando...", "No se pudo guardar el libro",
                () -> bookController.addBook(title, authors, editorial, price, stockText, state, genre, level),
                (Book book) -> {
                    JOptionPane.showMessageDialog(this, "Libro guardado (ID " + book.getIdProduct() + ").",
                            "Nuevo libro", JOptionPane.INFORMATION_MESSAGE);
                    clearFields();
                });
    }

    private void confirmClear() {
        int option = JOptionPane.showConfirmDialog(this, "¿Borrar los datos escritos?", "Limpiar formulario",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (option == JOptionPane.YES_OPTION) {
            clearFields();
        }
    }

    private void clearFields() {
        for (JTextField field : List.of(txtTitle, txtAuthor, txtEditorial, txtGenre, txtPrice)) {
            field.setText("");
        }
        txtStock.setText("0");
        cmbState.setSelectedIndex(0);
        cmbLevel.setSelectedIndex(0);
        txtTitle.requestFocusInWindow();
    }
}
