package ec.edu.espe.bookstoreapp.model;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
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
public class InvoicePdfPersistence {

    private static final Path INVOICE_DIRECTORY = Path.of("invoices");
    private static final DateTimeFormatter FILE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");

    private static final PDType1Font FONT = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
    private static final PDType1Font FONT_BOLD = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);

    private static final float MARGIN = 50f;
    private static final float LINE = 16f;
    // Columnas de la tabla: tipo, producto, cantidad, precio, subtotal
    private static final float[] COL_X = {MARGIN, 120f, 340f, 400f, 480f};

    public static Path generateInvoice(Sale sale) throws IOException {
        if (sale == null) {
            throw new IllegalArgumentException("La venta no puede ser null.");
        }
        if (sale.getDetails() == null || sale.getDetails().isEmpty()) {
            throw new IllegalArgumentException("No se puede generar una factura sin productos.");
        }
        if (sale.getPayment() == null) {
            throw new IllegalArgumentException("La venta todavía no tiene un pago registrado.");
        }

        Files.createDirectories(INVOICE_DIRECTORY);
        Path file = INVOICE_DIRECTORY.resolve("factura_" + sale.getIdSale() + "_"
                + LocalDateTime.now().format(FILE_FORMAT) + ".pdf");

        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);
            PDPageContentStream out = new PDPageContentStream(document, page);
            float y = page.getMediaBox().getHeight() - MARGIN;

            try {
                text(out, FONT_BOLD, 18, MARGIN, y, "LIBRERIA OLIVO CULTURAL");
                y -= LINE * 1.8f;
                text(out, FONT_BOLD, 12, MARGIN, y, "Comprobante de venta #" + sale.getIdSale());
                y -= LINE * 1.5f;

                String customerName = sale.getCustomer() != null && sale.getCustomer().getName() != null
                        ? sale.getCustomer().getName() : "Consumidor Final";
                String method = sale.getPayment().getPaymentMethod() != null
                        ? sale.getPayment().getPaymentMethod().getNamePaymentMethod() : "No especificado";

                y = labelValue(out, y, "Fecha:", sale.getDate() != null ? sale.getDate().toString() : "");
                y = labelValue(out, y, "Cliente:", customerName);
                y = labelValue(out, y, "Tipo de venta:", sale.getTypeSale());
                y = labelValue(out, y, "Método de pago:", method);
                y -= LINE;

                text(out, FONT_BOLD, 10, COL_X[0], y, "Tipo");
                text(out, FONT_BOLD, 10, COL_X[1], y, "Producto");
                text(out, FONT_BOLD, 10, COL_X[2], y, "Cant.");
                text(out, FONT_BOLD, 10, COL_X[3], y, "P. unit.");
                text(out, FONT_BOLD, 10, COL_X[4], y, "Subtotal");
                y -= 4;
                line(out, y);
                y -= LINE;

                for (SaleDetail detail : sale.getDetails()) {
                    if (detail == null || detail.getProduct() == null) {
                        throw new IllegalArgumentException("Hay un detalle sin producto asociado.");
                    }
                    // Nueva pagina si no queda espacio para la fila y los totales
                    if (y < MARGIN + LINE * 6) {
                        out.close();
                        page = new PDPage(PDRectangle.A4);
                        document.addPage(page);
                        out = new PDPageContentStream(document, page);
                        y = page.getMediaBox().getHeight() - MARGIN;
                    }
                    Product product = detail.getProduct();
                    String type = product instanceof Book ? "Libro"
                            : product instanceof Journal ? "Revista" : "Producto";

                    text(out, FONT, 10, COL_X[0], y, type);
                    text(out, FONT, 10, COL_X[1], y, fit(product.getTitle(), 38));
                    text(out, FONT, 10, COL_X[2], y, String.valueOf(detail.getQuantityProduct()));
                    text(out, FONT, 10, COL_X[3], y, "$" + money(product.getPrice()));
                    text(out, FONT, 10, COL_X[4], y, "$" + money(detail.computeSubtotal()));
                    y -= LINE;
                }

                y -= 2;
                line(out, y);
                y -= LINE * 1.3f;

                float total = sale.computeTotal();
                float received = sale.getPayment().getAmountPayment();
                text(out, FONT_BOLD, 12, COL_X[3] - 60, y, "TOTAL:");
                text(out, FONT_BOLD, 12, COL_X[4], y, "$" + money(total));
                y -= LINE * 1.2f;
                text(out, FONT, 10, COL_X[3] - 60, y, "Monto recibido:");
                text(out, FONT, 10, COL_X[4], y, "$" + money(received));
                y -= LINE;
                text(out, FONT, 10, COL_X[3] - 60, y, "Cambio:");
                text(out, FONT, 10, COL_X[4], y, "$" + money(received - total));
                y -= LINE * 2;

                if (sale.getFooterNote() != null && !sale.getFooterNote().isBlank()) {
                    text(out, FONT, 10, MARGIN, y, fit(sale.getFooterNote(), 90));
                }
            } finally {
                out.close();
            }

            document.save(file.toFile());
        }
        return file;
    }

    private static float labelValue(PDPageContentStream out, float y, String label, String value) throws IOException {
        text(out, FONT_BOLD, 10, MARGIN, y, label);
        text(out, FONT, 10, MARGIN + 95, y, fit(value, 80));
        return y - LINE;
    }

    private static void text(PDPageContentStream out, PDType1Font font, float size, float x, float y, String value)
            throws IOException {
        out.beginText();
        out.setFont(font, size);
        out.newLineAtOffset(x, y);
        out.showText(sanitize(value));
        out.endText();
    }

    private static void line(PDPageContentStream out, float y) throws IOException {
        out.moveTo(MARGIN, y);
        out.lineTo(PDRectangle.A4.getWidth() - MARGIN, y);
        out.stroke();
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
