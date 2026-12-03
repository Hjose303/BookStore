package ec.edu.espe.bookstoreapp.model;

import java.time.LocalDate;
import java.util.ArrayList;

/**
 *
 * @author Julian Olalla, 404 Founders, @ESPE
 */
public class Purchase implements ICalculable {
    private static int idCurrent = 1;
    private int idPurchase;
    private LocalDate date;
    private Supplier supplier;
    private ArrayList<PurchaseDetail> details;

    public Purchase(LocalDate date, Supplier supplier) {
        this.idPurchase = idCurrent++;
        this.date = date;
        this.supplier = supplier;
        this.details = new ArrayList<>();
    }

    public void addDetailPurchase(PurchaseDetail detail) {
        if (detail != null
                && detail.getStockPurchase() > 0
                && detail.getPurchasePrice() >= 0
                && detail.getProduct() != null) {
            details.add(detail);
        }
    }

    @Override
    public float computeTotal() {
        float total = 0f;
        if (details != null) {
            for (PurchaseDetail detail : details) {
                if (detail != null) {
                    total += detail.computeSubtotal();
                }
            }
        }
        return total;
    }

    public static int getIdCurrent() {
        return idCurrent;
    }

    public static void setIdCurrent(int idCurrent) {
        Purchase.idCurrent = idCurrent;
    }

    public int getIdPurchase() {
        return idPurchase;
    }

    public void setIdPurchase(int idPurchase) {
        this.idPurchase = idPurchase;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public Supplier getSupplier() {
        return supplier;
    }

    public void setSupplier(Supplier supplier) {
        this.supplier = supplier;
    }

    public ArrayList<PurchaseDetail> getDetails() {
        return details;
    }

    public void setDetails(ArrayList<PurchaseDetail> details) {
        this.details = details;
    }

    @Override
    public String toString() {
        return "Purchase{"
                + "idPurchase=" + idPurchase
                + ", date=" + date
                + ", supplier=" + supplier
                + ", details=" + details
                + ", total=" + computeTotal()
                + '}';
    }
}