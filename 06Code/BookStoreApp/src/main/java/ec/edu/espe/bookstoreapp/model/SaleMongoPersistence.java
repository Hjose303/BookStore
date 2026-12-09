package ec.edu.espe.bookstoreapp.model;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.bson.Document;

public class SaleMongoPersistence {

    public static final String COLLECTION = "Sales";
    public static final String ID_FIELD = "idSale";

    public static ArrayList<Sale> loadSales(Map<Integer, Product> products, Map<Integer, Customer> customers) {
        ArrayList<Document> documents = MongoStore.findAll(COLLECTION, ID_FIELD);
        Set<Integer> paymentIds = new HashSet<>();
        Set<Integer> detailIds = new HashSet<>();
        for (Document document : documents) {
            MongoStore.collect(paymentIds, document, "idPayment");
            detailIds.addAll(MongoStore.ids(document, "detailIds"));
        }
        Map<Integer, Payment> payments = PaymentMongoPersistence.loadByIds(paymentIds);
        Map<Integer, SaleDetail> details = SaleDetailMongoPersistence.loadByIds(detailIds, products);

        ArrayList<Sale> sales = new ArrayList<>();
        for (Document document : documents) {
            Sale sale = new Sale(
                    MongoStore.date(document, "date"),
                    MongoStore.text(document, "typeSale"),
                    MongoStore.text(document, "footerNote"),
                    MongoStore.lookup(customers, MongoStore.reference(document, "idCustomer")),
                    MongoStore.lookup(payments, MongoStore.reference(document, "idPayment")));
            sale.setIdSale(MongoStore.integer(document, ID_FIELD));
            ArrayList<SaleDetail> saleDetails = new ArrayList<>();
            for (Integer detailId : MongoStore.ids(document, "detailIds")) {
                SaleDetail detail = details.get(detailId);
                if (detail != null) {
                    saleDetails.add(detail);
                }
            }
            sale.setDetails(saleDetails);
            sales.add(sale);
        }
        return sales;
    }

    public static void saveSale(Sale sale) {
        if (sale == null) {
            return;
        }
        saveReferences(sale);
        MongoStore.upsert(COLLECTION, ID_FIELD, sale.getIdSale(), toDocument(sale));
    }

    public static void replaceAll(List<Sale> sales) {
        List<Document> documents = new ArrayList<>();
        for (Sale sale : sales) {
            if (sale != null) {
                saveReferences(sale);
                documents.add(toDocument(sale));
            }
        }
        MongoStore.replaceAll(COLLECTION, documents);
    }

    private static void saveReferences(Sale sale) {
        CustomerMongoPersistence.saveCustomer(sale.getCustomer());
        PaymentMongoPersistence.savePayment(sale.getPayment());
        if (sale.getDetails() != null) {
            for (SaleDetail detail : sale.getDetails()) {
                SaleDetailMongoPersistence.saveSaleDetail(detail);
            }
        }
    }

    private static Document toDocument(Sale sale) {
        ArrayList<Integer> detailIds = new ArrayList<>();
        if (sale.getDetails() != null) {
            for (SaleDetail detail : sale.getDetails()) {
                if (detail != null) {
                    detailIds.add(detail.getIdDetail());
                }
            }
        }
        Customer customer = sale.getCustomer();
        Payment payment = sale.getPayment();
        return new Document(ID_FIELD, sale.getIdSale())
                .append("date", MongoStore.format(sale.getDate()))
                .append("typeSale", sale.getTypeSale())
                .append("footerNote", sale.getFooterNote())
                .append("idCustomer", customer == null ? null : customer.getIdCustomer())
                .append("idPayment", payment == null ? null : payment.getIdPayment())
                .append("detailIds", detailIds);
    }
}
