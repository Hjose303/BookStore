package ec.edu.espe.bookstoreapp.model;

/**
 *
 * @author Nestor Olivo, 404 Founders, @ESPE
 */
public class Author {
    private static int idCurrent = 1;
    private int idAuthor;
    private String name;

    public Author() {
        this.idAuthor = idCurrent++;
    }

    public Author(String name) {
        this.idAuthor = idCurrent++;
        this.name = name;
    }

    public static int getIdCurrent() {
        return idCurrent;
    }

    public static void setIdCurrent(int idCurrent) {
        Author.idCurrent = idCurrent;
    }

    public int getIdAuthor() {
        return idAuthor;
    }

    public void setIdAuthor(int idAuthor) {
        this.idAuthor = idAuthor;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return "Author{"
                + "idAuthor=" + idAuthor
                + ", name='" + name + '\''
                + '}';
    }
}