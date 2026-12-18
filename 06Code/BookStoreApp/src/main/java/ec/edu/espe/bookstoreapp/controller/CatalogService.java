package ec.edu.espe.bookstoreapp.controller;

import ec.edu.espe.bookstoreapp.exception.InvalidValueException;
import ec.edu.espe.bookstoreapp.model.Author;
import ec.edu.espe.bookstoreapp.model.AuthorMongoPersistence;
import ec.edu.espe.bookstoreapp.model.Customer;
import ec.edu.espe.bookstoreapp.model.CustomerMongoPersistence;
import ec.edu.espe.bookstoreapp.model.Editorial;
import ec.edu.espe.bookstoreapp.model.EditorialMongoPersistence;
import ec.edu.espe.bookstoreapp.model.EducationalLevel;
import ec.edu.espe.bookstoreapp.model.EducationalLevelMongoPersistence;
import ec.edu.espe.bookstoreapp.model.LiteraryGenre;
import ec.edu.espe.bookstoreapp.model.LiteraryGenreMongoPersistence;
import ec.edu.espe.bookstoreapp.model.PaymentMethod;
import ec.edu.espe.bookstoreapp.model.PaymentMethodMongoPersistence;
import ec.edu.espe.bookstoreapp.model.ProductMongoPersistence;
import ec.edu.espe.bookstoreapp.model.StorageErrors;
import ec.edu.espe.bookstoreapp.model.Supplier;
import ec.edu.espe.bookstoreapp.model.SupplierMongoPersistence;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntSupplier;
import java.util.regex.Pattern;

public final class CatalogService {
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final Pattern PHONE = Pattern.compile("^\\+?[0-9][0-9 \\-]{5,18}$");
    private static final Pattern DOCUMENT = Pattern.compile("^[A-Za-z0-9\\-]{5,20}$");

    public static final String CONSUMER_FINAL_NAME = "Consumidor Final";
    public static final String CONSUMER_FINAL_ID = "9999999999999";

    private record Simple<T>(String label, BiFunction<Integer, String, T> create, Function<String, T> findByName,
            IntSupplier nextId, Consumer<T> save) {
    }

    private static final Simple<Author> AUTHOR = new Simple<>("autor",
            (id, name) -> {
                Author author = new Author(name);
                author.setIdAuthor(id);
                return author;
            },
            AuthorMongoPersistence::findByName,
            AuthorMongoPersistence::nextId,
            AuthorMongoPersistence::saveAuthor);

    private static final Simple<Editorial> EDITORIAL = new Simple<>("editorial",
            (id, name) -> {
                Editorial editorial = new Editorial(name);
                editorial.setIdEditorial(id);
                return editorial;
            },
            EditorialMongoPersistence::findByName,
            EditorialMongoPersistence::nextId,
            EditorialMongoPersistence::saveEditorial);

    private static final Simple<LiteraryGenre> GENRE = new Simple<>("genero literario",
            (id, name) -> new LiteraryGenre(id, name),
            LiteraryGenreMongoPersistence::findByName,
            LiteraryGenreMongoPersistence::nextId,
            LiteraryGenreMongoPersistence::saveLiteraryGenre);

    private static final Simple<EducationalLevel> LEVEL = new Simple<>("nivel educativo",
            (id, name) -> {
                EducationalLevel level = new EducationalLevel(name);
                level.setIdLevel(id);
                return level;
            },
            EducationalLevelMongoPersistence::findByName,
            EducationalLevelMongoPersistence::nextId,
            EducationalLevelMongoPersistence::saveEducationalLevel);

    private static final Simple<PaymentMethod> PAYMENT = new Simple<>("metodo de pago",
            (id, name) -> {
                PaymentMethod method = new PaymentMethod(name);
                method.setIdPaymentMethod(id);
                return method;
            },
            PaymentMethodMongoPersistence::findByName,
            PaymentMethodMongoPersistence::nextId,
            PaymentMethodMongoPersistence::savePaymentMethod);

    private CatalogService() {
    }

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
        T existing = spec.findByName().apply(name);
        if (existing != null) {
            if (failIfExists) {
                throw new InvalidValueException("Ya existe un " + spec.label() + " llamado \"" + name + "\".");
            }
            return existing;
        }
        T created = spec.create().apply(spec.nextId().getAsInt(), name);
        try {
            spec.save().accept(created);
        } catch (RuntimeException ex) {
            if (StorageErrors.isDuplicateKey(ex)) {
                T raced = spec.findByName().apply(name);
                if (raced != null && !failIfExists) {
                    return raced;
                }
                throw new InvalidValueException("Ya existe un " + spec.label() + " llamado \"" + name + "\".");
            }
            throw ex;
        }
        return created;
    }

    public static ArrayList<Author> authors() {
        return AuthorMongoPersistence.loadAll();
    }

    public static ArrayList<Editorial> editorials() {
        return EditorialMongoPersistence.loadAll();
    }

    public static ArrayList<LiteraryGenre> genres() {
        return LiteraryGenreMongoPersistence.loadAll();
    }

    public static ArrayList<EducationalLevel> levels() {
        return EducationalLevelMongoPersistence.loadAll();
    }

    public static ArrayList<PaymentMethod> paymentMethods() {
        return PaymentMethodMongoPersistence.loadAll();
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

     static final List<String> PAYMENT_METHOD_NAMES = List.of("Efectivo", "Transferencia", "Tarjeta");

    public static ArrayList<PaymentMethod> paymentMethodsOrDefaults() {
        ArrayList<PaymentMethod> methods = new ArrayList<>();
        try {
            for (String name : PAYMENT_METHOD_NAMES) {
                methods.add(getOrCreatePaymentMethod(name));
            }
        } catch (InvalidValueException ex) {
            throw new IllegalStateException(ex);
        }
        return methods;
    }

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

    public static int nextProductId() {
        return ProductMongoPersistence.nextId();
    }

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
        customer.setIdCustomer(CustomerMongoPersistence.nextId());
        DataStore.registerCustomer(customer);
        return customer;
    }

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
        supplier.setIdSupplier(SupplierMongoPersistence.nextId());
        try {
            DataStore.registerSupplier(supplier);
        } catch (RuntimeException ex) {
            if (StorageErrors.isDuplicateKey(ex)) {
                throw new InvalidValueException("Ya existe un proveedor llamado \"" + cleanName + "\".");
            }
            throw ex;
        }
        return supplier;
    }
}
