package ec.edu.espe.bookstoreapp.model;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import org.bson.Document;

public class EducationalLevelMongoPersistence {

    private static final String COLLECTION = "EducationalLevels";
    private static final String ID_FIELD = "idLevel";

    public static Map<Integer, EducationalLevel> loadByIds(Collection<Integer> ids) {
        Map<Integer, EducationalLevel> levels = new LinkedHashMap<>();
        for (Document document : MongoStore.findByIds(COLLECTION, ID_FIELD, ids)) {
            EducationalLevel level = new EducationalLevel(MongoStore.text(document, "nameEducationalLevel"));
            level.setIdLevel(MongoStore.integer(document, ID_FIELD));
            levels.put(level.getIdLevel(), level);
        }
        return levels;
    }

    public static void saveEducationalLevel(EducationalLevel level) {
        if (level == null) {
            return;
        }
        Document document = new Document(ID_FIELD, level.getIdLevel())
                .append("nameEducationalLevel", level.getNameEducationalLevel());
        MongoStore.upsert(COLLECTION, ID_FIELD, level.getIdLevel(), document);
    }
}
