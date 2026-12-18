package ec.edu.espe.bookstoreapp.model;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import org.bson.Document;

public class SaleDetailMongoPersistence {
    private static final String COLLECTION = "SaleDetails";
    private static final String ID_FIELD = "idDetail";

    public static Map<Integer, SaleDetail> loadByIds(Collection<Integer> ids, Map<Integer, Product> products) {
        Map<Integer, SaleDetail> details = new LinkedHashMap<>();
        for (Document document : MongoStore.findByIds(COLLECTION, ID_FIELD, ids)) {
            SaleDetail detail = new SaleDetail(
                    MongoStore.lookup(products, MongoStore.reference(document, "idProduct")),
                    MongoStore.integer(document, "quantityProduct"));
            detail.setIdDetail(MongoStore.integer(document, ID_FIELD));
            detail.setUnitPrice(MongoStore.decimal(document, "unitPrice"));
            details.put(detail.getIdDetail(), detail);
        }
        return details;
    }

    public static int nextId() {
        return MongoStore.nextId(COLLECTION, COLLECTION, ID_FIELD);
    }
}
