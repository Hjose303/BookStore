package ec.edu.espe.bookstoreapp.model;

import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import org.bson.Document;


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
<<<<<<< HEAD
                    .append("password", administrator.getPassword())
                    .append("profile", administrator.getProfile().name()));
=======
                    .append("password", administrator.getPassword()));
>>>>>>> 362d8fd79eb8893b610ba4584ad9c88a07be73f9
        } catch (RuntimeException ex) {
            if (MongoStore.isDuplicateKey(ex)) {
                return false; // otro equipo registro el mismo usuario al mismo tiempo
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
        administrator.setProfile(UserProfile.fromText(MongoStore.text(document, "profile")));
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
}
