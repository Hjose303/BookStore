package ec.edu.espe.bookstoreapp.controller;

import ec.edu.espe.bookstoreapp.model.Author;
import ec.edu.espe.bookstoreapp.model.Book;
import ec.edu.espe.bookstoreapp.model.Journal;
import ec.edu.espe.bookstoreapp.model.Product;
import java.util.ArrayList;
import java.util.Comparator;

/** Busqueda en vivo de libros y revistas (titulo, autor, editorial, genero, nivel o codigo). */
public final class ProductSearch {
    public enum Kind { ALL, BOOKS, JOURNALS }

    private static final int MAX_RESULTS = 500;

    private ProductSearch() {
    }

    public static ArrayList<Product> search(String query, Kind kind, boolean onlyInStock) {
        ArrayList<Product> results = new ArrayList<>();
        for (Product product : DataStore.getProducts()) {
            if (product == null) {
                continue;
            }
            if (kind == Kind.BOOKS && !(product instanceof Book)) {
                continue;
            }
            if (kind == Kind.JOURNALS && !(product instanceof Journal)) {
                continue;
            }
            if (onlyInStock && product.getStock() <= 0) {
                continue;
            }
            if (TextSearch.matches(query, product.getTitle(), authors(product), editorial(product),
                    category(product), String.valueOf(product.getIdProduct()))) {
                results.add(product);
            }
        }
        results.sort(Comparator.comparing(p -> TextSearch.normalize(p.getTitle())));
        if (results.size() > MAX_RESULTS) {
            return new ArrayList<>(results.subList(0, MAX_RESULTS));
        }
        return results;
    }

    public static String type(Product product) {
        return product instanceof Book ? "Libro" : "Revista";
    }

    public static String authors(Product product) {
        if (!(product instanceof Book book) || book.getAuthor() == null) {
            return "";
        }
        StringBuilder names = new StringBuilder();
        for (Author author : book.getAuthor()) {
            if (author != null && author.getName() != null) {
                if (names.length() > 0) {
                    names.append(", ");
                }
                names.append(author.getName());
            }
        }
        return names.toString();
    }

    public static String editorial(Product product) {
        return product.getEditorial() == null || product.getEditorial().getNameEditorial() == null
                ? "" : product.getEditorial().getNameEditorial();
    }

    /** Genero y nivel para libros; anio de publicacion para revistas. */
    public static String category(Product product) {
        if (product instanceof Book book) {
            String genre = book.getLiteraryGenre() == null || book.getLiteraryGenre().getLiteraryGenre() == null
                    ? "" : book.getLiteraryGenre().getLiteraryGenre();
            String level = book.getEducationalLevel() == null
                    || book.getEducationalLevel().getNameEducationalLevel() == null
                    ? "" : book.getEducationalLevel().getNameEducationalLevel();
            return (genre + " " + level).trim();
        }
        if (product instanceof Journal journal && journal.getYearOfPublication() != null) {
            return String.valueOf(journal.getYearOfPublication().getYear());
        }
        return "";
    }
}
