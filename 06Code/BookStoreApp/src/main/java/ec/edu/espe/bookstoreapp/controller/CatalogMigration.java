package ec.edu.espe.bookstoreapp.controller;

import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import ec.edu.espe.bookstoreapp.model.MongoStore;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import org.bson.Document;

/**
 * Fusiona registros duplicados de los catalogos (la version anterior creaba una editorial, un autor, un genero,
 * un nivel y un metodo de pago NUEVOS por cada libro o venta). Para cada grupo de nombres iguales (sin
 * mayusculas ni tildes) se conserva el de menor id, se reapuntan los libros, revistas y pagos que usaban los
 * duplicados y se borran los duplicados.
 *
 * Uso (desde la carpeta del proyecto, con MONGODB_URI definida):
 *   mvn -q compile exec:java -Dexec.mainClass=ec.edu.espe.bookstoreapp.controller.CatalogMigration
 *       -> SIMULACION: solo muestra lo que cambiaria.
 *   mvn -q compile exec:java -Dexec.mainClass=ec.edu.espe.bookstoreapp.controller.CatalogMigration -Dexec.args=--apply
 *       -> aplica los cambios. HAGA UN RESPALDO ANTES (mongodump o "Export Collection" en Atlas/Compass).
 */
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

    private CatalogMigration() {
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
            String key = TextSearch.normalize(MongoStore.text(document, catalog.nameField()));
            byName.computeIfAbsent(key, k -> new ArrayList<>()).add(document);
        }
        int groups = 0;
        for (List<Document> group : byName.values()) {
            if (group.size() < 2) {
                continue;
            }
            groups++;
            int keep = MongoStore.integer(group.get(0), catalog.idField()); // viene ordenado por id ascendente
            List<Integer> duplicates = new ArrayList<>();
            for (int i = 1; i < group.size(); i++) {
                duplicates.add(MongoStore.integer(group.get(i), catalog.idField()));
            }
            System.out.printf("%s: \"%s\" tiene %d copias; se conserva id %d y se fusionan %s%n", catalog.collection(),
                    MongoStore.text(group.get(0), catalog.nameField()), group.size(), keep, duplicates);
            if (!apply) {
                continue;
            }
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
