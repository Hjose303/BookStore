package ec.edu.espe.bookstoreapp.controller;

import ec.edu.espe.bookstoreapp.model.Author;
import ec.edu.espe.bookstoreapp.model.Book;
import ec.edu.espe.bookstoreapp.model.Journal;
import ec.edu.espe.bookstoreapp.model.Product;
import java.util.ArrayList;

/**
 *
 * @author Nestor Olivo, 404 Founders, @ESPE
 */
public class InventoryController {
    private ArrayList<Product> products;

    public InventoryController() {
        this.products = new ArrayList<>();
    }

    public InventoryController(ArrayList<Product> products) {
        this.products = products != null ? products : new ArrayList<>();
    }

    public void registerProduct(Product product) {
        if (product != null && !products.contains(product)) {
            products.add(product);
        }
    }

    public ArrayList<Product> getAllProducts() {
        return products;
    }

    public ArrayList<Product> searchProductByTitle(String title) {
        ArrayList<Product> results = new ArrayList<>();
        if (title == null || title.isBlank()) {
            return results;
        }
        String query = title.trim().toLowerCase();
        for (Product product : products) {
            if (product != null && product.getTitle() != null
                    && product.getTitle().toLowerCase().contains(query)) {
                results.add(product);
            }
        }
        return results;
    }

    public ArrayList<Book> searchBookByAuthor(String author) {
        ArrayList<Book> results = new ArrayList<>();
        if (author == null || author.isBlank()) {
            return results;
        }
        String query = author.trim().toLowerCase();
        for (Product product : products) {
            if (product instanceof Book book && book.getAuthor() != null) {
                for (Author a : book.getAuthor()) {
                    if (a != null && a.getName() != null
                            && a.getName().toLowerCase().contains(query)) {
                        results.add(book);
                        break;
                    }
                }
            }
        }
        return results;
    }

    public ArrayList<Journal> searchJournalByName(String name) {
        ArrayList<Journal> results = new ArrayList<>();
        if (name == null || name.isBlank()) {
            return results;
        }
        String query = name.trim().toLowerCase();
        for (Product product : products) {
            if (product instanceof Journal journal && journal.getTitle() != null
                    && journal.getTitle().toLowerCase().contains(query)) {
                results.add(journal);
            }
        }
        return results;
    }

    public ArrayList<Product> getProducts() {
        return products;
    }

    public void setProducts(ArrayList<Product> products) {
        this.products = products != null ? products : new ArrayList<>();
    }
}