package ec.edu.espe.bookstoreapp.model;

/**
 *
 * @author Julian Olalla, 404 Founders, @ESPE
 */
public class PurchaseDetail {
    private static int idCurrent = 1;
    private int idPurchaseDetail;
    private int stockPurchase;
    private float purchasePrice;
    private Product product;

    public PurchaseDetail() {
        this.idPurchaseDetail = idCurrent++;
    }

    public PurchaseDetail(int stockPurchase, float purchasePrice, Product product) {
        this.idPurchaseDetail = idCurrent++;
        this.stockPurchase = stockPurchase;
        this.purchasePrice = purchasePrice;
        this.product = product;
    }

    public float computeSubtotal() {
        return stockPurchase * purchasePrice;
    }

    public static int getIdCurrent() {
        return idCurrent;
    }

    public static void setIdCurrent(int idCurrent) {
        PurchaseDetail.idCurrent = idCurrent;
    }

    public int getIdPurchaseDetail() {
        return idPurchaseDetail;
    }

    public void setIdPurchaseDetail(int idPurchaseDetail) {
        this.idPurchaseDetail = idPurchaseDetail;
    }

    public int getStockPurchase() {
        return stockPurchase;
    }

    public void setStockPurchase(int stockPurchase) {
        this.stockPurchase = stockPurchase;
    }

    public float getPurchasePrice() {
        return purchasePrice;
    }

    public void setPurchasePrice(float purchasePrice) {
        this.purchasePrice = purchasePrice;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    @Override
    public String toString() {
        return "PurchaseDetail{"
                + "idPurchaseDetail=" + idPurchaseDetail
                + ", stockPurchase=" + stockPurchase
                + ", purchasePrice=" + purchasePrice
                + ", product=" + product
                + '}';
    }
}