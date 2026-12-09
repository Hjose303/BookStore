package ec.edu.espe.bookstoreapp.model;

/**
 *
 * @author Dennis Noboa, 404 Founders, @ESPE
 */
public class Payment {
    private static int idCurrent = 1;
    private int idPayment;
    private float amountPayment;
    private PaymentMethod paymentMethod;

    public Payment() {
        this.idPayment = idCurrent++;
    }

    public Payment(float amountPayment, PaymentMethod paymentMethod) {
        this.idPayment = idCurrent++;
        this.amountPayment = amountPayment;
        this.paymentMethod = paymentMethod;
    }

    public boolean validatePayment(float total) {
        return amountPayment >= total;
    }

    public static int getIdCurrent() {
        return idCurrent;
    }

    public static void setIdCurrent(int idCurrent) {
        Payment.idCurrent = idCurrent;
    }

    public int getIdPayment() {
        return idPayment;
    }

    public void setIdPayment(int idPayment) {
        this.idPayment = idPayment;
    }

    public float getAmountPayment() {
        return amountPayment;
    }

    public void setAmountPayment(float amountPayment) {
        this.amountPayment = amountPayment;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    @Override
    public String toString() {
        return "Payment{"
                + "idPayment=" + idPayment
                + ", amountPayment=" + amountPayment
                + ", paymentMethod=" + paymentMethod
                + '}';
    }
}