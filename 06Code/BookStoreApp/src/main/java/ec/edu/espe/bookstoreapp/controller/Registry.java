package ec.edu.espe.bookstoreapp.controller;

import ec.edu.espe.bookstoreapp.exception.InvalidValueException;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Descripcion completa de un tipo de objeto para la interfaz: como se busca, como se muestra en una tabla y
 * que formulario se necesita para registrarlo. Con un Registry, la misma pantalla generica sirve para listar,
 * buscar y dar de alta autores, editoriales, clientes, proveedores, libros, etc.
 */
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
