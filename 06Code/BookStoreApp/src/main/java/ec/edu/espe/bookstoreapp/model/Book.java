package ec.edu.espe.bookstoreapp.model;

import java.util.ArrayList;

/**
 *
 * @author Nestor Olivo, 404 Founders, @ESPE
 */
public class Book extends Product {
    private ArrayList<Author> author;
    private LiteraryGenre literaryGenre;
    private EducationalLevel educationalLevel;

    public Book(String title, float price, int stock, String state, Editorial editorial,
            ArrayList<Author> author, LiteraryGenre literaryGenre, EducationalLevel educationalLevel) {
        super(title, price, stock, state, editorial);
        this.author = author != null ? author : new ArrayList<>();
        this.literaryGenre = literaryGenre;
        this.educationalLevel = educationalLevel;
    }

    public ArrayList<Author> getAuthor() {
        return author;
    }

    public void setAuthor(ArrayList<Author> author) {
        this.author = author;
    }

    public ArrayList<Author> getAuthors() {
        return author;
    }

    public void setAuthors(ArrayList<Author> authors) {
        this.author = authors;
    }

    public LiteraryGenre getLiteraryGenre() {
        return literaryGenre;
    }

    public void setLiteraryGenre(LiteraryGenre literaryGenre) {
        this.literaryGenre = literaryGenre;
    }

    public EducationalLevel getEducationalLevel() {
        return educationalLevel;
    }

    public void setEducationalLevel(EducationalLevel educationalLevel) {
        this.educationalLevel = educationalLevel;
    }

    @Override
    public String toString() {
        StringBuilder authorNames = new StringBuilder();
        if (author != null) {
            for (int i = 0; i < author.size(); i++) {
                Author currentAuthor = author.get(i);
                authorNames.append(currentAuthor != null ? currentAuthor.getName() : "N/A");
                if (i < author.size() - 1) {
                    authorNames.append(", ");
                }
            }
        }

        return "Book{"
                + "idProduct=" + idProduct
                + ", title='" + title + '\''
                + ", author=[" + authorNames + ']'
                + ", editorial=" + (editorial != null ? editorial.getNameEditorial() : "N/A")
                + ", price=" + price
                + ", stock=" + stock
                + ", state='" + state + '\''
                + ", literaryGenre=" + (literaryGenre != null ? literaryGenre.getLiteraryGenre() : "N/A")
                + ", educationalLevel=" + (educationalLevel != null ? educationalLevel.getNameEducationalLevel() : "N/A")
                + '}';
    }
}
