package ec.edu.espe.bookstoreapp.model;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.QuoteMode;

/**
 * 
 *
 * @author Nestor Olivo 404 Founders, @ESPE
 */
public class PurchaseCsvPersistence {

    private static final Path REPORT_DIRECTORY = Path.of("reports");
    private static final DateTimeFormatter FILE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");

    private static final CSVFormat EXCEL_SEMICOLON_FORMAT = CSVFormat.DEFAULT.builder()
            .setDelimiter(';')
            .setQuote('"')
            .setQuoteMode(QuoteMode.ALL_NON_NULL)
            .setRecordSeparator("\r\n")
            .build();

    public static Path generatePurchaseReport(List<Purchase> purchases) throws IOException {
        if (purchases == null || purchases.isEmpty()) {
            throw new IllegalArgumentException("La lista de compras no puede estar vacía.");
        }

        Files.createDirectories(REPORT_DIRECTORY);

        String fileName = "reporte_compras_" + LocalDateTime.now().format(FILE_FORMAT) + ".csv";
        Path file = REPORT_DIRECTORY.resolve(fileName);

        try (BufferedWriter writer = Files.newBufferedWriter(
                file,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE_NEW,
                StandardOpenOption.WRITE)) {

            writer.write('\uFEFF');
            writer.write("sep=;");
            writer.newLine();

            try (CSVPrinter printer = new CSVPrinter(writer, EXCEL_SEMICOLON_FORMAT)) {
                printer.printRecord("REPORTE HISTORICO DE COMPRAS - ADQUISICIONES");
                printer.println();

                printer.printRecord(
                        "Tipo de Producto",
                        "Codigo",
                        "Producto",
                        "Cantidad",
                        "Precio de Compra",
                        "Subtotal",
                        "Proveedor",
                        "Fecha Compra"
                );

                float grandTotalPurchases = 0.0f;

                for (Purchase purchase : purchases) {
                    if (purchase == null) {
                        continue;
                    }

                    String supplierName = purchase.getSupplier() != null
                            ? purchase.getSupplier().getNameSupplier()
                            : "Desconocido";
                    LocalDate purchaseDate = purchase.getDate();
                    grandTotalPurchases += purchase.computeTotal();

                    if (purchase.getDetails() != null) {
                        for (PurchaseDetail detail : purchase.getDetails()) {
                            if (detail == null) {
                                continue;
                            }

                            Product product = detail.getProduct();
                            String productType;
                            String productCode;
                            String productName;

                            if (product instanceof Book book) {
                                productType = "Libro";
                                productCode = String.valueOf(book.getIdProduct());
                                productName = book.getTitle();
                            } else if (product instanceof Journal journal) {
                                productType = "Revista";
                                productCode = String.valueOf(journal.getIdProduct());
                                productName = journal.getTitle();
                            } else if (product != null) {
                                productType = "Producto";
                                productCode = String.valueOf(product.getIdProduct());
                                productName = product.getTitle();
                            } else {
                                productType = "Desconocido";
                                productCode = "N/A";
                                productName = "Detalle vacío";
                            }

                            printer.printRecord(
                                    productType,
                                    productCode,
                                    productName,
                                    detail.getStockPurchase(),
                                    money(detail.getPurchasePrice()),
                                    money(detail.computeSubtotal()),
                                    supplierName,
                                    purchaseDate != null ? purchaseDate.toString() : ""
                            );
                        }
                    }
                }

                printer.println();
                printer.printRecord(
                        "TOTAL DE LAS COMPRAS",
                        "",
                        "",
                        "",
                        "",
                        money(grandTotalPurchases),
                        "",
                        ""
                );
            }
        }

        return file;
    }

    private static String money(float value) {
        return String.format(Locale.US, "%.2f", value);
    }
}