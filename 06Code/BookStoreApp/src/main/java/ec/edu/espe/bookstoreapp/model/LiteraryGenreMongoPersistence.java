package ec.edu.espe.bookstoreapp.model;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import org.bson.Document;

public class LiteraryGenreMongoPersistence {
    private static final String COLLECTION = "LiteraryGenres";
    private static final String ID_FIELD = "idLiteraryGenre";

    public static java.util.ArrayList<LiteraryGenre> loadAll() {
        java.util.ArrayList<LiteraryGenre> all = new java.util.ArrayList<>();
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

    public static LiteraryGenre fromDocument(Document document) {
        LiteraryGenre genre = new LiteraryGenre(MongoStore.integer(document, ID_FIELD),
                MongoStore.text(document, "literaryGenre"));
        genre.setLocation(MongoStore.text(document, "location"));
        return genre;
    }

    public static void saveLiteraryGenre(LiteraryGenre genre) {
        if (genre == null) {
            return;
        }
        Document document = new Document(ID_FIELD, genre.getIdLiteraryGenre())
                .append("literaryGenre", genre.getLiteraryGenre())
                .append("location", genre.getLocation());
        MongoStore.upsert(COLLECTION, ID_FIELD, genre.getIdLiteraryGenre(), document);
    }
}
