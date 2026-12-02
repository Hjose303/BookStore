package ec.edu.espe.bookstoreapp.controller;

import ec.edu.espe.bookstoreapp.model.Purchase;
import ec.edu.espe.bookstoreapp.model.PurchaseDetail;
import ec.edu.espe.bookstoreapp.model.Sale;
import ec.edu.espe.bookstoreapp.model.SaleDetail;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 *
 * @author Nestor Olivo, 404 Founders, @ESPE
 */
public class FinancialCalculator {

    private ArrayList<Sale> sales;
    private ArrayList<Purchase> purchases;

    public FinancialCalculator() {
        this.sales = new ArrayList<>();
        this.purchases = new ArrayList<>();
    }

    public FinancialCalculator(ArrayList<Sale> sales, ArrayList<Purchase> purchases) {
        this.sales = sales != null ? sales : new ArrayList<>();
        this.purchases = purchases != null ? purchases : new ArrayList<>();
    }

    public float calculateNetProfit(ArrayList<Sale> sales, ArrayList<Purchase> purchases) {
        float totalSales = 0.0f;
        if (sales != null) {
            for (Sale sale : sales) {
                if (sale != null) {
                    totalSales += sale.computeTotal();
                }
            }
        }

        float totalPurchases = 0.0f;
        if (purchases != null) {
            for (Purchase purchase : purchases) {
                if (purchase != null) {
                    totalPurchases += purchase.computeTotal();
                }
            }
        }

        return totalSales - totalPurchases;
    }

    public float calculateProfitByPeriod(String periodType, LocalDate startDate, LocalDate endDate) {
        LocalDate effectiveEnd = endDate != null ? endDate : LocalDate.now();
        LocalDate effectiveStart = startDate;

        if (effectiveStart == null && periodType != null) {
            switch (periodType.trim().toUpperCase()) {
                case "DAILY" -> effectiveStart = effectiveEnd;
                case "WEEKLY" -> effectiveStart = effectiveEnd.minusDays(6);
                case "MONTHLY" -> effectiveStart = effectiveEnd.withDayOfMonth(1);
                case "YEARLY" -> effectiveStart = effectiveEnd.withDayOfYear(1);
                default -> effectiveStart = effectiveEnd;
            }
        }

        if (effectiveStart == null) {
            return 0.0f;
        }

        if (effectiveStart.isAfter(effectiveEnd)) {
            LocalDate temp = effectiveStart;
            effectiveStart = effectiveEnd;
            effectiveEnd = temp;
        }

        ArrayList<Sale> filteredSales = new ArrayList<>();
        if (sales != null) {
            for (Sale sale : sales) {
                if (sale != null && sale.getDate() != null
                        && !sale.getDate().isBefore(effectiveStart)
                        && !sale.getDate().isAfter(effectiveEnd)) {
                    filteredSales.add(sale);
                }
            }
        }

        ArrayList<Purchase> filteredPurchases = new ArrayList<>();
        if (purchases != null) {
            for (Purchase purchase : purchases) {
                if (purchase != null && purchase.getDate() != null
                        && !purchase.getDate().isBefore(effectiveStart)
                        && !purchase.getDate().isAfter(effectiveEnd)) {
                    filteredPurchases.add(purchase);
                }
            }
        }

        return calculateNetProfit(filteredSales, filteredPurchases);
    }

    public int calculateInventoryMovements(ArrayList<Sale> sales, ArrayList<Purchase> purchases) {
        int movements = 0;
        if (sales != null) {
            for (Sale sale : sales) {
                if (sale != null && sale.getDetails() != null) {
                    for (SaleDetail detail : sale.getDetails()) {
                        if (detail != null && detail.getQuantityProduct() > 0) {
                            movements += detail.getQuantityProduct();
                        }
                    }
                }
            }
        }
        if (purchases != null) {
            for (Purchase purchase : purchases) {
                if (purchase != null && purchase.getDetails() != null) {
                    for (PurchaseDetail detail : purchase.getDetails()) {
                        if (detail != null && detail.getStockPurchase() > 0) {
                            movements += detail.getStockPurchase();
                        }
                    }
                }
            }
        }
        return movements;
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