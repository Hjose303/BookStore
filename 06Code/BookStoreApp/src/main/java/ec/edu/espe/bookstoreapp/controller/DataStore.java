package ec.edu.espe.bookstoreapp.controller;

import com.google.gson.reflect.TypeToken;
import ec.edu.espe.bookstoreapp.model.Book;
import ec.edu.espe.bookstoreapp.model.BookMongoPersistence;
import ec.edu.espe.bookstoreapp.model.Customer;
import ec.edu.espe.bookstoreapp.model.Journal;
import ec.edu.espe.bookstoreapp.model.JsonPersistence;
import ec.edu.espe.bookstoreapp.model.Purchase;
import ec.edu.espe.bookstoreapp.model.Sale;
import java.util.ArrayList;

/**
 *
 * @author Dennis Noboa, 404 Founders, @ESPE
 */
public class DataStore {

    private static ArrayList<Book> books;
    private static ArrayList<Journal> journals;
    private static ArrayList<Customer> customers;
    private static ArrayList<Sale> sales;
    private static ArrayList<Purchase> purchases;
    private static boolean loaded = false;

    private DataStore() {
    }

    public static synchronized void load() {
        if (loaded) {
            return;
        }
        books = BookMongoPersistence.loadBooks();
        if (books.isEmpty()) {
            // First run with MongoDB: bring the books from the local JSON; save() below uploads them.
            books = JsonPersistence.loadList("books.json", new TypeToken<ArrayList<Book>>() {});
        }
        journals = JsonPersistence.loadList("journals.json", new TypeToken<ArrayList<Journal>>() {});
        customers = JsonPersistence.loadList("customers.json", new TypeToken<ArrayList<Customer>>() {});
        sales = JsonPersistence.loadList("sales.json", new TypeToken<ArrayList<Sale>>() {});
        purchases = JsonPersistence.loadList("purchases.json", new TypeToken<ArrayList<Purchase>>() {});
        IdManager.repair(books, journals, customers, sales, purchases);
        loaded = true;
        save();
    }

    public static synchronized void save() {
        BookMongoPersistence.saveBooks(books);
        JsonPersistence.saveList("journals.json", journals);
        JsonPersistence.saveList("customers.json", customers);
        JsonPersistence.saveList("sales.json", sales);
        JsonPersistence.saveList("purchases.json", purchases);
    }

    public static ArrayList<Book> getBooks() {
        load();
        return books;
    }

    public static ArrayList<Journal> getJournals() {
        load();
        return journals;
    }

    public static ArrayList<Customer> getCustomers() {
        load();
        return customers;
    }

    public static ArrayList<Sale> getSales() {
        load();
        return sales;
    }

    public static ArrayList<Purchase> getPurchases() {
        load();
        return purchases;
    }
}