package ec.edu.espe.bookstoreapp.controller;

import ec.edu.espe.bookstoreapp.model.Author;
import ec.edu.espe.bookstoreapp.model.Book;
import ec.edu.espe.bookstoreapp.model.Customer;
import ec.edu.espe.bookstoreapp.model.EducationalLevel;
import ec.edu.espe.bookstoreapp.model.Editorial;
import ec.edu.espe.bookstoreapp.model.LiteraryGenre;
import ec.edu.espe.bookstoreapp.model.Purchase;
import ec.edu.espe.bookstoreapp.model.PurchaseDetail;
import ec.edu.espe.bookstoreapp.model.Sale;
import ec.edu.espe.bookstoreapp.model.SaleDetail;
import ec.edu.espe.bookstoreapp.model.Supplier;
import ec.edu.espe.bookstoreapp.model.UserProfile;
import java.time.LocalDate;
import java.util.ArrayList;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Casos de prueba de la lógica de negocio. Cada prueba indica el caso de uso (UC),
 * el elemento del Product Backlog (PBL) y el requisito del SRS que verifica.
 */
public class BusinessLogicTest {

    private static final LocalDate DAY = LocalDate.of(2026, 3, 10);

    private Book book(String title, float price, int stock) {
        ArrayList<Author> authors = new ArrayList<>();
        authors.add(new Author("Autor de prueba"));
        return new Book(title, price, stock, "Nuevo", new Editorial("Editorial"), authors,
                new LiteraryGenre("Novela"), new EducationalLevel("Universidad"));
    }

    private Sale saleOf(Book book, int quantity, LocalDate date) {
        Sale sale = new Sale(date, new Customer("Cliente de prueba"), "Contado");
        sale.addDetail(new SaleDetail(book, quantity));
        return sale;
    }

    private Purchase purchaseOf(Book book, int quantity, float cost, LocalDate date) {
        Purchase purchase = new Purchase(date, new Supplier("Proveedor de prueba"));
        purchase.addDetailPurchase(new PurchaseDetail(quantity, cost, book));
        return purchase;
    }

    // ---------------------------------------------------------------- UC Record Sale / CALC (total de la venta)

    @Test
    @DisplayName("UC Record Sale: el total de la venta es precio x cantidad")
    public void saleTotalIsPriceTimesQuantity() {
        Sale sale = saleOf(book("Clean Code", 25.50f, 10), 3, DAY);

        assertEquals(76.50f, sale.computeTotal(), 0.001f);
    }

    @Test
    @DisplayName("UC Record Sale: el total suma varios detalles")
    public void saleTotalAddsSeveralDetails() {
        Sale sale = new Sale(DAY, new Customer("Cliente"), "Contado");
        sale.addDetail(new SaleDetail(book("A", 10f, 5), 2));
        sale.addDetail(new SaleDetail(book("B", 4.5f, 5), 4));

        assertEquals(38.0f, sale.computeTotal(), 0.001f);
    }

    @Test
    @DisplayName("CALC-04 Stock: una venta mayor al stock disponible no se agrega")
    public void saleRejectsQuantityAboveStock() {
        Sale sale = saleOf(book("Libro agotado", 10f, 2), 5, DAY);

        assertTrue(sale.getDetails().isEmpty());
        assertEquals(0f, sale.computeTotal(), 0.001f);
    }

    @Test
    @DisplayName("CALC-04 Stock: cantidad cero o negativa no es válida")
    public void saleRejectsZeroOrNegativeQuantity() {
        Book book = book("Libro", 10f, 5);

        assertFalse(book.validateStock(0));
        assertFalse(book.validateStock(-1));
        assertTrue(book.validateStock(5));
    }

    @Test
    @DisplayName("CALC-04 Stock: el stock se actualiza y nunca queda negativo")
    public void stockUpdatesAndNeverGoesNegative() {
        Book book = book("Libro", 10f, 5);

        book.updateStock(-3);
        assertEquals(2, book.getStock());

        book.updateStock(-10);
        assertEquals(0, book.getStock());

        book.updateStock(7);
        assertEquals(7, book.getStock());
    }

    // ---------------------------------------------------------------- UC Record Purchase / CALC-06

    @Test
    @DisplayName("UC Record Purchase: el total de la compra es cantidad x costo")
    public void purchaseTotalIsQuantityTimesCost() {
        Purchase purchase = purchaseOf(book("Libro", 20f, 0), 6, 8.25f, DAY);

        assertEquals(49.5f, purchase.computeTotal(), 0.001f);
    }

    @Test
    @DisplayName("UC Record Purchase: una compra con cantidad cero no agrega detalle")
    public void purchaseRejectsZeroQuantity() {
        Purchase purchase = purchaseOf(book("Libro", 20f, 0), 0, 8f, DAY);

        assertTrue(purchase.getDetails().isEmpty());
        assertEquals(0f, purchase.computeTotal(), 0.001f);
    }

    // ---------------------------------------------------------------- UC Calculate Net Profit / CALC-03

    @Test
    @DisplayName("UC Calculate Net Profit: utilidad = ventas - compras")
    public void netProfitIsSalesMinusPurchases() {
        Book book = book("Libro", 30f, 50);
        ArrayList<Sale> sales = new ArrayList<>();
        sales.add(saleOf(book, 4, DAY));
        ArrayList<Purchase> purchases = new ArrayList<>();
        purchases.add(purchaseOf(book, 10, 12f, DAY));

        float profit = new FinancialCalculator().calculateNetProfit(sales, purchases);

        assertEquals(0f, profit, 0.001f); // 4 x 30 vendidos (120) - 10 x 12 comprados (120)
    }

    @Test
    @DisplayName("UC Calculate Net Profit: sin movimientos la utilidad es cero")
    public void netProfitIsZeroWithoutMovements() {
        assertEquals(0f, new FinancialCalculator().calculateNetProfit(new ArrayList<>(), new ArrayList<>()), 0.001f);
        assertEquals(0f, new FinancialCalculator().calculateNetProfit(null, null), 0.001f);
    }

    @Test
    @DisplayName("UC Calculate Net Profit: la utilidad puede ser negativa (pérdida)")
    public void netProfitCanBeNegative() {
        Book book = book("Libro", 10f, 50);
        ArrayList<Sale> sales = new ArrayList<>();
        sales.add(saleOf(book, 2, DAY));
        ArrayList<Purchase> purchases = new ArrayList<>();
        purchases.add(purchaseOf(book, 10, 5f, DAY));

        assertEquals(-30f, new FinancialCalculator().calculateNetProfit(sales, purchases), 0.001f);
    }

    // ---------------------------------------------------------------- UC Calculate Inventory Movements / CALC-04

    @Test
    @DisplayName("UC Calculate Inventory Movements: suma unidades vendidas y compradas")
    public void inventoryMovementsCountSoldAndPurchasedUnits() {
        Book book = book("Libro", 10f, 50);
        ArrayList<Sale> sales = new ArrayList<>();
        sales.add(saleOf(book, 3, DAY));
        ArrayList<Purchase> purchases = new ArrayList<>();
        purchases.add(purchaseOf(book, 7, 5f, DAY));

        assertEquals(10, new FinancialCalculator().calculateInventoryMovements(sales, purchases));
    }

    // ---------------------------------------------------------------- UC Generate Sales Report / CALC-05

    @Test
    @DisplayName("UC Generate Sales Report: solo suma ventas dentro del periodo")
    public void salesTotalByPeriodIncludesOnlyRange() {
        Book book = book("Libro", 10f, 100);
        ArrayList<Sale> sales = new ArrayList<>();
        sales.add(saleOf(book, 1, LocalDate.of(2026, 3, 1)));
        sales.add(saleOf(book, 2, LocalDate.of(2026, 3, 15)));
        sales.add(saleOf(book, 3, LocalDate.of(2026, 4, 2)));

        float total = Operations.totalSalesByPeriod(LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 31), sales);

        assertEquals(30f, total, 0.001f);
    }

    @Test
    @DisplayName("UC Generate Sales Report: periodo con fin anterior al inicio devuelve cero")
    public void salesTotalByInvertedPeriodIsZero() {
        ArrayList<Sale> sales = new ArrayList<>();
        sales.add(saleOf(book("Libro", 10f, 10), 1, DAY));

        assertEquals(0f, Operations.totalSalesByPeriod(LocalDate.of(2026, 5, 1), LocalDate.of(2026, 4, 1), sales),
                0.001f);
    }

    // ---------------------------------------------------------------- SRS seguridad: perfiles de usuario

    @Test
    @DisplayName("SRS Seguridad: el Administrador tiene todos los permisos")
    public void administratorHasAllPermissions() {
        UserProfile admin = UserProfile.ADMINISTRADOR;

        assertTrue(admin.canSell());
        assertTrue(admin.canManageInventory());
        assertTrue(admin.canSeeReports());
        assertTrue(admin.canEditRecords());
    }

    @Test
    @DisplayName("SRS Seguridad: el Vendedor vende pero no administra inventario ni edita registros")
    public void sellerCanSellButNotManage() {
        UserProfile seller = UserProfile.VENDEDOR;

        assertTrue(seller.canSell());
        assertFalse(seller.canManageInventory());
        assertFalse(seller.canSeeReports());
        assertFalse(seller.canEditRecords());
    }

    @Test
    @DisplayName("SRS Seguridad: el Contador ve reportes pero no vende ni edita")
    public void accountantCanOnlyReadReports() {
        UserProfile accountant = UserProfile.CONTADOR;

        assertTrue(accountant.canSeeReports());
        assertFalse(accountant.canSell());
        assertFalse(accountant.canManageInventory());
        assertFalse(accountant.canEditRecords());
    }

    @Test
    @DisplayName("SRS Seguridad: una cuenta sin perfil guardado se trata como Administrador")
    public void legacyAccountsDefaultToAdministrator() {
        assertEquals(UserProfile.ADMINISTRADOR, UserProfile.fromText(null));
        assertEquals(UserProfile.ADMINISTRADOR, UserProfile.fromText(""));
        assertEquals(UserProfile.ADMINISTRADOR, UserProfile.fromText("desconocido"));
        assertEquals(UserProfile.VENDEDOR, UserProfile.fromText("vendedor"));
        assertEquals(UserProfile.CONTADOR, UserProfile.fromText(" CONTADOR "));
    }
}
