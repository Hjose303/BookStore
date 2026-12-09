package ec.edu.espe.bookstoreapp.model;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

/**
 *
 * @author Julian Olalla, 404 Founders, @ESPE
 */
public class PurchasePdfPersistence {

    private static final Path REPORT_DIRECTORY = Path.of("reports");
    private static final DateTimeFormatter FILE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");

    private static final PDType1Font FONT = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
    private static final PDType1Font FONT_BOLD = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);

    private static final PDRectangle LANDSCAPE = new PDRectangle(
            PDRectangle.A4.getHeight(), PDRectangle.A4.getWidth());
    private static final float MARGIN = 40f;
    private static final float LINE = 15f;
    // Columnas: tipo, codigo, producto, cantidad, precio, subtotal, proveedor, fecha
    private static final float[] COL_X = {40f, 95f, 145f, 380f, 425f, 495f, 565f, 710f};
    private static final String[] HEADERS = {
        "Tipo", "Código", "Producto", "Cant.", "P. compra", "Subtotal", "Proveedor", "Fecha"
    };

    public static Path generatePurchaseReport(List<Purchase> purchases) throws IOException {
        if (purchases == null || purchases.isEmpty()) {
            throw new IllegalArgumentException("La lista de compras no puede estar vacía.");
        }

        Files.createDirectories(REPORT_DIRECTORY);
        Path file = REPORT_DIRECTORY.resolve(
                "reporte_compras_" + LocalDateTime.now().format(FILE_FORMAT) + ".pdf");

        try (PDDocument document = new PDDocument()) {
            Cursor cursor = new Cursor(document);
            cursor.newPage(true);

            float grandTotal = 0f;

            for (Purchase purchase : purchases) {
                if (purchase == null) {
                    continue;
                }
                String supplierName = purchase.getSupplier() != null
                        ? purchase.getSupplier().getNameSupplier() : "Desconocido";
                LocalDate date = purchase.getDate();
                grandTotal += purchase.computeTotal();

                if (purchase.getDetails() == null) {
                    continue;
                }
                for (PurchaseDetail detail : purchase.getDetails()) {
                    if (detail == null) {
                        continue;
                    }
                    if (cursor.y < MARGIN + LINE * 3) {
                        cursor.newPage(false);
                    }

                    Product product = detail.getProduct();
                    String type;
                    String code;
                    String name;
                    if (product instanceof Book) {
                        type = "Libro";
                    } else if (product instanceof Journal) {
                        type = "Revista";
                    } else if (product != null) {
                        type = "Producto";
                    } else {
                        type = "Desconocido";
                    }
                    code = product != null ? String.valueOf(product.getIdProduct()) : "N/A";
                    name = product != null ? product.getTitle() : "Detalle vacío";

                    cursor.row(FONT, new String[]{
                        type,
                        code,
                        fit(name, 40),
                        String.valueOf(detail.getStockPurchase()),
                        "$" + money(detail.getPurchasePrice()),
                        "$" + money(detail.computeSubtotal()),
                        fit(supplierName, 24),
                        date != null ? date.toString() : ""
                    });
                }
            }

            if (cursor.y < MARGIN + LINE * 3) {
                cursor.newPage(false);
            }
            cursor.y -= 4;
            cursor.line();
            cursor.y -= LINE * 1.3f;
            cursor.text(FONT_BOLD, 11, COL_X[0], "TOTAL DE LAS COMPRAS");
            cursor.text(FONT_BOLD, 11, COL_X[5], "$" + money(grandTotal));

            cursor.close();
            document.save(file.toFile());
        }
        return file;
    }

    /**
     * Lleva el control de la pagina actual y de la posicion vertical.
     */
    private static final class Cursor {

        private final PDDocument document;
        private PDPageContentStream out;
        private float y;

        Cursor(PDDocument document) {
            this.document = document;
        }

        void newPage(boolean first) throws IOException {
            close();
            PDPage page = new PDPage(LANDSCAPE);
            document.addPage(page);
            out = new PDPageContentStream(document, page);
            y = page.getMediaBox().getHeight() - MARGIN;

            if (first) {
                text(FONT_BOLD, 16, MARGIN, "REPORTE HISTÓRICO DE COMPRAS - ADQUISICIONES");
                y -= LINE * 1.3f;
                text(FONT, 9, MARGIN, "Generado: "
                        + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
                y -= LINE * 1.8f;
            }
            row(FONT_BOLD, HEADERS);
            y += LINE - 4;
            line();
            y -= LINE;
        }

        void row(PDType1Font font, String[] cells) throws IOException {
            for (int i = 0; i < cells.length; i++) {
                text(font, 9, COL_X[i], cells[i]);
            }
            y -= LINE;
        }

        void text(PDType1Font font, float size, float x, String value) throws IOException {
            out.beginText();
            out.setFont(font, size);
            out.newLineAtOffset(x, y);
            out.showText(sanitize(value));
            out.endText();
        }

        void line() throws IOException {
            out.moveTo(MARGIN, y);
            out.lineTo(LANDSCAPE.getWidth() - MARGIN, y);
            out.stroke();
        }

        void close() throws IOException {
            if (out != null) {
                out.close();
                out = null;
            }
        }
    }

    /**
     * Las fuentes estandar solo soportan WinAnsi: reemplaza caracteres no
     * soportados.
     */
    private static String sanitize(String value) {
        if (value == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(value.length());
        for (char c : value.toCharArray()) {
            sb.append((c >= 32 && c <= 255) ? c : '?');
        }
        return sb.toString();
    }

    private static String fit(String value, int max) {
        if (value == null) {
            return "";
        }
        return value.length() <= max ? value : value.substring(0, max - 3) + "...";
    }

    private static String money(float value) {
        return String.format(Locale.US, "%.2f", value);
    }
}
