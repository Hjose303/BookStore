package ec.edu.espe.bookstoreapp.model;

/**
 *
 * @author Nestor Olivo, 404 Founders, @ESPE
 */
public class Editorial {
    private static int idCurrent = 1;
    private int idEditorial;
    private String nameEditorial;

    public Editorial() {
        this.idEditorial = idCurrent++;
    }

    public Editorial(String nameEditorial) {
        this.idEditorial = idCurrent++;
        this.nameEditorial = nameEditorial;
    }

    public static int getIdCurrent() {
        return idCurrent;
    }

    public static void setIdCurrent(int idCurrent) {
        Editorial.idCurrent = idCurrent;
    }

    public int getIdEditorial() {
        return idEditorial;
    }

    public void setIdEditorial(int idEditorial) {
        this.idEditorial = idEditorial;
    }

    public String getNameEditorial() {
        return nameEditorial;
    }

    public void setNameEditorial(String nameEditorial) {
        this.nameEditorial = nameEditorial;
    }

    @Override
    public String toString() {
        return "Editorial{"
                + "idEditorial=" + idEditorial
                + ", nameEditorial='" + nameEditorial + '\''
                + '}';
    }
}