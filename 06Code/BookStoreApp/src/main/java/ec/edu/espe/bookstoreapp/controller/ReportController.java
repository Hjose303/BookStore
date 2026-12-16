package ec.edu.espe.bookstoreapp.controller;

import ec.edu.espe.bookstoreapp.exception.InvalidValueException;
import ec.edu.espe.bookstoreapp.model.Customer;
import ec.edu.espe.bookstoreapp.model.Purchase;
import ec.edu.espe.bookstoreapp.model.PurchaseCsvPersistence;
import ec.edu.espe.bookstoreapp.model.PurchasePdfPersistence;
import ec.edu.espe.bookstoreapp.model.SaleCsvPersistence;
import ec.edu.espe.bookstoreapp.model.SalePdfPersistence;
import ec.edu.espe.bookstoreapp.model.Sale;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;

public class ReportController {
    public record EconomicSummary(float income, float expenses, float balance) {
    }

    public EconomicSummary getEconomicSummary(LocalDate startDate, LocalDate endDate)
            throws InvalidValueException {
        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            throw new InvalidValueException(
                    "La fecha \"Desde\" no puede ser posterior a la fecha \"Hasta\".");
        }

        DataStore.refresh();
        ArrayList<Sale> sales = DataStore.getSales();
        ArrayList<Purchase> purchases = DataStore.getPurchases();
        ReportGenerator generator = new ReportGenerator(sales, purchases);

        float income = generator.calculateTotalSales(startDate, endDate);
        float expenses = generator.calculateTotalPurchases(startDate, endDate);
        return new EconomicSummary(income, expenses, income - expenses);
    }

    public ArrayList<Customer> getCustomersByFrequency() {
        ArrayList<Customer> customers = new ArrayList<>();
        for (Customer customer : DataStore.getCustomers()) {
            if (customer != null) {
                customers.add(customer);
            }
        }
        customers.sort(Comparator
                .comparingInt(ReportController::visitCount).reversed()
                .thenComparing(c -> c.getName() == null ? "" : c.getName(),
                        String.CASE_INSENSITIVE_ORDER));
        return customers;
    }

    public static int visitCount(Customer customer) {
        return customer == null || customer.getVisitHistory() == null
                ? 0
                : customer.getVisitHistory().size();
    }

    /** Rango de fechas elegido por el usuario; un extremo nulo significa "sin limite". */
    public record DateRange(LocalDate from, LocalDate to) {
        public boolean isUnbounded() {
            return from == null && to == null;
        }
    }

    public Path exportPurchasesReportCsv() throws InvalidValueException, IOException {
        return exportPurchasesReportCsv(null, null);
    }

    public Path exportPurchasesReportPdf() throws InvalidValueException, IOException {
        return exportPurchasesReportPdf(null, null);
    }

    public Path exportSalesReportCsv() throws InvalidValueException, IOException {
        return exportSalesReportCsv(null, null);
    }

    public Path exportSalesReportPdf() throws InvalidValueException, IOException {
        return exportSalesReportPdf(null, null);
    }

    public Path exportPurchasesReportCsv(LocalDate from, LocalDate to) throws InvalidValueException, IOException {
        return PurchaseCsvPersistence.generatePurchaseReport(purchasesInRange(from, to), from, to);
    }

    public Path exportPurchasesReportPdf(LocalDate from, LocalDate to) throws InvalidValueException, IOException {
        return PurchasePdfPersistence.generatePurchaseReport(purchasesInRange(from, to), from, to);
    }

    public Path exportSalesReportCsv(LocalDate from, LocalDate to) throws InvalidValueException, IOException {
        return SaleCsvPersistence.generateSalesReport(salesInRange(from, to), from, to);
    }

    public Path exportSalesReportPdf(LocalDate from, LocalDate to) throws InvalidValueException, IOException {
        return SalePdfPersistence.generateSalesReport(salesInRange(from, to), from, to);
    }

    private ArrayList<Sale> salesInRange(LocalDate from, LocalDate to) throws InvalidValueException {
        validateRange(from, to);
        DataStore.refresh();
        ArrayList<Sale> selected = new ArrayList<>();
        for (Sale sale : DataStore.getSales()) {
            if (sale != null && isInRange(sale.getDate(), from, to)) {
                selected.add(sale);
            }
        }
        selected.sort(Comparator.comparing(Sale::getDate, Comparator.nullsLast(Comparator.naturalOrder())));
        if (selected.isEmpty()) {
            throw new InvalidValueException(emptyMessage("ventas", from, to));
        }
        return selected;
    }

    private ArrayList<Purchase> purchasesInRange(LocalDate from, LocalDate to) throws InvalidValueException {
        validateRange(from, to);
        DataStore.refresh();
        ArrayList<Purchase> selected = new ArrayList<>();
        for (Purchase purchase : DataStore.getPurchases()) {
            if (purchase != null && isInRange(purchase.getDate(), from, to)) {
                selected.add(purchase);
            }
        }
        selected.sort(Comparator.comparing(Purchase::getDate, Comparator.nullsLast(Comparator.naturalOrder())));
        if (selected.isEmpty()) {
            throw new InvalidValueException(emptyMessage("compras", from, to));
        }
        return selected;
    }

    private static void validateRange(LocalDate from, LocalDate to) throws InvalidValueException {
        if (from != null && to != null && from.isAfter(to)) {
            throw new InvalidValueException("La fecha \"Desde\" no puede ser posterior a la fecha \"Hasta\".");
        }
    }

    /** Los extremos son inclusivos; si hay un limite, una fecha desconocida no entra en el reporte. */
    private static boolean isInRange(LocalDate date, LocalDate from, LocalDate to) {
        if (from == null && to == null) {
            return true;
        }
        return date != null && (from == null || !date.isBefore(from)) && (to == null || !date.isAfter(to));
    }

    private static String emptyMessage(String what, LocalDate from, LocalDate to) {
        if (from == null && to == null) {
            return "No hay " + what + " registradas para generar el reporte.";
        }
        return "No hay " + what + " en el período seleccionado.\n" + ec.edu.espe.bookstoreapp.model.ReportFormat
                .period(from, to);
    }
}
