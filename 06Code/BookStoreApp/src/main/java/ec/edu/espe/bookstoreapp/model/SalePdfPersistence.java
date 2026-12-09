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
public class SalePdfPersistence {

    private static final Path REPORT_DIRECTORY = Path.of("reports");
    private static final DateTimeFormatter FILE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");

    private static final PDType1Font FONT = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
    private static final PDType1Font FONT_BOLD = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);

    private static final PDRectangle LANDSCAPE = new PDRectangle(
            PDRectangle.A4.getHeight(), PDRectangle.A4.getWidth());
    private static final float MARGIN = 40f;
    private static final float LINE = 15f;
    private static final float[] COL_X = {40f, 100f, 215f, 285f, 365f, 415f, 600f, 650f, 720f};
    private static final String[] HEADERS = {
        "Fecha", "Cliente", "Tipo venta", "Pago", "Tipo", "Producto", "Cant.", "P. unit.", "Subtotal"
    };

    public static Path generateSalesReport(List<Sale> sales) throws IOException {
        if (sales == null || sales.isEmpty()) {
            throw new IllegalArgumentException("La lista de ventas no puede estar vacía.");
        }

        Files.createDirectories(REPORT_DIRECTORY);
        Path file = REPORT_DIRECTORY.resolve(
                "reporte_ventas_" + LocalDateTime.now().format(FILE_FORMAT) + ".pdf");

        try (PDDocument document = new PDDocument()) {
            Cursor cursor = new Cursor(document);
            cursor.newPage(true);

            float grandTotal = 0f;

            for (Sale sale : sales) {
                if (sale == null) {
                    continue;
                }
                LocalDate date = sale.getDate();
                String customerName = sale.getCustomer() != null && sale.getCustomer().getName() != null
                        ? sale.getCustomer().getName() : "Consumidor Final";
                String paymentMethod = sale.getPayment() != null && sale.getPayment().getPaymentMethod() != null
                        ? sale.getPayment().getPaymentMethod().getNamePaymentMethod() : "N/A";
                grandTotal += sale.computeTotal();

                if (sale.getDetails() == null) {
                    continue;
                }
                for (SaleDetail detail : sale.getDetails()) {
                    if (detail == null) {
                        continue;
                    }
                    if (cursor.y < MARGIN + LINE * 3) {
                        cursor.newPage(false);
                    }

                    Product product = detail.getProduct();
                    String type;
                    if (product instanceof Book) {
                        type = "Libro";
                    } else if (product instanceof Journal) {
                        type = "Revista";
                    } else if (product != null) {
                        type = "Producto";
                    } else {
                        type = "Desconocido";
                    }

                    cursor.row(FONT, new String[]{
                        date != null ? date.toString() : "",
                        fit(customerName, 22),
                        fit(sale.getTypeSale(), 12),
                        fit(paymentMethod, 14),
                        type,
                        fit(product != null ? product.getTitle() : "Detalle vacío", 36),
                        String.valueOf(detail.getQuantityProduct()),
                        "$" + money(product != null ? product.getPrice() : 0.0f),
                        "$" + money(detail.computeSubtotal())
                    });
                }
            }

            if (cursor.y < MARGIN + LINE * 3) {
                cursor.newPage(false);
            }
            cursor.y -= 4;
            cursor.line();
            cursor.y -= LINE * 1.3f;
            cursor.text(FONT_BOLD, 11, COL_X[0], "TOTAL DE LAS VENTAS");
            cursor.text(FONT_BOLD, 11, COL_X[8], "$" + money(grandTotal));

            cursor.close();
            document.save(file.toFile());
        }
        return file;
    }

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
                text(FONT_BOLD, 16, MARGIN, "REPORTE HISTÓRICO DE VENTAS");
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
