package ec.edu.espe.bookstoreapp.model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import org.bson.Document;

public class AuthorMongoPersistence {
    private static final String COLLECTION = "Authors";
    private static final String ID_FIELD = "idAuthor";
    private static final String NAME_FIELD = "name";

    public static ArrayList<Author> loadAll() {
        ArrayList<Author> all = new ArrayList<>();
        for (Document document : MongoStore.findAll(COLLECTION, ID_FIELD)) {
            all.add(fromDocument(document));
        }
        return all;
    }

    public static Map<Integer, Author> loadByIds(Collection<Integer> ids) {
        Map<Integer, Author> found = new LinkedHashMap<>();
        for (Document document : MongoStore.findByIds(COLLECTION, ID_FIELD, ids)) {
            Author item = fromDocument(document);
            found.put(item.getIdAuthor(), item);
        }
        return found;
    }

    public static Author findByName(String name) {
        Document document = MongoStore.findByName(COLLECTION, NAME_FIELD, name);
        return document == null ? null : fromDocument(document);
    }

    public static int nextId() {
        return MongoStore.nextId(COLLECTION, COLLECTION, ID_FIELD);
    }

    public static void saveAuthor(Author item) {
        if (item == null) {
            return;
        }
        Document document = new Document(ID_FIELD, item.getIdAuthor())
                .append(NAME_FIELD, item.getName());
        MongoStore.upsert(COLLECTION, ID_FIELD, item.getIdAuthor(), document);
    }

    private static Author fromDocument(Document document) {
        Author item = new Author(MongoStore.text(document, NAME_FIELD));
        item.setIdAuthor(MongoStore.integer(document, ID_FIELD));
        return item;
    }
}
