package ec.edu.espe.bookstoreapp.controller;

import ec.edu.espe.bookstoreapp.exception.EmptyInventoryException;
import ec.edu.espe.bookstoreapp.exception.InvalidValueException;
import ec.edu.espe.bookstoreapp.model.Book;
import ec.edu.espe.bookstoreapp.model.Journal;
import ec.edu.espe.bookstoreapp.model.Product;
import ec.edu.espe.bookstoreapp.model.Purchase;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class NewPurchaseController {

    public static class PurchaseLine {

        private final Product product;
        private final int quantity;
        private final float unitCost;

        PurchaseLine(Product product, int quantity, float unitCost) {
            this.product = product;
            this.quantity = quantity;
            this.unitCost = unitCost;
        }

        public String getType() {
            return product instanceof Book ? "Libro" : "Revista";
        }

        public String getName() {
            return product != null ? product.getTitle() : "";
        }

        public int getQuantity() {
            return quantity;
        }

        public float getUnitCost() {
            return unitCost;
        }

        public float getSubtotal() {
            return unitCost * quantity;
        }
    }

    public static class PurchaseResult {

        private final float total;
        private final String info;

        PurchaseResult(float total, String info) {
            this.total = total;
            this.info = info;
        }

        public float getTotal() {
            return total;
        }

        public String getInfo() {
            return info;
        }
    }

    private final ArrayList<PurchaseLine> lines = new ArrayList<>();

    public ArrayList<String> getProductLabels(boolean books) {
        ArrayList<String> labels = new ArrayList<>();
        List<? extends Product> inventory = books ? DataStore.getBooks() : DataStore.getJournals();
        for (Product product : inventory) {
            if (product != null) {
                labels.add(product.getTitle() + " (stock " + product.getStock() + ")");
            }
        }
        return labels;
    }

    public PurchaseLine addLine(boolean book, int index, String quantityText, String costText)
            throws EmptyInventoryException, InvalidValueException {
        List<? extends Product> inventory = book ? DataStore.getBooks() : DataStore.getJournals();

        Operations.requireNonEmptyInventory(inventory, book ? "libros" : "revistas");
        Operations.requireValidIndex(index, inventory.size(), "producto");
        int quantity = Integer.parseInt(quantityText.trim());
        Operations.requirePositive(quantity, "cantidad");
        float cost = Float.parseFloat(costText.trim());
        Operations.requireNonNegative(cost, "precio de compra");

        Product selected = inventory.get(index);
        if (selected == null) {
            throw new InvalidValueException("El producto seleccionado no es valido.");
        }

        PurchaseLine line = new PurchaseLine(selected, quantity, cost);
        lines.add(line);
        return line;
    }

    public void removeLine(int row) throws InvalidValueException {
        if (row < 0 || row >= lines.size()) {
            throw new InvalidValueException("Seleccione una fila de la compra.");
        }
        lines.remove(row);
    }

    public float getTotal() {
        float total = 0.0f;
        for (PurchaseLine line : lines) {
            total += line.getSubtotal();
        }
        return total;
    }

    public PurchaseResult registerPurchase(String supplierName) throws InvalidValueException {
        String name = supplierName.trim();
        if (name.isEmpty()) {
            throw new InvalidValueException("Ingrese el nombre del proveedor.");
        }
        if (lines.isEmpty()) {
            throw new InvalidValueException("La compra no tiene productos.");
        }

        Purchase purchase = new Purchase(LocalDate.now(),
                Operations.findOrCreateSupplier(name, DataStore.getSuppliers()));
        for (PurchaseLine line : lines) {
            if (line.product instanceof Book book) {
                Operations.addBookToPurchase(purchase, book, line.quantity, line.unitCost);
            } else if (line.product instanceof Journal journal) {
                Operations.addJournalToPurchase(purchase, journal, line.quantity, line.unitCost);
            }
        }
        Operations.registerPurchase(purchase, DataStore.getPurchases());

        String info = "";
        try {
            DataStore.savePurchase(purchase);
        } catch (RuntimeException ex) {
            info = "\nNo se pudo guardar la compra en la base de datos: " + ex.getMessage();
        }

        float total = purchase.computeTotal();
        lines.clear();
        return new PurchaseResult(total, info);
    }
}
