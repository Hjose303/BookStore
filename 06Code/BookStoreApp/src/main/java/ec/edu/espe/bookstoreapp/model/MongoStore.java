package ec.edu.espe.bookstoreapp.model;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Projections;
import com.mongodb.client.model.ReplaceOptions;
import com.mongodb.client.model.Sorts;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import org.bson.Document;

public final class MongoStore {

    private static final String URI = "mongodb+srv://jaolalla_db_user:%s@cluster0.qzrdwnw.mongodb.net/";
    private static final String DATABASE = "Bookly";
    private static MongoClient client;

    private MongoStore() {
    }

    private static synchronized MongoClient client() {
        if (client == null) {
            String password = System.getenv("MONGODB_PASSWORD");
            if (password == null || password.isBlank()) {
                throw new IllegalStateException("Falta la variable de entorno MONGODB_PASSWORD.");
            }
            MongoClient created = MongoClients.create(URI.formatted(URLEncoder.encode(password, StandardCharsets.UTF_8)));
            Runtime.getRuntime().addShutdownHook(new Thread(created::close));
            client = created;
        }
        return client;
    }

    public static MongoCollection<Document> collection(String name) {
        return client().getDatabase(DATABASE).getCollection(name);
    }

    public static ArrayList<Document> findAll(String collection, String idField) {
        ArrayList<Document> documents = new ArrayList<>();
        for (Document document : collection(collection).find().sort(Sorts.ascending(idField))) {
            documents.add(document);
        }
        return documents;
    }

    public static ArrayList<Document> findByIds(String collection, String idField, Collection<Integer> ids) {
        ArrayList<Document> documents = new ArrayList<>();
        if (ids.isEmpty()) {
            return documents;
        }
        for (Document document : collection(collection).find(Filters.in(idField, ids)).sort(Sorts.ascending(idField))) {
            documents.add(document);
        }
        return documents;
    }

    public static boolean isEmpty(String collection) {
        return collection(collection).countDocuments() == 0;
    }

    public static void upsert(String collection, String idField, int id, Document document) {
        collection(collection).replaceOne(Filters.eq(idField, id), document, new ReplaceOptions().upsert(true));
    }

    public static void replaceAll(String collection, List<Document> documents) {
        MongoCollection<Document> target = collection(collection);
        List<Object> previous = new ArrayList<>();
        for (Document old : target.find().projection(Projections.include("_id"))) {
            previous.add(old.get("_id"));
        }
        if (!documents.isEmpty()) {
            target.insertMany(documents);
        }
        if (!previous.isEmpty()) {
            target.deleteMany(Filters.in("_id", previous));
        }
    }

    public static Integer reference(Document document, String key) {
        Number value = document.get(key, Number.class);
        return value == null ? null : value.intValue();
    }

    public static void collect(Collection<Integer> target, Document document, String key) {
        Integer value = reference(document, key);
        if (value != null) {
            target.add(value);
        }
    }

    public static int integer(Document document, String key) {
        Integer value = reference(document, key);
        return value == null ? 0 : value;
    }

    public static float decimal(Document document, String key) {
        Number value = document.get(key, Number.class);
        return value == null ? 0.0f : value.floatValue();
    }

    public static String text(Document document, String key) {
        return document.getString(key);
    }

    public static LocalDate date(Document document, String key) {
        String value = document.getString(key);
        return value == null || value.isBlank() ? null : LocalDate.parse(value);
    }

    public static List<Integer> ids(Document document, String key) {
        return document.getList(key, Integer.class, new ArrayList<>());
    }

    public static List<String> texts(Document document, String key) {
        return document.getList(key, String.class, new ArrayList<>());
    }

    public static double number(float value) {
        return Double.parseDouble(Float.toString(value));
    }

    public static String format(LocalDate date) {
        return date == null ? null : date.toString();
    }

    public static <T> T lookup(Map<Integer, T> items, Integer id) {
        return id == null ? null : items.get(id);
    }
}
