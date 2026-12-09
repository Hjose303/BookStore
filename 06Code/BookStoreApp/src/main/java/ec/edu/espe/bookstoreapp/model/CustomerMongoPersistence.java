package ec.edu.espe.bookstoreapp.model;

import java.time.LocalDate;
import java.util.ArrayList;
import org.bson.Document;

public class CustomerMongoPersistence {

    private static final String COLLECTION = "Customers";
    private static final String ID_FIELD = "idCustomer";

    public static boolean isEmpty() {
        return MongoStore.isEmpty(COLLECTION);
    }

    public static ArrayList<Customer> loadCustomers() {
        ArrayList<Customer> customers = new ArrayList<>();
        for (Document document : MongoStore.findAll(COLLECTION, ID_FIELD)) {
            Customer customer = new Customer(MongoStore.text(document, "name"));
            customer.setIdCustomer(MongoStore.integer(document, ID_FIELD));
            ArrayList<LocalDate> visits = new ArrayList<>();
            for (String visit : MongoStore.texts(document, "visitHistory")) {
                visits.add(LocalDate.parse(visit));
            }
            customer.setVisitHistory(visits);
            customers.add(customer);
        }
        return customers;
    }

    public static void saveCustomer(Customer customer) {
        if (customer == null) {
            return;
        }
        ArrayList<String> visits = new ArrayList<>();
        if (customer.getVisitHistory() != null) {
            for (LocalDate visit : customer.getVisitHistory()) {
                visits.add(MongoStore.format(visit));
            }
        }
        Document document = new Document(ID_FIELD, customer.getIdCustomer())
                .append("name", customer.getName())
                .append("visitHistory", visits);
        MongoStore.upsert(COLLECTION, ID_FIELD, customer.getIdCustomer(), document);
    }
}
