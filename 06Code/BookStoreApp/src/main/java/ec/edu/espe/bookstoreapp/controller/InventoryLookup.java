package ec.edu.espe.bookstoreapp.controller;

import ec.edu.espe.bookstoreapp.exception.EmptyInventoryException;
import ec.edu.espe.bookstoreapp.exception.InvalidValueException;
import ec.edu.espe.bookstoreapp.model.Product;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

final class InventoryLookup {
    private InventoryLookup() {
    }

    static List<? extends Product> inventory(boolean books) {
        return books ? DataStore.getBooks() : DataStore.getJournals();
    }

    static ArrayList<String> labels(boolean books, Function<Product, String> labeler) {
        ArrayList<String> labels = new ArrayList<>();
        for (Product product : inventory(books)) {
            if (product != null) {
                labels.add(labeler.apply(product));
            }
        }
        return labels;
    }

    static List<? extends Product> requireSelectable(boolean books, int index)
            throws EmptyInventoryException, InvalidValueException {
        List<? extends Product> inventory = inventory(books);
        Operations.requireNonEmptyInventory(inventory, books ? "libros" : "revistas");
        Operations.requireValidIndex(index, inventory.size(), "producto");
        return inventory;
    }

    static Product pick(List<? extends Product> inventory, int index) throws InvalidValueException {
        Product selected = inventory.get(index);
        if (selected == null) {
            throw new InvalidValueException("El producto seleccionado no es valido.");
        }
        return selected;
    }

    static void requireRow(int row, int size, String message) throws InvalidValueException {
        if (row < 0 || row >= size) {
            throw new InvalidValueException(message);
        }
    }
}
