package ec.edu.espe.bookstoreapp.controller;

import ec.edu.espe.bookstoreapp.model.CatalogMigration;
import ec.edu.espe.bookstoreapp.model.MongoStore;
import java.util.function.Consumer;

public final class StartupController {
    private StartupController() {
    }

    public static void checkConnection() {
        MongoStore.ping();
    }

    public static void prepareData(Consumer<String> progress) {
        if (MongoStore.hasIndexProblems()) {
            progress.accept("Corrigiendo catálogos...");
            CatalogMigration.repairAndReindex();
        }
        progress.accept("Cargando datos...");
        DataStore.load();
    }
}
