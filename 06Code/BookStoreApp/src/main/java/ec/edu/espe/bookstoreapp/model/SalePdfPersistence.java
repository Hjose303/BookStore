package ec.edu.espe.bookstoreapp.model;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import org.apache.pdfbox.pdmodel.PDDocument;

import static ec.edu.espe.bookstoreapp.model.PdfReportCursor.LINE;
import static ec.edu.espe.bookstoreapp.model.PdfReportCursor.MARGIN;
import static ec.edu.espe.bookstoreapp.model.PdfSupport.FONT;
import static ec.edu.espe.bookstoreapp.model.PdfSupport.FONT_BOLD;
import static ec.edu.espe.bookstoreapp.model.ReportFormat.fit;
import static ec.edu.espe.bookstoreapp.model.ReportFormat.money;

public class SalePdfPersistence {
    private static final Path REPORT_DIRECTORY = AppPaths.dir("reports");
    private static final float[] COL_X = {40f, 100f, 215f, 285f, 365f, 415f, 600f, 650f, 720f};
    private static final String TITLE = "REPORTE DE VENTAS";
    private static final String[] HEADERS = {
        "Fecha", "Cliente", "Tipo venta", "Pago", "Tipo", "Producto", "Cant.", "P. unit.", "Subtotal"
    };

    public static Path generateSalesReport(List<Sale> sales) throws IOException {
        return generateSalesReport(sales, null, null);
    }

    public static Path generateSalesReport(List<Sale> sales, LocalDate from, LocalDate to) throws IOException {
        if (sales == null || sales.isEmpty()) {
            throw new IllegalArgumentException("La lista de ventas no puede estar vacía.");
        }

        Files.createDirectories(REPORT_DIRECTORY);
        Path file = REPORT_DIRECTORY.resolve(
                "reporte_ventas_" + ReportFormat.fileTimestamp() + ".pdf");

        try (PDDocument document = new PDDocument()) {
            PdfReportCursor cursor = new PdfReportCursor(document, TITLE, ReportFormat.period(from, to), HEADERS, COL_X);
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
                    String type = ReportFormat.productType(product);

                    cursor.row(FONT, new String[]{
                        date != null ? date.toString() : "",
                        fit(customerName, 22),
                        fit(sale.getTypeSale(), 12),
                        fit(paymentMethod, 14),
                        type,
                        fit(product != null ? product.getTitle() : "Detalle vacío", 36),
                        String.valueOf(detail.getQuantityProduct()),
                        "$" + money(detail.getUnitPrice()),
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
}
