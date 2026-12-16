package ec.edu.espe.bookstoreapp.model;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import org.bson.Document;

public class AuthorMongoPersistence {
    private static final String COLLECTION = "Authors";
    private static final String ID_FIELD = "idAuthor";

    public static java.util.ArrayList<Author> loadAll() {
        java.util.ArrayList<Author> all = new java.util.ArrayList<>();
        for (Document document : MongoStore.findAll(COLLECTION, ID_FIELD)) {
            Author item = new Author(MongoStore.text(document, "name"));
            item.setIdAuthor(MongoStore.integer(document, ID_FIELD));
            all.add(item);
        }
        return all;
    }

    public static Map<Integer, Author> loadByIds(Collection<Integer> ids) {
        Map<Integer, Author> authors = new LinkedHashMap<>();
        for (Document document : MongoStore.findByIds(COLLECTION, ID_FIELD, ids)) {
            Author author = new Author(MongoStore.text(document, "name"));
            author.setIdAuthor(MongoStore.integer(document, ID_FIELD));
            authors.put(author.getIdAuthor(), author);
        }
        return authors;
    }

    public static void saveAuthor(Author author) {
        if (author == null) {
            return;
        }
        Document document = new Document(ID_FIELD, author.getIdAuthor())
                .append("name", author.getName());
        MongoStore.upsert(COLLECTION, ID_FIELD, author.getIdAuthor(), document);
    }
}
