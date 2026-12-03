package ec.edu.espe.bookstoreapp.model;

/**
 *
 * @author Nestor Olivo, 404 Founders, @ESPE
 */
public class LiteraryGenre {
    private static int idCurrentGenre = 1;
    private int idLiteraryGenre;
    private String literaryGenre;

    public LiteraryGenre() {
        this.idLiteraryGenre = idCurrentGenre++;
    }

    public LiteraryGenre(String literaryGenre) {
        this.idLiteraryGenre = idCurrentGenre++;
        this.literaryGenre = literaryGenre;
    }

    public LiteraryGenre(int idLiteraryGenre, String literaryGenre) {
        this.idLiteraryGenre = idLiteraryGenre;
        this.literaryGenre = literaryGenre;
        if (idLiteraryGenre >= idCurrentGenre) {
            idCurrentGenre = idLiteraryGenre + 1;
        }
    }

    public static int getIdCurrentGenre() {
        return idCurrentGenre;
    }

    public static void setIdCurrentGenre(int idCurrentGenre) {
        LiteraryGenre.idCurrentGenre = idCurrentGenre;
    }

    public int getIdLiteraryGenre() {
        return idLiteraryGenre;
    }

    public void setIdLiteraryGenre(int idLiteraryGenre) {
        this.idLiteraryGenre = idLiteraryGenre;
    }

    public String getLiteraryGenre() {
        return literaryGenre;
    }

    public void setLiteraryGenre(String literaryGenre) {
        this.literaryGenre = literaryGenre;
    }

    @Override
    public String toString() {
        return "LiteraryGenre{"
                + "idLiteraryGenre=" + idLiteraryGenre
                + ", literaryGenre='" + literaryGenre + '\''
                + '}';
    }
}