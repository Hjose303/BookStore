package ec.edu.espe.bookstoreapp.model;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.bson.Document;

/**
 * Coleccion Purchases. Purchase se compone de PurchaseDetail (rombo relleno en el diagrama): los detalles se
 * guardan embebidos en la compra, en una sola escritura. Supplier es una asociacion: solo se guarda su id.
 *
 * Documento: { idPurchase, date, idSupplier,
 *              details: [ { idPurchaseDetail, idProduct, stockPurchase, purchasePrice } ] }
 *
 * Las compras con el formato anterior (detailIds en PurchaseDetails) se siguen leyendo.
 */
public class PurchaseMongoPersistence {
    private static final String COLLECTION = "Purchases";
    private static final String ID_FIELD = "idPurchase";

    public static boolean isEmpty() {
        return MongoStore.isEmpty(COLLECTION);
    }

    public static ArrayList<Purchase> loadPurchases(Map<Integer, Product> products, Map<Integer, Supplier> suppliers) {
        ArrayList<Document> documents = MongoStore.findAll(COLLECTION, ID_FIELD);
        Set<Integer> legacyDetailIds = new HashSet<>();
        for (Document document : documents) {
            if (!document.containsKey("details")) {
                legacyDetailIds.addAll(MongoStore.ids(document, "detailIds"));
            }
        }
        Map<Integer, PurchaseDetail> legacyDetails = PurchaseDetailMongoPersistence.loadByIds(legacyDetailIds, products);

        ArrayList<Purchase> purchases = new ArrayList<>();
        for (Document document : documents) {
            Purchase purchase = new Purchase(
                    MongoStore.date(document, "date"),
                    MongoStore.lookup(suppliers, MongoStore.reference(document, "idSupplier")));
            purchase.setIdPurchase(MongoStore.integer(document, ID_FIELD));
            ArrayList<PurchaseDetail> purchaseDetails = new ArrayList<>();
            if (document.containsKey("details")) {
                for (Document item : MongoStore.documents(document, "details")) {
                    PurchaseDetail detail = new PurchaseDetail(
                            MongoStore.integer(item, "stockPurchase"),
                            MongoStore.decimal(item, "purchasePrice"),
                            MongoStore.lookup(products, MongoStore.reference(item, "idProduct")));
                    detail.setIdPurchaseDetail(MongoStore.integer(item, "idPurchaseDetail"));
                    purchaseDetails.add(detail);
                }
            } else {
                for (Integer detailId : MongoStore.ids(document, "detailIds")) {
                    PurchaseDetail detail = legacyDetails.get(detailId);
                    if (detail != null) {
                        purchaseDetails.add(detail);
                    }
                }
            }
            purchase.setDetails(purchaseDetails);
            purchases.add(purchase);
        }
        return purchases;
    }

    public static void savePurchase(Purchase purchase) {
        if (purchase == null) {
            return;
        }
        ArrayList<Document> details = new ArrayList<>();
        if (purchase.getDetails() != null) {
            for (PurchaseDetail detail : purchase.getDetails()) {
                if (detail != null) {
                    Product product = detail.getProduct();
                    details.add(new Document("idPurchaseDetail", detail.getIdPurchaseDetail())
                            .append("idProduct", product == null ? null : product.getIdProduct())
                            .append("stockPurchase", detail.getStockPurchase())
                            .append("purchasePrice", MongoStore.number(detail.getPurchasePrice())));
                }
            }
        }
        Supplier supplier = purchase.getSupplier();
        Document document = new Document(ID_FIELD, purchase.getIdPurchase())
                .append("date", MongoStore.format(purchase.getDate()))
                .append("idSupplier", supplier == null ? null : supplier.getIdSupplier())
                .append("details", details);
        MongoStore.upsert(COLLECTION, ID_FIELD, purchase.getIdPurchase(), document);
    }
}
