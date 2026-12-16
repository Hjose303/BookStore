package ec.edu.espe.bookstoreapp.controller;

import ec.edu.espe.bookstoreapp.exception.InvalidValueException;
import ec.edu.espe.bookstoreapp.model.Author;
import ec.edu.espe.bookstoreapp.model.Book;
import java.util.ArrayList;
import java.util.Objects;

public class BookController {
     public Book addBook(String title, String authorsText, String editorial, String priceText,
            String stockText, String state, String genre, String level) throws InvalidValueException {
        if (title.trim().isEmpty() || editorial.trim().isEmpty() || genre.trim().isEmpty()) {
            throw new InvalidValueException("Completa título, editorial y género.");
        }

        ArrayList<String> authors = new ArrayList<>();
        java.util.Set<String> seenAuthors = new java.util.HashSet<>();
        for (String name : authorsText.split(",")) {
            String clean = CatalogService.clean(name);
            if (!clean.isEmpty() && seenAuthors.add(TextSearch.normalize(clean))) {
                authors.add(clean);
            }
        }
        if (authors.isEmpty()) {
            throw new InvalidValueException("Agrega al menos un autor. Separa varios con comas.");
        }

        float price = Float.parseFloat(priceText.trim().replace(',', '.'));
        Operations.requireNonNegative(price, "precio");
        int stock = Integer.parseInt(stockText.trim());
        Operations.requireInRange(stock, 0, 1000000, "stock inicial");

        ArrayList<Book> inventory = DataStore.getBooks();
        for (Book existing : inventory) {
            if (existing != null && sameText(existing.getTitle(), title)
                    && existing.getEditorial() != null && sameText(existing.getEditorial().getNameEditorial(), editorial)
                    && sameText(existing.getState(), state)) {
                throw new InvalidValueException("Ese libro ya existe (ID " + existing.getIdProduct()
                        + "). Para sumar unidades, registra una compra.");
            }
        }
        Book book = Operations.addBook(inventory, title.trim(), authors, editorial.trim(),
                price, stock, state, genre.trim(), level);
        try {
            // Operations.addBook crea editorial/autores/genero nuevos en memoria; aqui se sustituyen por los
            // registros que ya existen en MongoDB (o se crean una sola vez) para no duplicar colecciones.
            book.setEditorial(CatalogService.getOrCreateEditorial(editorial));
            book.setLiteraryGenre(CatalogService.getOrCreateGenre(genre));
            book.setEducationalLevel(level == null || level.isBlank() ? null : CatalogService.getOrCreateLevel(level));
            ArrayList<Author> resolved = new ArrayList<>();
            for (String name : authors) {
                resolved.add(CatalogService.getOrCreateAuthor(name));
            }
            book.setAuthor(resolved);
            book.setIdProduct(CatalogService.nextProductId());
            DataStore.saveBook(book);
        } catch (RuntimeException | InvalidValueException ex) {
            inventory.remove(book);
            throw ex;
        }
        return book;
    }

    static boolean sameText(String a, String b) {
        return a != null && b != null && TextSearch.normalize(CatalogService.clean(a))
                .equals(TextSearch.normalize(CatalogService.clean(b)));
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
