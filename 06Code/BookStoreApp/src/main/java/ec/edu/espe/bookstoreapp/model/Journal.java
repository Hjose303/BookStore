package ec.edu.espe.bookstoreapp.model;

import java.time.LocalDate;

/**
 *
 * @author Nestor Olivo, 404 Founders, @ESPE
 */
public class Journal extends Product {
    private LocalDate yearOfPublication;

    public Journal(String title, float price, int stock, String state, Editorial editorial, LocalDate yearOfPublication) {
        super(title, price, stock, state, editorial);
        this.yearOfPublication = yearOfPublication;
    }

    public LocalDate getYearOfPublication() {
        return yearOfPublication;
    }

    public void setYearOfPublication(LocalDate yearOfPublication) {
        this.yearOfPublication = yearOfPublication;
    }

    @Override
    public String toString() {
        return "Journal{"
                + "idProduct=" + idProduct
                + ", title='" + title + '\''
                + ", price=" + price
                + ", stock=" + stock
                + ", state='" + state + '\''
                + ", editorial=" + editorial
                + ", yearOfPublication=" + yearOfPublication
                + '}';
    }
}