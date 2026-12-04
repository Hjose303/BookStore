package ec.edu.espe.bookstoreapp.controller;

import ec.edu.espe.bookstoreapp.exception.InvalidValueException;
import ec.edu.espe.bookstoreapp.model.Customer;
import ec.edu.espe.bookstoreapp.model.Purchase;
import ec.edu.espe.bookstoreapp.model.PurchaseCsvPersistence;
import ec.edu.espe.bookstoreapp.model.Sale;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;

/**
 *
 * @author Dennis Noboa, 404 Founders, @ESPE
 */
public class ReportController {

    public record EconomicSummary(float income, float expenses, float balance) {
    }

    /**
     * 
     * @throws InvalidValueException si la fecha inicial es posterior a la final
     */
    public EconomicSummary getEconomicSummary(LocalDate startDate, LocalDate endDate)
            throws InvalidValueException {
        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            throw new InvalidValueException(
                    "La fecha \"Desde\" no puede ser posterior a la fecha \"Hasta\".");
        }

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

    /**
     *
     * @return ruta del archivo CSV generado
     * @throws InvalidValueException si todavia no hay compras registradas
     * @throws IOException si no se pudo escribir el archivo
     */
    public Path exportPurchasesReport() throws InvalidValueException, IOException {
        ArrayList<Purchase> purchases = DataStore.getPurchases();
        if (purchases.isEmpty()) {
            throw new InvalidValueException("No hay compras registradas para generar el reporte.");
        }
        return PurchaseCsvPersistence.generatePurchaseReport(purchases);
    }
}
