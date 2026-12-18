package ec.edu.espe.bookstoreapp.model;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.bson.Document;

public class SaleMongoPersistence {
    private static final String COLLECTION = "Sales";
    private static final String ID_FIELD = "idSale";

    public static ArrayList<Sale> loadSales(Map<Integer, Product> products, Map<Integer, Customer> customers) {
        ArrayList<Document> documents = MongoStore.findAll(COLLECTION, ID_FIELD);
        Set<Integer> legacyPaymentIds = new HashSet<>();
        Set<Integer> legacyDetailIds = new HashSet<>();
        Set<Integer> methodIds = new HashSet<>();
        for (Document document : documents) {
            Document payment = MongoStore.document(document, "payment");
            if (payment != null) {
                MongoStore.collect(methodIds, payment, "idPaymentMethod");
            } else {
                MongoStore.collect(legacyPaymentIds, document, "idPayment");
            }
            if (!document.containsKey("details")) {
                legacyDetailIds.addAll(MongoStore.ids(document, "detailIds"));
            }
        }
        Map<Integer, PaymentMethod> methods = PaymentMethodMongoPersistence.loadByIds(methodIds);
        Map<Integer, Payment> legacyPayments = PaymentMongoPersistence.loadByIds(legacyPaymentIds);
        Map<Integer, SaleDetail> legacyDetails = SaleDetailMongoPersistence.loadByIds(legacyDetailIds, products);

        ArrayList<Sale> sales = new ArrayList<>();
        for (Document document : documents) {
            Payment payment;
            Document embeddedPayment = MongoStore.document(document, "payment");
            if (embeddedPayment != null) {
                payment = new Payment(MongoStore.decimal(embeddedPayment, "amountPayment"),
                        MongoStore.lookup(methods, MongoStore.reference(embeddedPayment, "idPaymentMethod")));
                payment.setIdPayment(MongoStore.integer(embeddedPayment, "idPayment"));
            } else {
                payment = MongoStore.lookup(legacyPayments, MongoStore.reference(document, "idPayment"));
            }
            Sale sale = new Sale(
                    MongoStore.date(document, "date"),
                    MongoStore.text(document, "typeSale"),
                    MongoStore.text(document, "footerNote"),
                    MongoStore.lookup(customers, MongoStore.reference(document, "idCustomer")),
                    payment);
            sale.setIdSale(MongoStore.integer(document, ID_FIELD));

            ArrayList<SaleDetail> saleDetails = new ArrayList<>();
            if (document.containsKey("details")) {
                for (Document item : MongoStore.documents(document, "details")) {
                    SaleDetail detail = new SaleDetail(
                            MongoStore.lookup(products, MongoStore.reference(item, "idProduct")),
                            MongoStore.integer(item, "quantityProduct"));
                    detail.setIdDetail(MongoStore.integer(item, "idDetail"));
                    detail.setUnitPrice(MongoStore.decimal(item, "unitPrice"));
                    saleDetails.add(detail);
                }
            } else {
                for (Integer detailId : MongoStore.ids(document, "detailIds")) {
                    SaleDetail detail = legacyDetails.get(detailId);
                    if (detail != null) {
                        saleDetails.add(detail);
                    }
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
        MongoStore.upsert(COLLECTION, ID_FIELD, sale.getIdSale(), toDocument(sale));
    }

    public static void replaceAll(List<Sale> sales) {
        List<Document> documents = new ArrayList<>();
        for (Sale sale : sales) {
            if (sale != null) {
                documents.add(toDocument(sale));
            }
        }
        MongoStore.replaceAll(COLLECTION, documents);
    }

    private static Document toDocument(Sale sale) {
        ArrayList<Document> details = new ArrayList<>();
        if (sale.getDetails() != null) {
            for (SaleDetail detail : sale.getDetails()) {
                if (detail != null) {
                    Product product = detail.getProduct();
                    details.add(new Document("idDetail", detail.getIdDetail())
                            .append("idProduct", product == null ? null : product.getIdProduct())
                            .append("quantityProduct", detail.getQuantityProduct())
                            .append("unitPrice", MongoStore.number(detail.getUnitPrice())));
                }
            }
        }
        Customer customer = sale.getCustomer();
        Payment payment = sale.getPayment();
        Document paymentDocument = null;
        if (payment != null) {
            PaymentMethod method = payment.getPaymentMethod();
            paymentDocument = new Document("idPayment", payment.getIdPayment())
                    .append("amountPayment", MongoStore.number(payment.getAmountPayment()))
                    .append("idPaymentMethod", method == null ? null : method.getIdPaymentMethod());
        }
        return new Document(ID_FIELD, sale.getIdSale())
                .append("date", MongoStore.format(sale.getDate()))
                .append("typeSale", sale.getTypeSale())
                .append("footerNote", sale.getFooterNote())
                .append("idCustomer", customer == null ? null : customer.getIdCustomer())
                .append("payment", paymentDocument)
                .append("details", details);
    }

    public static int nextId() {
        return MongoStore.nextId(COLLECTION, COLLECTION, ID_FIELD);
    }

    public static List<String> loadRawJson() {
        List<String> items = new ArrayList<>();
        for (Document document : MongoStore.findAll(COLLECTION, ID_FIELD)) {
            document.remove("_id");
            items.add(document.toJson());
        }
        return items;
    }
}
