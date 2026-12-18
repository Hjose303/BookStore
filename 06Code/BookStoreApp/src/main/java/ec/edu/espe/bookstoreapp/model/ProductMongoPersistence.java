package ec.edu.espe.bookstoreapp.model;

public final class ProductMongoPersistence {
    private static final String SEQUENCE = "Products";

    private ProductMongoPersistence() {
    }

    public static int nextId() {
        return MongoStore.nextId(SEQUENCE,
                BookMongoPersistence.COLLECTION, BookMongoPersistence.ID_FIELD,
                JournalMongoPersistence.COLLECTION, JournalMongoPersistence.ID_FIELD);
    }
}
