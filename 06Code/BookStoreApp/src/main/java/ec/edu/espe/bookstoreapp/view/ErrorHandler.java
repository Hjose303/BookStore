package ec.edu.espe.bookstoreapp.view;

import com.mongodb.MongoException;
import com.mongodb.MongoSecurityException;
import com.mongodb.MongoSocketException;
import com.mongodb.MongoTimeoutException;
import ec.edu.espe.bookstoreapp.exception.EmptyInventoryException;
import ec.edu.espe.bookstoreapp.exception.InvalidValueException;
import ec.edu.espe.bookstoreapp.model.MongoStore;
import java.awt.Component;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.util.concurrent.ExecutionException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JOptionPane;

/**
 * Traduce excepciones a mensajes claros para el usuario y deja el detalle tecnico en el log
 * (carpeta logs/). Los errores de validacion se muestran tal cual y no se registran como fallos.
 * Nunca se muestran trazas ni mensajes internos del driver.
 */
public final class ErrorHandler {
    private static final Logger LOGGER = Logger.getLogger(ErrorHandler.class.getName());

    private ErrorHandler() {
    }

    /** Quita los envoltorios de SwingWorker / reflexion para llegar a la causa real. */
    public static Throwable unwrap(Throwable error) {
        Throwable current = error;
        while (current.getCause() != null && (current instanceof ExecutionException
                || current instanceof InvocationTargetException
                || (current instanceof IllegalStateException && current.getCause() instanceof InvalidValueException))) {
            current = current.getCause();
        }
        return current;
    }

    public static boolean isValidation(Throwable error) {
        Throwable cause = unwrap(error);
        return cause instanceof InvalidValueException || cause instanceof EmptyInventoryException
                || cause instanceof IllegalArgumentException; // incluye NumberFormatException
    }

    /** Mensaje para el usuario; registra el detalle tecnico salvo en errores de validacion. */
    public static String userMessage(String action, Throwable error) {
        Throwable cause = unwrap(error);
        if (cause instanceof InvalidValueException || cause instanceof EmptyInventoryException) {
            return cause.getMessage();
        }
        if (cause instanceof NumberFormatException) {
            return "Revisa los campos numéricos: usa solo números (decimales con punto o coma).";
        }
        if (cause instanceof IllegalArgumentException && cause.getMessage() != null) {
            return cause.getMessage(); // validaciones escritas por la aplicacion
        }
        LOGGER.log(Level.SEVERE, action, cause);
        if (cause instanceof MongoSecurityException) {
            return "La base de datos rechazó las credenciales. Revisa el usuario y la clave en MONGODB_URI.";
        }
        if (cause instanceof MongoTimeoutException || cause instanceof MongoSocketException) {
            return "Sin conexión con la base de datos. Revisa tu internet e inténtalo de nuevo.";
        }
        if (cause instanceof RuntimeException runtime && MongoStore.isDuplicateKey(runtime)) {
            return "Ese registro ya existe.";
        }
        if (cause instanceof MongoException) {
            return "La base de datos no pudo completar la operación. Inténtalo de nuevo.";
        }
        if (cause instanceof IllegalStateException && cause.getMessage() != null) {
            return cause.getMessage(); // mensajes de configuracion o de negocio escritos por la aplicacion
        }
        if (cause instanceof IOException) {
            return "No se pudo leer o escribir el archivo. Revisa permisos y espacio en disco.";
        }
        return "Ocurrió un error inesperado. El detalle quedó registrado en " + AppLog.location() + ".";
    }

    /** Muestra un dialogo: advertencia para validaciones, error para fallos tecnicos. */
    public static void show(Component parent, String title, String action, Throwable error) {
        String message = userMessage(action, error);
        int type = isValidation(error) ? JOptionPane.WARNING_MESSAGE : JOptionPane.ERROR_MESSAGE;
        JOptionPane.showMessageDialog(parent, message, title, type);
    }
}
