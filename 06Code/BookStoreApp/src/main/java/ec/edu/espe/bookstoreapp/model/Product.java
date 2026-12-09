package ec.edu.espe.bookstoreapp.model;

/**
 *
 * @author Nestor Olivo, 404 Founders, @ESPE
 */
public abstract class Product {
    private static int currentId;
    protected int idProduct;
    protected String title;
    protected float price;
    protected int stock;
    protected String state;
    protected Editorial editorial;

    public Product(String title, float price, int stock, String state, Editorial editorial) {
        this.idProduct = ++currentId;
        this.title = title;
        this.price = price;
        this.stock = stock;
        this.state = state;
        this.editorial = editorial;
    }

    public boolean validateStock(int quantity) {
        return quantity > 0 && this.stock >= quantity;
    }

    public void updateStock(int quantity) {
        this.stock += quantity;
        if (this.stock < 0) {
            this.stock = 0;
        }
    }

    public static int getCurrentId() {
        return currentId;
    }

    public static void setCurrentId(int currentId) {
        Product.currentId = currentId;
    }

    public int getIdProduct() {
        return idProduct;
    }

    public void setIdProduct(int idProduct) {
        this.idProduct = idProduct;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public float getPrice() {
        return price;
    }

    public void setPrice(float price) {
        this.price = price;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public Editorial getEditorial() {
        return editorial;
    }

    public void setEditorial(Editorial editorial) {
        this.editorial = editorial;
    }

    @Override
    public String toString() {
        return "Product{"
                + "idProduct=" + idProduct
                + ", title='" + title + '\''
                + ", price=" + price
                + ", stock=" + stock
                + ", state='" + state + '\''
                + ", editorial=" + editorial
                + '}';
    }
}