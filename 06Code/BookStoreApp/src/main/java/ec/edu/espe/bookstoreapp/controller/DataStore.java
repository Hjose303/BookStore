package ec.edu.espe.bookstoreapp.controller;

import ec.edu.espe.bookstoreapp.model.Book;
import ec.edu.espe.bookstoreapp.model.BookMongoPersistence;
import ec.edu.espe.bookstoreapp.model.Customer;
import ec.edu.espe.bookstoreapp.model.CustomerMongoPersistence;
import ec.edu.espe.bookstoreapp.model.Journal;
import ec.edu.espe.bookstoreapp.model.JournalMongoPersistence;
import ec.edu.espe.bookstoreapp.model.Product;
import ec.edu.espe.bookstoreapp.model.Purchase;
import ec.edu.espe.bookstoreapp.model.PurchaseDetail;
import ec.edu.espe.bookstoreapp.model.PurchaseMongoPersistence;
import ec.edu.espe.bookstoreapp.model.Sale;
import ec.edu.espe.bookstoreapp.model.SaleDetail;
import ec.edu.espe.bookstoreapp.model.SaleMongoPersistence;
import ec.edu.espe.bookstoreapp.model.Supplier;
import ec.edu.espe.bookstoreapp.model.SupplierMongoPersistence;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.ToIntFunction;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author Dennis Noboa, 404 Founders, @ESPE
 */
public class DataStore {

    private static final Logger LOGGER = Logger.getLogger(DataStore.class.getName());

    private static ArrayList<Book> books = new ArrayList<>();
    private static ArrayList<Journal> journals = new ArrayList<>();
    private static ArrayList<Customer> customers = new ArrayList<>();
    private static ArrayList<Supplier> suppliers = new ArrayList<>();
    private static ArrayList<Sale> sales = new ArrayList<>();
    private static ArrayList<Purchase> purchases = new ArrayList<>();
    private static boolean loaded = false;

    private DataStore() {
    }

    public static synchronized void load() {
        if (loaded) {
            return;
        }
        LegacyMigration.run();
        fetch();
        loaded = true;
    }

    public static synchronized void refresh() {
        try {
            fetch();
            loaded = true;
        } catch (RuntimeException ex) {
            if (!loaded) {
                throw ex;
            }
            LOGGER.log(Level.WARNING, "No se pudo actualizar desde MongoDB; se conservan los datos en memoria.", ex);
        }
    }

    private static void fetch() {
        ArrayList<Book> fetchedBooks = BookMongoPersistence.loadBooks();
        ArrayList<Journal> fetchedJournals = JournalMongoPersistence.loadJournals();
        ArrayList<Customer> fetchedCustomers = CustomerMongoPersistence.loadCustomers();
        ArrayList<Supplier> fetchedSuppliers = SupplierMongoPersistence.loadSuppliers();

        ArrayList<Product> products = new ArrayList<>(fetchedBooks);
        products.addAll(fetchedJournals);
        Map<Integer, Product> productsById = index(products, Product::getIdProduct);
        Map<Integer, Customer> customersById = index(fetchedCustomers, Customer::getIdCustomer);
        Map<Integer, Supplier> suppliersById = index(fetchedSuppliers, Supplier::getIdSupplier);

        ArrayList<Sale> fetchedSales = SaleMongoPersistence.loadSales(productsById, customersById);
        ArrayList<Purchase> fetchedPurchases = PurchaseMongoPersistence.loadPurchases(productsById, suppliersById);

        IdManager.restore(fetchedBooks, fetchedJournals, fetchedCustomers, fetchedSuppliers,
                fetchedSales, fetchedPurchases);

        books = fetchedBooks;
        journals = fetchedJournals;
        customers = fetchedCustomers;
        suppliers = fetchedSuppliers;
        sales = fetchedSales;
        purchases = fetchedPurchases;
    }

    public static synchronized void saveBook(Book book) {
        load();
        BookMongoPersistence.saveBook(book);
    }

    public static synchronized void saveJournal(Journal journal) {
        load();
        JournalMongoPersistence.saveJournal(journal);
    }

    public static synchronized void saveSale(Sale sale) {
        load();
        SaleMongoPersistence.saveSale(sale);
        Set<Product> products = new LinkedHashSet<>();
        for (SaleDetail detail : sale.getDetails()) {
            products.add(detail.getProduct());
        }
        saveProducts(products);
    }

    public static synchronized void savePurchase(Purchase purchase) {
        load();
        PurchaseMongoPersistence.savePurchase(purchase);
        Set<Product> products = new LinkedHashSet<>();
        for (PurchaseDetail detail : purchase.getDetails()) {
            products.add(detail.getProduct());
        }
        saveProducts(products);
    }

    private static void saveProducts(Set<Product> products) {
        for (Product product : products) {
            if (product instanceof Book book) {
                BookMongoPersistence.saveBook(book);
            } else if (product instanceof Journal journal) {
                JournalMongoPersistence.saveJournal(journal);
            }
        }
    }

    public static synchronized ArrayList<Product> getProducts() {
        load();
        ArrayList<Product> products = new ArrayList<>(books);
        products.addAll(journals);
        return products;
    }

    public static synchronized ArrayList<Book> getBooks() {
        load();
        return books;
    }

    public static synchronized ArrayList<Journal> getJournals() {
        load();
        return journals;
    }

    public static synchronized ArrayList<Customer> getCustomers() {
        load();
        return customers;
    }

    public static synchronized ArrayList<Supplier> getSuppliers() {
        load();
        return suppliers;
    }

    public static synchronized ArrayList<Sale> getSales() {
        load();
        return sales;
    }

    public static synchronized ArrayList<Purchase> getPurchases() {
        load();
        return purchases;
    }

    private static <T> Map<Integer, T> index(List<T> items, ToIntFunction<T> idOf) {
        Map<Integer, T> map = new HashMap<>();
        for (T item : items) {
            map.put(idOf.applyAsInt(item), item);
        }
        return map;
    }
}
