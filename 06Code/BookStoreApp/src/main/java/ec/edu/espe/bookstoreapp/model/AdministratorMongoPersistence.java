package ec.edu.espe.bookstoreapp.model;

import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import java.util.ArrayList;
import java.util.List;
import org.bson.Document;
import org.bson.conversions.Bson;

public class AdministratorMongoPersistence {
    private static final String COLLECTION = "Accounts";
    private static final String ID_FIELD = "idAdmin";
    private static final String USER_FIELD = "userName";

    private static final String LEGACY_USER_FIELD = "username";

    public static boolean saveAdministrator(Administrator administrator) {
        if (findByUserName(administrator.getUsername()) != null) {
            return false;
        }
        administrator.setIdAdmin(MongoStore.nextId(COLLECTION, COLLECTION, ID_FIELD));
        try {
            MongoStore.collection(COLLECTION).insertOne(new Document(ID_FIELD, administrator.getIdAdmin())
                    .append(USER_FIELD, administrator.getUsername())
                    .append("password", administrator.getPassword()));
        } catch (RuntimeException ex) {
            if (MongoStore.isDuplicateKey(ex)) {
                return false;
            }
            throw ex;
        }
        return true;
    }

    public static Administrator findByUserName(String userName) {
        Document document = MongoStore.findByName(COLLECTION, USER_FIELD, userName);
        String userField = USER_FIELD;
        if (document == null) {
            document = MongoStore.findByName(COLLECTION, LEGACY_USER_FIELD, userName);
            userField = LEGACY_USER_FIELD;
        }
        if (document == null) {
            return null;
        }
        Administrator administrator = new Administrator(
                MongoStore.text(document, userField), MongoStore.text(document, "password"));
        administrator.setIdAdmin(MongoStore.integer(document, ID_FIELD));
        return administrator;
    }

    public static void updatePassword(Administrator administrator, String previousStored, String newStoredPassword) {
        MongoStore.collection(COLLECTION).updateOne(
                Filters.and(Filters.eq("password", previousStored),
                        Filters.or(Filters.eq(USER_FIELD, administrator.getUsername()),
                                Filters.eq(LEGACY_USER_FIELD, administrator.getUsername()))),
                Updates.combine(Updates.set("password", newStoredPassword),
                        Updates.set(USER_FIELD, administrator.getUsername())));
    }

    public static List<Administrator> loadAll() {
        List<Administrator> all = new ArrayList<>();
        for (Document document : MongoStore.findAll(COLLECTION, ID_FIELD)) {
            String userName = MongoStore.text(document, USER_FIELD);
            if (userName == null) {
                userName = MongoStore.text(document, LEGACY_USER_FIELD);
            }
            Administrator administrator = new Administrator(userName, MongoStore.text(document, "password"));
            administrator.setIdAdmin(MongoStore.integer(document, ID_FIELD));
            all.add(administrator);
        }
        return all;
    }

    public static boolean isEmpty() {
        return MongoStore.isEmpty(COLLECTION);
    }

    public static boolean changePassword(String userName, String newStoredPassword) {
        return MongoStore.collection(COLLECTION).updateOne(userFilter(userName),
                Updates.combine(Updates.set("password", newStoredPassword),
                        Updates.set(USER_FIELD, userName))).getMatchedCount() > 0;
    }

    public static boolean delete(String userName) {
        return MongoStore.collection(COLLECTION).deleteOne(userFilter(userName)).getDeletedCount() > 0;
    }

    private static Bson userFilter(String userName) {
        return Filters.or(Filters.eq(USER_FIELD, userName), Filters.eq(LEGACY_USER_FIELD, userName));
    }
}
