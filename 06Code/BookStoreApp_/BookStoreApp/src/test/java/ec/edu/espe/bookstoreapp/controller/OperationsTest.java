package ec.edu.espe.bookstoreapp.controller;

import ec.edu.espe.bookstoreapp.model.Author;
import ec.edu.espe.bookstoreapp.model.Book;
import ec.edu.espe.bookstoreapp.model.Customer;
import ec.edu.espe.bookstoreapp.model.EducationalLevel;
import ec.edu.espe.bookstoreapp.model.Editorial;
import ec.edu.espe.bookstoreapp.model.Journal;
import ec.edu.espe.bookstoreapp.model.LiteraryGenre;
import ec.edu.espe.bookstoreapp.model.Purchase;
import ec.edu.espe.bookstoreapp.model.Sale;
import ec.edu.espe.bookstoreapp.model.SaleDetail;
import ec.edu.espe.bookstoreapp.model.Supplier;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the implemented bookstore operations and model behavior.
 *
 * @author Julian Olalla, 404 Founders, @ESPE
 */
public class OperationsTest {

    private static final LocalDate TEST_DATE = LocalDate.of(2026, 1, 15);

    private ArrayList<String> authorNames(String... names) {
        return new ArrayList<>(Arrays.asList(names));
    }

    private Book createBook(String title, float price, int stock, String authorName) {
        ArrayList<Author> authors = new ArrayList<>();
        authors.add(new Author(authorName));
        return new Book(
                title,
                price,
                stock,
                "Available",
                new Editorial("Test Editorial"),
                authors,
                new LiteraryGenre("Fiction"),
                new EducationalLevel("University")
        );
    }

    private Journal createJournal(String title, float price, int stock) {
        return new Journal(
                title,
                price,
                stock,
                "Available",
                new Editorial("Test Editorial"),
                TEST_DATE
        );
    }

    private Sale createSaleWithBook(Book book, int quantity, LocalDate date) {
        Sale sale = new Sale(date, new Customer("Test Customer"), "Retail");
        sale.addDetail(new SaleDetail(book, quantity));
        return sale;
    }

//    private Purchase createPurchaseWithTotal(LocalDate date, float total) {
//        Purchase purchase = new Purchase(date, new Supplier("Test Supplier"));
//        purchase.(total);
//        return purchase;
//    }

    // =====================================================
    // 1. ADD BOOK - 10 TESTS
    // =====================================================

    @Test
    public void addBookAddsBookWithExpectedData() {
        ArrayList<Book> inventory = new ArrayList<>();

        Operations.addBook(inventory, "Clean Code", authorNames("Robert Martin"),
                "Prentice Hall", 35.50f, 8, "Available", "Programming", "University");

        assertEquals(1, inventory.size());
        assertEquals("Clean Code", inventory.get(0).getTitle());
        assertEquals("Robert Martin", inventory.get(0).getAuthor().get(0).getName());
        assertEquals(35.50f, inventory.get(0).getPrice(), 0.001f);
        assertEquals(8, inventory.get(0).getStock());
    }

    @Test
    public void addBookTrimsTitleAndAuthorNames() {
        ArrayList<Book> inventory = new ArrayList<>();

        Operations.addBook(inventory, "  Clean Code  ", authorNames("  Robert Martin  "),
                "Prentice Hall", 35.50f, 8, "Available", "Programming", "University");

        assertEquals("Clean Code", inventory.get(0).getTitle());
        assertEquals("Robert Martin", inventory.get(0).getAuthor().get(0).getName());
    }

    @Test
    public void addBookSupportsMultipleAuthors() {
        ArrayList<Book> inventory = new ArrayList<>();

        Operations.addBook(inventory, "Software Engineering", authorNames("Ian Sommerville", "John Doe"),
                "Pearson", 40.0f, 4, "Available", "Technology", "University");

        assertEquals(2, inventory.get(0).getAuthor().size());
        assertEquals("Ian Sommerville", inventory.get(0).getAuthor().get(0).getName());
        assertEquals("John Doe", inventory.get(0).getAuthor().get(1).getName());
    }

    @Test
    public void addBookAllowsZeroPriceAndStock() {
        ArrayList<Book> inventory = new ArrayList<>();

        Operations.addBook(inventory, "Sample Book", authorNames("A. Writer"),
                "Editorial", 0.0f, 0, "Out of stock", "General", "General");

        assertEquals(0.0f, inventory.get(0).getPrice(), 0.001f);
        assertEquals(0, inventory.get(0).getStock());
    }

    @Test
    public void addBookRejectsNullInventory() {
        assertThrows(IllegalArgumentException.class,
                () -> Operations.addBook(null, "Title", authorNames("Author"),
                        "Editorial", 10.0f, 1, "Available", "Fiction", "General"));
    }

    @Test
    public void addBookRejectsNullTitle() {
        assertThrows(IllegalArgumentException.class,
                () -> Operations.addBook(new ArrayList<>(), null, authorNames("Author"),
                        "Editorial", 10.0f, 1, "Available", "Fiction", "General"));
    }

    @Test
    public void addBookRejectsBlankTitle() {
        assertThrows(IllegalArgumentException.class,
                () -> Operations.addBook(new ArrayList<>(), "   ", authorNames("Author"),
                        "Editorial", 10.0f, 1, "Available", "Fiction", "General"));
    }

    @Test
    public void addBookRejectsNullAuthorList() {
        assertThrows(IllegalArgumentException.class,
                () -> Operations.addBook(new ArrayList<>(), "Title", null,
                        "Editorial", 10.0f, 1, "Available", "Fiction", "General"));
    }

    @Test
    public void addBookRejectsEmptyAuthorList() {
        assertThrows(IllegalArgumentException.class,
                () -> Operations.addBook(new ArrayList<>(), "Title", new ArrayList<>(),
                        "Editorial", 10.0f, 1, "Available", "Fiction", "General"));
    }

    @Test
    public void addBookRejectsInvalidAuthorsAndNegativeValues() {
        assertThrows(IllegalArgumentException.class,
                () -> Operations.addBook(new ArrayList<>(), "Title", authorNames(" ", ""),
                        "Editorial", 10.0f, 1, "Available", "Fiction", "General"));
        assertThrows(IllegalArgumentException.class,
                () -> Operations.addBook(new ArrayList<>(), "Title", authorNames("Author"),
                        "Editorial", -1.0f, 1, "Available", "Fiction", "General"));
        assertThrows(IllegalArgumentException.class,
                () -> Operations.addBook(new ArrayList<>(), "Title", authorNames("Author"),
                        "Editorial", 10.0f, -1, "Available", "Fiction", "General"));
    }

    // =====================================================
    // 2. ADD JOURNAL - 10 TESTS
    // =====================================================

    @Test
    public void addJournalAddsJournalWithExpectedData() {
        ArrayList<Journal> inventory = new ArrayList<>();
        LocalDate publicationDate = LocalDate.of(2025, 6, 1);

        Operations.addJournal(inventory, "Science Today", "Science Press", publicationDate,
                6.75f, 12, "Available");

        assertEquals(1, inventory.size());
        assertEquals("Science Today", inventory.get(0).getTitle());
        assertEquals("Science Press", inventory.get(0).getEditorial().getNameEditorial());
        assertEquals(publicationDate, inventory.get(0).getYearOfPublication());
        assertEquals(6.75f, inventory.get(0).getPrice(), 0.001f);
        assertEquals(12, inventory.get(0).getStock());
    }

    @Test
    public void addJournalPreservesStateAndEditorial() {
        ArrayList<Journal> inventory = new ArrayList<>();

        Operations.addJournal(inventory, "Tech Monthly", "Tech Press", TEST_DATE,
                5.0f, 3, "Discontinued");

        assertEquals("Discontinued", inventory.get(0).getState());
        assertEquals("Tech Press", inventory.get(0).getEditorial().getNameEditorial());
    }

    @Test
    public void addJournalCanAddMoreThanOneJournal() {
        ArrayList<Journal> inventory = new ArrayList<>();

        Operations.addJournal(inventory, "Journal One", "Editorial One", TEST_DATE,
                2.0f, 1, "Available");
        Operations.addJournal(inventory, "Journal Two", "Editorial Two", TEST_DATE,
                3.0f, 2, "Available");

        assertEquals(2, inventory.size());
    }

    @Test
    public void addJournalAllowsZeroPriceAndStock() {
        ArrayList<Journal> inventory = new ArrayList<>();

        Operations.addJournal(inventory, "Free Journal", "Editorial", TEST_DATE,
                0.0f, 0, "Out of stock");

        assertEquals(0.0f, inventory.get(0).getPrice(), 0.001f);
        assertEquals(0, inventory.get(0).getStock());
    }

    @Test
    public void addJournalRejectsNullInventory() {
        assertThrows(IllegalArgumentException.class,
                () -> Operations.addJournal(null, "Journal", "Editorial", TEST_DATE,
                        5.0f, 1, "Available"));
    }

    @Test
    public void addJournalRejectsNullName() {
        assertThrows(IllegalArgumentException.class,
                () -> Operations.addJournal(new ArrayList<>(), null, "Editorial", TEST_DATE,
                        5.0f, 1, "Available"));
    }

    @Test
    public void addJournalRejectsBlankName() {
        assertThrows(IllegalArgumentException.class,
                () -> Operations.addJournal(new ArrayList<>(), "  ", "Editorial", TEST_DATE,
                        5.0f, 1, "Available"));
    }

    @Test
    public void addJournalRejectsNegativePrice() {
        assertThrows(IllegalArgumentException.class,
                () -> Operations.addJournal(new ArrayList<>(), "Journal", "Editorial", TEST_DATE,
                        -1.0f, 1, "Available"));
    }

    @Test
    public void addJournalRejectsNegativeStock() {
        assertThrows(IllegalArgumentException.class,
                () -> Operations.addJournal(new ArrayList<>(), "Journal", "Editorial", TEST_DATE,
                        5.0f, -1, "Available"));
    }

    @Test
    public void addJournalRejectsNullPublicationDate() {
        assertThrows(IllegalArgumentException.class,
                () -> Operations.addJournal(new ArrayList<>(), "Journal", "Editorial", null,
                        5.0f, 1, "Available"));
    }

    // =====================================================
    // 3. INVENTORY SEARCH - 10 TESTS
    // =====================================================

    @Test
    public void searchBookByTitleFindsExactTitle() {
        Book book = createBook("Clean Code", 30.0f, 5, "Robert Martin");
        ArrayList<Book> inventory = new ArrayList<>();
        inventory.add(book);

        ArrayList<Book> result = Operations.searchBookByTitle("Clean Code", inventory);

        assertEquals(1, result.size());
        assertSame(book, result.get(0));
    }

    @Test
    public void searchBookByTitleFindsPartialTitle() {
        ArrayList<Book> inventory = new ArrayList<>();
        inventory.add(createBook("Clean Code", 30.0f, 5, "Robert Martin"));
        inventory.add(createBook("Clean Architecture", 32.0f, 4, "Robert Martin"));

        assertEquals(2, Operations.searchBookByTitle("Clean", inventory).size());
    }

    @Test
    public void searchBookByTitleIgnoresCase() {
        ArrayList<Book> inventory = new ArrayList<>();
        inventory.add(createBook("CLEAN CODE", 30.0f, 5, "Robert Martin"));

        assertEquals(1, Operations.searchBookByTitle("clean code", inventory).size());
    }

    @Test
    public void searchBookByTitleReturnsEmptyForNullArguments() {
        assertTrue(Operations.searchBookByTitle(null, new ArrayList<>()).isEmpty());
        assertTrue(Operations.searchBookByTitle("Title", null).isEmpty());
    }

    @Test
    public void searchBookByTitleIgnoresNullBooksAndNullTitles() {
        ArrayList<Book> inventory = new ArrayList<>();
        inventory.add(null);
        Book bookWithoutTitle = createBook("Temporary", 5.0f, 1, "Author");
        bookWithoutTitle.setTitle(null);
        inventory.add(bookWithoutTitle);
        inventory.add(createBook("Wanted Title", 5.0f, 1, "Author"));

        assertEquals(1, Operations.searchBookByTitle("Wanted", inventory).size());
    }

    @Test
    public void searchBookByAuthorFindsAuthorIgnoringCase() {
        ArrayList<Book> inventory = new ArrayList<>();
        Book book = createBook("Clean Code", 30.0f, 5, "Robert Martin");
        inventory.add(book);

        ArrayList<Book> result = Operations.searchBookByAuthor("robert martin", inventory);

        assertEquals(1, result.size());
        assertSame(book, result.get(0));
    }
}
