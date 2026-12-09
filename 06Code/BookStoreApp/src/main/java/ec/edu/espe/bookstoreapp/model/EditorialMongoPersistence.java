package ec.edu.espe.bookstoreapp.model;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import org.bson.Document;

public class EditorialMongoPersistence {

    private static final String COLLECTION = "Editorials";
    private static final String ID_FIELD = "idEditorial";

    public static boolean isEmpty() {
        return MongoStore.isEmpty(COLLECTION);
    }

    public static Map<Integer, Editorial> loadByIds(Collection<Integer> ids) {
        Map<Integer, Editorial> editorials = new LinkedHashMap<>();
        for (Document document : MongoStore.findByIds(COLLECTION, ID_FIELD, ids)) {
            Editorial editorial = new Editorial(MongoStore.text(document, "nameEditorial"));
            editorial.setIdEditorial(MongoStore.integer(document, ID_FIELD));
            editorials.put(editorial.getIdEditorial(), editorial);
        }
        return editorials;
    }

    public static void saveEditorial(Editorial editorial) {
        if (editorial == null) {
            return;
        }
        Document document = new Document(ID_FIELD, editorial.getIdEditorial())
                .append("nameEditorial", editorial.getNameEditorial());
        MongoStore.upsert(COLLECTION, ID_FIELD, editorial.getIdEditorial(), document);
    }
}
