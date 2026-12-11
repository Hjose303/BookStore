package ec.edu.espe.bookstoreapp.controller;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import ec.edu.espe.bookstoreapp.exception.InvalidValueException;
import ec.edu.espe.bookstoreapp.model.Author;
import ec.edu.espe.bookstoreapp.model.Book;
import ec.edu.espe.bookstoreapp.model.BookMongoPersistence;
import ec.edu.espe.bookstoreapp.model.Customer;
import ec.edu.espe.bookstoreapp.model.CustomerMongoPersistence;
import ec.edu.espe.bookstoreapp.model.Editorial;
import ec.edu.espe.bookstoreapp.model.EditorialMongoPersistence;
import ec.edu.espe.bookstoreapp.model.EducationalLevel;
import ec.edu.espe.bookstoreapp.model.Journal;
import ec.edu.espe.bookstoreapp.model.JournalMongoPersistence;
import ec.edu.espe.bookstoreapp.model.JsonPersistence;
import ec.edu.espe.bookstoreapp.model.LiteraryGenre;
import ec.edu.espe.bookstoreapp.model.MongoStore;
import ec.edu.espe.bookstoreapp.model.Product;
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
        // Editoriales, autores, generos, niveles y metodos de pago se resuelven por nombre (una sola vez cada
        // uno) antes de guardar: la version anterior creaba un registro nuevo por cada libro o venta.
        for (Book book : books) {
            resolveCatalogs(book);
        }
        for (Journal journal : journals) {
            journal.setEditorial(editorialOf(journal));
        }
        for (Sale sale : sales) {
            if (sale != null && sale.getPayment() != null && sale.getPayment().getPaymentMethod() != null) {
                sale.getPayment().setPaymentMethod(resolve(() -> CatalogService.getOrCreatePaymentMethod(
                        sale.getPayment().getPaymentMethod().getNamePaymentMethod())));
            }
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

    @FunctionalInterface
    private interface CatalogLookup<T> {
        T get() throws InvalidValueException;
    }

    /** Devuelve null si el nombre viene vacio en los datos antiguos (el registro queda sin esa referencia). */
    private static <T> T resolve(CatalogLookup<T> lookup) {
        try {
            return lookup.get();
        } catch (InvalidValueException ex) {
            return null;
        }
    }

    private static Editorial editorialOf(Product product) {
        Editorial editorial = product == null ? null : product.getEditorial();
        return editorial == null ? null
                : resolve(() -> CatalogService.getOrCreateEditorial(editorial.getNameEditorial()));
    }

    private static void resolveCatalogs(Book book) {
        if (book == null) {
            return;
        }
        book.setEditorial(editorialOf(book));
        LiteraryGenre genre = book.getLiteraryGenre();
        book.setLiteraryGenre(genre == null ? null
                : resolve(() -> CatalogService.getOrCreateGenre(genre.getLiteraryGenre())));
        EducationalLevel level = book.getEducationalLevel();
        book.setEducationalLevel(level == null ? null
                : resolve(() -> CatalogService.getOrCreateLevel(level.getNameEducationalLevel())));
        ArrayList<Author> authors = new ArrayList<>();
        java.util.Set<Integer> seen = new java.util.HashSet<>();
        if (book.getAuthor() != null) {
            for (Author author : book.getAuthor()) {
                Author resolved = author == null ? null
                        : resolve(() -> CatalogService.getOrCreateAuthor(author.getName()));
                if (resolved != null && seen.add(resolved.getIdAuthor())) {
                    authors.add(resolved);
                }
            }
        }
        book.setAuthor(authors);
    }

    private static <T> ArrayList<T> nonNull(ArrayList<T> list) {
        return list == null ? new ArrayList<>() : list;
    }
}
