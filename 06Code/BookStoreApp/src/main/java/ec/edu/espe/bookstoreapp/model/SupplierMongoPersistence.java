package ec.edu.espe.bookstoreapp.model;

import java.util.ArrayList;
import org.bson.Document;

public class SupplierMongoPersistence {
    private static final String COLLECTION = "Suppliers";
    private static final String ID_FIELD = "idSupplier";

    public static ArrayList<Supplier> loadSuppliers() {
        ArrayList<Supplier> suppliers = new ArrayList<>();
        for (Document document : MongoStore.findAll(COLLECTION, ID_FIELD)) {
            Supplier supplier = new Supplier(MongoStore.text(document, "nameSupplier"));
            supplier.setIdSupplier(MongoStore.integer(document, ID_FIELD));
            supplier.setRuc(MongoStore.text(document, "taxId"));
            supplier.setPhone(MongoStore.text(document, "phone"));
            supplier.setEmail(MongoStore.text(document, "email"));
            supplier.setAddress(MongoStore.text(document, "address"));
            suppliers.add(supplier);
        }
        return suppliers;
    }

    public static void saveSupplier(Supplier supplier) {
        if (supplier == null) {
            return;
        }
        Document document = new Document(ID_FIELD, supplier.getIdSupplier())
                .append("nameSupplier", supplier.getNameSupplier())
                .append("taxId", supplier.getRuc())
                .append("phone", supplier.getPhone())
                .append("email", supplier.getEmail())
                .append("address", supplier.getAddress());
        MongoStore.upsert(COLLECTION, ID_FIELD, supplier.getIdSupplier(), document);
    }

    public static int nextId() {
        return MongoStore.nextId(COLLECTION, COLLECTION, ID_FIELD);
    }
}
