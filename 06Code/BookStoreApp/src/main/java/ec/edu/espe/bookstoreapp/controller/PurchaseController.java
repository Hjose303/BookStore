package ec.edu.espe.bookstoreapp.controller;

import ec.edu.espe.bookstoreapp.model.Product;
import ec.edu.espe.bookstoreapp.model.Purchase;
import ec.edu.espe.bookstoreapp.model.PurchaseDetail;
import ec.edu.espe.bookstoreapp.model.Supplier;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * @author Nestor Olivo, 404 Founders, @ESPE
 */
public class PurchaseController {

    private ArrayList<Purchase> purchases;
    private ArrayList<Supplier> suppliers;

    public PurchaseController() {
        this.purchases = new ArrayList<>();
        this.suppliers = new ArrayList<>();
    }

    public PurchaseController(ArrayList<Purchase> purchases, ArrayList<Supplier> suppliers) {
        this.purchases = purchases != null ? purchases : new ArrayList<>();
        this.suppliers = suppliers != null ? suppliers : new ArrayList<>();
    }

    public void registerSupplier(Supplier supplier) {
        if (supplier == null) {
            return;
        }
        for (Supplier existing : suppliers) {
            if (existing == null) {
                continue;
            }
            boolean sameId = existing.getIdSupplier() == supplier.getIdSupplier();
            boolean sameName = existing.getNameSupplier() != null
                    && supplier.getNameSupplier() != null
                    && existing.getNameSupplier().trim().equalsIgnoreCase(
                            supplier.getNameSupplier().trim()
                    );
            if (sameId || sameName) {
                return;
            }
        }
        suppliers.add(supplier);
    }

    public boolean recordPurchase(Purchase purchase) {
        if (purchase == null || purchase.getDetails() == null || purchase.getDetails().isEmpty()) {
            return false;
        }

        if (purchase.getDate() == null) {
            purchase.setDate(LocalDate.now());
        }

        for (PurchaseDetail detail : purchase.getDetails()) {
            if (detail == null
                    || detail.getProduct() == null
                    || detail.getStockPurchase() <= 0
                    || detail.getPurchasePrice() < 0) {
                return false;
            }
        }

        Map<Integer, Product> productsById = new LinkedHashMap<>();
        Map<Integer, Integer> addedStockByProductId = new LinkedHashMap<>();

        for (PurchaseDetail detail : purchase.getDetails()) {
            Product product = detail.getProduct();
            int productId = product.getIdProduct();
            productsById.putIfAbsent(productId, product);
            addedStockByProductId.put(
                    productId,
                    addedStockByProductId.getOrDefault(productId, 0) + detail.getStockPurchase()
            );
        }

        for (Map.Entry<Integer, Integer> entry : addedStockByProductId.entrySet()) {
            Product product = productsById.get(entry.getKey());
            if (product != null) {
                product.updateStock(entry.getValue());
            }
        }

        if (purchase.getSupplier() != null) {
            registerSupplier(purchase.getSupplier());
        }

        purchases.add(purchase);
        return true;
    }

    public float getTotalPurchasesByPeriod(LocalDate startDate, LocalDate endDate) {
        float total = 0.0f;
        if (startDate == null || endDate == null) {
            return total;
        }

        LocalDate effectiveStart = startDate.isAfter(endDate) ? endDate : startDate;
        LocalDate effectiveEnd = startDate.isAfter(endDate) ? startDate : endDate;

        for (Purchase purchase : purchases) {
            if (purchase != null && purchase.getDate() != null
                    && !purchase.getDate().isBefore(effectiveStart)
                    && !purchase.getDate().isAfter(effectiveEnd)) {
                total += purchase.computeTotal();
            }
        }
        return total;
    }

    public ArrayList<Purchase> getPurchases() {
        return purchases;
    }

    public void setPurchases(ArrayList<Purchase> purchases) {
        this.purchases = purchases != null ? purchases : new ArrayList<>();
    }

    public ArrayList<Supplier> getSuppliers() {
        return suppliers;
    }

    public void setSuppliers(ArrayList<Supplier> suppliers) {
        this.suppliers = suppliers != null ? suppliers : new ArrayList<>();
    }
}