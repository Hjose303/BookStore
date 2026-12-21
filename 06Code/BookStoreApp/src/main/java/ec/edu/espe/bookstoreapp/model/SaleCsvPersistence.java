package ec.edu.espe.bookstoreapp.model;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import org.apache.commons.csv.CSVPrinter;

public class SaleCsvPersistence {
    private static final Path REPORT_DIRECTORY = AppPaths.dir("reports");

    public static Path generateSalesReport(List<Sale> sales) throws IOException {
        return generateSalesReport(sales, null, null);
    }

    public static Path generateSalesReport(List<Sale> sales, LocalDate from, LocalDate to) throws IOException {
        if (sales == null || sales.isEmpty()) {
            throw new IllegalArgumentException("La lista de ventas no puede estar vacía.");
        }

        try (CsvReportFile csv = CsvReportFile.create(REPORT_DIRECTORY, "reporte_ventas_")) {
            CSVPrinter printer = csv.printer();

            printer.printRecord("REPORTE DE VENTAS");
            printer.printRecord(ReportFormat.period(from, to));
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

                    printer.printRecord(
                            saleDate != null ? saleDate.toString() : "",
                            customerName,
                            sale.getTypeSale(),
                            paymentMethod,
                            ReportFormat.productType(product),
                            product != null ? String.valueOf(product.getIdProduct()) : "N/A",
                            product != null ? product.getTitle() : "Detalle vacío",
                            detail.getQuantityProduct(),
                            ReportFormat.money(detail.getUnitPrice()),
                            ReportFormat.money(detail.computeSubtotal())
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
                    ReportFormat.money(grandTotalSales)
            );

            return csv.path();
        }
    }
}
