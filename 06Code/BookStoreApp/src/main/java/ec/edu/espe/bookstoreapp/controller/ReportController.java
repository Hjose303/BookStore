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

    public Path exportPurchasesReportCsv() throws InvalidValueException, IOException {
        ArrayList<Purchase> purchases = DataStore.getPurchases();
        if (purchases.isEmpty()) {
            throw new InvalidValueException("No hay compras registradas para generar el reporte.");
        }
        return PurchaseCsvPersistence.generatePurchaseReport(purchases);
    }

    public Path exportPurchasesReportPdf() throws InvalidValueException, IOException {
        ArrayList<Purchase> purchases = DataStore.getPurchases();
        if (purchases.isEmpty()) {
            throw new InvalidValueException("No hay compras registradas para generar el reporte.");
        }
        return PurchasePdfPersistence.generatePurchaseReport(purchases);
    }

        public Path exportSalesReportCsv() throws InvalidValueException, IOException {
        return SaleCsvPersistence.generateSalesReport(loadSalesForReport());
    }

    public Path exportSalesReportPdf() throws InvalidValueException, IOException {
        return SalePdfPersistence.generateSalesReport(loadSalesForReport());
    }

    private ArrayList<Sale> loadSalesForReport() throws InvalidValueException {
        DataStore.refresh();
        ArrayList<Sale> sales = DataStore.getSales();
        if (sales.isEmpty()) {
            throw new InvalidValueException("No hay ventas registradas para generar el reporte.");
        }
        return sales;
    }
}
