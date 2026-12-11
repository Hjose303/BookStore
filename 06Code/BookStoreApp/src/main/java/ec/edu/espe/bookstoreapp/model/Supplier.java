package ec.edu.espe.bookstoreapp.model;

public class Supplier {
    private static int idCurrent = 1;
    private int idSupplier;
    private String nameSupplier;
    private String taxId;
    private String phone;
    private String email;
    private String address;

    public Supplier() {
        this.idSupplier = idCurrent++;
    }

    public Supplier(String nameSupplier) {
        this.idSupplier = idCurrent++;
        this.nameSupplier = nameSupplier;
    }

    public Supplier(String nameSupplier, String taxId, String phone, String email, String address) {
        this(nameSupplier);
        this.taxId = taxId;
        this.phone = phone;
        this.email = email;
        this.address = address;
    }

    public String getTaxId() {
        return taxId;
    }

    public void setTaxId(String taxId) {
        this.taxId = taxId;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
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
