package ec.edu.espe.bookstoreapp.model;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.bson.Document;

public class JournalMongoPersistence {
    public static final String COLLECTION = "Journals";
    public static final String ID_FIELD = "idProduct";

    public static boolean isEmpty() {
        return MongoStore.isEmpty(COLLECTION);
    }

    public static ArrayList<Journal> loadJournals() {
        ArrayList<Document> documents = MongoStore.findAll(COLLECTION, ID_FIELD);
        Set<Integer> editorialIds = new HashSet<>();
        for (Document document : documents) {
            MongoStore.collect(editorialIds, document, "idEditorial");
        }
        Map<Integer, Editorial> editorials = EditorialMongoPersistence.loadByIds(editorialIds);

        ArrayList<Journal> journals = new ArrayList<>();
        for (Document document : documents) {
            Journal journal = new Journal(
                    MongoStore.text(document, "title"),
                    MongoStore.decimal(document, "price"),
                    MongoStore.integer(document, "stock"),
                    MongoStore.text(document, "state"),
                    MongoStore.lookup(editorials, MongoStore.reference(document, "idEditorial")),
                    MongoStore.date(document, "yearOfPublication"));
            journal.setIdProduct(MongoStore.integer(document, ID_FIELD));
            journals.add(journal);
        }
        return journals;
    }

    public static void saveJournal(Journal journal) {
        if (journal == null) {
            return;
        }
        Editorial editorial = journal.getEditorial();
        Document document = new Document(ID_FIELD, journal.getIdProduct())
                .append("title", journal.getTitle())
                .append("price", MongoStore.number(journal.getPrice()))
                .append("stock", journal.getStock())
                .append("state", journal.getState())
                .append("idEditorial", editorial == null ? null : editorial.getIdEditorial())
                .append("yearOfPublication", MongoStore.format(journal.getYearOfPublication()));
        MongoStore.upsert(COLLECTION, ID_FIELD, journal.getIdProduct(), document);
    }

    public static boolean adjustStock(int idProduct, int delta) {
        return MongoStore.adjust(COLLECTION, ID_FIELD, idProduct, "stock", delta);
    }
}
