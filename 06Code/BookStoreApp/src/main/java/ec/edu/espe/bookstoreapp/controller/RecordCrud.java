package ec.edu.espe.bookstoreapp.controller;

import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import ec.edu.espe.bookstoreapp.exception.InvalidValueException;
import ec.edu.espe.bookstoreapp.model.Author;
import ec.edu.espe.bookstoreapp.model.MongoStore;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import org.bson.Document;
import org.bson.conversions.Bson;

/**
 * Operaciones de actualización (U) y eliminación (D) para las pantallas CRUD.
 * Trabaja sobre las mismas colecciones de MongoDB que ya usan las clases de persistencia
 * y se identifica por el título del {@link Registry} (Clientes, Libros, Autores, ...).
 * Antes de eliminar verifica que el registro no esté referenciado por otro documento.
 */
public final class RecordCrud {

    private static final String BOOKS = "Libros";
    private static final String JOURNALS = "Revistas";
    private static final String CUSTOMERS = "Clientes";
    private static final String SUPPLIERS = "Proveedores";
    private static final Pattern ID_NUMBER = Pattern.compile("^[A-Za-z0-9]{5,20}$");
    private static final Pattern PHONE = Pattern.compile("^[0-9+()\\- ]{7,20}$");
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private record Ref(String collection, String field) {
    }

    private record Spec(String collection, String idField, Map<String, String> textFields, List<Ref> refs) {
    }

    private static final Map<String, Spec> SPECS = new HashMap<>();

    static {
        List<Ref> productRefs = List.of(new Ref("Sales", "details.idProduct"),
                new Ref("Purchases", "details.idProduct"));
        SPECS.put("Autores", new Spec("Authors", "idAuthor", Map.of("name", "name"),
                List.of(new Ref("Books", "authorIds"))));
        SPECS.put("Editoriales", new Spec("Editorials", "idEditorial", Map.of("name", "nameEditorial"),
                List.of(new Ref("Books", "idEditorial"), new Ref("Journals", "idEditorial"))));
        SPECS.put("Géneros literarios", new Spec("LiteraryGenres", "idLiteraryGenre",
                Map.of("name", "literaryGenre", "location", "location"),
                List.of(new Ref("Books", "idLiteraryGenre"))));
        SPECS.put("Niveles educativos", new Spec("EducationalLevels", "idLevel",
                Map.of("name", "nameEducationalLevel"), List.of(new Ref("Books", "idLevel"))));
        SPECS.put("Métodos de pago", new Spec("PaymentMethods", "idPaymentMethod",
                Map.of("name", "namePaymentMethod"), List.of(new Ref("Sales", "payment.idPaymentMethod"))));
        SPECS.put(CUSTOMERS, new Spec("Customers", "idCustomer",
                Map.of("name", "name", "idNumber", "idNumber", "email", "email", "phone", "phone"),
                List.of(new Ref("Sales", "idCustomer"))));
        SPECS.put(SUPPLIERS, new Spec("Suppliers", "idSupplier",
                Map.of("name", "nameSupplier", "taxId", "taxId", "phone", "phone", "email", "email",
                        "address", "address"),
                List.of(new Ref("Purchases", "idSupplier"))));
        SPECS.put(BOOKS, new Spec("Books", "idProduct", Map.of(), productRefs));
        SPECS.put(JOURNALS, new Spec("Journals", "idProduct", Map.of(), productRefs));
    }

    private RecordCrud() {
    }

    /** Indica si el registro con este título puede editarse y eliminarse. */
    public static boolean supports(String registryTitle) {
        return SPECS.containsKey(registryTitle);
    }

    /** Devuelve los valores actuales del registro (clave del formulario -> texto) para precargar el diálogo. */
    public static Map<String, String> load(String registryTitle, int id) throws InvalidValueException {
        Spec spec = spec(registryTitle);
        Document document = find(spec, id);
        Map<String, String> values = new LinkedHashMap<>();
        if (BOOKS.equals(registryTitle)) {
            values.put("title", text(document, "title"));
            values.put("authors", authorNames(document));
            values.put("editorial", nameOf("Editorials", "idEditorial", "nameEditorial",
                    MongoStore.reference(document, "idEditorial")));
            values.put("genre", nameOf("LiteraryGenres", "idLiteraryGenre", "literaryGenre",
                    MongoStore.reference(document, "idLiteraryGenre")));
            values.put("level", nameOf("EducationalLevels", "idLevel", "nameEducationalLevel",
                    MongoStore.reference(document, "idLevel")));
            values.put("price", String.format(java.util.Locale.ROOT, "%.2f", MongoStore.decimal(document, "price")));
            values.put("stock", String.valueOf(MongoStore.integer(document, "stock")));
            values.put("state", text(document, "state"));
        } else if (JOURNALS.equals(registryTitle)) {
            LocalDate year = MongoStore.date(document, "yearOfPublication");
            values.put("name", text(document, "title"));
            values.put("editorial", nameOf("Editorials", "idEditorial", "nameEditorial",
                    MongoStore.reference(document, "idEditorial")));
            values.put("year", year == null ? "" : String.valueOf(year.getYear()));
            values.put("price", String.format(java.util.Locale.ROOT, "%.2f", MongoStore.decimal(document, "price")));
            values.put("stock", String.valueOf(MongoStore.integer(document, "stock")));
            values.put("state", text(document, "state"));
        } else {
            for (Map.Entry<String, String> field : spec.textFields().entrySet()) {
                values.put(field.getKey(), text(document, field.getValue()));
            }
        }
        return values;
    }

    /** Valida y guarda los cambios del registro en MongoDB. */
    public static void update(String registryTitle, int id, Map<String, String> values)
            throws InvalidValueException {
        Spec spec = spec(registryTitle);
        Document current = find(spec, id);
        if (CUSTOMERS.equals(registryTitle) && isConsumerFinal(current)) {
            throw new InvalidValueException("El cliente \"" + CatalogService.CONSUMER_FINAL_NAME
                    + "\" es propio del sistema y no se puede modificar.");
        }
        List<Bson> changes = new ArrayList<>();
        if (BOOKS.equals(registryTitle)) {
            bookChanges(values, changes);
        } else if (JOURNALS.equals(registryTitle)) {
            journalChanges(values, changes);
        } else {
            simpleChanges(spec, registryTitle, values, changes);
        }
        try {
            MongoStore.collection(spec.collection()).updateOne(Filters.eq(spec.idField(), id),
                    Updates.combine(changes));
        } catch (RuntimeException ex) {
            if (MongoStore.isDuplicateKey(ex)) {
                throw new InvalidValueException("Ya existe otro registro con ese nombre o dato único.");
            }
            throw ex;
        }
    }

    /** Elimina el registro si ningún otro documento lo referencia. */
    public static void delete(String registryTitle, int id) throws InvalidValueException {
        Spec spec = spec(registryTitle);
        Document current = find(spec, id);
        if (CUSTOMERS.equals(registryTitle) && isConsumerFinal(current)) {
            throw new InvalidValueException("El cliente \"" + CatalogService.CONSUMER_FINAL_NAME
                    + "\" es propio del sistema y no se puede eliminar.");
        }
        for (Ref ref : spec.refs()) {
            long uses = MongoStore.collection(ref.collection()).countDocuments(Filters.eq(ref.field(), id));
            if (uses > 0) {
                throw new InvalidValueException("No se puede eliminar: está en uso en " + uses + " registro(s) de "
                        + describe(ref.collection()) + ". Elimine o cambie esos registros primero.");
            }
        }
        MongoStore.collection(spec.collection()).deleteOne(Filters.eq(spec.idField(), id));
    }

    // ------------------------------------------------------------------ cambios por tipo

    private static void simpleChanges(Spec spec, String title, Map<String, String> values, List<Bson> changes)
            throws InvalidValueException {
        for (Map.Entry<String, String> field : spec.textFields().entrySet()) {
            String text = CatalogService.clean(values.get(field.getKey()));
            if ("name".equals(field.getKey())) {
                if (text.isEmpty()) {
                    throw new InvalidValueException("El nombre es obligatorio.");
                }
                if (text.length() > 120) {
                    throw new InvalidValueException("El nombre es demasiado largo (máximo 120).");
                }
            }
            if (!text.isEmpty()) {
                validateOptional(title, field.getKey(), text);
            }
            changes.add(Updates.set(field.getValue(), text.isEmpty() ? null : text));
        }
    }

    private static void validateOptional(String title, String key, String text) throws InvalidValueException {
        boolean person = CUSTOMERS.equals(title) || SUPPLIERS.equals(title);
        if (!person) {
            return;
        }
        if (("idNumber".equals(key) || "taxId".equals(key)) && !ID_NUMBER.matcher(text).matches()) {
            throw new InvalidValueException("La cédula o RUC debe tener de 5 a 20 letras o números.");
        }
        if ("phone".equals(key) && !PHONE.matcher(text).matches()) {
            throw new InvalidValueException("El teléfono solo admite números y debe tener entre 7 y 20 caracteres.");
        }
        if ("email".equals(key) && !EMAIL.matcher(text).matches()) {
            throw new InvalidValueException("El correo electrónico no es válido.");
        }
    }

    private static void bookChanges(Map<String, String> values, List<Bson> changes) throws InvalidValueException {
        String title = CatalogService.clean(values.get("title"));
        if (title.isEmpty()) {
            throw new InvalidValueException("El título es obligatorio.");
        }
        List<Integer> authorIds = new ArrayList<>();
        for (String name : String.valueOf(values.get("authors")).split(",")) {
            if (!CatalogService.clean(name).isEmpty()) {
                Author author = CatalogService.getOrCreateAuthor(name);
                if (!authorIds.contains(author.getIdAuthor())) {
                    authorIds.add(author.getIdAuthor());
                }
            }
        }
        if (authorIds.isEmpty()) {
            throw new InvalidValueException("Indique al menos un autor.");
        }
        changes.add(Updates.set("title", title));
        changes.add(Updates.set("authorIds", authorIds));
        changes.add(Updates.set("idEditorial",
                CatalogService.getOrCreateEditorial(values.get("editorial")).getIdEditorial()));
        changes.add(Updates.set("idLiteraryGenre",
                CatalogService.getOrCreateGenre(values.get("genre")).getIdLiteraryGenre()));
        changes.add(Updates.set("idLevel", CatalogService.getOrCreateLevel(values.get("level")).getIdLevel()));
        addPriceStockState(values, changes);
    }

    private static void journalChanges(Map<String, String> values, List<Bson> changes)
            throws InvalidValueException {
        String name = CatalogService.clean(values.get("name"));
        if (name.isEmpty()) {
            throw new InvalidValueException("El nombre de la revista es obligatorio.");
        }
        int year;
        try {
            year = Integer.parseInt(CatalogService.clean(values.get("year")));
        } catch (NumberFormatException ex) {
            throw new InvalidValueException("El año de publicación debe ser un número.");
        }
        Operations.requireInRange(year, 1900, LocalDate.now().getYear() + 1, "año de publicación");
        changes.add(Updates.set("title", name));
        changes.add(Updates.set("idEditorial",
                CatalogService.getOrCreateEditorial(values.get("editorial")).getIdEditorial()));
        changes.add(Updates.set("yearOfPublication", MongoStore.format(LocalDate.of(year, 1, 1))));
        addPriceStockState(values, changes);
    }

    private static void addPriceStockState(Map<String, String> values, List<Bson> changes)
            throws InvalidValueException {
        float price;
        int stock;
        try {
            price = Float.parseFloat(CatalogService.clean(values.get("price")).replace(',', '.'));
            stock = Integer.parseInt(CatalogService.clean(values.get("stock")));
        } catch (NumberFormatException ex) {
            throw new InvalidValueException("Precio y stock deben ser números válidos.");
        }
        Operations.requirePositive(price, "precio");
        if (stock < 0) {
            throw new InvalidValueException("El stock no puede ser negativo.");
        }
        changes.add(Updates.set("price", MongoStore.number(price)));
        changes.add(Updates.set("stock", stock));
        changes.add(Updates.set("state", CatalogService.clean(values.get("state"))));
    }

    // ------------------------------------------------------------------ utilidades

    private static Spec spec(String registryTitle) throws InvalidValueException {
        Spec spec = SPECS.get(registryTitle);
        if (spec == null) {
            throw new InvalidValueException("Este registro no admite edición.");
        }
        return spec;
    }

    private static Document find(Spec spec, int id) throws InvalidValueException {
        Document document = MongoStore.collection(spec.collection()).find(Filters.eq(spec.idField(), id)).first();
        if (document == null) {
            throw new InvalidValueException("El registro ya no existe. Actualice la lista.");
        }
        return document;
    }

    private static boolean isConsumerFinal(Document customer) {
        return CatalogService.CONSUMER_FINAL_NAME.equalsIgnoreCase(text(customer, "name"));
    }

    private static String text(Document document, String field) {
        String value = MongoStore.text(document, field);
        return value == null ? "" : value;
    }

    private static String nameOf(String collection, String idField, String nameField, Integer id) {
        if (id == null) {
            return "";
        }
        Document found = MongoStore.collection(collection).find(Filters.eq(idField, id)).first();
        return found == null ? "" : text(found, nameField);
    }

    private static String authorNames(Document book) {
        List<String> names = new ArrayList<>();
        for (Integer authorId : MongoStore.ids(book, "authorIds")) {
            String name = nameOf("Authors", "idAuthor", "name", authorId);
            if (!name.isEmpty()) {
                names.add(name);
            }
        }
        return String.join(", ", names);
    }

    private static String describe(String collection) {
        return switch (collection) {
            case "Books" -> "libros";
            case "Journals" -> "revistas";
            case "Sales" -> "ventas";
            case "Purchases" -> "compras";
            default -> collection;
        };
    }
}
