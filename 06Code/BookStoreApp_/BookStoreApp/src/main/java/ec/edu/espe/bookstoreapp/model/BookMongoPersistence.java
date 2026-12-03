package ec.edu.espe.bookstoreapp.model;

import com.google.gson.Gson;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReplaceOneModel;
import com.mongodb.client.model.ReplaceOptions;
import com.mongodb.client.model.WriteModel;
import org.bson.Document;

import java.util.ArrayList;
import java.util.List;

public class BookMongoPersistence {

    private static final String DATABASE = "Bookly";
    private static final String COLLECTION = "Books";
    private static final Gson GSON = new Gson();

    public static ArrayList<Book> loadBooks() {
        try (MongoClient mongoClient = UserMongoPersistence.connect()) {
            MongoCollection<Document> collection = mongoClient.getDatabase(DATABASE).getCollection(COLLECTION);

            ArrayList<Book> books = new ArrayList<>();
            for (Document document : collection.find()) {
                document.remove("_id");
                books.add(GSON.fromJson(document.toJson(), Book.class));
            }
            return books;
        }
    }
    
    public static void saveBook(Book book) {
        try (MongoClient mongoClient = UserMongoPersistence.connect()) {
            mongoClient.getDatabase(DATABASE).getCollection(COLLECTION).replaceOne(
                    Filters.eq("idProduct", book.getIdProduct()),
                    Document.parse(GSON.toJson(book)),
                    new ReplaceOptions().upsert(true));
        }
    }

    public static void saveBooks(List<Book> books) {
        try (MongoClient mongoClient = UserMongoPersistence.connect()) {
            MongoCollection<Document> collection = mongoClient.getDatabase(DATABASE).getCollection(COLLECTION);

            List<Integer> ids = new ArrayList<>();
            List<WriteModel<Document>> operations = new ArrayList<>();
            for (Book book : books) {
                ids.add(book.getIdProduct());
                operations.add(new ReplaceOneModel<>(
                        Filters.eq("idProduct", book.getIdProduct()),
                        Document.parse(GSON.toJson(book)),
                        new ReplaceOptions().upsert(true)));
            }

            if (!operations.isEmpty()) {
                collection.bulkWrite(operations);
            }
            collection.deleteMany(Filters.nin("idProduct", ids));
        }
    }
}