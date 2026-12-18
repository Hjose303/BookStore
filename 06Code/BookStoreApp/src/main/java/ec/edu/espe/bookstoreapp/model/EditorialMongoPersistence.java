package ec.edu.espe.bookstoreapp.model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import org.bson.Document;

public class EditorialMongoPersistence {
    private static final String COLLECTION = "Editorials";
    private static final String ID_FIELD = "idEditorial";
    private static final String NAME_FIELD = "nameEditorial";

    public static boolean isEmpty() {
        return MongoStore.isEmpty(COLLECTION);
    }

    public static ArrayList<Editorial> loadAll() {
        ArrayList<Editorial> all = new ArrayList<>();
        for (Document document : MongoStore.findAll(COLLECTION, ID_FIELD)) {
            all.add(fromDocument(document));
        }
        return all;
    }

    public static Map<Integer, Editorial> loadByIds(Collection<Integer> ids) {
        Map<Integer, Editorial> found = new LinkedHashMap<>();
        for (Document document : MongoStore.findByIds(COLLECTION, ID_FIELD, ids)) {
            Editorial item = fromDocument(document);
            found.put(item.getIdEditorial(), item);
        }
        return found;
    }

    public static Editorial findByName(String name) {
        Document document = MongoStore.findByName(COLLECTION, NAME_FIELD, name);
        return document == null ? null : fromDocument(document);
    }

    public static int nextId() {
        return MongoStore.nextId(COLLECTION, COLLECTION, ID_FIELD);
    }

    public static void saveEditorial(Editorial item) {
        if (item == null) {
            return;
        }
        Document document = new Document(ID_FIELD, item.getIdEditorial())
                .append(NAME_FIELD, item.getNameEditorial());
        MongoStore.upsert(COLLECTION, ID_FIELD, item.getIdEditorial(), document);
    }

    private static Editorial fromDocument(Document document) {
        Editorial item = new Editorial(MongoStore.text(document, NAME_FIELD));
        item.setIdEditorial(MongoStore.integer(document, ID_FIELD));
        return item;
    }
}
