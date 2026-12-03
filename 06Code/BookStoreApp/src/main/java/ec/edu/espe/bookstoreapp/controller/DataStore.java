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
<<<<<<< HEAD
        books = BookMongoPersistence.loadBooks();
        if (books.isEmpty()) {
            // First run with MongoDB: bring the books from the local JSON; save() below uploads them.
            books = JsonPersistence.loadList("books.json", new TypeToken<ArrayList<Book>>() {});
        }
        journals = JsonPersistence.loadList("journals.json", new TypeToken<ArrayList<Journal>>() {});
        customers = JsonPersistence.loadList("customers.json", new TypeToken<ArrayList<Customer>>() {});
        sales = JsonPersistence.loadList("sales.json", new TypeToken<ArrayList<Sale>>() {});
        purchases = JsonPersistence.loadList("purchases.json", new TypeToken<ArrayList<Purchase>>() {});
=======
        books = nonNull(JsonPersistence.loadList("books.json", new TypeToken<ArrayList<Book>>() {}));
        journals = nonNull(JsonPersistence.loadList("journals.json", new TypeToken<ArrayList<Journal>>() {}));
        customers = nonNull(JsonPersistence.loadList("customers.json", new TypeToken<ArrayList<Customer>>() {}));
        sales = nonNull(JsonPersistence.loadList("sales.json", new TypeToken<ArrayList<Sale>>() {}));
        purchases = nonNull(JsonPersistence.loadList("purchases.json", new TypeToken<ArrayList<Purchase>>() {}));

>>>>>>> 45ffcb06dae4d46fa735aa642a6e6cf7b709864c
        IdManager.repair(books, journals, customers, sales, purchases);
        loaded = true;
    }

    public static synchronized void reload() {
        loaded = false;
        load();
    }

    public static synchronized void save() {
<<<<<<< HEAD
        BookMongoPersistence.saveBooks(books);
        JsonPersistence.saveList("journals.json", journals);
        JsonPersistence.saveList("customers.json", customers);
        JsonPersistence.saveList("sales.json", sales);
        JsonPersistence.saveList("purchases.json", purchases);
=======
        if (!loaded) {
            load();
        }
        IdManager.repair(books, journals, customers, sales, purchases);
        JsonPersistence.saveList("books.json", nonNull(books));
        JsonPersistence.saveList("journals.json", nonNull(journals));
        JsonPersistence.saveList("customers.json", nonNull(customers));
        JsonPersistence.saveList("sales.json", nonNull(sales));
        JsonPersistence.saveList("purchases.json", nonNull(purchases));
>>>>>>> 45ffcb06dae4d46fa735aa642a6e6cf7b709864c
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
<<<<<<< HEAD
=======

    private static <T> ArrayList<T> nonNull(ArrayList<T> list) {
        return list == null ? new ArrayList<>() : list;
    }
>>>>>>> 45ffcb06dae4d46fa735aa642a6e6cf7b709864c
}