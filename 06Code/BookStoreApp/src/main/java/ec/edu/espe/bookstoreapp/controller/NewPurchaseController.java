package ec.edu.espe.bookstoreapp.controller;

import ec.edu.espe.bookstoreapp.exception.InvalidValueException;
import ec.edu.espe.bookstoreapp.model.Book;
import ec.edu.espe.bookstoreapp.model.Journal;
import ec.edu.espe.bookstoreapp.model.Product;
import ec.edu.espe.bookstoreapp.model.Purchase;
import ec.edu.espe.bookstoreapp.model.PurchaseDetail;
import ec.edu.espe.bookstoreapp.model.Supplier;
import java.time.LocalDate;
import java.util.ArrayList;

public class NewPurchaseController {
    private static final java.util.logging.Logger LOGGER =
            java.util.logging.Logger.getLogger(NewPurchaseController.class.getName());

    public static class PurchaseLine {
        private final Product product;
        private final int quantity;
        private final float unitCost;

        PurchaseLine(Product product, int quantity, float unitCost) {
            this.product = product;
            this.quantity = quantity;
            this.unitCost = unitCost;
        }

        public Product getProduct() {
            return product;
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

    public PurchaseLine addLine(Product product, int quantity, float unitCost) throws InvalidValueException {
        if (product == null) {
            throw new InvalidValueException("Selecciona un producto de la lista.");
        }
        Operations.requirePositive(quantity, "cantidad");
        Operations.requireNonNegative(unitCost, "precio de compra");
        PurchaseLine line = new PurchaseLine(product, quantity, unitCost);
        lines.add(line);
        return line;
    }

    public void removeLine(int row) throws InvalidValueException {
        if (row < 0 || row >= lines.size()) {
            throw new InvalidValueException("Selecciona una fila de la compra.");
        }
        lines.remove(row);
    }

    public int lineCount() {
        return lines.size();
    }

    public float getTotal() {
        float total = 0.0f;
        for (PurchaseLine line : lines) {
            total += line.getSubtotal();
        }
        return total;
    }

    /** Registra la compra a un proveedor ya registrado. Si falla el guardado se deshace el stock en memoria. */
    public PurchaseResult registerPurchase(Supplier supplier) throws InvalidValueException {
        if (supplier == null) {
            throw new InvalidValueException("Elige o registra el proveedor.");
        }
        if (lines.isEmpty()) {
            throw new InvalidValueException("La compra no tiene productos.");
        }

        Purchase purchase = new Purchase(LocalDate.now(), supplier);
        for (PurchaseLine line : lines) {
            if (line.product instanceof Book book) {
                Operations.addBookToPurchase(purchase, book, line.quantity, line.unitCost);
            } else if (line.product instanceof Journal journal) {
                Operations.addJournalToPurchase(purchase, journal, line.quantity, line.unitCost);
            }
        }
        ArrayList<Purchase> purchases = DataStore.getPurchases();
        Operations.registerPurchase(purchase, purchases);

        try {
            DataStore.savePurchase(purchase);
        } catch (RuntimeException ex) {
            for (PurchaseDetail detail : purchase.getDetails()) {
                detail.getProduct().updateStock(-detail.getStockPurchase());
            }
            purchases.remove(purchase);
            LOGGER.log(java.util.logging.Level.SEVERE, "Error al guardar la compra", ex);
            throw new InvalidValueException("No se pudo guardar la compra. No se sumó stock y la lista se conserva; "
                    + "revisa la conexión e inténtalo de nuevo.");
        }

        float total = purchase.computeTotal();
        lines.clear();
        return new PurchaseResult(total, "");
    }
}
