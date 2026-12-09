package ec.edu.espe.bookstoreapp.model;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.bson.Document;

public class BookMongoPersistence {

    public static final String COLLECTION = "Books";
    public static final String ID_FIELD = "idProduct";

    public static ArrayList<Book> loadBooks() {
        ArrayList<Document> documents = MongoStore.findAll(COLLECTION, ID_FIELD);
        Set<Integer> editorialIds = new HashSet<>();
        Set<Integer> authorIds = new HashSet<>();
        Set<Integer> genreIds = new HashSet<>();
        Set<Integer> levelIds = new HashSet<>();
        for (Document document : documents) {
            MongoStore.collect(editorialIds, document, "idEditorial");
            authorIds.addAll(MongoStore.ids(document, "authorIds"));
            MongoStore.collect(genreIds, document, "idLiteraryGenre");
            MongoStore.collect(levelIds, document, "idLevel");
        }
        Map<Integer, Editorial> editorials = EditorialMongoPersistence.loadByIds(editorialIds);
        Map<Integer, Author> authors = AuthorMongoPersistence.loadByIds(authorIds);
        Map<Integer, LiteraryGenre> genres = LiteraryGenreMongoPersistence.loadByIds(genreIds);
        Map<Integer, EducationalLevel> levels = EducationalLevelMongoPersistence.loadByIds(levelIds);

        ArrayList<Book> books = new ArrayList<>();
        for (Document document : documents) {
            ArrayList<Author> bookAuthors = new ArrayList<>();
            for (Integer authorId : MongoStore.ids(document, "authorIds")) {
                Author author = authors.get(authorId);
                if (author != null) {
                    bookAuthors.add(author);
                }
            }
            Book book = new Book(
                    MongoStore.text(document, "title"),
                    MongoStore.decimal(document, "price"),
                    MongoStore.integer(document, "stock"),
                    MongoStore.text(document, "state"),
                    MongoStore.lookup(editorials, MongoStore.reference(document, "idEditorial")),
                    bookAuthors,
                    MongoStore.lookup(genres, MongoStore.reference(document, "idLiteraryGenre")),
                    MongoStore.lookup(levels, MongoStore.reference(document, "idLevel")));
            book.setIdProduct(MongoStore.integer(document, ID_FIELD));
            books.add(book);
        }
        return books;
    }

    public static void saveBook(Book book) {
        if (book == null) {
            return;
        }
        saveReferences(book);
        MongoStore.upsert(COLLECTION, ID_FIELD, book.getIdProduct(), toDocument(book));
    }

    public static void replaceAll(List<Book> books) {
        List<Document> documents = new ArrayList<>();
        for (Book book : books) {
            if (book != null) {
                saveReferences(book);
                documents.add(toDocument(book));
            }
        }
        MongoStore.replaceAll(COLLECTION, documents);
    }

    private static void saveReferences(Book book) {
        EditorialMongoPersistence.saveEditorial(book.getEditorial());
        LiteraryGenreMongoPersistence.saveLiteraryGenre(book.getLiteraryGenre());
        EducationalLevelMongoPersistence.saveEducationalLevel(book.getEducationalLevel());
        if (book.getAuthor() != null) {
            for (Author author : book.getAuthor()) {
                AuthorMongoPersistence.saveAuthor(author);
            }
        }
    }

    private static Document toDocument(Book book) {
        ArrayList<Integer> authorIds = new ArrayList<>();
        if (book.getAuthor() != null) {
            for (Author author : book.getAuthor()) {
                if (author != null) {
                    authorIds.add(author.getIdAuthor());
                }
            }
        }
        Editorial editorial = book.getEditorial();
        LiteraryGenre genre = book.getLiteraryGenre();
        EducationalLevel level = book.getEducationalLevel();
        return new Document(ID_FIELD, book.getIdProduct())
                .append("title", book.getTitle())
                .append("price", MongoStore.number(book.getPrice()))
                .append("stock", book.getStock())
                .append("state", book.getState())
                .append("idEditorial", editorial == null ? null : editorial.getIdEditorial())
                .append("authorIds", authorIds)
                .append("idLiteraryGenre", genre == null ? null : genre.getIdLiteraryGenre())
                .append("idLevel", level == null ? null : level.getIdLevel());
    }
}
