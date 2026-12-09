package ec.edu.espe.bookstoreapp.model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import org.bson.Document;

public class PaymentMongoPersistence {

    private static final String COLLECTION = "Payments";
    private static final String ID_FIELD = "idPayment";

    public static Map<Integer, Payment> loadByIds(Collection<Integer> ids) {
        ArrayList<Document> documents = MongoStore.findByIds(COLLECTION, ID_FIELD, ids);
        Set<Integer> methodIds = new HashSet<>();
        for (Document document : documents) {
            MongoStore.collect(methodIds, document, "idPaymentMethod");
        }
        Map<Integer, PaymentMethod> methods = PaymentMethodMongoPersistence.loadByIds(methodIds);

        Map<Integer, Payment> payments = new LinkedHashMap<>();
        for (Document document : documents) {
            Payment payment = new Payment(
                    MongoStore.decimal(document, "amountPayment"),
                    MongoStore.lookup(methods, MongoStore.reference(document, "idPaymentMethod")));
            payment.setIdPayment(MongoStore.integer(document, ID_FIELD));
            payments.put(payment.getIdPayment(), payment);
        }
        return payments;
    }

    public static void savePayment(Payment payment) {
        if (payment == null) {
            return;
        }
        PaymentMethodMongoPersistence.savePaymentMethod(payment.getPaymentMethod());
        PaymentMethod method = payment.getPaymentMethod();
        Document document = new Document(ID_FIELD, payment.getIdPayment())
                .append("amountPayment", MongoStore.number(payment.getAmountPayment()))
                .append("idPaymentMethod", method == null ? null : method.getIdPaymentMethod());
        MongoStore.upsert(COLLECTION, ID_FIELD, payment.getIdPayment(), document);
    }
}
