package ec.edu.espe.bookstoreapp.controller;

import ec.edu.espe.bookstoreapp.exception.InvalidValueException;
import ec.edu.espe.bookstoreapp.model.Book;
import ec.edu.espe.bookstoreapp.model.BookMongoPersistence;
import java.util.ArrayList;
import java.util.Objects;

/**
 *
 * @author Julian Olalla, 404 Founders, @ESPE
 */
public class BookController {
    
     public Book addBook(String title, String authorsText, String editorial, String priceText,
            String stockText, String state, String genre, String level) throws InvalidValueException {
        if (title.trim().isEmpty() || editorial.trim().isEmpty() || genre.trim().isEmpty()) {
            throw new InvalidValueException("Titulo, editorial y genero literario son obligatorios.");
        }

        ArrayList<String> authors = new ArrayList<>();
        for (String name : authorsText.split(",")) {
            if (!name.isBlank()) {
                authors.add(name.trim());
            }
        }
        if (authors.isEmpty()) {
            throw new InvalidValueException("Ingrese al menos un autor (separe varios con comas).");
        }

        float price = Float.parseFloat(priceText.trim());
        Operations.requireNonNegative(price, "precio");
        int stock = Integer.parseInt(stockText.trim());
        Operations.requireInRange(stock, 0, 1000000, "stock inicial");

        Book book = Operations.addBook(DataStore.getBooks(), title.trim(), authors, editorial.trim(),
                price, stock, state, genre.trim(), level);
        BookMongoPersistence.saveBook(book);
        return book;
    }
     
    public ArrayList<Book> search(String title, String author, boolean onlyWithStock) {
        ArrayList<Book> all = DataStore.getBooks();
        ArrayList<Book> result = new ArrayList<>(all);
        result.removeIf(Objects::isNull);

        String titleQuery = title.trim();
        String authorQuery = author.trim();

        if (!titleQuery.isEmpty()) {
            result.retainAll(Operations.searchBookByTitle(titleQuery, all));
        }
        if (!authorQuery.isEmpty()) {
            result.retainAll(Operations.searchBookByAuthor(authorQuery, all));
        }
        if (onlyWithStock) {
            result.removeIf(book -> book.getStock() <= 0);
        }
        return result;
    }
    
    public int countBooks() {
        return DataStore.getBooks().size();
    }
}
