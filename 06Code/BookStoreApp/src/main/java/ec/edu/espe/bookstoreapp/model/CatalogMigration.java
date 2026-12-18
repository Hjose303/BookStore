package ec.edu.espe.bookstoreapp.model;

import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.bson.Document;

public final class CatalogMigration {
    private record Catalog(String collection, String idField, String nameField, List<String[]> references) {
    }

    private static final List<Catalog> CATALOGS = List.of(
            new Catalog("Editorials", "idEditorial", "nameEditorial",
                    List.<String[]>of(new String[]{"Books", "idEditorial"}, new String[]{"Journals", "idEditorial"})),
            new Catalog("Authors", "idAuthor", "name", List.<String[]>of(new String[]{"Books", "authorIds[]"})),
            new Catalog("LiteraryGenres", "idLiteraryGenre", "literaryGenre",
                    List.<String[]>of(new String[]{"Books", "idLiteraryGenre"})),
            new Catalog("EducationalLevels", "idLevel", "nameEducationalLevel",
                    List.<String[]>of(new String[]{"Books", "idLevel"})),
            new Catalog("PaymentMethods", "idPaymentMethod", "namePaymentMethod",
                    List.<String[]>of(new String[]{"Payments", "idPaymentMethod"},
                            new String[]{"Sales", "payment.idPaymentMethod"})));

    private static final Logger LOGGER = Logger.getLogger(CatalogMigration.class.getName());
    private static final String BACKUPS = "CatalogBackups";

    private CatalogMigration() {
    }

    public static void repairAndReindex() {
        if (!MongoStore.hasIndexProblems()) {
            return;
        }
        try {
            int groups = 0;
            for (Catalog catalog : CATALOGS) {
                groups += migrate(catalog, true);
            }
            MongoStore.retryIndexes();
            LOGGER.log(Level.INFO, "Catalogos reparados: {0} grupo(s) de duplicados fusionados.", groups);
        } catch (RuntimeException ex) {
            LOGGER.log(Level.WARNING, "No se pudo reparar los catalogos automaticamente; "
                    + "ejecute CatalogMigration --apply.", ex);
        }
    }

    private static String key(String text) {
        return text == null ? "" : normalize(text.replace('ñ', '\u0001').replace('Ñ', '\u0001'));
    }

    private static String normalize(String text) {
        String decomposed = Normalizer.normalize(text, Normalizer.Form.NFD);
        return decomposed.replaceAll("\\p{M}+", "").toLowerCase(Locale.ROOT).trim();
    }

    private static void backup(String collection, List<Document> removed) {
        List<Document> copies = new ArrayList<>();
        for (Document document : removed) {
            copies.add(new Document("collection", collection)
                    .append("backedUpAt", new java.util.Date())
                    .append("document", document));
        }
        MongoStore.collection(BACKUPS).insertMany(copies);
    }

    public static void main(String[] args) {
        boolean apply = args.length > 0 && "--apply".equals(args[0]);
        System.out.println(apply ? "== APLICANDO fusion de duplicados ==" : "== SIMULACION (no se modifica nada) ==");
        int groups = 0;
        for (Catalog catalog : CATALOGS) {
            groups += migrate(catalog, apply);
        }
        System.out.println(groups == 0 ? "No hay duplicados." : groups + " grupo(s) de duplicados "
                + (apply ? "fusionados." : "encontrados. Ejecute con --apply para fusionarlos (con respaldo)."));
    }

    private static int migrate(Catalog catalog, boolean apply) {
        Map<String, List<Document>> byName = new LinkedHashMap<>();
        for (Document document : MongoStore.findAll(catalog.collection(), catalog.idField())) {
            String key = key(MongoStore.text(document, catalog.nameField()));
            if (key.isEmpty()) {
                continue;
            }
            byName.computeIfAbsent(key, k -> new ArrayList<>()).add(document);
        }
        int groups = 0;
        for (List<Document> group : byName.values()) {
            if (group.size() < 2) {
                continue;
            }
            groups++;
            int keep = MongoStore.integer(group.get(0), catalog.idField());
            List<Integer> duplicates = new ArrayList<>();
            for (int i = 1; i < group.size(); i++) {
                duplicates.add(MongoStore.integer(group.get(i), catalog.idField()));
            }
            System.out.printf("%s: \"%s\" tiene %d copias; se conserva id %d y se fusionan %s%n", catalog.collection(),
                    MongoStore.text(group.get(0), catalog.nameField()), group.size(), keep, duplicates);
            if (!apply) {
                continue;
            }
            backup(catalog.collection(), group.subList(1, group.size()));
            for (String[] reference : catalog.references()) {
                repoint(reference[0], reference[1], keep, duplicates);
            }
            MongoStore.collection(catalog.collection()).deleteMany(Filters.in(catalog.idField(), duplicates));
        }
        return groups;
    }

    private static void repoint(String collection, String field, int keep, List<Integer> duplicates) {
        if (field.endsWith("[]")) {
            String array = field.substring(0, field.length() - 2);
            for (Document document : MongoStore.collection(collection).find(Filters.in(array, duplicates))) {
                LinkedHashSet<Integer> ids = new LinkedHashSet<>();
                for (Integer id : MongoStore.ids(document, array)) {
                    ids.add(duplicates.contains(id) ? keep : id);
                }
                MongoStore.collection(collection).updateOne(Filters.eq("_id", document.get("_id")),
                        Updates.set(array, new ArrayList<>(ids)));
            }
        } else {
            MongoStore.collection(collection).updateMany(Filters.in(field, duplicates), Updates.set(field, keep));
        }
    }
}
