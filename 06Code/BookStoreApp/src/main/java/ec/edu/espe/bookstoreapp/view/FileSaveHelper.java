package ec.edu.espe.bookstoreapp.view;

import java.awt.Component;
import java.awt.Image;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 *
 * @author Julian Olalla, 404 Founders, @ESPE
 */
public class FileSaveHelper {
    
    private static final String SUCCESS_ICON_PATH = "/images/SuccessIcon.png";
    private static final int SUCCESS_ICON_WIDTH = 64;
    
    /**
     * @return la ruta elegida, o null si el usuario cancelo o hubo un error
     */
    public static Path saveCopy(Component parent, Path source, String dialogTitle) {
        if (source == null || !Files.exists(source)) {
            JOptionPane.showMessageDialog(parent,
                    "No se encontró el archivo generado para guardar.",
                    "Error al guardar", JOptionPane.ERROR_MESSAGE);
            return null;
        }

        String name = source.getFileName().toString();
        int dot = name.lastIndexOf('.');
        String ext = dot >= 0 ? name.substring(dot + 1) : "";

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle(dialogTitle);
        chooser.setSelectedFile(new File(chooser.getCurrentDirectory(), name));
        if (!ext.isEmpty()) {
            chooser.setFileFilter(new FileNameExtensionFilter(
                    ext.toUpperCase() + " (*." + ext + ")", ext));
        }

        if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return null; // el usuario cancelo
        }

        File target = chooser.getSelectedFile();
        if (!ext.isEmpty() && !target.getName().toLowerCase().endsWith("." + ext.toLowerCase())) {
            target = new File(target.getParentFile(), target.getName() + "." + ext);
        }

        if (target.exists()) {
            int answer = JOptionPane.showConfirmDialog(parent,
                    "El archivo ya existe. ¿Desea reemplazarlo?",
                    "Confirmar", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (answer != JOptionPane.YES_OPTION) {
                return null;
            }
        }

        try {
            Files.copy(source, target.toPath(), StandardCopyOption.REPLACE_EXISTING);                        
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(parent,
                    "No se pudo guardar el archivo: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }
        
        JOptionPane.showMessageDialog(parent,
                "Archivo guardado correctamente en:\n" + target.getAbsolutePath(),
                "Guardado exitoso", JOptionPane.INFORMATION_MESSAGE, loadSuccessIcon());
        return target.toPath();
    }
    
    private static Icon loadSuccessIcon() {
        URL url = FileSaveHelper.class.getResource(SUCCESS_ICON_PATH);
        if (url == null) {
            return null;
        }
        ImageIcon original = new ImageIcon(url);
        if (original.getIconWidth() <= 0) {
            return null;
        }
        int height = Math.max(1, original.getIconHeight() * SUCCESS_ICON_WIDTH / original.getIconWidth());
        Image scaled = original.getImage().getScaledInstance(SUCCESS_ICON_WIDTH, height, Image.SCALE_SMOOTH);
        return new ImageIcon(scaled);
    }
}
