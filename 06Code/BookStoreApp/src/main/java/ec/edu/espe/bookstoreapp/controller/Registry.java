package ec.edu.espe.bookstoreapp.controller;

import ec.edu.espe.bookstoreapp.exception.InvalidValueException;
import java.util.List;
import java.util.Map;
import java.util.function.Function;


public record Registry<T>(
        String title,
        String singular,
        String[] columns,
        List<FieldSpec> fields,
        Function<String, List<T>> search,
        Function<T, Object[]> row,
        Function<T, String> label,
        Creator<T> creator) {

    @FunctionalInterface
    public interface Creator<T> {
        T create(Map<String, String> values) throws InvalidValueException;
    }
}
