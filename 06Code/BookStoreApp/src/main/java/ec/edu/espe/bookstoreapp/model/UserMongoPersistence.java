package ec.edu.espe.bookstoreapp.model;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import org.bson.Document;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Stores login users in MongoDB Atlas. The database password is read from the
 * MONGODB_PASSWORD environment variable so it is not written in the source code.
 */
public class UserMongoPersistence {

    private static final String URI = "mongodb+srv://jaolalla_db_user:%s@cluster0.qzrdwnw.mongodb.net/";
    private static final String DATABASE = "Bookly";
    private static final String COLLECTION = "Accounts";

    private static MongoClient connect() {
        String password = System.getenv("MONGODB_PASSWORD");
        if (password == null || password.isBlank()) {
            throw new IllegalStateException("Falta la variable de entorno MONGODB_PASSWORD.");
        }
        return MongoClients.create(URI.formatted(URLEncoder.encode(password, StandardCharsets.UTF_8)));
    }

    /**
     * @return false if the user name already exists, true if it was saved.
     */
    public static boolean saveUser(String userName, String encryptedPassword) {
        try (MongoClient mongoClient = connect()) {
            MongoCollection<Document> users = mongoClient.getDatabase(DATABASE).getCollection(COLLECTION);

            if (users.find(new Document("userName", userName)).first() != null) {
                return false;
            }
            users.insertOne(new Document("userName", userName).append("password", encryptedPassword));
            return true;
        }
    }

    public static boolean validateUser(String userName, String encryptedPassword) {
        try (MongoClient mongoClient = connect()) {
            MongoCollection<Document> users = mongoClient.getDatabase(DATABASE).getCollection(COLLECTION);

            return users.find(new Document("userName", userName).append("password", encryptedPassword)).first() != null;
        }
    }
}
