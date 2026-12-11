package ec.edu.espe.bookstoreapp.view;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 * Registro tecnico en logs/bookly0.log (rota a 1 MB, 5 archivos) y manejador de excepciones no capturadas:
 * ningun error queda en silencio y el usuario ve un aviso breve en lugar de una pantalla congelada.
 */
public final class AppLog {
    private static final Logger LOGGER = Logger.getLogger(AppLog.class.getName());
    private static final Path DIRECTORY = Path.of("logs");
    private static boolean initialized;

    private AppLog() {
    }

    /** Texto para los mensajes al usuario. */
    public static String location() {
        return "la carpeta logs";
    }

    public static synchronized void init() {
        if (initialized) {
            return;
        }
        initialized = true;
        System.setProperty("java.util.logging.SimpleFormatter.format",
                "%1$tF %1$tT %4$s %2$s - %5$s%6$s%n");
        try {
            Files.createDirectories(DIRECTORY);
            FileHandler file = new FileHandler(DIRECTORY.resolve("bookly%g.log").toString(), 1_000_000, 5, true);
            file.setFormatter(new SimpleFormatter());
            file.setEncoding("UTF-8");
            Logger.getLogger("").addHandler(file);
        } catch (IOException | SecurityException ex) {
            LOGGER.log(Level.WARNING, "No se pudo crear el archivo de log; se usa solo la consola.", ex);
        }
        // El driver de MongoDB es muy verboso en INFO.
        Logger.getLogger("org.mongodb.driver").setLevel(Level.WARNING);

        Thread.setDefaultUncaughtExceptionHandler((thread, error) -> {
            LOGGER.log(Level.SEVERE, "Excepcion no controlada en el hilo " + thread.getName(), error);
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(null,
                    "Ocurrió un error inesperado. El detalle quedó registrado en " + location() + ".",
                    "Error", JOptionPane.ERROR_MESSAGE));
        });
    }
}
