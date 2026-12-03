package ec.edu.espe.bookstoreapp.model;

/**
 *
 * @author Julian Olalla, 404 Founders, @ESPE
 */
public class Supplier {
    private static int idCurrent = 1;
    private int idSupplier;
    private String nameSupplier;

    public Supplier() {
        this.idSupplier = idCurrent++;
    }

    public Supplier(String nameSupplier) {
        this.idSupplier = idCurrent++;
        this.nameSupplier = nameSupplier;
    }

    public static int getIdCurrent() {
        return idCurrent;
    }

    public static void setIdCurrent(int idCurrent) {
        Supplier.idCurrent = idCurrent;
    }

    public int getIdSupplier() {
        return idSupplier;
    }

    public void setIdSupplier(int idSupplier) {
        this.idSupplier = idSupplier;
    }

    public String getNameSupplier() {
        return nameSupplier;
    }

    public void setNameSupplier(String nameSupplier) {
        this.nameSupplier = nameSupplier;
    }

    @Override
    public String toString() {
        return "Supplier{"
                + "idSupplier=" + idSupplier
                + ", nameSupplier='" + nameSupplier + '\''
                + '}';
    }
}