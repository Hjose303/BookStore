package ec.edu.espe.bookstoreapp.model;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import org.bson.Document;

public class AuthorMongoPersistence {

    private static final String COLLECTION = "Authors";
    private static final String ID_FIELD = "idAuthor";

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
