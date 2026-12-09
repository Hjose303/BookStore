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
            details.put(detail.getIdDetail(), detail);
        }
        return details;
    }

    public static void saveSaleDetail(SaleDetail detail) {
        if (detail == null) {
            return;
        }
        Product product = detail.getProduct();
        Document document = new Document(ID_FIELD, detail.getIdDetail())
                .append("quantityProduct", detail.getQuantityProduct())
                .append("idProduct", product == null ? null : product.getIdProduct());
        MongoStore.upsert(COLLECTION, ID_FIELD, detail.getIdDetail(), document);
    }
}
