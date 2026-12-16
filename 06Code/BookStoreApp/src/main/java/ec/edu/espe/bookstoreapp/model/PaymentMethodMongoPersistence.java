package ec.edu.espe.bookstoreapp.model;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import org.bson.Document;

public class PaymentMethodMongoPersistence {
    private static final String COLLECTION = "PaymentMethods";
    private static final String ID_FIELD = "idPaymentMethod";

    public static java.util.ArrayList<PaymentMethod> loadAll() {
        java.util.ArrayList<PaymentMethod> all = new java.util.ArrayList<>();
        for (Document document : MongoStore.findAll(COLLECTION, ID_FIELD)) {
            PaymentMethod item = new PaymentMethod(MongoStore.text(document, "namePaymentMethod"));
            item.setIdPaymentMethod(MongoStore.integer(document, ID_FIELD));
            all.add(item);
        }
        return all;
    }

    public static Map<Integer, PaymentMethod> loadByIds(Collection<Integer> ids) {
        Map<Integer, PaymentMethod> methods = new LinkedHashMap<>();
        for (Document document : MongoStore.findByIds(COLLECTION, ID_FIELD, ids)) {
            PaymentMethod method = new PaymentMethod(MongoStore.text(document, "namePaymentMethod"));
            method.setIdPaymentMethod(MongoStore.integer(document, ID_FIELD));
            methods.put(method.getIdPaymentMethod(), method);
        }
        return methods;
    }

    public static void savePaymentMethod(PaymentMethod method) {
        if (method == null) {
            return;
        }
        Document document = new Document(ID_FIELD, method.getIdPaymentMethod())
                .append("namePaymentMethod", method.getNamePaymentMethod());
        MongoStore.upsert(COLLECTION, ID_FIELD, method.getIdPaymentMethod(), document);
    }
}
