package ec.edu.espe.bookstoreapp.controller;

import ec.edu.espe.bookstoreapp.exception.InvalidValueException;
import ec.edu.espe.bookstoreapp.model.Journal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Objects;

public class JournalController {
    public Journal addJournal(String name, String editorial, String yearText, String priceText,
            String stockText, String state) throws InvalidValueException {
        if (name.trim().isEmpty() || editorial.trim().isEmpty()) {
            throw new InvalidValueException("Completa nombre y editorial.");
        }

        int year = Integer.parseInt(yearText.trim());
        Operations.requireInRange(year, 1900, LocalDate.now().getYear() + 1, "año de publicación");
        float price = Float.parseFloat(priceText.trim().replace(',', '.'));
        Operations.requireNonNegative(price, "precio");
        int stock = Integer.parseInt(stockText.trim());
        Operations.requireInRange(stock, 0, 1000000, "stock inicial");

        ArrayList<Journal> inventory = DataStore.getJournals();
        for (Journal existing : inventory) {
            if (existing != null && BookController.sameText(existing.getTitle(), name)
                    && existing.getEditorial() != null
                    && BookController.sameText(existing.getEditorial().getNameEditorial(), editorial)
                    && existing.getYearOfPublication() != null && existing.getYearOfPublication().getYear() == year
                    && BookController.sameText(existing.getState(), state)) {
                throw new InvalidValueException("Esa revista ya existe (ID " + existing.getIdProduct()
                        + "). Para sumar unidades, registra una compra.");
            }
        }
        Journal journal = Operations.addJournal(inventory, name.trim(), editorial.trim(),
                LocalDate.of(year, 1, 1), price, stock, state);
        try {
            journal.setEditorial(CatalogService.getOrCreateEditorial(editorial));
            journal.setIdProduct(CatalogService.nextProductId());
            DataStore.saveJournal(journal);
        } catch (RuntimeException | InvalidValueException ex) {
            inventory.remove(journal);
            throw ex;
        }
        return journal;
    }

    public ArrayList<Journal> search(String title) {
        ArrayList<Journal> safeAll = new ArrayList<>(DataStore.getJournals());
        safeAll.removeIf(Objects::isNull);

        String query = title.trim();
        ArrayList<Journal> result = query.isEmpty()
                ? new ArrayList<>(safeAll)
                : Operations.searchJournalByTitle(query, safeAll);
        result.removeIf(Objects::isNull);
        return result;
    }

    public int countJournals() {
        return (int) DataStore.getJournals().stream().filter(Objects::nonNull).count();
    }
}
