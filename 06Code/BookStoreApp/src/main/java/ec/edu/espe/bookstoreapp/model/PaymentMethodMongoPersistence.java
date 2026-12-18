package ec.edu.espe.bookstoreapp.model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import org.bson.Document;

public class PaymentMethodMongoPersistence {
    private static final String COLLECTION = "PaymentMethods";
    private static final String ID_FIELD = "idPaymentMethod";
    private static final String NAME_FIELD = "namePaymentMethod";

    public static ArrayList<PaymentMethod> loadAll() {
        ArrayList<PaymentMethod> all = new ArrayList<>();
        for (Document document : MongoStore.findAll(COLLECTION, ID_FIELD)) {
            all.add(fromDocument(document));
        }
        return all;
    }

    public static Map<Integer, PaymentMethod> loadByIds(Collection<Integer> ids) {
        Map<Integer, PaymentMethod> found = new LinkedHashMap<>();
        for (Document document : MongoStore.findByIds(COLLECTION, ID_FIELD, ids)) {
            PaymentMethod item = fromDocument(document);
            found.put(item.getIdPaymentMethod(), item);
        }
        return found;
    }

    public static PaymentMethod findByName(String name) {
        Document document = MongoStore.findByName(COLLECTION, NAME_FIELD, name);
        return document == null ? null : fromDocument(document);
    }

    public static int nextId() {
        return MongoStore.nextId(COLLECTION, COLLECTION, ID_FIELD);
    }

    public static void savePaymentMethod(PaymentMethod item) {
        if (item == null) {
            return;
        }
        Document document = new Document(ID_FIELD, item.getIdPaymentMethod())
                .append(NAME_FIELD, item.getNamePaymentMethod());
        MongoStore.upsert(COLLECTION, ID_FIELD, item.getIdPaymentMethod(), document);
    }

    private static PaymentMethod fromDocument(Document document) {
        PaymentMethod item = new PaymentMethod(MongoStore.text(document, NAME_FIELD));
        item.setIdPaymentMethod(MongoStore.integer(document, ID_FIELD));
        return item;
    }
}
