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

public class PurchasePdfPersistence {
    private static final Path REPORT_DIRECTORY = AppPaths.dir("reports");
    private static final float[] COL_X = {40f, 95f, 145f, 380f, 425f, 495f, 565f, 710f};
    private static final String TITLE = "REPORTE DE COMPRAS - ADQUISICIONES";
    private static final String[] HEADERS = {
        "Tipo", "Código", "Producto", "Cant.", "P. compra", "Subtotal", "Proveedor", "Fecha"
    };

    public static Path generatePurchaseReport(List<Purchase> purchases) throws IOException {
        return generatePurchaseReport(purchases, null, null);
    }

    public static Path generatePurchaseReport(List<Purchase> purchases, LocalDate from, LocalDate to)
            throws IOException {
        if (purchases == null || purchases.isEmpty()) {
            throw new IllegalArgumentException("La lista de compras no puede estar vacía.");
        }

        Files.createDirectories(REPORT_DIRECTORY);
        Path file = REPORT_DIRECTORY.resolve(
                "reporte_compras_" + ReportFormat.fileTimestamp() + ".pdf");

        try (PDDocument document = new PDDocument()) {
            PdfReportCursor cursor = new PdfReportCursor(document, TITLE, ReportFormat.period(from, to), HEADERS, COL_X);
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
                    String type = ReportFormat.productType(product);
                    String code = product != null ? String.valueOf(product.getIdProduct()) : "N/A";
                    String name = product != null ? product.getTitle() : "Detalle vacío";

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
}
