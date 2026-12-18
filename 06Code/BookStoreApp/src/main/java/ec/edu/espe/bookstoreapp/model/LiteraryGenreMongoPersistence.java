package ec.edu.espe.bookstoreapp.model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import org.bson.Document;

public class LiteraryGenreMongoPersistence {
    private static final String COLLECTION = "LiteraryGenres";
    private static final String ID_FIELD = "idLiteraryGenre";
    private static final String NAME_FIELD = "literaryGenre";
    private static final String LOCATION_FIELD = "location";

    public static ArrayList<LiteraryGenre> loadAll() {
        ArrayList<LiteraryGenre> all = new ArrayList<>();
        for (Document document : MongoStore.findAll(COLLECTION, ID_FIELD)) {
            all.add(fromDocument(document));
        }
        return all;
    }

    public static Map<Integer, LiteraryGenre> loadByIds(Collection<Integer> ids) {
        Map<Integer, LiteraryGenre> genres = new LinkedHashMap<>();
        for (Document document : MongoStore.findByIds(COLLECTION, ID_FIELD, ids)) {
            LiteraryGenre genre = fromDocument(document);
            genres.put(genre.getIdLiteraryGenre(), genre);
        }
        return genres;
    }

    public static LiteraryGenre findByName(String name) {
        Document document = MongoStore.findByName(COLLECTION, NAME_FIELD, name);
        return document == null ? null : fromDocument(document);
    }

    public static int nextId() {
        return MongoStore.nextId(COLLECTION, COLLECTION, ID_FIELD);
    }

    public static void saveLiteraryGenre(LiteraryGenre genre) {
        if (genre == null) {
            return;
        }
        Document document = new Document(ID_FIELD, genre.getIdLiteraryGenre())
                .append(NAME_FIELD, genre.getLiteraryGenre())
                .append(LOCATION_FIELD, genre.getLocation());
        MongoStore.upsert(COLLECTION, ID_FIELD, genre.getIdLiteraryGenre(), document);
    }

    private static LiteraryGenre fromDocument(Document document) {
        LiteraryGenre genre = new LiteraryGenre(MongoStore.integer(document, ID_FIELD),
                MongoStore.text(document, NAME_FIELD));
        genre.setLocation(MongoStore.text(document, LOCATION_FIELD));
        return genre;
    }
}
