package ec.edu.espe.bookstoreapp.model;

/**
 *
 * @author Dennis Noboa, 404 Founders, @ESPE
 */
public class SaleDetail {
    private static int idCurrent = 1;
    private int idDetail;
    private int quantityProduct;
    private Product product;

    public SaleDetail() {
        this.idDetail = idCurrent++;
    }

    public SaleDetail(Product product, int quantityProduct) {
        this.idDetail = idCurrent++;
        this.product = product;
        this.quantityProduct = quantityProduct;
    }

    public boolean validateProduct() {
        return product != null && quantityProduct > 0 && product.validateStock(quantityProduct);
    }

    public float computeSubtotal(float unitPrice, int quantityProduct) {
        return unitPrice * quantityProduct;
    }

    public float computeSubtotal() {
        if (product == null) {
            return 0.0f;
        }
        return computeSubtotal(product.getPrice(), quantityProduct);
    }

    public static int getIdCurrent() {
        return idCurrent;
    }

    public static void setIdCurrent(int idCurrent) {
        SaleDetail.idCurrent = idCurrent;
    }

    public int getIdDetail() {
        return idDetail;
    }

    public void setIdDetail(int idDetail) {
        this.idDetail = idDetail;
    }

    public int getQuantityProduct() {
        return quantityProduct;
    }

    public void setQuantityProduct(int quantityProduct) {
        this.quantityProduct = quantityProduct;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    @Override
    public String toString() {
        return "SaleDetail{"
                + "idDetail=" + idDetail
                + ", quantityProduct=" + quantityProduct
                + ", product=" + product
                + '}';
    }
}