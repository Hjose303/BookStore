package ec.edu.espe.bookstoreapp.controller;

import com.google.gson.reflect.TypeToken;
import ec.edu.espe.bookstoreapp.model.Book;
import ec.edu.espe.bookstoreapp.model.BookMongoPersistence;
import ec.edu.espe.bookstoreapp.model.Customer;
import ec.edu.espe.bookstoreapp.model.Journal;
import ec.edu.espe.bookstoreapp.model.JsonPersistence;
import ec.edu.espe.bookstoreapp.model.Product;
import ec.edu.espe.bookstoreapp.model.Purchase;
import ec.edu.espe.bookstoreapp.model.Sale;
import ec.edu.espe.bookstoreapp.model.SaleMongoPersistence;
import java.util.ArrayList;

/**
 *
 * @author Dennis Noboa, 404 Founders, @ESPE
 */
public class DataStore {

    private static ArrayList<Book> books = new ArrayList<>();
    private static ArrayList<Journal> journals = new ArrayList<>();
    private static ArrayList<Customer> customers = new ArrayList<>();
    private static ArrayList<Sale> sales = new ArrayList<>();
    private static ArrayList<Purchase> purchases = new ArrayList<>();
    private static boolean loaded = false;

    private DataStore() {
    }

    public static synchronized void load() {
        if (loaded) {
            return;
        }

        books = BookMongoPersistence.loadBooks();
        journals = nonNull(JsonPersistence.loadList("journals.json", new TypeToken<ArrayList<Journal>>() {
        }));
        customers = nonNull(JsonPersistence.loadList("customers.json", new TypeToken<ArrayList<Customer>>() {
        }));
        sales = nonNull(JsonPersistence.loadList("sales.json", new TypeToken<ArrayList<Sale>>() {
        }));
        purchases = nonNull(JsonPersistence.loadList("purchases.json", new TypeToken<ArrayList<Purchase>>() {
        }));

        IdManager.repair(books, journals, customers, sales, purchases);
        loaded = true;
    }

    public static synchronized void reload() {
        loaded = false;
        load();
    }

    public static synchronized void save() {
        if (!loaded) {
            load();
        }
        IdManager.repair(books, journals, customers, sales, purchases);
        BookMongoPersistence.saveBooks(nonNull(books));
        JsonPersistence.saveList("journals.json", nonNull(journals));
        JsonPersistence.saveList("customers.json", nonNull(customers));
        JsonPersistence.saveList("sales.json", nonNull(sales));
        JsonPersistence.saveList("purchases.json", nonNull(purchases));
    }

    /**
     * Carga las ventas desde MongoDB. Si la coleccion esta vacia y existe el
     * antiguo data/sales.json, sube esas ventas una sola vez (migracion).
     */
    private static ArrayList<Sale> loadSalesFromMongo() {
        ArrayList<Sale> fromMongo = nonNull(SaleMongoPersistence.loadSales());
        if (fromMongo.isEmpty()) {
            ArrayList<Sale> legacy = nonNull(JsonPersistence.loadList("sales.json", new TypeToken<ArrayList<Sale>>() {
            }));
            if (!legacy.isEmpty()) {
                SaleMongoPersistence.saveSales(legacy);
                return legacy;
            }
        }
        return fromMongo;
    }

    /**
     * Guarda en MongoDB, de inmediato, la venta recien realizada, el stock de
     * los libros y el resto de datos locales.
     */
    public static synchronized void saveSale(Sale sale) {
        load();
        SaleMongoPersistence.saveSale(sale);
        save();
    }

    /**
     * Vuelve a leer las ventas desde MongoDB para que los reportes muestren el
     * estado actual de la base de datos.
     */
    public static synchronized void refreshSales() {
        load();
        try {
            sales = loadSalesFromMongo();
            IdManager.repair(books, journals, customers, sales, purchases);
        } catch (RuntimeException ex) {
            // Sin conexion: se conservan las ventas que ya estan en memoria.
        }
    }

    public static synchronized ArrayList<Product> getProducts() {
        load();
        ArrayList<Product> products = new ArrayList<>();
        products.addAll(nonNull(books));
        products.addAll(nonNull(journals));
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

    public static synchronized ArrayList<Sale> getSales() {
        load();
        return sales;
    }

    public static synchronized ArrayList<Purchase> getPurchases() {
        load();
        return purchases;
    }

    private static <T> ArrayList<T> nonNull(ArrayList<T> list) {
        return list == null ? new ArrayList<>() : list;
    }
}
