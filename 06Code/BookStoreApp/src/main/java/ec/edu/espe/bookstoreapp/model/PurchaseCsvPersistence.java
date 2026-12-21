package ec.edu.espe.bookstoreapp.model;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import org.apache.commons.csv.CSVPrinter;

public class PurchaseCsvPersistence {
    private static final Path REPORT_DIRECTORY = AppPaths.dir("reports");

    public static Path generatePurchaseReport(List<Purchase> purchases) throws IOException {
        return generatePurchaseReport(purchases, null, null);
    }

    public static Path generatePurchaseReport(List<Purchase> purchases, LocalDate from, LocalDate to)
            throws IOException {
        if (purchases == null || purchases.isEmpty()) {
            throw new IllegalArgumentException("La lista de compras no puede estar vacía.");
        }

        try (CsvReportFile csv = CsvReportFile.create(REPORT_DIRECTORY, "reporte_compras_")) {
            CSVPrinter printer = csv.printer();

            printer.printRecord("REPORTE DE COMPRAS - ADQUISICIONES");
            printer.printRecord(ReportFormat.period(from, to));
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

                if (purchase.getDetails() == null) {
                    continue;
                }
                for (PurchaseDetail detail : purchase.getDetails()) {
                    if (detail == null) {
                        continue;
                    }

                    Product product = detail.getProduct();

                    printer.printRecord(
                            ReportFormat.productType(product),
                            product != null ? String.valueOf(product.getIdProduct()) : "N/A",
                            product != null ? product.getTitle() : "Detalle vacío",
                            detail.getStockPurchase(),
                            ReportFormat.money(detail.getPurchasePrice()),
                            ReportFormat.money(detail.computeSubtotal()),
                            supplierName,
                            purchaseDate != null ? purchaseDate.toString() : ""
                    );
                }
            }

            printer.println();
            printer.printRecord(
                    "TOTAL DE LAS COMPRAS",
                    "",
                    "",
                    "",
                    "",
                    ReportFormat.money(grandTotalPurchases),
                    "",
                    ""
            );

            return csv.path();
        }
    }
}
