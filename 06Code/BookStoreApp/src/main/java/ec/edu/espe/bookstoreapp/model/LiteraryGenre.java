package ec.edu.espe.bookstoreapp.model;

public class LiteraryGenre {
    private static int idCurrentGenre = 1;
    private int idLiteraryGenre;
    private String literaryGenre;
    /** Ubicacion del genero en la tienda (estante/pasillo), segun el diagrama de clases. Opcional. */
    private String location;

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

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    @Override
    public String toString() {
        return "LiteraryGenre{"
                + "idLiteraryGenre=" + idLiteraryGenre
                + ", literaryGenre='" + literaryGenre + '\''
                + '}';
    }
}
