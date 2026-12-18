package ec.edu.espe.bookstoreapp.model;

import java.time.LocalDate;
import java.util.List;
import org.bson.Document;

public final class StoredRecord {
    private final Document document;

    StoredRecord(Document document) {
        this.document = document;
    }

    public String text(String key) {
        String value = MongoStore.text(document, key);
        return value == null ? "" : value;
    }

    public int integer(String key) {
        return MongoStore.integer(document, key);
    }

    public float decimal(String key) {
        return MongoStore.decimal(document, key);
    }

    public LocalDate date(String key) {
        return MongoStore.date(document, key);
    }

    public Integer reference(String key) {
        return MongoStore.reference(document, key);
    }

    public List<Integer> ids(String key) {
        return MongoStore.ids(document, key);
    }
}
