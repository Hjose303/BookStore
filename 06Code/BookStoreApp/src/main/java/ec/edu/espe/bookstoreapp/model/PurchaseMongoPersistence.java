package ec.edu.espe.bookstoreapp.model;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.bson.Document;

public class PurchaseMongoPersistence {

    private static final String COLLECTION = "Purchases";
    private static final String ID_FIELD = "idPurchase";

    public static boolean isEmpty() {
        return MongoStore.isEmpty(COLLECTION);
    }

    public static ArrayList<Purchase> loadPurchases(Map<Integer, Product> products, Map<Integer, Supplier> suppliers) {
        ArrayList<Document> documents = MongoStore.findAll(COLLECTION, ID_FIELD);
        Set<Integer> detailIds = new HashSet<>();
        for (Document document : documents) {
            detailIds.addAll(MongoStore.ids(document, "detailIds"));
        }
        Map<Integer, PurchaseDetail> details = PurchaseDetailMongoPersistence.loadByIds(detailIds, products);

        ArrayList<Purchase> purchases = new ArrayList<>();
        for (Document document : documents) {
            Purchase purchase = new Purchase(
                    MongoStore.date(document, "date"),
                    MongoStore.lookup(suppliers, MongoStore.reference(document, "idSupplier")));
            purchase.setIdPurchase(MongoStore.integer(document, ID_FIELD));
            ArrayList<PurchaseDetail> purchaseDetails = new ArrayList<>();
            for (Integer detailId : MongoStore.ids(document, "detailIds")) {
                PurchaseDetail detail = details.get(detailId);
                if (detail != null) {
                    purchaseDetails.add(detail);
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
        SupplierMongoPersistence.saveSupplier(purchase.getSupplier());
        ArrayList<Integer> detailIds = new ArrayList<>();
        if (purchase.getDetails() != null) {
            for (PurchaseDetail detail : purchase.getDetails()) {
                if (detail != null) {
                    PurchaseDetailMongoPersistence.savePurchaseDetail(detail);
                    detailIds.add(detail.getIdPurchaseDetail());
                }
            }
        }
        Supplier supplier = purchase.getSupplier();
        Document document = new Document(ID_FIELD, purchase.getIdPurchase())
                .append("date", MongoStore.format(purchase.getDate()))
                .append("idSupplier", supplier == null ? null : supplier.getIdSupplier())
                .append("detailIds", detailIds);
        MongoStore.upsert(COLLECTION, ID_FIELD, purchase.getIdPurchase(), document);
    }
}
