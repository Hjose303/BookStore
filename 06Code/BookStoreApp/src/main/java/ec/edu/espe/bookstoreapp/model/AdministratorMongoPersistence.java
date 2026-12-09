package ec.edu.espe.bookstoreapp.model;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Sorts;
import org.bson.Document;

public class AdministratorMongoPersistence {

    private static final String COLLECTION = "Accounts";
    private static final String ID_FIELD = "idAdmin";

    public static boolean saveAdministrator(Administrator administrator) {
        MongoCollection<Document> accounts = MongoStore.collection(COLLECTION);
        if (accounts.find(new Document("userName", administrator.getUsername())).first() != null) {
            return false;
        }
        Document last = accounts.find().sort(Sorts.descending(ID_FIELD)).first();
        administrator.setIdAdmin(last == null ? 1 : MongoStore.integer(last, ID_FIELD) + 1);
        accounts.insertOne(new Document(ID_FIELD, administrator.getIdAdmin())
                .append("userName", administrator.getUsername())
                .append("password", administrator.getPassword()));
        return true;
    }

    public static Administrator findAdministrator(String userName, String encryptedPassword) {
        Document document = MongoStore.collection(COLLECTION).find(
                new Document("userName", userName).append("password", encryptedPassword)).first();
        if (document == null) {
            return null;
        }
        Administrator administrator = new Administrator(
                MongoStore.text(document, "userName"), MongoStore.text(document, "password"));
        administrator.setIdAdmin(MongoStore.integer(document, ID_FIELD));
        return administrator;
    }
}
