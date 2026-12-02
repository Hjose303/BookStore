package ec.edu.espe.bookstoreapp.model;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.QuoteMode;

/**
 * Generación de facturas en CSV usando Apache Commons CSV.
 *
 * @author Nestor Olivo, Found ERROR 404, @ESPE
 */
public class InvoiceCsvPersistence {

    private static final Path INVOICE_DIRECTORY = Path.of("invoices");

    private static final DateTimeFormatter FILE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");

    private static final CSVFormat EXCEL_SEMICOLON_FORMAT = CSVFormat.DEFAULT.builder()
            .setDelimiter(';')
            .setQuote('"')
            .setQuoteMode(QuoteMode.ALL_NON_NULL)
            .setRecordSeparator("\r\n")
            .build();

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

        String fileName = "factura_"
                + sale.getIdSale() + "_"
                + LocalDateTime.now().format(FILE_FORMAT)
                + ".csv";

        Path file = INVOICE_DIRECTORY.resolve(fileName);

        try (BufferedWriter writer = Files.newBufferedWriter(
                file,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE_NEW,
                StandardOpenOption.WRITE)) {

            writer.write('\uFEFF');
            writer.write("sep=;");
            writer.newLine();

            try (CSVPrinter printer = new CSVPrinter(writer, EXCEL_SEMICOLON_FORMAT)) {
                printer.printRecord("LIBRERIA OLIVO CULTURAL");
                printer.printRecord("Numero de venta", sale.getIdSale());
                printer.printRecord("Fecha", sale.getDate() != null ? sale.getDate().toString() : "");

                String customerName = sale.getCustomer() != null
                        ? sale.getCustomer().getName()
                        : "Consumidor Final";
                printer.printRecord("Cliente", customerName);
                printer.printRecord("Tipo de venta", sale.getTypeSale());

                String paymentMethodName = sale.getPayment().getPaymentMethod() != null
                        ? sale.getPayment().getPaymentMethod().getNamePaymentMethod()
                        : "No especificado";
                printer.printRecord("Metodo de pago", paymentMethodName);

                printer.println();
                printer.printRecord(
                        "Tipo de producto",
                        "Codigo",
                        "Producto",
                        "Cantidad",
                        "Precio unitario",
                        "Subtotal"
                );

                for (SaleDetail detail : sale.getDetails()) {
                    if (detail == null || detail.getProduct() == null) {
                        throw new IllegalArgumentException("Hay un detalle sin producto asociado.");
                    }

                    Product product = detail.getProduct();
                    String productType;
                    if (product instanceof Book) {
                        productType = "Libro";
                    } else if (product instanceof Journal) {
                        productType = "Revista";
                    } else {
                        productType = "Producto";
                    }

                    printer.printRecord(
                            productType,
                            product.getIdProduct(),
                            product.getTitle(),
                            detail.getQuantityProduct(),
                            money(product.getPrice()),
                            money(detail.computeSubtotal())
                    );
                }

                printer.println();

                float total = sale.computeTotal();
                float received = sale.getPayment().getAmountPayment();
                float change = received - total;

                printer.printRecord("TOTAL DE LA VENTA", "", "", "", "", money(total));
                printer.printRecord("Monto recibido", money(received));
                printer.printRecord("Cambio", money(change));
            }
        }

        return file;
    }

    private static String money(float value) {
        return String.format(Locale.US, "%.2f", value);
    }
}