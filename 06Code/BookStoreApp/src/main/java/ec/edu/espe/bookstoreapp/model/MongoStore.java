package ec.edu.espe.bookstoreapp.model;

import com.mongodb.ConnectionString;
import com.mongodb.ErrorCategory;
import com.mongodb.MongoClientSettings;
import com.mongodb.MongoWriteException;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Collation;
import com.mongodb.client.model.CollationStrength;
import com.mongodb.client.model.FindOneAndUpdateOptions;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.Indexes;
import com.mongodb.client.model.Projections;
import com.mongodb.client.model.ReplaceOptions;
import com.mongodb.client.model.ReturnDocument;
import com.mongodb.client.model.Sorts;
import com.mongodb.client.model.Updates;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.bson.Document;
import org.bson.conversions.Bson;

/**
 * Punto unico de acceso a MongoDB.
 *
 * Configuracion por variables de entorno (nada de credenciales en el codigo):
 *   MONGODB_URI       cadena de conexion completa (recomendado), p. ej. mongodb+srv://usuario:clave@cluster/...
 *   MONGODB_PASSWORD  alternativa heredada: solo la clave; se usa con el usuario/cluster por defecto de abajo.
 *   MONGODB_DATABASE  nombre de la base (por defecto "Bookly").
 */
public final class MongoStore {
    private static final Logger LOGGER = Logger.getLogger(MongoStore.class.getName());
    private static final String LEGACY_URI = "mongodb+srv://jaolalla_db_user:%s@cluster0.qzrdwnw.mongodb.net/";
    private static final String DEFAULT_DATABASE = "Bookly";
    private static final String COUNTERS = "Counters";
    private static final Collation CASE_INSENSITIVE = Collation.builder()
            .locale("es").collationStrength(CollationStrength.PRIMARY).build();

    private static MongoClient client;
    private static boolean indexesChecked;

    private MongoStore() {
    }

    private static String databaseName() {
        String name = System.getenv("MONGODB_DATABASE");
        return name == null || name.isBlank() ? DEFAULT_DATABASE : name.trim();
    }

    private static String connectionString() {
        String uri = System.getenv("MONGODB_URI");
        if (uri != null && !uri.isBlank()) {
            return uri.trim();
        }
        String password = System.getenv("MONGODB_PASSWORD");
        if (password == null || password.isBlank()) {
            throw new IllegalStateException(
                    "Falta configurar la conexión: define la variable de entorno MONGODB_URI (o MONGODB_PASSWORD).");
        }
        return LEGACY_URI.formatted(URLEncoder.encode(password, StandardCharsets.UTF_8));
    }

    private static synchronized MongoClient client() {
        if (client == null) {
            ConnectionString uri;
            try {
                uri = new ConnectionString(connectionString());
            } catch (IllegalArgumentException ex) {
                throw new IllegalStateException(
                        "La variable MONGODB_URI no tiene un formato válido (mongodb:// o mongodb+srv://).", ex);
            }
            MongoClientSettings settings = MongoClientSettings.builder()
                    .applyConnectionString(uri)
                    .applyToClusterSettings(b -> b.serverSelectionTimeout(10, TimeUnit.SECONDS))
                    .applyToSocketSettings(b -> b.connectTimeout(10, TimeUnit.SECONDS).readTimeout(15, TimeUnit.SECONDS))
                    .applyToConnectionPoolSettings(b -> b.maxSize(10).minSize(1))
                    .retryWrites(true)
                    .build();
            MongoClient created = MongoClients.create(settings);
            Runtime.getRuntime().addShutdownHook(new Thread(created::close));
            client = created;
        }
        return client;
    }

    /** Comprueba que el servidor responde; util para mostrar un error claro al iniciar la aplicacion. */
    public static void ping() {
        client().getDatabase(databaseName()).runCommand(new Document("ping", 1));
    }

    public static MongoCollection<Document> collection(String name) {
        MongoCollection<Document> target = client().getDatabase(databaseName()).getCollection(name);
        ensureIndexes();
        return target;
    }

    private static MongoCollection<Document> raw(String name) {
        return client().getDatabase(databaseName()).getCollection(name);
    }

    /**
     * Crea los indices una sola vez. Antes se comprueba la conexion: si el servidor no responde se lanza la
     * excepcion de inmediato (antes cada createIndex esperaba el timeout y el error se tragaba, por lo que el
     * inicio de sesion quedaba "Conectando..." varios minutos). Los indices de "nombre unico" pueden fallar si
     * la base ya tiene duplicados: se avisa en el log y se debe ejecutar CatalogMigration.
     */
    private static synchronized void ensureIndexes() {
        if (indexesChecked) {
            return;
        }
        client().getDatabase(databaseName()).runCommand(new Document("ping", 1));
        indexesChecked = true;
        unique("Books", "idProduct");
        unique("Journals", "idProduct");
        unique("Customers", "idCustomer");
        unique("Suppliers", "idSupplier");
        unique("Sales", "idSale");
        unique("SaleDetails", "idDetail");
        unique("Payments", "idPayment");
        unique("Purchases", "idPurchase");
        unique("PurchaseDetails", "idPurchaseDetail");
        unique("Authors", "idAuthor");
        unique("Editorials", "idEditorial");
        unique("LiteraryGenres", "idLiteraryGenre");
        unique("EducationalLevels", "idLevel");
        unique("PaymentMethods", "idPaymentMethod");
        unique("Accounts", "idAdmin");
        uniqueName("Authors", "name");
        uniqueName("Editorials", "nameEditorial");
        uniqueName("LiteraryGenres", "literaryGenre");
        uniqueName("EducationalLevels", "nameEducationalLevel");
        uniqueName("PaymentMethods", "namePaymentMethod");
        uniqueName("Suppliers", "nameSupplier");
        uniqueName("Accounts", "userName");
        plain("Books", "title");
        plain("Journals", "title");
        plain("Sales", "date");
        plain("Purchases", "date");
        plain("Customers", "name");
    }

    private static void unique(String collection, String field) {
        createIndex(collection, Indexes.ascending(field), new IndexOptions().unique(true));
    }

    private static void uniqueName(String collection, String field) {
        createIndex(collection, Indexes.ascending(field),
                new IndexOptions().unique(true).collation(CASE_INSENSITIVE).sparse(true));
    }

    private static void plain(String collection, String field) {
        createIndex(collection, Indexes.ascending(field), new IndexOptions());
    }

    private static void createIndex(String collection, Bson keys, IndexOptions options) {
        try {
            raw(collection).createIndex(keys, options);
        } catch (com.mongodb.MongoTimeoutException | com.mongodb.MongoSocketException ex) {
            indexesChecked = false; // se reintentara en la siguiente operacion
            throw ex;
        } catch (RuntimeException ex) {
            LOGGER.log(Level.WARNING, "No se pudo crear el indice de " + collection + " (" + keys
                    + "). Si hay duplicados, ejecute CatalogMigration.", ex);
        }
    }

    /**
     * Siguiente identificador de una secuencia, atomico en el servidor (no depende de contadores en memoria,
     * asi dos equipos abiertos a la vez no repiten ids). La primera vez se siembra con el maximo existente en
     * las colecciones indicadas como pares {coleccion, campoId}.
     */
    public static int nextId(String sequence, String... collectionAndIdField) {
        MongoCollection<Document> counters = raw(COUNTERS);
        long max = 0;
        for (int i = 0; i + 1 < collectionAndIdField.length; i += 2) {
            Document last = raw(collectionAndIdField[i]).find()
                    .sort(Sorts.descending(collectionAndIdField[i + 1])).limit(1).first();
            if (last != null) {
                max = Math.max(max, integer(last, collectionAndIdField[i + 1]));
            }
        }
        try {
            counters.updateOne(Filters.eq("_id", sequence), Updates.setOnInsert("seq", max),
                    new com.mongodb.client.model.UpdateOptions().upsert(true));
        } catch (MongoWriteException ex) {
            if (ex.getError().getCategory() != ErrorCategory.DUPLICATE_KEY) {
                throw ex;
            }
        }
        Document updated = counters.findOneAndUpdate(Filters.eq("_id", sequence), Updates.inc("seq", 1),
                new FindOneAndUpdateOptions().returnDocument(ReturnDocument.AFTER));
        return updated == null ? 1 : integer(updated, "seq");
    }

    /**
     * Suma (o resta) a un campo numerico de forma atomica en el servidor. Si delta es negativo solo se aplica
     * cuando el valor actual alcanza (por ejemplo, no deja el stock bajo cero). Devuelve false si no se aplico.
     */
    public static boolean adjust(String collection, String idField, int id, String field, int delta) {
        Bson filter = delta < 0
                ? Filters.and(Filters.eq(idField, id), Filters.gte(field, -delta))
                : Filters.eq(idField, id);
        return collection(collection).updateOne(filter, Updates.inc(field, delta)).getMatchedCount() > 0;
    }

    /** Busca por igualdad de texto sin distinguir mayusculas ni tildes. */
    public static Document findByName(String collection, String field, String value) {
        return collection(collection).find(Filters.eq(field, value)).collation(CASE_INSENSITIVE).first();
    }

    public static boolean isDuplicateKey(RuntimeException ex) {
        return ex instanceof MongoWriteException write && write.getError().getCategory() == ErrorCategory.DUPLICATE_KEY;
    }

    public static ArrayList<Document> find(String collection, String idField, Bson filter) {
        ArrayList<Document> documents = new ArrayList<>();
        for (Document document : collection(collection).find(filter).sort(Sorts.ascending(idField))) {
            documents.add(document);
        }
        return documents;
    }

    public static ArrayList<Document> findAll(String collection, String idField) {
        ArrayList<Document> documents = new ArrayList<>();
        for (Document document : collection(collection).find().sort(Sorts.ascending(idField))) {
            documents.add(document);
        }
        return documents;
    }

    public static ArrayList<Document> findByIds(String collection, String idField, Collection<Integer> ids) {
        ArrayList<Document> documents = new ArrayList<>();
        if (ids.isEmpty()) {
            return documents;
        }
        for (Document document : collection(collection).find(Filters.in(idField, ids)).sort(Sorts.ascending(idField))) {
            documents.add(document);
        }
        return documents;
    }

    public static boolean isEmpty(String collection) {
        return collection(collection).countDocuments() == 0;
    }

    public static void upsert(String collection, String idField, int id, Document document) {
        collection(collection).replaceOne(Filters.eq(idField, id), document, new ReplaceOptions().upsert(true));
    }

    public static void replaceAll(String collection, List<Document> documents) {
        MongoCollection<Document> target = collection(collection);
        List<Object> previous = new ArrayList<>();
        for (Document old : target.find().projection(Projections.include("_id"))) {
            previous.add(old.get("_id"));
        }
        if (!documents.isEmpty()) {
            target.insertMany(documents);
        }
        if (!previous.isEmpty()) {
            target.deleteMany(Filters.in("_id", previous));
        }
    }

    /**
     * Lectores tolerantes: los documentos editados a mano (Atlas/Compass) o importados pueden traer numeros
     * como Int64/Double/String o fechas como Date. Antes un solo dato con otro tipo lanzaba ClassCastException
     * al cargar los datos y el inicio de sesion fallaba con un "error inesperado".
     */
    private static Integer toInteger(Object value) {
        if (value instanceof Number number) {
            return number.intValue();
        }
        if (value instanceof String text && !text.isBlank()) {
            try {
                return (int) Double.parseDouble(text.trim());
            } catch (NumberFormatException ex) {
                LOGGER.log(Level.WARNING, "Valor numerico no valido en MongoDB: {0}", text);
            }
        }
        return null;
    }

    public static Integer reference(Document document, String key) {
        return toInteger(document.get(key));
    }

    public static void collect(Collection<Integer> target, Document document, String key) {
        Integer value = reference(document, key);
        if (value != null) {
            target.add(value);
        }
    }

    public static int integer(Document document, String key) {
        Integer value = reference(document, key);
        return value == null ? 0 : value;
    }

    public static float decimal(Document document, String key) {
        Object value = document.get(key);
        if (value instanceof Number number) {
            return number.floatValue();
        }
        if (value instanceof String text && !text.isBlank()) {
            try {
                return Float.parseFloat(text.trim().replace(',', '.'));
            } catch (NumberFormatException ex) {
                LOGGER.log(Level.WARNING, "Valor decimal no valido en MongoDB ({0}): {1}", new Object[]{key, text});
            }
        }
        return 0.0f;
    }

    public static String text(Document document, String key) {
        Object value = document.get(key);
        return value == null ? null : value.toString();
    }

    public static LocalDate date(Document document, String key) {
        return toDate(document.get(key));
    }

    private static LocalDate toDate(Object value) {
        if (value instanceof java.util.Date date) {
            return date.toInstant().atZone(java.time.ZoneOffset.UTC).toLocalDate();
        }
        if (value instanceof String text && !text.isBlank()) {
            try {
                return LocalDate.parse(text.trim().length() > 10 ? text.trim().substring(0, 10) : text.trim());
            } catch (java.time.format.DateTimeParseException ex) {
                LOGGER.log(Level.WARNING, "Fecha no valida en MongoDB: {0}", text);
            }
        }
        return null;
    }

    public static List<Integer> ids(Document document, String key) {
        List<Integer> result = new ArrayList<>();
        if (document.get(key) instanceof List<?> values) {
            for (Object value : values) {
                Integer id = toInteger(value);
                if (id != null) {
                    result.add(id);
                }
            }
        }
        return result;
    }

    public static List<LocalDate> dates(Document document, String key) {
        List<LocalDate> result = new ArrayList<>();
        if (document.get(key) instanceof List<?> values) {
            for (Object value : values) {
                LocalDate date = toDate(value);
                if (date != null) {
                    result.add(date);
                }
            }
        }
        return result;
    }

    /** Subdocumentos embebidos (composicion del diagrama: detalles de venta/compra y pago). */
    public static List<Document> documents(Document document, String key) {
        List<Document> result = new ArrayList<>();
        if (document.get(key) instanceof List<?> values) {
            for (Object value : values) {
                if (value instanceof Document child) {
                    result.add(child);
                }
            }
        }
        return result;
    }

    public static Document document(Document document, String key) {
        return document.get(key) instanceof Document child ? child : null;
    }

    /** Agrega un valor a un arreglo sin reescribir el resto del documento. */
    public static void push(String collection, String idField, int id, String field, Object value) {
        collection(collection).updateOne(Filters.eq(idField, id), Updates.push(field, value));
    }

    public static double number(float value) {
        return Double.parseDouble(Float.toString(value));
    }

    public static String format(LocalDate date) {
        return date == null ? null : date.toString();
    }

    public static <T> T lookup(Map<Integer, T> items, Integer id) {
        return id == null ? null : items.get(id);
    }
}
