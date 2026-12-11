package ec.edu.espe.bookstoreapp.controller;

import ec.edu.espe.bookstoreapp.model.Book;
import ec.edu.espe.bookstoreapp.model.BookMongoPersistence;
import ec.edu.espe.bookstoreapp.model.Customer;
import ec.edu.espe.bookstoreapp.model.CustomerMongoPersistence;
import ec.edu.espe.bookstoreapp.model.Journal;
import ec.edu.espe.bookstoreapp.model.JournalMongoPersistence;
import ec.edu.espe.bookstoreapp.model.MongoStore;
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
        try {
            LegacyMigration.run();
        } catch (RuntimeException ex) {
            // La importacion de datos antiguos (carpeta data/) es opcional: si falla no debe impedir el ingreso.
            LOGGER.log(Level.WARNING, "No se pudo importar los datos antiguos de la carpeta data/.", ex);
        }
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

    public static synchronized void registerCustomer(Customer customer) {
        load();
        CustomerMongoPersistence.saveCustomer(customer);
        customers.add(customer);
    }

    public static synchronized void registerSupplier(Supplier supplier) {
        load();
        SupplierMongoPersistence.saveSupplier(supplier);
        suppliers.add(supplier);
    }

    /** Ids de ventas nuevas entregados por el servidor: dos cajas abiertas a la vez no repiten numero. */
    private static void assignSaleIds(Sale sale) {
        sale.setIdSale(MongoStore.nextId("Sales", "Sales", "idSale"));
        if (sale.getPayment() != null) {
            sale.getPayment().setIdPayment(MongoStore.nextId("Payments", "Payments", "idPayment"));
        }
        for (SaleDetail detail : sale.getDetails()) {
            detail.setIdDetail(MongoStore.nextId("SaleDetails", "SaleDetails", "idDetail"));
        }
    }

    private static void assignPurchaseIds(Purchase purchase) {
        purchase.setIdPurchase(MongoStore.nextId("Purchases", "Purchases", "idPurchase"));
        for (PurchaseDetail detail : purchase.getDetails()) {
            detail.setIdPurchaseDetail(
                    MongoStore.nextId("PurchaseDetails", "PurchaseDetails", "idPurchaseDetail"));
        }
    }

    private static boolean adjustStock(Product product, int delta) {
        String collection = product instanceof Book ? BookMongoPersistence.COLLECTION : JournalMongoPersistence.COLLECTION;
        return MongoStore.adjust(collection, "idProduct", product.getIdProduct(), "stock", delta);
    }

    /**
     * Guarda la venta y descuenta el stock en MongoDB con operaciones atomicas ($inc con control de existencias),
     * de modo que dos cajas vendiendo el mismo libro no se pisen. Si algo falla se devuelve el stock ya descontado.
     */
    public static synchronized void saveSale(Sale sale) {
        load();
        assignSaleIds(sale);
        ArrayList<SaleDetail> applied = new ArrayList<>();
        try {
            for (SaleDetail detail : sale.getDetails()) {
                if (!adjustStock(detail.getProduct(), -detail.getQuantityProduct())) {
                    throw new IllegalStateException("Stock insuficiente en la base de datos para \""
                            + detail.getProduct().getTitle() + "\".");
                }
                applied.add(detail);
            }
            SaleMongoPersistence.saveSale(sale);
        } catch (RuntimeException ex) {
            for (SaleDetail detail : applied) {
                try {
                    adjustStock(detail.getProduct(), detail.getQuantityProduct());
                } catch (RuntimeException rollbackError) {
                    LOGGER.log(Level.SEVERE, "No se pudo devolver el stock de " + detail.getProduct().getTitle(),
                            rollbackError);
                }
            }
            throw ex;
        }
        try {
            // La venta ya quedo guardada: si falla solo el historial de visitas se registra y no se revierte.
            CustomerMongoPersistence.addVisit(sale.getCustomer(), sale.getDate());
        } catch (RuntimeException ex) {
            LOGGER.log(Level.WARNING, "Venta " + sale.getIdSale() + " guardada, pero no se pudo registrar la visita "
                    + "del cliente.", ex);
        }
    }

    public static synchronized void savePurchase(Purchase purchase) {
        load();
        assignPurchaseIds(purchase);
        ArrayList<PurchaseDetail> applied = new ArrayList<>();
        try {
            for (PurchaseDetail detail : purchase.getDetails()) {
                if (!adjustStock(detail.getProduct(), detail.getStockPurchase())) {
                    throw new IllegalStateException("El producto \"" + detail.getProduct().getTitle()
                            + "\" ya no existe en la base de datos.");
                }
                applied.add(detail);
            }
            PurchaseMongoPersistence.savePurchase(purchase);
        } catch (RuntimeException ex) {
            for (PurchaseDetail detail : applied) {
                try {
                    adjustStock(detail.getProduct(), -detail.getStockPurchase());
                } catch (RuntimeException rollbackError) {
                    LOGGER.log(Level.SEVERE, "No se pudo revertir el stock de " + detail.getProduct().getTitle(),
                            rollbackError);
                }
            }
            throw ex;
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
