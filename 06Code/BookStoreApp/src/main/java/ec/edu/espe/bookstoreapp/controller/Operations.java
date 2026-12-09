package ec.edu.espe.bookstoreapp.controller;

import ec.edu.espe.bookstoreapp.exception.EmptyInventoryException;
import ec.edu.espe.bookstoreapp.exception.InvalidValueException;
import ec.edu.espe.bookstoreapp.model.Author;
import ec.edu.espe.bookstoreapp.model.Book;
import ec.edu.espe.bookstoreapp.model.Customer;
import ec.edu.espe.bookstoreapp.model.EducationalLevel;
import ec.edu.espe.bookstoreapp.model.Editorial;
import ec.edu.espe.bookstoreapp.model.Journal;
import ec.edu.espe.bookstoreapp.model.LiteraryGenre;
import ec.edu.espe.bookstoreapp.model.Payment;
import ec.edu.espe.bookstoreapp.model.PaymentMethod;
import ec.edu.espe.bookstoreapp.model.Product;
import ec.edu.espe.bookstoreapp.model.Purchase;
import ec.edu.espe.bookstoreapp.model.PurchaseDetail;
import ec.edu.espe.bookstoreapp.model.Sale;
import ec.edu.espe.bookstoreapp.model.SaleDetail;
import ec.edu.espe.bookstoreapp.model.Supplier;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 *
 * @author Nestor Olivo, 404 Founders, @ESPE
 */
public class Operations {

    public static void requireInRange(int value, int min, int max, String fieldName) throws InvalidValueException {
        if (value < min || value > max) {
            throw new InvalidValueException("El campo " + fieldName + " debe estar entre " + min + " y " + max + ".");
        }
    }

    public static void requirePositive(int value, String fieldName) throws InvalidValueException {
        if (value <= 0) {
            throw new InvalidValueException("El campo " + fieldName + " debe ser mayor a cero.");
        }
    }

    public static void requirePositive(float value, String fieldName) throws InvalidValueException {
        if (value <= 0) {
            throw new InvalidValueException("El campo " + fieldName + " debe ser mayor a cero.");
        }
    }

    public static void requireNonNegative(float value, String fieldName) throws InvalidValueException {
        if (value < 0) {
            throw new InvalidValueException("El campo " + fieldName + " no puede ser negativo.");
        }
    }

    public static void requireValidIndex(int index, int size, String fieldName) throws InvalidValueException {
        if (index < 0 || index >= size) {
            throw new InvalidValueException("El " + fieldName + " seleccionado no existe. Elija un numero entre 0 y "
                    + (size - 1) + ".");
        }
    }

    public static void requireNonEmptyInventory(List<?> inventory, String productName)
            throws EmptyInventoryException {
        if (inventory == null || inventory.isEmpty()) {
            throw new EmptyInventoryException("No hay " + productName + " registrados en el inventario.");
        }
    }

    public static LocalDate parseDate(String text) throws InvalidValueException {
        if (text == null || text.isBlank()) {
            throw new InvalidValueException("La fecha es obligatoria (formato AAAA-MM-DD).");
        }
        try {
            return LocalDate.parse(text.trim());
        } catch (DateTimeParseException e) {
            throw new InvalidValueException("Fecha no valida. Use el formato AAAA-MM-DD, por ejemplo 2026-12-01.");
        }
    }

    public static ArrayList<Book> searchBookByTitle(String titleQuery, ArrayList<Book> allBooks) {
        if (allBooks == null || titleQuery == null) {
            return new ArrayList<>();
        }
        String query = titleQuery.trim().toLowerCase();
        return allBooks.stream()
                .filter(book -> book != null
                        && book.getTitle() != null
                        && book.getTitle().toLowerCase().contains(query))
                .collect(Collectors.toCollection(ArrayList::new));
    }

    public static ArrayList<Book> searchBookByAuthor(String authorName, ArrayList<Book> allBooks) {
        if (allBooks == null || authorName == null) {
            return new ArrayList<>();
        }
        String query = authorName.trim().toLowerCase();
        return allBooks.stream()
                .filter(book -> book != null
                        && book.getAuthor() != null
                        && book.getAuthor().stream()
                                .anyMatch(author -> author != null
                                        && author.getName() != null
                                        && author.getName().trim().toLowerCase().equals(query)))
                .collect(Collectors.toCollection(ArrayList::new));
    }

    public static ArrayList<Journal> searchJournalByTitle(String titleQuery, ArrayList<Journal> allJournals) {
        if (allJournals == null || titleQuery == null) {
            return new ArrayList<>();
        }
        String query = titleQuery.trim().toLowerCase();
        return allJournals.stream()
                .filter(journal -> journal != null
                        && journal.getTitle() != null
                        && journal.getTitle().toLowerCase().contains(query))
                .collect(Collectors.toCollection(ArrayList::new));
    }

    public static Book addBook(
            ArrayList<Book> inventory,
            String title,
            ArrayList<String> authorNames,
            String editorialName,
            float price,
            int initialStock,
            String state,
            String genreName,
            String eduLevelName) {

        if (inventory == null) {
            throw new IllegalArgumentException("El inventario de libros no puede ser null.");
        }
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("El titulo del libro es obligatorio.");
        }
        if (authorNames == null || authorNames.isEmpty()) {
            throw new IllegalArgumentException("El libro debe tener al menos un autor.");
        }
        if (price < 0 || initialStock < 0) {
            throw new IllegalArgumentException("El precio y el stock inicial no pueden ser negativos.");
        }

        ArrayList<Author> authors = new ArrayList<>();
        for (String authorName : authorNames) {
            if (authorName != null && !authorName.isBlank()) {
                authors.add(new Author(authorName.trim()));
            }
        }

        if (authors.isEmpty()) {
            throw new IllegalArgumentException("Debe ingresar al menos un autor valido.");
        }

        Editorial editorial = new Editorial(editorialName != null ? editorialName.trim() : "");
        LiteraryGenre literaryGenre = new LiteraryGenre(genreName != null ? genreName.trim() : "");
        EducationalLevel educationalLevel = new EducationalLevel(eduLevelName != null ? eduLevelName.trim() : "");

        Book book = new Book(
                title.trim(),
                price,
                initialStock,
                state != null ? state.trim() : "Disponible",
                editorial,
                authors,
                literaryGenre,
                educationalLevel
        );

        inventory.add(book);
        return book;
    }

    public static Journal addJournal(
            ArrayList<Journal> inventory,
            String name,
            String editorialName,
            LocalDate yearOfPublication,
            float price,
            int initialStock,
            String state) {

        if (inventory == null) {
            throw new IllegalArgumentException("El inventario de revistas no puede ser null.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("El nombre de la revista es obligatorio.");
        }
        if (price < 0 || initialStock < 0) {
            throw new IllegalArgumentException("El precio y el stock inicial no pueden ser negativos.");
        }
        if (yearOfPublication == null) {
            throw new IllegalArgumentException("El anio de publicacion es obligatorio.");
        }

        Editorial editorial = new Editorial(editorialName != null ? editorialName.trim() : "");
        Journal journal = new Journal(
                name.trim(),
                price,
                initialStock,
                state != null ? state.trim() : "Disponible",
                editorial,
                yearOfPublication
        );
        inventory.add(journal);
        return journal;
    }

    public static Customer findOrCreateCustomer(String customerName, ArrayList<Customer> customers) {
        if (customers == null) {
            customers = new ArrayList<>();
        }

        Customer customer = null;
        if (customerName != null && !customerName.isBlank()) {
            String normalized = customerName.trim();
            for (Customer existing : customers) {
                if (existing != null
                        && existing.getName() != null
                        && existing.getName().trim().equalsIgnoreCase(normalized)) {
                    customer = existing;
                    break;
                }
            }
            if (customer == null) {
                customer = new Customer(normalized);
                customers.add(customer);
            }
            customer.addVisitDate(LocalDate.now());
        }

        return customer;
    }

    public static Supplier findOrCreateSupplier(String supplierName, ArrayList<Supplier> suppliers) {
        String normalized = (supplierName == null || supplierName.isBlank())
                ? "Proveedor no identificado"
                : supplierName.trim();
        for (Supplier existing : suppliers) {
            if (existing != null
                    && existing.getNameSupplier() != null
                    && existing.getNameSupplier().trim().equalsIgnoreCase(normalized)) {
                return existing;
            }
        }
        Supplier supplier = new Supplier(normalized);
        suppliers.add(supplier);
        return supplier;
    }

    public static Sale createSale(Customer customer, String typeSale) {
        return new Sale(LocalDate.now(), customer, typeSale);
    }

    public static boolean addBookToSale(Sale sale, Book book, int quantity) {
        if (sale == null || book == null || quantity <= 0) {
            return false;
        }
        if (book.getStock() < quantity) {
            return false;
        }
        SaleDetail detail = new SaleDetail(book, quantity);
        return addDetailToSale(sale, detail);
    }

    public static boolean addJournalToSale(Sale sale, Journal journal, int quantity) {
        if (sale == null || journal == null || quantity <= 0) {
            return false;
        }
        if (journal.getStock() < quantity) {
            return false;
        }
        SaleDetail detail = new SaleDetail(journal, quantity);
        return addDetailToSale(sale, detail);
    }

    private static boolean addDetailToSale(Sale sale, SaleDetail detail) {
        if (sale == null || detail == null || !detail.validateProduct()) {
            return false;
        }
        sale.addDetail(detail);
        return true;
    }

    public static boolean registerPayment(
            Sale sale,
            String paymentMethodName,
            float amountPaid,
            ArrayList<Sale> sales) {

        if (sale == null || sales == null
                || paymentMethodName == null
                || paymentMethodName.isBlank()
                || amountPaid < 0) {
            return false;
        }

        if (sale.getDetails() == null || sale.getDetails().isEmpty()) {
            return false;
        }

        float total = sale.computeTotal();
        if (total <= 0 || amountPaid < total) {
            return false;
        }

        if (!hasEnoughStock(sale)) {
            return false;
        }

        PaymentMethod paymentMethod = new PaymentMethod(paymentMethodName.trim());
        Payment payment = new Payment(amountPaid, paymentMethod);
        if (!payment.validatePayment(total)) {
            return false;
        }

        for (SaleDetail detail : sale.getDetails()) {
            Product product = detail.getProduct();
            if (product != null) {
                product.updateStock(-detail.getQuantityProduct());
            }
        }

        sale.setPayment(payment);
        sales.add(sale);
        return true;
    }

    private static boolean hasEnoughStock(Sale sale) {
        Map<Product, Integer> quantitiesByProduct = new IdentityHashMap<>();

        for (SaleDetail detail : sale.getDetails()) {
            if (detail == null || detail.getQuantityProduct() <= 0 || detail.getProduct() == null) {
                return false;
            }
            Product product = detail.getProduct();
            int accumulated = quantitiesByProduct.getOrDefault(product, 0) + detail.getQuantityProduct();
            if (accumulated > product.getStock()) {
                return false;
            }
            quantitiesByProduct.put(product, accumulated);
        }
        return true;
    }

    public static float totalSalesByPeriod(LocalDate start, LocalDate end, ArrayList<Sale> sales) {
        if (start == null || end == null || sales == null || end.isBefore(start)) {
            return 0.0f;
        }

        float totalSales = 0.0f;
        for (Sale sale : sales) {
            if (sale != null
                    && sale.getDate() != null
                    && !sale.getDate().isBefore(start)
                    && !sale.getDate().isAfter(end)) {
                totalSales += sale.computeTotal();
            }
        }
        return totalSales;
    }

    public static Purchase createPurchase(String supplierName) {
        String normalizedSupplier = (supplierName == null || supplierName.isBlank())
                ? "Proveedor no identificado"
                : supplierName.trim();
        return new Purchase(LocalDate.now(), new Supplier(normalizedSupplier));
    }

    private static void validatePurchaseDetail(Purchase purchase, int quantity, float price) {
        if (purchase == null) {
            throw new IllegalArgumentException("La compra no puede ser null.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero.");
        }
        if (price < 0) {
            throw new IllegalArgumentException("El precio de compra no puede ser negativo.");
        }
    }

    public static void addBookToPurchase(Purchase purchase, Book book, int quantity, float price) {
        validatePurchaseDetail(purchase, quantity, price);
        if (book == null) {
            throw new IllegalArgumentException("El libro no puede ser null.");
        }
        purchase.addDetailPurchase(new PurchaseDetail(quantity, price, book));
    }

    public static void addJournalToPurchase(Purchase purchase, Journal journal, int quantity, float price) {
        validatePurchaseDetail(purchase, quantity, price);
        if (journal == null) {
            throw new IllegalArgumentException("La revista no puede ser null.");
        }
        purchase.addDetailPurchase(new PurchaseDetail(quantity, price, journal));
    }

    public static void registerPurchase(Purchase purchase, ArrayList<Purchase> purchases) {
        if (purchase == null || purchases == null) {
            throw new IllegalArgumentException("La compra y el listado de compras no pueden ser null.");
        }
        if (purchase.getDetails() != null) {
            for (PurchaseDetail detail : purchase.getDetails()) {
                if (detail != null && detail.getProduct() != null) {
                    detail.getProduct().updateStock(detail.getStockPurchase());
                }
            }
        }
        purchases.add(purchase);
    }

    public static String encryptPassword(String password) {
        if (password == null) {
            return null;
        }
        StringBuilder encrypted = new StringBuilder(password.length());
        for (char character : password.toCharArray()) {
            encrypted.append((char) (character + 1));
        }
        return encrypted.toString();
    }
}