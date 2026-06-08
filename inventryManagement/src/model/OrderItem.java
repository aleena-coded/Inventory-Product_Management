package model;

public class OrderItem {

    private final Product product;
    private int quantity;
    private double subtotal;

    public OrderItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
        recalculateSubtotal();
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
        recalculateSubtotal();
    }

    public double getSubtotal() {
        return subtotal;
    }

    private void recalculateSubtotal() {
        this.subtotal = product.getPrice() * quantity;
    }

    @Override
    public String toString() {
        return String.format("%s x %d = %.2f", product.getName(), quantity, subtotal);
    }
}
