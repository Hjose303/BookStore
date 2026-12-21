package ec.edu.espe.bookstoreapp.model;

import java.io.IOException;
import java.nio.file.Path;
import org.apache.commons.csv.CSVPrinter;

public class InvoiceCsvPersistence {
    private static final Path INVOICE_DIRECTORY = AppPaths.dir("invoices");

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

        try (CsvReportFile csv = CsvReportFile.create(INVOICE_DIRECTORY, "factura_" + sale.getIdSale() + "_")) {
            CSVPrinter printer = csv.printer();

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

                printer.printRecord(
                        ReportFormat.productType(product),
                        product.getIdProduct(),
                        product.getTitle(),
                        detail.getQuantityProduct(),
                        ReportFormat.money(detail.getUnitPrice()),
                        ReportFormat.money(detail.computeSubtotal())
                );
            }

            printer.println();

            float total = sale.computeTotal();
            float received = sale.getPayment().getAmountPayment();
            float change = received - total;

            printer.printRecord("TOTAL DE LA VENTA", "", "", "", "", ReportFormat.money(total));
            printer.printRecord("Monto recibido", ReportFormat.money(received));
            printer.printRecord("Cambio", ReportFormat.money(change));

            return csv.path();
        }
    }
}
