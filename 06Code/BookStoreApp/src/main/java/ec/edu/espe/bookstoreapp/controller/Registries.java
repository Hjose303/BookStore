package ec.edu.espe.bookstoreapp.controller;

import ec.edu.espe.bookstoreapp.exception.InvalidValueException;
import ec.edu.espe.bookstoreapp.model.Author;
import ec.edu.espe.bookstoreapp.model.Book;
import ec.edu.espe.bookstoreapp.model.Customer;
import ec.edu.espe.bookstoreapp.model.Editorial;
import ec.edu.espe.bookstoreapp.model.EducationalLevel;
import ec.edu.espe.bookstoreapp.model.Journal;
import ec.edu.espe.bookstoreapp.model.LiteraryGenre;
import ec.edu.espe.bookstoreapp.model.PaymentMethod;
import ec.edu.espe.bookstoreapp.model.Supplier;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Un Registry por cada objeto del sistema. Todos leen y escriben en su propia coleccion de MongoDB:
 * Authors, Editorials, LiteraryGenres, EducationalLevels, PaymentMethods, Customers, Suppliers, Books y Journals.
 */
public final class Registries {
    private Registries() {
    }

    /** Todos los registros, en el orden en que se muestran en el menu. */
    public static List<Registry<?>> all() {
        return List.of(customers(), suppliers(), authors(), editorials(), genres(), levels(), paymentMethods());
    }

    private static String value(Map<String, String> values, String key) {
        String text = values.get(key);
        return text == null ? "" : text.trim();
    }

    private static String dash(String text) {
        return text == null || text.isBlank() ? "-" : text;
    }

    private static <T> Function<String, List<T>> filter(java.util.function.Supplier<List<T>> source,
            Function<T, String[]> fields) {
        return query -> {
            List<T> result = new ArrayList<>();
            for (T item : source.get()) {
                if (item != null && TextSearch.matches(query, fields.apply(item))) {
                    result.add(item);
                }
            }
            return result;
        };
    }

    private static FieldSpec name(String key, String label) {
        return FieldSpec.text(key, label, true, "");
    }

    // ------------------------------------------------------------------ catalogos de nombre

    public static Registry<Author> authors() {
        return new Registry<>("Autores", "autor", new String[]{"ID", "Nombre"},
                List.of(name("name", "Nombre completo")),
                filter(CatalogService::authors, a -> new String[]{a.getName()}),
                a -> new Object[]{a.getIdAuthor(), a.getName()},
                Author::getName,
                v -> CatalogService.registerAuthor(value(v, "name")));
    }

    public static Registry<Editorial> editorials() {
        return new Registry<>("Editoriales", "editorial", new String[]{"ID", "Nombre"},
                List.of(name("name", "Nombre de la editorial")),
                filter(CatalogService::editorials, e -> new String[]{e.getNameEditorial()}),
                e -> new Object[]{e.getIdEditorial(), e.getNameEditorial()},
                Editorial::getNameEditorial,
                v -> CatalogService.registerEditorial(value(v, "name")));
    }

    public static Registry<LiteraryGenre> genres() {
        return new Registry<>("Géneros literarios", "género literario", new String[]{"ID", "Género", "Ubicación"},
                List.of(name("name", "Género"),
                        FieldSpec.text("location", "Ubicación", false, "Ej.: Estante A2")),
                filter(CatalogService::genres, g -> new String[]{g.getLiteraryGenre(), g.getLocation()}),
                g -> new Object[]{g.getIdLiteraryGenre(), g.getLiteraryGenre(), dash(g.getLocation())},
                LiteraryGenre::getLiteraryGenre,
                v -> CatalogService.registerGenre(value(v, "name"), value(v, "location")));
    }

    public static Registry<EducationalLevel> levels() {
        return new Registry<>("Niveles educativos", "nivel educativo", new String[]{"ID", "Nivel"},
                List.of(name("name", "Nivel educativo")),
                filter(CatalogService::levels, l -> new String[]{l.getNameEducationalLevel()}),
                l -> new Object[]{l.getIdLevel(), l.getNameEducationalLevel()},
                EducationalLevel::getNameEducationalLevel,
                v -> CatalogService.registerLevel(value(v, "name")));
    }

    public static Registry<PaymentMethod> paymentMethods() {
        return new Registry<>("Métodos de pago", "método de pago", new String[]{"ID", "Método"},
                List.of(name("name", "Método de pago")),
                filter(CatalogService::paymentMethods, m -> new String[]{m.getNamePaymentMethod()}),
                m -> new Object[]{m.getIdPaymentMethod(), m.getNamePaymentMethod()},
                PaymentMethod::getNamePaymentMethod,
                v -> CatalogService.registerPaymentMethod(value(v, "name")));
    }

    // ------------------------------------------------------------------ personas

    public static Registry<Customer> customers() {
        return new Registry<>("Clientes", "cliente",
                new String[]{"ID", "Nombre", "Cédula/RUC", "Correo", "Teléfono", "Visitas"},
                List.of(name("name", "Nombre completo"),
                        FieldSpec.text("idNumber", "Cédula / RUC", false, "5 a 20 letras o números"),
                        FieldSpec.text("email", "Correo electrónico", false, "nombre@dominio.com"),
                        FieldSpec.text("phone", "Teléfono", false, "0991234567")),
                filter(DataStore::getCustomers,
                        c -> new String[]{c.getName(), c.getIdNumber(), c.getEmail(), c.getPhone()}),
                c -> new Object[]{c.getIdCustomer(), dash(c.getName()), dash(c.getIdNumber()), dash(c.getEmail()),
                    dash(c.getPhone()), c.getVisitHistory() == null ? 0 : c.getVisitHistory().size()},
                c -> c.getName() + (c.getIdNumber() == null ? "" : "  ·  " + c.getIdNumber()),
                v -> CatalogService.registerCustomer(value(v, "name"), value(v, "idNumber"),
                        value(v, "email"), value(v, "phone")));
    }

    public static Registry<Supplier> suppliers() {
        return new Registry<>("Proveedores", "proveedor",
                new String[]{"ID", "Nombre", "RUC", "Teléfono", "Correo", "Dirección"},
                List.of(name("name", "Nombre / razón social"),
                        FieldSpec.text("taxId", "RUC", false, "5 a 20 letras o números"),
                        FieldSpec.text("phone", "Teléfono", false, "022345678"),
                        FieldSpec.text("email", "Correo electrónico", false, "ventas@proveedor.com"),
                        FieldSpec.text("address", "Dirección", false, "")),
                filter(DataStore::getSuppliers,
                        s -> new String[]{s.getNameSupplier(), s.getTaxId(), s.getPhone(), s.getEmail(), s.getAddress()}),
                s -> new Object[]{s.getIdSupplier(), dash(s.getNameSupplier()), dash(s.getTaxId()),
                    dash(s.getPhone()), dash(s.getEmail()), dash(s.getAddress())},
                s -> s.getNameSupplier() + (s.getTaxId() == null ? "" : "  ·  " + s.getTaxId()),
                v -> CatalogService.registerSupplier(value(v, "name"), value(v, "taxId"), value(v, "phone"),
                        value(v, "email"), value(v, "address")));
    }

    // ------------------------------------------------------------------ productos

    private static String number(String text) {
        return text == null ? "" : text.trim().replace(',', '.');
    }

    public static Registry<Book> books() {
        return new Registry<>("Libros", "libro",
                new String[]{"ID", "Título", "Autores", "Editorial", "Categoría", "Precio", "Stock"},
                List.of(name("title", "Título"),
                        FieldSpec.text("authors", "Autor(es)", true, "separe varios con comas"),
                        FieldSpec.text("editorial", "Editorial", true, ""),
                        FieldSpec.text("genre", "Género literario", true, ""),
                        FieldSpec.choice("level", "Nivel educativo", () -> {
                            List<String> names = new ArrayList<>();
                            for (EducationalLevel level : CatalogService.levelsOrDefaults()) {
                                names.add(level.getNameEducationalLevel());
                            }
                            return names;
                        }),
                        FieldSpec.text("price", "Precio de venta ($)", true, "12.50"),
                        FieldSpec.text("stock", "Stock inicial", true, "0"),
                        FieldSpec.choice("state", "Estado", () -> List.of("Nuevo", "Usado"))),
                filter(DataStore::getBooks, b -> new String[]{b.getTitle(), ProductSearch.authors(b),
                    ProductSearch.editorial(b), ProductSearch.category(b), String.valueOf(b.getIdProduct())}),
                b -> new Object[]{b.getIdProduct(), b.getTitle(), ProductSearch.authors(b), ProductSearch.editorial(b),
                    ProductSearch.category(b), String.format("$%.2f", b.getPrice()), b.getStock()},
                Book::getTitle,
                v -> {
                    try {
                        return new BookController().addBook(value(v, "title"), value(v, "authors"),
                                value(v, "editorial"), number(v.get("price")), number(v.get("stock")),
                                value(v, "state"), value(v, "genre"), value(v, "level"));
                    } catch (NumberFormatException ex) {
                        throw new InvalidValueException("Precio y stock deben ser números válidos.");
                    }
                });
    }

    public static Registry<Journal> journals() {
        return new Registry<>("Revistas", "revista",
                new String[]{"ID", "Nombre", "Editorial", "Año", "Precio", "Stock"},
                List.of(name("name", "Nombre de la revista"),
                        FieldSpec.text("editorial", "Editorial", true, ""),
                        FieldSpec.text("year", "Año de publicación", true, "2026"),
                        FieldSpec.text("price", "Precio de venta ($)", true, "4.50"),
                        FieldSpec.text("stock", "Stock inicial", true, "0"),
                        FieldSpec.choice("state", "Estado", () -> List.of("Nuevo", "Usado"))),
                filter(DataStore::getJournals, j -> new String[]{j.getTitle(), ProductSearch.editorial(j),
                    ProductSearch.category(j), String.valueOf(j.getIdProduct())}),
                j -> new Object[]{j.getIdProduct(), j.getTitle(), ProductSearch.editorial(j),
                    ProductSearch.category(j), String.format("$%.2f", j.getPrice()), j.getStock()},
                Journal::getTitle,
                v -> {
                    try {
                        return new JournalController().addJournal(value(v, "name"), value(v, "editorial"),
                                value(v, "year"), number(v.get("price")), number(v.get("stock")), value(v, "state"));
                    } catch (NumberFormatException ex) {
                        throw new InvalidValueException("Año, precio y stock deben ser números válidos.");
                    }
                });
    }
}
