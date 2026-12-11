package ec.edu.espe.bookstoreapp.view;

import ec.edu.espe.bookstoreapp.controller.JournalController;
import ec.edu.espe.bookstoreapp.controller.Registries;
import ec.edu.espe.bookstoreapp.model.Journal;
import java.awt.BorderLayout;
import java.time.LocalDate;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * Alta de revista: datos de la publicacion (nombre, editorial, año) e ingreso al inventario
 * (estado, precio, stock inicial). Formulario escrito a mano (ya no usa el diseñador de NetBeans).
 */
public class PnlAddJournals extends JPanel {
    private final JournalController journalController = new JournalController();
    private final JTextField txtName = new JTextField();
    private final JTextField txtEditorial = new JTextField();
    private final JTextField txtYear = new JTextField(String.valueOf(LocalDate.now().getYear()));
    private final JComboBox<String> cmbState = new JComboBox<>(new String[]{"Nuevo", "Usado"});
    private final JTextField txtPrice = new JTextField();
    private final JTextField txtStock = new JTextField("0");
    private final JButton btmSave = new JButton("Guardar revista");
    private final JButton btmClear = new JButton("Limpiar");

    public PnlAddJournals() {
        setLayout(new BorderLayout());
        setBackground(BooklyTheme.BACKGROUND);
        for (JTextField field : List.of(txtName, txtEditorial, txtYear, txtPrice, txtStock)) {
            UiStyler.styleTextField(field);
        }
        UiStyler.styleComboBox(cmbState);
        UiStyler.styleButton(btmSave, BooklyTheme.ACCENT, 9, 22);
        UiStyler.styleButton(btmClear, BooklyTheme.NEUTRAL_BUTTON, 9, 22);
        FieldPicker.attach(txtEditorial, Registries.editorials(), e -> e.getNameEditorial(), false);

        FormLayout.Section data = new FormLayout.Section("Datos de la revista")
                .field("Nombre *", txtName, null, true)
                .field("Editorial *", FormLayout.withPicker(txtEditorial), null, false)
                .field("Año de publicación *", txtYear, "Ej.: " + LocalDate.now().getYear(), false);
        FormLayout.Section stock = new FormLayout.Section("Inventario")
                .field("Estado", cmbState, null, false)
                .field("Precio de venta (USD) *", txtPrice, "Ej.: 4.99", false)
                .field("Stock inicial", txtStock, "Más unidades: regístralas en Compras.", false);

        add(FormLayout.page("Nueva revista", "Los campos con * son obligatorios.",
                FormLayout.stack(data.panel(), stock.panel()), FormLayout.actions(btmClear, btmSave)),
                BorderLayout.CENTER);

        btmSave.addActionListener(e -> save());
        btmClear.addActionListener(e -> confirmClear());
    }

    private void save() {
        String name = txtName.getText();
        String editorial = txtEditorial.getText();
        String year = txtYear.getText();
        String price = txtPrice.getText();
        String stockText = txtStock.getText();
        String state = String.valueOf(cmbState.getSelectedItem());
        FormLayout.runInBackground(this, btmSave, "Guardando...", "No se pudo guardar la revista",
                () -> journalController.addJournal(name, editorial, year, price, stockText, state),
                (Journal journal) -> {
                    JOptionPane.showMessageDialog(this, "Revista guardada (ID " + journal.getIdProduct() + ").",
                            "Nueva revista", JOptionPane.INFORMATION_MESSAGE);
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
        for (JTextField field : List.of(txtName, txtEditorial, txtPrice)) {
            field.setText("");
        }
        txtYear.setText(String.valueOf(LocalDate.now().getYear()));
        txtStock.setText("0");
        cmbState.setSelectedIndex(0);
        txtName.requestFocusInWindow();
    }
}
