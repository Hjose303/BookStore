package ec.edu.espe.bookstoreapp.controller;

import ec.edu.espe.bookstoreapp.model.Customer;
import ec.edu.espe.bookstoreapp.model.Payment;
import ec.edu.espe.bookstoreapp.model.Product;
import ec.edu.espe.bookstoreapp.model.Sale;
import ec.edu.espe.bookstoreapp.model.SaleDetail;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 
 * @author Nestor Olivo, 404 Founders, @ESPE
 */
public class SaleController {

    private ArrayList<Sale> sales;
    private ArrayList<Customer> customers;

    public SaleController() {
        this.sales = new ArrayList<>();
        this.customers = new ArrayList<>();
    }

    public SaleController(ArrayList<Sale> sales, ArrayList<Customer> customers) {
        this.sales = sales != null ? sales : new ArrayList<>();
        this.customers = customers != null ? customers : new ArrayList<>();
    }

    public void registerCustomer(Customer customer) {
        if (customer == null) {
            return;
        }

        for (Customer existing : customers) {
            if (existing == null) {
                continue;
            }

            boolean sameId = existing.getIdCustomer() == customer.getIdCustomer();
            boolean sameName = existing.getName() != null
                    && customer.getName() != null
                    && existing.getName().trim().equalsIgnoreCase(
                            customer.getName().trim()
                    );

            if (sameId || sameName) {
                return;
            }
        }

        customers.add(customer);
    }

    public boolean recordSale(Sale sale) {
        if (sale == null
                || sale.getDetails() == null
                || sale.getDetails().isEmpty()) {
            return false;
        }

        if (sale.getDate() == null) {
            sale.setDate(LocalDate.now());
        }

        for (SaleDetail detail : sale.getDetails()) {
            if (detail == null
                    || detail.getProduct() == null
                    || detail.getQuantityProduct() <= 0
                    || !detail.validateProduct()) {
                return false;
            }
        }

        float total = sale.computeTotal();
        Payment payment = sale.getPayment();

        if (payment == null || !payment.validatePayment(total)) {
            return false;
        }

        Map<Integer, Product> productsById = new LinkedHashMap<>();
        Map<Integer, Integer> requiredStock = new LinkedHashMap<>();

        for (SaleDetail detail : sale.getDetails()) {
            Product product = detail.getProduct();
            int productId = product.getIdProduct();

            productsById.putIfAbsent(productId, product);
            requiredStock.put(
                    productId,
                    requiredStock.getOrDefault(productId, 0)
                    + detail.getQuantityProduct()
            );
        }

        for (Map.Entry<Integer, Integer> entry : requiredStock.entrySet()) {
            Product product = productsById.get(entry.getKey());
            if (product == null || product.getStock() < entry.getValue()) {
                return false;
            }
        }

        for (Map.Entry<Integer, Integer> entry : requiredStock.entrySet()) {
            Product product = productsById.get(entry.getKey());
            product.updateStock(-entry.getValue());
        }

        if (sale.getCustomer() != null) {
            sale.getCustomer().addVisitDate(sale.getDate());
            registerCustomer(sale.getCustomer());
        }

        sales.add(sale);
        return true;
    }

    public ArrayList<Product> getBestSellers() {
        Map<Integer, Product> productsById = new LinkedHashMap<>();
        Map<Integer, Integer> quantityByProductId = new LinkedHashMap<>();

        for (Sale sale : sales) {
            if (sale == null || sale.getDetails() == null) {
                continue;
            }

            for (SaleDetail detail : sale.getDetails()) {
                if (detail != null
                        && detail.getProduct() != null
                        && detail.getQuantityProduct() > 0) {

                    Product product = detail.getProduct();
                    int productId = product.getIdProduct();

                    productsById.putIfAbsent(productId, product);
                    quantityByProductId.put(
                            productId,
                            quantityByProductId.getOrDefault(productId, 0)
                            + detail.getQuantityProduct()
                    );
                }
            }
        }

        var sortedEntries = new ArrayList<>(quantityByProductId.entrySet());
        sortedEntries.sort((a, b) -> Integer.compare(b.getValue(), a.getValue()));

        ArrayList<Product> bestSellers = new ArrayList<>();
        for (var entry : sortedEntries) {
            Product product = productsById.get(entry.getKey());
            if (product != null) {
                bestSellers.add(product);
            }
        }
        return bestSellers;
    }

    public ArrayList<Sale> getSalesByPeriod(
            LocalDate startDate, LocalDate endDate) {
        ArrayList<Sale> filtered = new ArrayList<>();

        if (startDate == null || endDate == null) {
            return filtered;
        }

        LocalDate effectiveStart = startDate.isAfter(endDate)
                ? endDate : startDate;

        LocalDate effectiveEnd = startDate.isAfter(endDate)
                ? startDate : endDate;

        for (Sale sale : sales) {
            if (sale != null
                    && sale.getDate() != null
                    && !sale.getDate().isBefore(effectiveStart)
                    && !sale.getDate().isAfter(effectiveEnd)) {

                filtered.add(sale);
            }
        }

        return filtered;
    }

    public ArrayList<Sale> getSales() {
        return sales;
    }

    public void setSales(ArrayList<Sale> sales) {
        this.sales = sales != null ? sales : new ArrayList<>();
    }

    public ArrayList<Customer> getCustomers() {
        return customers;
    }

    public void setCustomers(ArrayList<Customer> customers) {
        this.customers = customers != null ? customers : new ArrayList<>();
    }
}
