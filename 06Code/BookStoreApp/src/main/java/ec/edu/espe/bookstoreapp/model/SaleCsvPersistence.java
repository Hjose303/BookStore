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
 * @author Julian Olalla, 404 Founders, @ESPE
 */
public class SaleCsvPersistence {

    private static final Path REPORT_DIRECTORY = Path.of("reports");
    private static final DateTimeFormatter FILE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");

    private static final CSVFormat EXCEL_SEMICOLON_FORMAT = CSVFormat.DEFAULT.builder()
            .setDelimiter(';')
            .setQuote('"')
            .setQuoteMode(QuoteMode.ALL_NON_NULL)
            .setRecordSeparator("\r\n")
            .build();

    public static Path generateSalesReport(List<Sale> sales) throws IOException {
        if (sales == null || sales.isEmpty()) {
            throw new IllegalArgumentException("La lista de ventas no puede estar vacía.");
        }

        Files.createDirectories(REPORT_DIRECTORY);

        String fileName = "reporte_ventas_" + LocalDateTime.now().format(FILE_FORMAT) + ".csv";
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
                printer.printRecord("REPORTE HISTORICO DE VENTAS");
                printer.println();

                printer.printRecord(
                        "Fecha Venta",
                        "Cliente",
                        "Tipo de Venta",
                        "Metodo de Pago",
                        "Tipo de Producto",
                        "Codigo",
                        "Producto",
                        "Cantidad",
                        "Precio Unitario",
                        "Subtotal"
                );

                float grandTotalSales = 0.0f;

                for (Sale sale : sales) {
                    if (sale == null) {
                        continue;
                    }

                    LocalDate saleDate = sale.getDate();
                    String customerName = sale.getCustomer() != null && sale.getCustomer().getName() != null
                            ? sale.getCustomer().getName()
                            : "Consumidor Final";
                    String paymentMethod = sale.getPayment() != null && sale.getPayment().getPaymentMethod() != null
                            ? sale.getPayment().getPaymentMethod().getNamePaymentMethod()
                            : "N/A";
                    grandTotalSales += sale.computeTotal();

                    if (sale.getDetails() == null) {
                        continue;
                    }
                    for (SaleDetail detail : sale.getDetails()) {
                        if (detail == null) {
                            continue;
                        }

                        Product product = detail.getProduct();
                        String productType;
                        if (product instanceof Book) {
                            productType = "Libro";
                        } else if (product instanceof Journal) {
                            productType = "Revista";
                        } else if (product != null) {
                            productType = "Producto";
                        } else {
                            productType = "Desconocido";
                        }

                        printer.printRecord(
                                saleDate != null ? saleDate.toString() : "",
                                customerName,
                                sale.getTypeSale(),
                                paymentMethod,
                                productType,
                                product != null ? String.valueOf(product.getIdProduct()) : "N/A",
                                product != null ? product.getTitle() : "Detalle vacío",
                                detail.getQuantityProduct(),
                                money(product != null ? product.getPrice() : 0.0f),
                                money(detail.computeSubtotal())
                        );
                    }
                }

                printer.println();
                printer.printRecord(
                        "TOTAL DE LAS VENTAS",
                        "",
                        "",
                        "",
                        "",
                        "",
                        "",
                        "",
                        "",
                        money(grandTotalSales)
                );
            }
        }

        return file;
    }

    private static String money(float value) {
        return String.format(Locale.US, "%.2f", value);
    }
}
