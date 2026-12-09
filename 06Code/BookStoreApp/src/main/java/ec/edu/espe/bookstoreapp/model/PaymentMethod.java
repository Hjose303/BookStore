package ec.edu.espe.bookstoreapp.model;

/**
 *
 * @author Dennis Noboa, 404 Founders, @ESPE
 */
public class PaymentMethod {
    private static int idCurrent = 1;
    private int idPaymentMethod;
    private String namePaymentMethod;

    public PaymentMethod() {
        this.idPaymentMethod = idCurrent++;
    }

    public PaymentMethod(String namePaymentMethod) {
        this.idPaymentMethod = idCurrent++;
        this.namePaymentMethod = namePaymentMethod;
    }

    public static int getIdCurrent() {
        return idCurrent;
    }

    public static void setIdCurrent(int idCurrent) {
        PaymentMethod.idCurrent = idCurrent;
    }

    public int getIdPaymentMethod() {
        return idPaymentMethod;
    }

    public void setIdPaymentMethod(int idPaymentMethod) {
        this.idPaymentMethod = idPaymentMethod;
    }

    public String getNamePaymentMethod() {
        return namePaymentMethod;
    }

    public void setNamePaymentMethod(String namePaymentMethod) {
        this.namePaymentMethod = namePaymentMethod;
    }

    @Override
    public String toString() {
        return "PaymentMethod{"
                + "idPaymentMethod=" + idPaymentMethod
                + ", namePaymentMethod='" + namePaymentMethod + '\''
                + '}';
    }
}