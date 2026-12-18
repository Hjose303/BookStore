package ec.edu.espe.bookstoreapp.model;

import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.bson.Document;
import org.bson.conversions.Bson;

public final class RecordRepository {
    private RecordRepository() {
    }

    public static StoredRecord findById(String collection, String idField, int id) {
        Document document = MongoStore.collection(collection).find(Filters.eq(idField, id)).first();
        return document == null ? null : new StoredRecord(document);
    }

    public static String nameOf(String collection, String idField, String nameField, Integer id) {
        if (id == null) {
            return "";
        }
        StoredRecord found = findById(collection, idField, id);
        return found == null ? "" : found.text(nameField);
    }

    public static void update(String collection, String idField, int id, Map<String, Object> changes) {
        List<Bson> updates = new ArrayList<>();
        for (Map.Entry<String, Object> change : changes.entrySet()) {
            updates.add(Updates.set(change.getKey(), change.getValue()));
        }
        MongoStore.collection(collection).updateOne(Filters.eq(idField, id), Updates.combine(updates));
    }

    public static long countReferences(String collection, String field, int id) {
        return MongoStore.collection(collection).countDocuments(Filters.eq(field, id));
    }

    public static void delete(String collection, String idField, int id) {
        MongoStore.collection(collection).deleteOne(Filters.eq(idField, id));
    }

    public static String dateValue(LocalDate date) {
        return MongoStore.format(date);
    }

    public static double numberValue(float value) {
        return MongoStore.number(value);
    }
}
