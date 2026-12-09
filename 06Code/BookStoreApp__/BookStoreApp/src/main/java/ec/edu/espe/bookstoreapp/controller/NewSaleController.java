package ec.edu.espe.bookstoreapp.controller;

import ec.edu.espe.bookstoreapp.exception.EmptyInventoryException;
import ec.edu.espe.bookstoreapp.exception.InvalidValueException;
import ec.edu.espe.bookstoreapp.model.Book;
import ec.edu.espe.bookstoreapp.model.Customer;
import ec.edu.espe.bookstoreapp.model.InvoiceCsvPersistence;
import ec.edu.espe.bookstoreapp.model.InvoicePdfPersistence;
import ec.edu.espe.bookstoreapp.model.Journal;
import ec.edu.espe.bookstoreapp.model.Product;
import ec.edu.espe.bookstoreapp.model.Sale;
import java.util.ArrayList;
import java.util.List;
import java.nio.file.Path;

public class NewSaleController {

    public static class CartLine {

        private final Product product;
        private final int quantity;

        CartLine(Product product, int quantity) {
            this.product = product;
            this.quantity = quantity;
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

        public float getUnitPrice() {
            return product != null ? product.getPrice() : 0.0f;
        }

        public float getSubtotal() {
            return getUnitPrice() * quantity;
        }
    }

    public static class SaleResult {

        private final float change;
        private final String invoiceInfo;
        private final Path csvFile;
        private final Path pdfFile;

        SaleResult(float change, String invoiceInfo, Path csvFile, Path pdfFile) {
            this.change = change;
            this.invoiceInfo = invoiceInfo;
            this.csvFile = csvFile;
            this.pdfFile = pdfFile;
        }

        public float getChange() {
            return change;
        }

        public String getInvoiceInfo() {
            return invoiceInfo;
        }

        public Path getCsvFile() {
            return csvFile;
        }

        public Path getPdfFile() {
            return pdfFile;
        }
    }

    private final ArrayList<CartLine> cart = new ArrayList<>();

    public ArrayList<String> getProductLabels(boolean books) {
        ArrayList<String> labels = new ArrayList<>();
        List<? extends Product> inventory = books ? DataStore.getBooks() : DataStore.getJournals();
        for (Product product : inventory) {
            if (product != null) {
                labels.add(product.getTitle() + " - $" + product.getPrice() + " (stock " + product.getStock() + ")");
            }
        }
        return labels;
    }

    public CartLine addToCart(boolean book, int index, int quantity)
            throws EmptyInventoryException, InvalidValueException {
        List<? extends Product> inventory = book ? DataStore.getBooks() : DataStore.getJournals();

        Operations.requireNonEmptyInventory(inventory, book ? "libros" : "revistas");
        Operations.requireValidIndex(index, inventory.size(), "producto");
        Operations.requirePositive(quantity, "cantidad");

        Product selected = inventory.get(index);
        if (selected == null) {
            throw new InvalidValueException("El producto seleccionado no es valido.");
        }

        int stock = selected.getStock();
        int alreadyInCart = quantityInCart(selected);
        if (alreadyInCart + quantity > stock) {
            throw new InvalidValueException("Stock insuficiente. Disponible: " + stock
                    + ", ya en el carrito: " + alreadyInCart + ".");
        }

        CartLine line = new CartLine(selected, quantity);
        cart.add(line);
        return line;
    }

    public void removeLine(int row) throws InvalidValueException {
        if (row < 0 || row >= cart.size()) {
            throw new InvalidValueException("Seleccione una fila del carrito.");
        }
        cart.remove(row);
    }

    public float getTotal() {
        float total = 0.0f;
        for (CartLine line : cart) {
            if (line != null) {
                total += line.getSubtotal();
            }
        }
        return total;
    }

    public SaleResult processSale(String customerName, String paidText, String saleType, String paymentMethod)
            throws InvalidValueException {
        String name = customerName.trim();
        if (name.isEmpty()) {
            throw new InvalidValueException("Ingrese el nombre del cliente.");
        }
        if (cart.isEmpty()) {
            throw new InvalidValueException("El carrito esta vacio.");
        }
        float paid = Float.parseFloat(paidText.trim());
        float total = getTotal();
        if (paid < total) {
            throw new InvalidValueException(String.format("El monto abonado ($%.2f) es menor al total ($%.2f).", paid, total));
        }

        Customer customer = Operations.findOrCreateCustomer(name, DataStore.getCustomers());
        Sale sale = Operations.createSale(customer, saleType);
        for (CartLine line : cart) {
            if (line == null || line.product == null) {
                continue;
            }
            boolean added;
            if (line.product instanceof Book book) {
                added = Operations.addBookToSale(sale, book, line.quantity);
            } else if (line.product instanceof Journal journal) {
                added = Operations.addJournalToSale(sale, journal, line.quantity);
            } else {
                added = false;
            }
            if (!added) {
                throw new InvalidValueException("Stock insuficiente para " + line.getName() + ".");
            }
        }
        if (!Operations.registerPayment(sale, paymentMethod, paid, DataStore.getSales())) {
            throw new InvalidValueException("No se pudo registrar el pago (stock o monto no validos).");
        }

        // Guardado inmediato en MongoDB (venta + stock de libros + clientes, etc.)
        String dbInfo = "";
        try {
            DataStore.saveSale(sale);
        } catch (RuntimeException ex) {
            dbInfo = "\nNo se pudo guardar la venta en la base de datos: " + ex.getMessage();
        }

        StringBuilder invoiceInfo = new StringBuilder();
        Path csvFile = null;
        Path pdfFile = null;
        try {
            csvFile = InvoiceCsvPersistence.generateInvoice(sale);            
        } catch (java.io.IOException ex) {
            invoiceInfo.append("\nNo se pudo generar la factura CSV: ").append(ex.getMessage());
        }
        try {
            pdfFile = InvoicePdfPersistence.generateInvoice(sale);            
        } catch (java.io.IOException ex) {
            invoiceInfo.append("\nNo se pudo generar la factura PDF: ").append(ex.getMessage());
        }
        invoiceInfo.append(dbInfo);

        cart.clear();
        return new SaleResult(paid - total, invoiceInfo.toString(), csvFile, pdfFile);
    }

    private int quantityInCart(Product product) {
        int total = 0;
        for (CartLine line : cart) {
            if (line != null && line.product == product) {
                total += line.quantity;
            }
        }
        return total;
    }
}
