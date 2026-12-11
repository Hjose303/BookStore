package ec.edu.espe.bookstoreapp.view;

import ec.edu.espe.bookstoreapp.exception.InvalidValueException;
import java.awt.Component;
import java.io.IOException;
import java.nio.file.Path;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JOptionPane;

final class ReportExporter {
    @FunctionalInterface
    interface Generator {
        Path generate() throws InvalidValueException, IOException;
    }

    private ReportExporter() {
    }

    static void export(Component parent, Logger logger, Generator generator,
            String saveDialogTitle, String dialogTitle, String failureMessage) {
        try {
            Path file = generator.generate();
            FileSaveHelper.saveCopy(parent, file, saveDialogTitle);
        } catch (InvalidValueException ex) {
            JOptionPane.showMessageDialog(parent, ex.getMessage(),
                    dialogTitle, JOptionPane.WARNING_MESSAGE);
        } catch (IOException ex) {
            logger.log(Level.SEVERE, failureMessage, ex);
            JOptionPane.showMessageDialog(parent,
                    failureMessage + ". Revisa permisos y espacio en disco; el detalle quedó en la carpeta logs.",
                    dialogTitle, JOptionPane.ERROR_MESSAGE);
        }
    }
}
