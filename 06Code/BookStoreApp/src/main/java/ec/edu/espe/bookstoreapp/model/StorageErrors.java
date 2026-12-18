package ec.edu.espe.bookstoreapp.model;

import com.mongodb.MongoException;
import com.mongodb.MongoSecurityException;
import com.mongodb.MongoSocketException;
import com.mongodb.MongoTimeoutException;

public final class StorageErrors {
    private StorageErrors() {
    }

    public static boolean isDuplicateKey(Throwable error) {
        return error instanceof RuntimeException runtime && MongoStore.isDuplicateKey(runtime);
    }

    public static boolean isConnectionFailure(Throwable error) {
        return error instanceof MongoTimeoutException || error instanceof MongoSocketException;
    }

    public static boolean isAuthenticationFailure(Throwable error) {
        return error instanceof MongoSecurityException;
    }

    public static boolean isStorageFailure(Throwable error) {
        return error instanceof MongoException;
    }
}
