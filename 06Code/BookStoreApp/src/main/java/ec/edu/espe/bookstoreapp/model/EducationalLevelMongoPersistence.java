package ec.edu.espe.bookstoreapp.model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import org.bson.Document;

public class EducationalLevelMongoPersistence {
    private static final String COLLECTION = "EducationalLevels";
    private static final String ID_FIELD = "idLevel";
    private static final String NAME_FIELD = "nameEducationalLevel";

    public static ArrayList<EducationalLevel> loadAll() {
        ArrayList<EducationalLevel> all = new ArrayList<>();
        for (Document document : MongoStore.findAll(COLLECTION, ID_FIELD)) {
            all.add(fromDocument(document));
        }
        return all;
    }

    public static Map<Integer, EducationalLevel> loadByIds(Collection<Integer> ids) {
        Map<Integer, EducationalLevel> found = new LinkedHashMap<>();
        for (Document document : MongoStore.findByIds(COLLECTION, ID_FIELD, ids)) {
            EducationalLevel item = fromDocument(document);
            found.put(item.getIdLevel(), item);
        }
        return found;
    }

    public static EducationalLevel findByName(String name) {
        Document document = MongoStore.findByName(COLLECTION, NAME_FIELD, name);
        return document == null ? null : fromDocument(document);
    }

    public static int nextId() {
        return MongoStore.nextId(COLLECTION, COLLECTION, ID_FIELD);
    }

    public static void saveEducationalLevel(EducationalLevel item) {
        if (item == null) {
            return;
        }
        Document document = new Document(ID_FIELD, item.getIdLevel())
                .append(NAME_FIELD, item.getNameEducationalLevel());
        MongoStore.upsert(COLLECTION, ID_FIELD, item.getIdLevel(), document);
    }

    private static EducationalLevel fromDocument(Document document) {
        EducationalLevel item = new EducationalLevel(MongoStore.text(document, NAME_FIELD));
        item.setIdLevel(MongoStore.integer(document, ID_FIELD));
        return item;
    }
}
