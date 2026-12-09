package ec.edu.espe.bookstoreapp.model;

import com.google.gson.Gson;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReplaceOptions;
import java.util.ArrayList;
import java.util.List;
import org.bson.Document;

/**
 *
 * @author Julian Olalla, 404 Founders, @ESPE
 */
public class SaleMongoPersistence {

    private static final String DATABASE = "Bookly";
    private static final String COLLECTION = "Sales";
    private static final Gson GSON = JsonPersistence.gson();

    public static ArrayList<Sale> loadSales() {
        try (MongoClient mongoClient = UserMongoPersistence.connect()) {
            MongoCollection<Document> collection = mongoClient.getDatabase(DATABASE).getCollection(COLLECTION);

            ArrayList<Sale> sales = new ArrayList<>();
            for (Document document : collection.find().sort(new Document("idSale", 1))) {
                document.remove("_id");
                sales.add(GSON.fromJson(document.toJson(), Sale.class));
            }
            return sales;
        }
    }
    
    public static void saveSale(Sale sale) {
        if (sale == null) {
            return;
        }
        try (MongoClient mongoClient = UserMongoPersistence.connect()) {
            mongoClient.getDatabase(DATABASE).getCollection(COLLECTION).replaceOne(
                    Filters.eq("idSale", sale.getIdSale()),
                    Document.parse(GSON.toJson(sale)),
                    new ReplaceOptions().upsert(true));
        }
    }
    
    public static void saveSales(List<Sale> sales) {
        try (MongoClient mongoClient = UserMongoPersistence.connect()) {
            MongoCollection<Document> collection = mongoClient.getDatabase(DATABASE).getCollection(COLLECTION);
            for (Sale sale : sales) {
                if (sale != null) {
                    collection.replaceOne(
                            Filters.eq("idSale", sale.getIdSale()),
                            Document.parse(GSON.toJson(sale)),
                            new ReplaceOptions().upsert(true));
                }
            }
        }
    }
}
