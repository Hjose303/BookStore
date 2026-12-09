package ec.edu.espe.bookstoreapp.model;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import org.bson.Document;

public class LiteraryGenreMongoPersistence {

    private static final String COLLECTION = "LiteraryGenres";
    private static final String ID_FIELD = "idLiteraryGenre";

    public static Map<Integer, LiteraryGenre> loadByIds(Collection<Integer> ids) {
        Map<Integer, LiteraryGenre> genres = new LinkedHashMap<>();
        for (Document document : MongoStore.findByIds(COLLECTION, ID_FIELD, ids)) {
            LiteraryGenre genre = new LiteraryGenre(
                    MongoStore.integer(document, ID_FIELD),
                    MongoStore.text(document, "literaryGenre"));
            genres.put(genre.getIdLiteraryGenre(), genre);
        }
        return genres;
    }

    public static void saveLiteraryGenre(LiteraryGenre genre) {
        if (genre == null) {
            return;
        }
        Document document = new Document(ID_FIELD, genre.getIdLiteraryGenre())
                .append("literaryGenre", genre.getLiteraryGenre());
        MongoStore.upsert(COLLECTION, ID_FIELD, genre.getIdLiteraryGenre(), document);
    }
}
