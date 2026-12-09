package ec.edu.espe.bookstoreapp.controller;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import ec.edu.espe.bookstoreapp.model.Book;
import ec.edu.espe.bookstoreapp.model.BookMongoPersistence;
import ec.edu.espe.bookstoreapp.model.Customer;
import ec.edu.espe.bookstoreapp.model.CustomerMongoPersistence;
import ec.edu.espe.bookstoreapp.model.EditorialMongoPersistence;
import ec.edu.espe.bookstoreapp.model.Journal;
import ec.edu.espe.bookstoreapp.model.JournalMongoPersistence;
import ec.edu.espe.bookstoreapp.model.JsonPersistence;
import ec.edu.espe.bookstoreapp.model.MongoStore;
import ec.edu.espe.bookstoreapp.model.Purchase;
import ec.edu.espe.bookstoreapp.model.PurchaseMongoPersistence;
import ec.edu.espe.bookstoreapp.model.Sale;
import ec.edu.espe.bookstoreapp.model.SaleMongoPersistence;
import ec.edu.espe.bookstoreapp.model.Supplier;
import ec.edu.espe.bookstoreapp.model.SupplierMongoPersistence;
import java.util.ArrayList;
import org.bson.Document;

final class LegacyMigration {

    private static final Gson BOOK_GSON = new Gson();

    private LegacyMigration() {
    }

    static void run() {
        if (!isPending()) {
            return;
        }

        ArrayList<Book> books = loadLegacyBooks();
        ArrayList<Journal> journals = nonNull(JsonPersistence.loadList("journals.json",
                new TypeToken<ArrayList<Journal>>() {
        }));
        ArrayList<Customer> customers = nonNull(JsonPersistence.loadList("customers.json",
                new TypeToken<ArrayList<Customer>>() {
        }));
        ArrayList<Sale> sales = loadLegacySales();
        ArrayList<Purchase> purchases = nonNull(JsonPersistence.loadList("purchases.json",
                new TypeToken<ArrayList<Purchase>>() {
        }));

        IdManager.repair(books, journals, customers, sales, purchases);
        ArrayList<Supplier> suppliers = unifySuppliers(purchases);

        for (Customer customer : customers) {
            CustomerMongoPersistence.saveCustomer(customer);
        }
        for (Supplier supplier : suppliers) {
            SupplierMongoPersistence.saveSupplier(supplier);
        }
        for (Journal journal : journals) {
            JournalMongoPersistence.saveJournal(journal);
        }
        for (Purchase purchase : purchases) {
            PurchaseMongoPersistence.savePurchase(purchase);
        }
        BookMongoPersistence.replaceAll(books);
        SaleMongoPersistence.replaceAll(sales);
    }

    private static boolean isPending() {
        return EditorialMongoPersistence.isEmpty()
                && CustomerMongoPersistence.isEmpty()
                && JournalMongoPersistence.isEmpty()
                && PurchaseMongoPersistence.isEmpty();
    }

    private static ArrayList<Book> loadLegacyBooks() {
        ArrayList<Book> books = new ArrayList<>();
        for (Document document : MongoStore.findAll(BookMongoPersistence.COLLECTION, BookMongoPersistence.ID_FIELD)) {
            document.remove("_id");
            books.add(BOOK_GSON.fromJson(document.toJson(), Book.class));
        }
        return books;
    }

    private static ArrayList<Sale> loadLegacySales() {
        ArrayList<Sale> sales = new ArrayList<>();
        Gson gson = JsonPersistence.gson();
        for (Document document : MongoStore.findAll(SaleMongoPersistence.COLLECTION, SaleMongoPersistence.ID_FIELD)) {
            document.remove("_id");
            sales.add(gson.fromJson(document.toJson(), Sale.class));
        }
        if (!sales.isEmpty()) {
            return sales;
        }
        return nonNull(JsonPersistence.loadList("sales.json", new TypeToken<ArrayList<Sale>>() {
        }));
    }

    private static ArrayList<Supplier> unifySuppliers(ArrayList<Purchase> purchases) {
        ArrayList<Supplier> suppliers = new ArrayList<>();
        for (Purchase purchase : purchases) {
            if (purchase != null && purchase.getSupplier() != null) {
                purchase.setSupplier(Operations.findOrCreateSupplier(
                        purchase.getSupplier().getNameSupplier(), suppliers));
            }
        }
        return suppliers;
    }

    private static <T> ArrayList<T> nonNull(ArrayList<T> list) {
        return list == null ? new ArrayList<>() : list;
    }
}
