package ec.edu.espe.bookstoreapp.controller;

import ec.edu.espe.bookstoreapp.exception.InvalidValueException;
import ec.edu.espe.bookstoreapp.model.Author;
import ec.edu.espe.bookstoreapp.model.AuthorMongoPersistence;
import ec.edu.espe.bookstoreapp.model.Customer;
import ec.edu.espe.bookstoreapp.model.Editorial;
import ec.edu.espe.bookstoreapp.model.EditorialMongoPersistence;
import ec.edu.espe.bookstoreapp.model.EducationalLevel;
import ec.edu.espe.bookstoreapp.model.EducationalLevelMongoPersistence;
import ec.edu.espe.bookstoreapp.model.LiteraryGenre;
import ec.edu.espe.bookstoreapp.model.LiteraryGenreMongoPersistence;
import ec.edu.espe.bookstoreapp.model.MongoStore;
import ec.edu.espe.bookstoreapp.model.PaymentMethod;
import ec.edu.espe.bookstoreapp.model.PaymentMethodMongoPersistence;
import ec.edu.espe.bookstoreapp.model.Supplier;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.regex.Pattern;
import org.bson.Document;

/**
 * Altas y consultas de todos los objetos "pequenos" del sistema (autores, editoriales, generos, niveles,
 * metodos de pago, clientes y proveedores). Cada tipo vive en su propia coleccion de MongoDB, el nombre es
 * unico sin distinguir mayusculas/tildes y el id lo entrega el servidor (MongoStore.nextId).
 */
public final class CatalogService {
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final Pattern PHONE = Pattern.compile("^\\+?[0-9][0-9 \\-]{5,18}$");
    private static final Pattern DOCUMENT = Pattern.compile("^[A-Za-z0-9\\-]{5,20}$");

    public static final String CONSUMER_FINAL_NAME = "Consumidor Final";
    public static final String CONSUMER_FINAL_ID = "9999999999999";

    /** Descripcion de un catalogo de "solo nombre". */
    private record Simple<T>(String label, String collection, String idField, String nameField,
            BiFunction<Integer, String, T> create, Function<Document, T> fromDocument, Consumer<T> save) {
    }

    private static final Simple<Author> AUTHOR = new Simple<>("autor", "Authors", "idAuthor", "name",
            (id, name) -> {
                Author a = new Author(name);
                a.setIdAuthor(id);
                return a;
            },
            d -> {
                Author a = new Author(MongoStore.text(d, "name"));
                a.setIdAuthor(MongoStore.integer(d, "idAuthor"));
                return a;
            },
            AuthorMongoPersistence::saveAuthor);

    private static final Simple<Editorial> EDITORIAL = new Simple<>("editorial", "Editorials", "idEditorial",
            "nameEditorial",
            (id, name) -> {
                Editorial e = new Editorial(name);
                e.setIdEditorial(id);
                return e;
            },
            d -> {
                Editorial e = new Editorial(MongoStore.text(d, "nameEditorial"));
                e.setIdEditorial(MongoStore.integer(d, "idEditorial"));
                return e;
            },
            EditorialMongoPersistence::saveEditorial);

    private static final Simple<LiteraryGenre> GENRE = new Simple<>("genero literario", "LiteraryGenres",
            "idLiteraryGenre", "literaryGenre",
            (id, name) -> new LiteraryGenre(id, name),
            LiteraryGenreMongoPersistence::fromDocument,
            LiteraryGenreMongoPersistence::saveLiteraryGenre);

    private static final Simple<EducationalLevel> LEVEL = new Simple<>("nivel educativo", "EducationalLevels",
            "idLevel", "nameEducationalLevel",
            (id, name) -> {
                EducationalLevel l = new EducationalLevel(name);
                l.setIdLevel(id);
                return l;
            },
            d -> {
                EducationalLevel l = new EducationalLevel(MongoStore.text(d, "nameEducationalLevel"));
                l.setIdLevel(MongoStore.integer(d, "idLevel"));
                return l;
            },
            EducationalLevelMongoPersistence::saveEducationalLevel);

    private static final Simple<PaymentMethod> PAYMENT = new Simple<>("metodo de pago", "PaymentMethods",
            "idPaymentMethod", "namePaymentMethod",
            (id, name) -> {
                PaymentMethod m = new PaymentMethod(name);
                m.setIdPaymentMethod(id);
                return m;
            },
            d -> {
                PaymentMethod m = new PaymentMethod(MongoStore.text(d, "namePaymentMethod"));
                m.setIdPaymentMethod(MongoStore.integer(d, "idPaymentMethod"));
                return m;
            },
            PaymentMethodMongoPersistence::savePaymentMethod);

    private CatalogService() {
    }

    // ------------------------------------------------------------------ utilidades

    public static String clean(String text) {
        return text == null ? "" : text.trim().replaceAll("\\s+", " ");
    }

    private static String optional(String text) {
        String cleaned = clean(text);
        return cleaned.isEmpty() ? null : cleaned;
    }

    private static <T> T getOrCreate(Simple<T> spec, String rawName, boolean failIfExists)
            throws InvalidValueException {
        String name = clean(rawName);
        if (name.isEmpty()) {
            throw new InvalidValueException("El nombre del " + spec.label() + " es obligatorio.");
        }
        if (name.length() > 120) {
            throw new InvalidValueException("El nombre del " + spec.label() + " es demasiado largo (máximo 120).");
        }
        Document existing = MongoStore.findByName(spec.collection(), spec.nameField(), name);
        if (existing != null) {
            if (failIfExists) {
                throw new InvalidValueException("Ya existe un " + spec.label() + " llamado \"" + name + "\".");
            }
            return spec.fromDocument().apply(existing);
        }
        int id = MongoStore.nextId(spec.collection(), spec.collection(), spec.idField());
        T created = spec.create().apply(id, name);
        try {
            spec.save().accept(created);
        } catch (RuntimeException ex) {
            if (MongoStore.isDuplicateKey(ex)) {
                // Otro equipo lo registro al mismo tiempo: se reutiliza el existente.
                Document raced = MongoStore.findByName(spec.collection(), spec.nameField(), name);
                if (raced != null && !failIfExists) {
                    return spec.fromDocument().apply(raced);
                }
                throw new InvalidValueException("Ya existe un " + spec.label() + " llamado \"" + name + "\".");
            }
            throw ex;
        }
        return created;
    }

    private static <T> ArrayList<T> all(Simple<T> spec) {
        ArrayList<T> items = new ArrayList<>();
        for (Document document : MongoStore.findAll(spec.collection(), spec.idField())) {
            items.add(spec.fromDocument().apply(document));
        }
        return items;
    }

    // ------------------------------------------------------------------ catalogos de nombre

    public static ArrayList<Author> authors() {
        return all(AUTHOR);
    }

    public static ArrayList<Editorial> editorials() {
        return all(EDITORIAL);
    }

    public static ArrayList<LiteraryGenre> genres() {
        return all(GENRE);
    }

    public static ArrayList<EducationalLevel> levels() {
        return all(LEVEL);
    }

    public static ArrayList<PaymentMethod> paymentMethods() {
        return all(PAYMENT);
    }

    public static Author registerAuthor(String name) throws InvalidValueException {
        return getOrCreate(AUTHOR, name, true);
    }

    public static Editorial registerEditorial(String name) throws InvalidValueException {
        return getOrCreate(EDITORIAL, name, true);
    }

    public static LiteraryGenre registerGenre(String name, String location) throws InvalidValueException {
        LiteraryGenre genre = getOrCreate(GENRE, name, true);
        String place = optional(location);
        if (place != null) {
            genre.setLocation(place);
            LiteraryGenreMongoPersistence.saveLiteraryGenre(genre);
        }
        return genre;
    }

    public static EducationalLevel registerLevel(String name) throws InvalidValueException {
        return getOrCreate(LEVEL, name, true);
    }

    public static PaymentMethod registerPaymentMethod(String name) throws InvalidValueException {
        return getOrCreate(PAYMENT, name, true);
    }

    public static Author getOrCreateAuthor(String name) throws InvalidValueException {
        return getOrCreate(AUTHOR, name, false);
    }

    public static Editorial getOrCreateEditorial(String name) throws InvalidValueException {
        return getOrCreate(EDITORIAL, name, false);
    }

    public static LiteraryGenre getOrCreateGenre(String name) throws InvalidValueException {
        return getOrCreate(GENRE, name, false);
    }

    public static EducationalLevel getOrCreateLevel(String name) throws InvalidValueException {
        return getOrCreate(LEVEL, name, false);
    }

    public static PaymentMethod getOrCreatePaymentMethod(String name) throws InvalidValueException {
        return getOrCreate(PAYMENT, name, false);
    }

    /** Metodos de pago por defecto la primera vez que se usa una base vacia. */
    public static ArrayList<PaymentMethod> paymentMethodsOrDefaults() {
        ArrayList<PaymentMethod> methods = paymentMethods();
        if (methods.isEmpty()) {
            try {
                for (String name : List.of("Efectivo", "Tarjeta", "Transferencia")) {
                    getOrCreatePaymentMethod(name);
                }
            } catch (InvalidValueException ex) {
                throw new IllegalStateException(ex);
            }
            methods = paymentMethods();
        }
        return methods;
    }

    /** Niveles educativos por defecto la primera vez que se usa una base vacia. */
    public static ArrayList<EducationalLevel> levelsOrDefaults() {
        ArrayList<EducationalLevel> levels = levels();
        if (levels.isEmpty()) {
            try {
                for (String name : List.of("Básico", "Bachillerato", "Universitario", "General")) {
                    getOrCreateLevel(name);
                }
            } catch (InvalidValueException ex) {
                throw new IllegalStateException(ex);
            }
            levels = levels();
        }
        return levels;
    }

    // ------------------------------------------------------------------ productos

    public static int nextProductId() {
        return MongoStore.nextId("Products", "Books", "idProduct", "Journals", "idProduct");
    }

    // ------------------------------------------------------------------ clientes

    public static Customer registerCustomer(String name, String idNumber, String email, String phone)
            throws InvalidValueException {
        String cleanName = clean(name);
        if (cleanName.isEmpty()) {
            throw new InvalidValueException("El nombre del cliente es obligatorio.");
        }
        String document = optional(idNumber);
        if (document != null) {
            if (!DOCUMENT.matcher(document).matches()) {
                throw new InvalidValueException("La cédula/RUC debe tener entre 5 y 20 letras o numeros.");
            }
            for (Customer existing : DataStore.getCustomers()) {
                if (document.equalsIgnoreCase(existing.getIdNumber())) {
                    throw new InvalidValueException("Ya existe un cliente con la cedula/RUC " + document + ".");
                }
            }
        }
        String mail = optional(email);
        if (mail != null && !EMAIL.matcher(mail).matches()) {
            throw new InvalidValueException("El correo electronico no es válido.");
        }
        String phoneNumber = optional(phone);
        if (phoneNumber != null && !PHONE.matcher(phoneNumber).matches()) {
            throw new InvalidValueException("El telefono no es valido (solo numeros, +, espacios o guiones).");
        }
        Customer customer = new Customer(cleanName, document, mail, phoneNumber);
        customer.setIdCustomer(MongoStore.nextId("Customers", "Customers", "idCustomer"));
        DataStore.registerCustomer(customer);
        return customer;
    }

    /** Cliente generico para ventas sin datos del comprador; se crea una sola vez. */
    public static Customer consumerFinal() {
        for (Customer existing : DataStore.getCustomers()) {
            if (CONSUMER_FINAL_ID.equals(existing.getIdNumber())) {
                return existing;
            }
        }
        try {
            return registerCustomer(CONSUMER_FINAL_NAME, CONSUMER_FINAL_ID, null, null);
        } catch (InvalidValueException ex) {
            throw new IllegalStateException(ex);
        }
    }

    // ------------------------------------------------------------------ proveedores

    public static Supplier registerSupplier(String name, String taxId, String phone, String email, String address)
            throws InvalidValueException {
        String cleanName = clean(name);
        if (cleanName.isEmpty()) {
            throw new InvalidValueException("El nombre del proveedor es obligatorio.");
        }
        for (Supplier existing : DataStore.getSuppliers()) {
            if (existing.getNameSupplier() != null
                    && TextSearch.normalize(existing.getNameSupplier()).equals(TextSearch.normalize(cleanName))) {
                throw new InvalidValueException("Ya existe un proveedor llamado \"" + cleanName + "\".");
            }
        }
        String tax = optional(taxId);
        if (tax != null && !DOCUMENT.matcher(tax).matches()) {
            throw new InvalidValueException("El RUC debe tener entre 5 y 20 letras o numeros.");
        }
        String mail = optional(email);
        if (mail != null && !EMAIL.matcher(mail).matches()) {
            throw new InvalidValueException("El correo electronico no es válido.");
        }
        String phoneNumber = optional(phone);
        if (phoneNumber != null && !PHONE.matcher(phoneNumber).matches()) {
            throw new InvalidValueException("El telefono no es valido (solo numeros, +, espacios o guiones).");
        }
        Supplier supplier = new Supplier(cleanName, tax, phoneNumber, mail, optional(address));
        supplier.setIdSupplier(MongoStore.nextId("Suppliers", "Suppliers", "idSupplier"));
        try {
            DataStore.registerSupplier(supplier);
        } catch (RuntimeException ex) {
            if (MongoStore.isDuplicateKey(ex)) {
                throw new InvalidValueException("Ya existe un proveedor llamado \"" + cleanName + "\".");
            }
            throw ex;
        }
        return supplier;
    }
}
