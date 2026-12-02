package ec.edu.espe.bookstoreapp.model;

import java.time.LocalDate;
import java.util.ArrayList;

/**
 *
 * @author Dennis Noboa, 404 Founders, @ESPE
 */
public class Sale implements ICalculable {
    private static int idCurrent = 1;
    private int idSale;
    private LocalDate date;
    private String typeSale;
    private String footerNote;
    private Customer customer;
    private Payment payment;
    private ArrayList<SaleDetail> details;

    public Sale(LocalDate date, String typeSale, String footerNote, Customer customer, Payment payment) {
        this.idSale = idCurrent++;
        this.date = date;
        this.typeSale = typeSale;
        this.footerNote = footerNote;
        this.customer = customer;
        this.payment = payment;
        this.details = new ArrayList<>();
    }

    public Sale(LocalDate date, Customer customer, String typeSale) {
        this(date, typeSale, "Gracias por su compra", customer, null);
    }

    public void addDetail(SaleDetail detail) {
        if (detail != null && detail.validateProduct() && detail.getQuantityProduct() > 0) {
            details.add(detail);
        }
    }

    @Override
    public float computeTotal() {
        float total = 0.0f;
        if (details != null) {
            for (SaleDetail detail : details) {
                if (detail != null) {
                    total += detail.computeSubtotal();
                }
            }
        }
        return total;
    }

    public String generateInternalSaleNote() {
        StringBuilder note = new StringBuilder();
        note.append("=== NOTA INTERNA DE VENTA #").append(idSale).append(" ===\n");
        note.append("Fecha: ").append(date).append("\n");
        note.append("Cliente: ").append(customer != null ? customer.getName() : "Consumidor Final").append("\n");
        note.append("Tipo de venta: ").append(typeSale).append("\n");
        note.append("Detalles:\n");
        if (details != null) {
            for (SaleDetail detail : details) {
                if (detail != null && detail.getProduct() != null) {
                    note.append(" - ").append(detail.getProduct().getTitle())
                        .append(" x").append(detail.getQuantityProduct())
                        .append(" = $").append(detail.computeSubtotal()).append("\n");
                }
            }
        }
        note.append("Total: $").append(computeTotal()).append("\n");
        if (payment != null && payment.getPaymentMethod() != null) {
            note.append("Método de pago: ").append(payment.getPaymentMethod().getNamePaymentMethod()).append("\n");
        }
        if (footerNote != null && !footerNote.isBlank()) {
            note.append("Nota: ").append(footerNote).append("\n");
        }
        return note.toString();
    }

    public static int getIdCurrent() {
        return idCurrent;
    }

    public static void setIdCurrent(int idCurrent) {
        Sale.idCurrent = idCurrent;
    }

    public int getIdSale() {
        return idSale;
    }

    public void setIdSale(int idSale) {
        this.idSale = idSale;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getTypeSale() {
        return typeSale;
    }

    public void setTypeSale(String typeSale) {
        this.typeSale = typeSale;
    }

    public String getFooterNote() {
        return footerNote;
    }

    public void setFooterNote(String footerNote) {
        this.footerNote = footerNote;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public Payment getPayment() {
        return payment;
    }

    public void setPayment(Payment payment) {
        this.payment = payment;
    }

    public ArrayList<SaleDetail> getDetails() {
        return details;
    }

    public void setDetails(ArrayList<SaleDetail> details) {
        this.details = details != null ? details : new ArrayList<>();
    }

    @Override
    public String toString() {
        return "Sale{"
                + "idSale=" + idSale
                + ", date=" + date
                + ", typeSale='" + typeSale + '\''
                + ", footerNote='" + footerNote + '\''
                + ", customer=" + customer
                + ", payment=" + payment
                + ", details=" + details
                + '}';
    }
}
