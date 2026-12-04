package ec.edu.espe.bookstoreapp.controller;

import ec.edu.espe.bookstoreapp.model.IReportable;
import ec.edu.espe.bookstoreapp.model.Purchase;
import ec.edu.espe.bookstoreapp.model.Sale;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Locale;

/**
 * @author Nestor Olivo, 404 Founders, @ESPE
 */
public class ReportGenerator implements IReportable {

    private ArrayList<Sale> sales;
    private ArrayList<Purchase> purchases;

    public ReportGenerator() {
        this.sales = new ArrayList<>();
        this.purchases = new ArrayList<>();
    }

    public ReportGenerator(ArrayList<Sale> sales, ArrayList<Purchase> purchases) {
        this.sales = sales != null ? sales : new ArrayList<>();
        this.purchases = purchases != null ? purchases : new ArrayList<>();
    }

    @Override
    public void generateReport(LocalDate startDate, LocalDate endDate) {
        LocalDate effectiveStart = startDate;
        LocalDate effectiveEnd = endDate;

        if (effectiveStart != null && effectiveEnd != null && effectiveStart.isAfter(effectiveEnd)) {
            LocalDate temp = effectiveStart;
            effectiveStart = effectiveEnd;
            effectiveEnd = temp;
        }

        float totalSales = 0.0f;
        int saleCount = 0;
        if (sales != null) {
            for (Sale sale : sales) {
                if (sale != null && sale.getDate() != null
                        && (effectiveStart == null || !sale.getDate().isBefore(effectiveStart))
                        && (effectiveEnd == null || !sale.getDate().isAfter(effectiveEnd))) {
                    totalSales += sale.computeTotal();
                    saleCount++;
                }
            }
        }

        float totalPurchases = 0.0f;
        int purchaseCount = 0;
        if (purchases != null) {
            for (Purchase purchase : purchases) {
                if (purchase != null && purchase.getDate() != null
                        && (effectiveStart == null || !purchase.getDate().isBefore(effectiveStart))
                        && (effectiveEnd == null || !purchase.getDate().isAfter(effectiveEnd))) {
                    totalPurchases += purchase.computeTotal();
                    purchaseCount++;
                }
            }
        }

        float netBalance = totalSales - totalPurchases;
        System.out.println("=== REPORTE DEL PERIODO (" + effectiveStart + " a " + effectiveEnd + ") ===");
        System.out.println("Ventas registradas: " + saleCount
                + " | Total ventas: $" + String.format(Locale.US, "%.2f", totalSales));
        System.out.println("Compras registradas: " + purchaseCount
                + " | Total compras: $" + String.format(Locale.US, "%.2f", totalPurchases));
        System.out.println("Balance neto: $" + String.format(Locale.US, "%.2f", netBalance));
    }

    /**
     * Total vendido en el periodo. Una fecha null significa "sin limite" en
     * ese extremo; si las fechas vienen invertidas se intercambian.
     */
    public float calculateTotalSales(LocalDate startDate, LocalDate endDate) {
        float total = 0.0f;
        for (Sale sale : sales) {
            if (sale != null && isInPeriod(sale.getDate(), startDate, endDate)) {
                total += sale.computeTotal();
            }
        }
        return total;
    }

    /**
     * Total comprado en el periodo (mismas reglas de fechas que las ventas).
     */
    public float calculateTotalPurchases(LocalDate startDate, LocalDate endDate) {
        float total = 0.0f;
        for (Purchase purchase : purchases) {
            if (purchase != null && isInPeriod(purchase.getDate(), startDate, endDate)) {
                total += purchase.computeTotal();
            }
        }
        return total;
    }

    /**
     * Balance neto del periodo: ventas - compras.
     */
    public float calculateNetBalance(LocalDate startDate, LocalDate endDate) {
        return calculateTotalSales(startDate, endDate)
                - calculateTotalPurchases(startDate, endDate);
    }

    private static boolean isInPeriod(LocalDate date, LocalDate startDate, LocalDate endDate) {
        if (date == null) {
            return false;
        }
        LocalDate effectiveStart = startDate;
        LocalDate effectiveEnd = endDate;
        if (effectiveStart != null && effectiveEnd != null && effectiveStart.isAfter(effectiveEnd)) {
            LocalDate temp = effectiveStart;
            effectiveStart = effectiveEnd;
            effectiveEnd = temp;
        }
        return (effectiveStart == null || !date.isBefore(effectiveStart))
                && (effectiveEnd == null || !date.isAfter(effectiveEnd));
    }

    public String generateIncomeAndExpenseReport(ArrayList<Sale> sales, ArrayList<Purchase> purchases) {
        float totalIncome = 0.0f;
        if (sales != null) {
            for (Sale sale : sales) {
                if (sale != null) {
                    totalIncome += sale.computeTotal();
                }
            }
        }

        float totalExpense = 0.0f;
        if (purchases != null) {
            for (Purchase purchase : purchases) {
                if (purchase != null) {
                    totalExpense += purchase.computeTotal();
                }
            }
        }

        float netBalance = totalIncome - totalExpense;
        StringBuilder sb = new StringBuilder();
        sb.append("=== REPORTE DE INGRESOS Y EGRESOS ===\n");
        sb.append("Ingresos totales (Ventas): $").append(String.format(Locale.US, "%.2f", totalIncome)).append("\n");
        sb.append("Egresos totales (Compras): $").append(String.format(Locale.US, "%.2f", totalExpense)).append("\n");
        sb.append("Utilidad / Balance neto: $").append(String.format(Locale.US, "%.2f", netBalance)).append("\n");
        return sb.toString();
    }

    public ArrayList<Sale> getSales() {
        return sales;
    }

    public void setSales(ArrayList<Sale> sales) {
        this.sales = sales != null ? sales : new ArrayList<>();
    }

    public ArrayList<Purchase> getPurchases() {
        return purchases;
    }

    public void setPurchases(ArrayList<Purchase> purchases) {
        this.purchases = purchases != null ? purchases : new ArrayList<>();
    }
}