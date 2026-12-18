package ec.edu.espe.bookstoreapp.controller;

import ec.edu.espe.bookstoreapp.exception.InvalidValueException;
import ec.edu.espe.bookstoreapp.model.Author;
import ec.edu.espe.bookstoreapp.model.RecordRepository;
import ec.edu.espe.bookstoreapp.model.StorageErrors;
import ec.edu.espe.bookstoreapp.model.StoredRecord;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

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

    public static boolean supports(String registryTitle) {
        return SPECS.containsKey(registryTitle);
    }

    public static Map<String, String> load(String registryTitle, int id) throws InvalidValueException {
        Spec spec = spec(registryTitle);
        StoredRecord record = find(spec, id);
        Map<String, String> values = new LinkedHashMap<>();
        if (BOOKS.equals(registryTitle)) {
            values.put("title", record.text("title"));
            values.put("authors", authorNames(record));
            values.put("editorial",
                    nameOf("Editorials", "idEditorial", "nameEditorial", record.reference("idEditorial")));
            values.put("genre", nameOf("LiteraryGenres", "idLiteraryGenre", "literaryGenre",
                    record.reference("idLiteraryGenre")));
            values.put("level", nameOf("EducationalLevels", "idLevel", "nameEducationalLevel",
                    record.reference("idLevel")));
            values.put("price", String.format(Locale.ROOT, "%.2f", record.decimal("price")));
            values.put("stock", String.valueOf(record.integer("stock")));
            values.put("state", record.text("state"));
        } else if (JOURNALS.equals(registryTitle)) {
            LocalDate year = record.date("yearOfPublication");
            values.put("name", record.text("title"));
            values.put("editorial",
                    nameOf("Editorials", "idEditorial", "nameEditorial", record.reference("idEditorial")));
            values.put("year", year == null ? "" : String.valueOf(year.getYear()));
            values.put("price", String.format(Locale.ROOT, "%.2f", record.decimal("price")));
            values.put("stock", String.valueOf(record.integer("stock")));
            values.put("state", record.text("state"));
        } else {
            for (Map.Entry<String, String> field : spec.textFields().entrySet()) {
                values.put(field.getKey(), record.text(field.getValue()));
            }
        }
        return values;
    }

    public static void update(String registryTitle, int id, Map<String, String> values)
            throws InvalidValueException {
        Spec spec = spec(registryTitle);
        StoredRecord current = find(spec, id);
        if (CUSTOMERS.equals(registryTitle) && isConsumerFinal(current)) {
            throw new InvalidValueException("El cliente \"" + CatalogService.CONSUMER_FINAL_NAME
                    + "\" es propio del sistema y no se puede modificar.");
        }
        Map<String, Object> changes = new LinkedHashMap<>();
        if (BOOKS.equals(registryTitle)) {
            bookChanges(values, changes);
        } else if (JOURNALS.equals(registryTitle)) {
            journalChanges(values, changes);
        } else {
            simpleChanges(spec, registryTitle, values, changes);
        }
        try {
            RecordRepository.update(spec.collection(), spec.idField(), id, changes);
        } catch (RuntimeException ex) {
            if (StorageErrors.isDuplicateKey(ex)) {
                throw new InvalidValueException("Ya existe otro registro con ese nombre o dato único.");
            }
            throw ex;
        }
    }

    public static void delete(String registryTitle, int id) throws InvalidValueException {
        Spec spec = spec(registryTitle);
        StoredRecord current = find(spec, id);
        if (CUSTOMERS.equals(registryTitle) && isConsumerFinal(current)) {
            throw new InvalidValueException("El cliente \"" + CatalogService.CONSUMER_FINAL_NAME
                    + "\" es propio del sistema y no se puede eliminar.");
        }
        for (Ref ref : spec.refs()) {
            long uses = RecordRepository.countReferences(ref.collection(), ref.field(), id);
            if (uses > 0) {
                throw new InvalidValueException("No se puede eliminar: está en uso en " + uses + " registro(s) de "
                        + describe(ref.collection()) + ". Elimine o cambie esos registros primero.");
            }
        }
        RecordRepository.delete(spec.collection(), spec.idField(), id);
    }

    private static void simpleChanges(Spec spec, String title, Map<String, String> values,
            Map<String, Object> changes)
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
            changes.put(field.getValue(), text.isEmpty() ? null : text);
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

    private static void bookChanges(Map<String, String> values, Map<String, Object> changes)
            throws InvalidValueException {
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
        changes.put("title", title);
        changes.put("authorIds", authorIds);
        changes.put("idEditorial", CatalogService.getOrCreateEditorial(values.get("editorial")).getIdEditorial());
        changes.put("idLiteraryGenre", CatalogService.getOrCreateGenre(values.get("genre")).getIdLiteraryGenre());
        changes.put("idLevel", CatalogService.getOrCreateLevel(values.get("level")).getIdLevel());
        addPriceStockState(values, changes);
    }

    private static void journalChanges(Map<String, String> values, Map<String, Object> changes)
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
        changes.put("title", name);
        changes.put("idEditorial", CatalogService.getOrCreateEditorial(values.get("editorial")).getIdEditorial());
        changes.put("yearOfPublication", RecordRepository.dateValue(LocalDate.of(year, 1, 1)));
        addPriceStockState(values, changes);
    }

    private static void addPriceStockState(Map<String, String> values, Map<String, Object> changes)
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
        changes.put("price", RecordRepository.numberValue(price));
        changes.put("stock", stock);
        changes.put("state", CatalogService.clean(values.get("state")));
    }

    private static Spec spec(String registryTitle) throws InvalidValueException {
        Spec spec = SPECS.get(registryTitle);
        if (spec == null) {
            throw new InvalidValueException("Este registro no admite edición.");
        }
        return spec;
    }

    private static StoredRecord find(Spec spec, int id) throws InvalidValueException {
        StoredRecord record = RecordRepository.findById(spec.collection(), spec.idField(), id);
        if (record == null) {
            throw new InvalidValueException("El registro ya no existe. Actualice la lista.");
        }
        return record;
    }

    private static boolean isConsumerFinal(StoredRecord customer) {
        return CatalogService.CONSUMER_FINAL_NAME.equalsIgnoreCase(customer.text("name"));
    }

    private static String nameOf(String collection, String idField, String nameField, Integer id) {
        return RecordRepository.nameOf(collection, idField, nameField, id);
    }

    private static String authorNames(StoredRecord book) {
        List<String> names = new ArrayList<>();
        for (Integer authorId : book.ids("authorIds")) {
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
