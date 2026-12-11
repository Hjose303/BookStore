package ec.edu.espe.bookstoreapp.model;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import org.bson.Document;

/** Solo lectura de ventas/compras guardadas con el formato anterior (colecciones separadas). */
public class PurchaseDetailMongoPersistence {
    private static final String COLLECTION = "PurchaseDetails";
    private static final String ID_FIELD = "idPurchaseDetail";

    public static Map<Integer, PurchaseDetail> loadByIds(Collection<Integer> ids, Map<Integer, Product> products) {
        Map<Integer, PurchaseDetail> details = new LinkedHashMap<>();
        for (Document document : MongoStore.findByIds(COLLECTION, ID_FIELD, ids)) {
            PurchaseDetail detail = new PurchaseDetail(
                    MongoStore.integer(document, "stockPurchase"),
                    MongoStore.decimal(document, "purchasePrice"),
                    MongoStore.lookup(products, MongoStore.reference(document, "idProduct")));
            detail.setIdPurchaseDetail(MongoStore.integer(document, ID_FIELD));
            details.put(detail.getIdPurchaseDetail(), detail);
        }
        return details;
    }
}
