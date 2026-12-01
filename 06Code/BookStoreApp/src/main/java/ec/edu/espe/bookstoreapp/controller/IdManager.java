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
import ec.edu.espe.bookstoreapp.model.Purchase;
import ec.edu.espe.bookstoreapp.model.PurchaseDetail;
import ec.edu.espe.bookstoreapp.model.Sale;
import ec.edu.espe.bookstoreapp.model.SaleDetail;
import ec.edu.espe.bookstoreapp.model.Supplier;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Set;

/**
 *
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

        relinkReferences(books, journals, customers, sales, purchases);
        repairDuplicates(books, journals, customers, sales, purchases);
        restoreCounters(books, journals, customers, sales, purchases);
    }
    
    private static void relinkReferences(
            ArrayList<Book> books,
            ArrayList<Journal> journals,
            ArrayList<Customer> customers,
            ArrayList<Sale> sales,
            ArrayList<Purchase> purchases) {

        for (Sale sale : sales) {
            if (sale == null) {
                continue;
            }
            Customer canonical = findCustomer(customers, sale.getCustomer());
            if (canonical != null) {
                sale.setCustomer(canonical);
            }
            if (sale.getDetails() == null) {
                continue;
            }
            for (SaleDetail detail : sale.getDetails()) {
                if (detail == null) {
                    continue;
                }
                Book book = findBook(books, detail.getBook());
                if (book != null) {
                    detail.setBook(book);
                }
                Journal journal = findJournal(journals, detail.getJournal());
                if (journal != null) {
                    detail.setJournal(journal);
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
                Book book = findBook(books, detail.getBook());
                if (book != null) {
                    detail.setBook(book);
                }
                Journal journal = findJournal(journals, detail.getJournal());
                if (journal != null) {
                    detail.setJournal(journal);
                }
            }
        }
    }

    private static Customer findCustomer(ArrayList<Customer> customers, Customer copy) {
        if (copy == null || copy.getName() == null) {
            return null;
        }
        for (Customer customer : customers) {
            if (customer != null && copy.getName().equalsIgnoreCase(customer.getName())) {
                return customer;
            }
        }
        return null;
    }

    private static Book findBook(ArrayList<Book> books, Book copy) {
        if (copy == null || copy.getTitle() == null) {
            return null;
        }
        for (Book book : books) {
            if (book != null && copy.getTitle().equalsIgnoreCase(book.getTitle())) {
                return book;
            }
        }
        return null;
    }

    private static Journal findJournal(ArrayList<Journal> journals, Journal copy) {
        if (copy == null || copy.getNameJournal() == null) {
            return null;
        }
        for (Journal journal : journals) {
            if (journal != null && copy.getNameJournal().equalsIgnoreCase(journal.getNameJournal())) {
                return journal;
            }
        }
        return null;
    }

    private static void repairDuplicates(
            ArrayList<Book> books,
            ArrayList<Journal> journals,
            ArrayList<Customer> customers,
            ArrayList<Sale> sales,
            ArrayList<Purchase> purchases) {

        Set<Object> visited = java.util.Collections.newSetFromMap(new IdentityHashMap<>());

        Set<Integer> bookIds = new HashSet<>();
        Set<Integer> authorIds = new HashSet<>();
        Set<Integer> editorialIds = new HashSet<>();
        Set<Integer> genreIds = new HashSet<>();
        Set<Integer> levelIds = new HashSet<>();
        for (Book book : books) {
            if (book == null || !visited.add(book)) {
                continue;
            }
            book.setIdBook(unique(bookIds, book.getIdBook()));
            if (book.getAuthors() != null) {
                for (Author author : book.getAuthors()) {
                    if (author != null && visited.add(author)) {
                        author.setIdAuthor(unique(authorIds, author.getIdAuthor()));
                    }
                }
            }
            Editorial editorial = book.getEditorial();
            if (editorial != null && visited.add(editorial)) {
                editorial.setIdEditorial(unique(editorialIds, editorial.getIdEditorial()));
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

        Set<Integer> journalIds = new HashSet<>();
        for (Journal journal : journals) {
            if (journal == null || !visited.add(journal)) {
                continue;
            }
            journal.setIdJournal(unique(journalIds, journal.getIdJournal()));
            Editorial editorial = journal.getEditorial();
            if (editorial != null && visited.add(editorial)) {
                editorial.setIdEditorial(unique(editorialIds, editorial.getIdEditorial()));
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
                // customer not present in customers.json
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
            ArrayList<Book> books,
            ArrayList<Journal> journals,
            ArrayList<Customer> customers,
            ArrayList<Sale> sales,
            ArrayList<Purchase> purchases) {

        int book = -1, journal = -1, customer = -1, sale = -1, purchase = -1;
        int author = -1, editorial = -1, genre = -1, level = -1;
        int payment = -1, method = -1, saleDetail = -1, purchaseDetail = -1, supplier = -1;

        for (Book b : books) {
            if (b == null) {
                continue;
            }
            book = Math.max(book, b.getIdBook());
            if (b.getAuthors() != null) {
                for (Author a : b.getAuthors()) {
                    if (a != null) {
                        author = Math.max(author, a.getIdAuthor());
                    }
                }
            }
            if (b.getEditorial() != null) {
                editorial = Math.max(editorial, b.getEditorial().getIdEditorial());
            }
            if (b.getLiteraryGenre() != null) {
                genre = Math.max(genre, b.getLiteraryGenre().getIdLiteraryGenre());
            }
            if (b.getEducationalLevel() != null) {
                level = Math.max(level, b.getEducationalLevel().getIdLevel());
            }
        }
        for (Journal j : journals) {
            if (j == null) {
                continue;
            }
            journal = Math.max(journal, j.getIdJournal());
            if (j.getEditorial() != null) {
                editorial = Math.max(editorial, j.getEditorial().getIdEditorial());
            }
        }
        for (Customer c : customers) {
            if (c != null) {
                customer = Math.max(customer, c.getIdCustomer());
            }
        }
        for (Sale s : sales) {
            if (s == null) {
                continue;
            }
            sale = Math.max(sale, s.getIdSale());
            if (s.getCustomer() != null) {
                customer = Math.max(customer, s.getCustomer().getIdCustomer());
            }
            if (s.getPayment() != null) {
                payment = Math.max(payment, s.getPayment().getIdPayment());
                if (s.getPayment().getPaymentMethod() != null) {
                    method = Math.max(method, s.getPayment().getPaymentMethod().getIdPaymentMethod());
                }
            }
            if (s.getDetails() != null) {
                for (SaleDetail d : s.getDetails()) {
                    if (d != null) {
                        saleDetail = Math.max(saleDetail, d.getIdDetail());
                    }
                }
            }
        }
        for (Purchase p : purchases) {
            if (p == null) {
                continue;
            }
            purchase = Math.max(purchase, p.getIdPurchase());
            if (p.getSupplier() != null) {
                supplier = Math.max(supplier, p.getSupplier().getIdSupplier());
            }
            if (p.getDetails() != null) {
                for (PurchaseDetail d : p.getDetails()) {
                    if (d != null) {
                        purchaseDetail = Math.max(purchaseDetail, d.getIdPurchaseDetail());
                    }
                }
            }
        }

        Book.setIdCurrent(book + 1);
        Journal.setIdCurrent(journal + 1);
        Customer.setIdCurrent(customer + 1);
        Sale.setIdCurrent(sale + 1);
        Purchase.setIdCurrent(purchase + 1);
        Author.setIdCurrent(author + 1);
        Editorial.setIdCurrent(editorial + 1);
        LiteraryGenre.setIdCurrent(genre + 1);
        EducationalLevel.setIdCurrentLevel(level + 1);
        Payment.setIdCurrent(payment + 1);
        PaymentMethod.setIdCurrent(method + 1);
        SaleDetail.setIdCurrent(saleDetail + 1);
        PurchaseDetail.setIdCurrent(purchaseDetail + 1);
        Supplier.setIdCurrent(supplier + 1);
    }

    private static <T> ArrayList<T> nonNull(ArrayList<T> list) {
        return list == null ? new ArrayList<>() : list;
    }
}
