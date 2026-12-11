package ec.edu.espe.bookstoreapp.controller;

import java.util.List;
import java.util.function.Supplier;

/** Un campo de un formulario de registro: texto libre o lista de opciones (que puede venir de la base de datos). */
public record FieldSpec(String key, String label, boolean required, String hint, Supplier<List<String>> options) {

    public static FieldSpec text(String key, String label, boolean required, String hint) {
        return new FieldSpec(key, label, required, hint, null);
    }

    public static FieldSpec choice(String key, String label, Supplier<List<String>> options) {
        return new FieldSpec(key, label, true, "", options);
    }

    public boolean isChoice() {
        return options != null;
    }
}
