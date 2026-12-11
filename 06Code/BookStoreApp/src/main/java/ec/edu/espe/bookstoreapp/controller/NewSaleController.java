package ec.edu.espe.bookstoreapp.controller;

import ec.edu.espe.bookstoreapp.exception.InvalidValueException;
import ec.edu.espe.bookstoreapp.model.Book;
import ec.edu.espe.bookstoreapp.model.Customer;
import ec.edu.espe.bookstoreapp.model.InvoiceCsvPersistence;
import ec.edu.espe.bookstoreapp.model.InvoicePdfPersistence;
import ec.edu.espe.bookstoreapp.model.Journal;
import ec.edu.espe.bookstoreapp.model.PaymentMethod;
import ec.edu.espe.bookstoreapp.model.Product;
import ec.edu.espe.bookstoreapp.model.Sale;
import ec.edu.espe.bookstoreapp.model.SaleDetail;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class NewSaleController {
    private static final java.util.logging.Logger LOGGER =
            java.util.logging.Logger.getLogger(NewSaleController.class.getName());

    public static class CartLine {
        private final Product product;
        private final int quantity;

        CartLine(Product product, int quantity) {
            this.product = product;
            this.quantity = quantity;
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

    /** Unidades que aun se pueden agregar de un producto: stock menos lo que ya esta en el carrito. */
    public int availableFor(Product product) {
        return product == null ? 0 : Math.max(0, product.getStock() - quantityInCart(product));
    }

    public CartLine addToCart(Product product, int quantity) throws InvalidValueException {
        if (product == null) {
            throw new InvalidValueException("Selecciona un producto de la lista.");
        }
        Operations.requirePositive(quantity, "cantidad");
        int available = availableFor(product);
        if (quantity > available) {
            throw new InvalidValueException("Stock insuficiente de \"" + product.getTitle() + "\". Disponible: "
                    + available + " (stock " + product.getStock() + ", ya en el carrito "
                    + quantityInCart(product) + ").");
        }
        CartLine line = new CartLine(product, quantity);
        cart.add(line);
        return line;
    }

    public void removeLine(int row) throws InvalidValueException {
        if (row < 0 || row >= cart.size()) {
            throw new InvalidValueException("Selecciona una fila del carrito.");
        }
        cart.remove(row);
    }

    public int lineCount() {
        return cart.size();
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

    /**
     * Procesa la venta. Si customer es null se registra como "Consumidor Final". Si no se puede guardar en la
     * base de datos se deshace todo (stock, historial de visitas, lista en memoria) y el carrito se conserva.
     */
    public SaleResult processSale(Customer customer, String paidText, String saleType, String paymentMethodName)
            throws InvalidValueException {
        if (cart.isEmpty()) {
            throw new InvalidValueException("El carrito está vacío.");
        }
        float paid;
        try {
            paid = Float.parseFloat(paidText.trim().replace(',', '.'));
        } catch (NumberFormatException ex) {
            throw new InvalidValueException("El monto abonado debe ser un número válido.");
        }
        float total = getTotal();
        if (paid < total) {
            throw new InvalidValueException(String.format("El monto abonado ($%.2f) es menor al total ($%.2f).", paid, total));
        }
        if (paymentMethodName == null || paymentMethodName.isBlank()) {
            throw new InvalidValueException("Selecciona el método de pago.");
        }

        PaymentMethod method;
        Customer buyer;
        try {
            method = CatalogService.getOrCreatePaymentMethod(paymentMethodName);
            buyer = customer != null ? customer : CatalogService.consumerFinal();
        } catch (RuntimeException ex) {
            LOGGER.log(java.util.logging.Level.SEVERE, "Error al leer cliente/metodo de pago", ex);
            throw new InvalidValueException("No se pudo leer la base de datos. Revisa la conexión e inténtalo de nuevo.");
        }

        Sale sale = Operations.createSale(buyer, saleType);
        for (CartLine line : cart) {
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
        ArrayList<Sale> sales = DataStore.getSales();
        if (!Operations.registerPayment(sale, method.getNamePaymentMethod(), paid, sales)) {
            throw new InvalidValueException("No se pudo registrar el pago (revisa stock y monto).");
        }
        sale.getPayment().setPaymentMethod(method);
        buyer.addVisitDate(LocalDate.now());

        try {
            DataStore.saveSale(sale);
        } catch (RuntimeException ex) {
            for (SaleDetail detail : sale.getDetails()) {
                detail.getProduct().updateStock(detail.getQuantityProduct());
            }
            sales.remove(sale);
            if (!buyer.getVisitHistory().isEmpty()) {
                buyer.getVisitHistory().remove(buyer.getVisitHistory().size() - 1);
            }
            LOGGER.log(java.util.logging.Level.SEVERE, "Error al guardar la venta", ex);
            throw new InvalidValueException("No se pudo guardar la venta. No se descontó stock y el carrito se conserva; "
                    + "revisa la conexión e inténtalo de nuevo.");
        }

        StringBuilder invoiceInfo = new StringBuilder();
        Path csvFile = null;
        Path pdfFile = null;
        try {
            csvFile = InvoiceCsvPersistence.generateInvoice(sale);
        } catch (java.io.IOException ex) {
            LOGGER.log(java.util.logging.Level.WARNING, "Error al generar factura CSV", ex);
            invoiceInfo.append("\nNo se pudo generar la factura CSV (detalle en la carpeta logs).");
        }
        try {
            pdfFile = InvoicePdfPersistence.generateInvoice(sale);
        } catch (java.io.IOException ex) {
            LOGGER.log(java.util.logging.Level.WARNING, "Error al generar factura PDF", ex);
            invoiceInfo.append("\nNo se pudo generar la factura PDF (detalle en la carpeta logs).");
        }

        cart.clear();
        return new SaleResult(paid - total, invoiceInfo.toString(), csvFile, pdfFile);
    }

    public List<CartLine> getLines() {
        return List.copyOf(cart);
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
