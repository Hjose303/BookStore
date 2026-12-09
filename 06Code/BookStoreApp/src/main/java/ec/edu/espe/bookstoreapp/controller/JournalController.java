package ec.edu.espe.bookstoreapp.controller;

import ec.edu.espe.bookstoreapp.exception.InvalidValueException;
import ec.edu.espe.bookstoreapp.model.Journal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Objects;

public class JournalController {

    public void addJournal(String name, String editorial, String yearText, String priceText,
            String stockText, String state) throws InvalidValueException {
        if (name.trim().isEmpty() || editorial.trim().isEmpty()) {
            throw new InvalidValueException("Nombre y editorial son obligatorios.");
        }

        int year = Integer.parseInt(yearText.trim());
        Operations.requireInRange(year, 1, LocalDate.now().getYear() + 1, "anio de publicacion");
        float price = Float.parseFloat(priceText.trim());
        Operations.requireNonNegative(price, "precio");
        int stock = Integer.parseInt(stockText.trim());
        Operations.requireInRange(stock, 0, 1000000, "stock inicial");

        Journal journal = Operations.addJournal(DataStore.getJournals(), name.trim(), editorial.trim(),
                LocalDate.of(year, 1, 1), price, stock, state);
        DataStore.saveJournal(journal);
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
