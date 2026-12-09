package ec.edu.espe.bookstoreapp.controller;

import ec.edu.espe.bookstoreapp.model.Author;
import ec.edu.espe.bookstoreapp.model.Book;
import ec.edu.espe.bookstoreapp.model.Customer;
import ec.edu.espe.bookstoreapp.model.EducationalLevel;
import ec.edu.espe.bookstoreapp.model.Editorial;
import ec.edu.espe.bookstoreapp.model.Journal;
import ec.edu.espe.bookstoreapp.model.LiteraryGenre;
import ec.edu.espe.bookstoreapp.model.Payment;
import ec.edu.espe.bookstoreapp.model.PaymentMethod;
import ec.edu.espe.bookstoreapp.model.Product;
import ec.edu.espe.bookstoreapp.model.Purchase;
import ec.edu.espe.bookstoreapp.model.PurchaseDetail;
import ec.edu.espe.bookstoreapp.model.Sale;
import ec.edu.espe.bookstoreapp.model.SaleDetail;
import ec.edu.espe.bookstoreapp.model.Supplier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Set;

/**
 * @author Dennis Noboa, 404 Founders, @ESPE
 */
public class IdManager {

    private IdManager() {
    }

    public static void repair(
            ArrayList<Book> books,
            ArrayList<Journal> journals,
            ArrayList<Customer> customers,
            ArrayList<Sale> sales,
            ArrayList<Purchase> purchases) {

        books = nonNull(books);
        journals = nonNull(journals);
        customers = nonNull(customers);
        sales = nonNull(sales);
        purchases = nonNull(purchases);

        ArrayList<Product> allProducts = new ArrayList<>();
        allProducts.addAll(books);
        allProducts.addAll(journals);

        relinkReferences(allProducts, customers, sales, purchases);
        repairDuplicates(allProducts, customers, sales, purchases);
        restoreCounters(allProducts, customers, new ArrayList<>(), sales, purchases);
    }

    public static void restore(
            ArrayList<Book> books,
            ArrayList<Journal> journals,
            ArrayList<Customer> customers,
            ArrayList<Supplier> suppliers,
            ArrayList<Sale> sales,
            ArrayList<Purchase> purchases) {

        ArrayList<Product> allProducts = new ArrayList<>();
        allProducts.addAll(books);
        allProducts.addAll(journals);
        restoreCounters(allProducts, customers, suppliers, sales, purchases);
    }

    private static void relinkReferences(
            ArrayList<Product> products,
            ArrayList<Customer> customers,
            ArrayList<Sale> sales,
            ArrayList<Purchase> purchases) {

        for (Sale sale : sales) {
            if (sale == null) {
                continue;
            }
            Customer canonicalCustomer = findCustomer(customers, sale.getCustomer());
            if (canonicalCustomer != null) {
                sale.setCustomer(canonicalCustomer);
            }
            if (sale.getDetails() == null) {
                continue;
            }
            for (SaleDetail detail : sale.getDetails()) {
                if (detail == null) {
                    continue;
                }
                Product canonicalProduct = findProduct(products, detail.getProduct());
                if (canonicalProduct != null) {
                    detail.setProduct(canonicalProduct);
                }
            }
        }

        for (Purchase purchase : purchases) {
            if (purchase == null || purchase.getDetails() == null) {
                continue;
            }
            for (PurchaseDetail detail : purchase.getDetails()) {
                if (detail == null) {
                    continue;
                }
                Product canonicalProduct = findProduct(products, detail.getProduct());
                if (canonicalProduct != null) {
                    detail.setProduct(canonicalProduct);
                }
            }
        }
    }

    private static Customer findCustomer(ArrayList<Customer> customers, Customer copy) {
        if (copy == null || copy.getName() == null) {
            return null;
        }
        for (Customer customer : customers) {
            if (customer != null && customer.getName() != null
                    && copy.getName().trim().equalsIgnoreCase(customer.getName().trim())) {
                return customer;
            }
        }
        return null;
    }

    private static Product findProduct(ArrayList<Product> products, Product copy) {
        if (copy == null || copy.getTitle() == null) {
            return null;
        }
        for (Product product : products) {
            if (product != null && product.getTitle() != null
                    && product.getClass().equals(copy.getClass())
                    && copy.getTitle().trim().equalsIgnoreCase(product.getTitle().trim())) {
                return product;
            }
        }
        return null;
    }

    private static void repairDuplicates(
            ArrayList<Product> products,
            ArrayList<Customer> customers,
            ArrayList<Sale> sales,
            ArrayList<Purchase> purchases) {

        Set<Object> visited = Collections.newSetFromMap(new IdentityHashMap<>());

        Set<Integer> productIds = new HashSet<>();
        Set<Integer> authorIds = new HashSet<>();
        Set<Integer> editorialIds = new HashSet<>();
        Set<Integer> genreIds = new HashSet<>();
        Set<Integer> levelIds = new HashSet<>();

        for (Product product : products) {
            if (product == null || !visited.add(product)) {
                continue;
            }
            product.setIdProduct(unique(productIds, product.getIdProduct()));

            Editorial editorial = product.getEditorial();
            if (editorial != null && visited.add(editorial)) {
                editorial.setIdEditorial(unique(editorialIds, editorial.getIdEditorial()));
            }

            if (product instanceof Book book) {
                if (book.getAuthor() != null) {
                    for (Author author : book.getAuthor()) {
                        if (author != null && visited.add(author)) {
                            author.setIdAuthor(unique(authorIds, author.getIdAuthor()));
                        }
                    }
                }
                LiteraryGenre genre = book.getLiteraryGenre();
                if (genre != null && visited.add(genre)) {
                    genre.setIdLiteraryGenre(unique(genreIds, genre.getIdLiteraryGenre()));
                }
                EducationalLevel level = book.getEducationalLevel();
                if (level != null && visited.add(level)) {
                    level.setIdLevel(unique(levelIds, level.getIdLevel()));
                }
            }
        }

        Set<Integer> customerIds = new HashSet<>();
        for (Customer customer : customers) {
            if (customer != null && visited.add(customer)) {
                customer.setIdCustomer(unique(customerIds, customer.getIdCustomer()));
            }
        }

        Set<Integer> saleIds = new HashSet<>();
        Set<Integer> saleDetailIds = new HashSet<>();
        Set<Integer> paymentIds = new HashSet<>();
        Set<Integer> methodIds = new HashSet<>();
        for (Sale sale : sales) {
            if (sale == null || !visited.add(sale)) {
                continue;
            }
            sale.setIdSale(unique(saleIds, sale.getIdSale()));

            Customer customer = sale.getCustomer();
            if (customer != null && visited.add(customer)) {
                customer.setIdCustomer(unique(customerIds, customer.getIdCustomer()));
            }
            Payment payment = sale.getPayment();
            if (payment != null && visited.add(payment)) {
                payment.setIdPayment(unique(paymentIds, payment.getIdPayment()));
                PaymentMethod method = payment.getPaymentMethod();
                if (method != null && visited.add(method)) {
                    method.setIdPaymentMethod(unique(methodIds, method.getIdPaymentMethod()));
                }
            }
            if (sale.getDetails() != null) {
                for (SaleDetail detail : sale.getDetails()) {
                    if (detail != null && visited.add(detail)) {
                        detail.setIdDetail(unique(saleDetailIds, detail.getIdDetail()));
                    }
                }
            }
        }

        Set<Integer> purchaseIds = new HashSet<>();
        Set<Integer> purchaseDetailIds = new HashSet<>();
        Set<Integer> supplierIds = new HashSet<>();
        for (Purchase purchase : purchases) {
            if (purchase == null || !visited.add(purchase)) {
                continue;
            }
            purchase.setIdPurchase(unique(purchaseIds, purchase.getIdPurchase()));
            Supplier supplier = purchase.getSupplier();
            if (supplier != null && visited.add(supplier)) {
                supplier.setIdSupplier(unique(supplierIds, supplier.getIdSupplier()));
            }
            if (purchase.getDetails() != null) {
                for (PurchaseDetail detail : purchase.getDetails()) {
                    if (detail != null && visited.add(detail)) {
                        detail.setIdPurchaseDetail(unique(purchaseDetailIds, detail.getIdPurchaseDetail()));
                    }
                }
            }
        }
    }

    private static int unique(Set<Integer> used, int id) {
        if (id >= 0 && used.add(id)) {
            return id;
        }
        int next = 0;
        for (int value : used) {
            next = Math.max(next, value + 1);
        }
        used.add(next);
        return next;
    }

    private static void restoreCounters(
            ArrayList<Product> products,
            ArrayList<Customer> customers,
            ArrayList<Supplier> suppliers,
            ArrayList<Sale> sales,
            ArrayList<Purchase> purchases) {

        int productMax = -1;
        int customerMax = -1;
        int saleMax = -1;
        int purchaseMax = -1;
        int authorMax = -1;
        int editorialMax = -1;
        int genreMax = -1;
        int levelMax = -1;
        int paymentMax = -1;
        int methodMax = -1;
        int saleDetailMax = -1;
        int purchaseDetailMax = -1;
        int supplierMax = -1;

        for (Product product : products) {
            if (product == null) {
                continue;
            }
            productMax = Math.max(productMax, product.getIdProduct());

            if (product.getEditorial() != null) {
                editorialMax = Math.max(editorialMax, product.getEditorial().getIdEditorial());
            }

            if (product instanceof Book book) {
                if (book.getAuthor() != null) {
                    for (Author author : book.getAuthor()) {
                        if (author != null) {
                            authorMax = Math.max(authorMax, author.getIdAuthor());
                        }
                    }
                }
                if (book.getLiteraryGenre() != null) {
                    genreMax = Math.max(genreMax, book.getLiteraryGenre().getIdLiteraryGenre());
                }
                if (book.getEducationalLevel() != null) {
                    levelMax = Math.max(levelMax, book.getEducationalLevel().getIdLevel());
                }
            }
        }

        for (Customer c : customers) {
            if (c != null) {
                customerMax = Math.max(customerMax, c.getIdCustomer());
            }
        }

        for (Supplier supplier : suppliers) {
            if (supplier != null) {
                supplierMax = Math.max(supplierMax, supplier.getIdSupplier());
            }
        }

        for (Sale s : sales) {
            if (s == null) {
                continue;
            }
            saleMax = Math.max(saleMax, s.getIdSale());
            if (s.getCustomer() != null) {
                customerMax = Math.max(customerMax, s.getCustomer().getIdCustomer());
            }
            if (s.getPayment() != null) {
                paymentMax = Math.max(paymentMax, s.getPayment().getIdPayment());
                if (s.getPayment().getPaymentMethod() != null) {
                    methodMax = Math.max(methodMax, s.getPayment().getPaymentMethod().getIdPaymentMethod());
                }
            }
            if (s.getDetails() != null) {
                for (SaleDetail d : s.getDetails()) {
                    if (d != null) {
                        saleDetailMax = Math.max(saleDetailMax, d.getIdDetail());
                    }
                }
            }
        }

        for (Purchase p : purchases) {
            if (p == null) {
                continue;
            }
            purchaseMax = Math.max(purchaseMax, p.getIdPurchase());
            if (p.getSupplier() != null) {
                supplierMax = Math.max(supplierMax, p.getSupplier().getIdSupplier());
            }
            if (p.getDetails() != null) {
                for (PurchaseDetail d : p.getDetails()) {
                    if (d != null) {
                        purchaseDetailMax = Math.max(purchaseDetailMax, d.getIdPurchaseDetail());
                    }
                }
            }
        }

        Product.setCurrentId(productMax + 1);
        Customer.setIdCurrent(customerMax + 1);
        Sale.setIdCurrent(saleMax + 1);
        Purchase.setIdCurrent(purchaseMax + 1);
        Author.setIdCurrent(authorMax + 1);
        Editorial.setIdCurrent(editorialMax + 1);
        LiteraryGenre.setIdCurrentGenre(genreMax + 1);
        EducationalLevel.setIdCurrentLevel(levelMax + 1);
        Payment.setIdCurrent(paymentMax + 1);
        PaymentMethod.setIdCurrent(methodMax + 1);
        SaleDetail.setIdCurrent(saleDetailMax + 1);
        PurchaseDetail.setIdCurrent(purchaseDetailMax + 1);
        Supplier.setIdCurrent(supplierMax + 1);
    }

    private static <T> ArrayList<T> nonNull(ArrayList<T> list) {
        return list == null ? new ArrayList<>() : list;
    }
}