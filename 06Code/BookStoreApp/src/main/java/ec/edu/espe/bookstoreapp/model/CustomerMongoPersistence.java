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
            customer.setIdNumber(MongoStore.text(document, "idNumber"));
            customer.setEmail(MongoStore.text(document, "email"));
            customer.setPhone(MongoStore.text(document, "phone"));
            customer.setVisitHistory(new ArrayList<>(MongoStore.dates(document, "visitHistory")));
            customers.add(customer);
        }
        return customers;
    }

    /** Registra una visita sin reescribir el resto del cliente (evita pisar cambios hechos en otro equipo). */
    public static void addVisit(Customer customer, LocalDate date) {
        if (customer != null && date != null) {
            MongoStore.push(COLLECTION, ID_FIELD, customer.getIdCustomer(), "visitHistory", MongoStore.format(date));
        }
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
                .append("idNumber", customer.getIdNumber())
                .append("email", customer.getEmail())
                .append("phone", customer.getPhone())
                .append("visitHistory", visits);
        MongoStore.upsert(COLLECTION, ID_FIELD, customer.getIdCustomer(), document);
    }
}
