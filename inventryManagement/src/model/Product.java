package model;

import exceptions.InvalidPriceException;
import exceptions.InvalidQuantityException;

public class Product {

    private int id;
    private String name;
    private String category;
    private double price;
    private int quantity;

    public Product(int id, String name, String category, double price, int quantity)
            throws InvalidPriceException, InvalidQuantityException {
        this.id = id;
        this.name = name;
        this.category = category;
        setPrice(price);
        setQuantity(quantity);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) throws InvalidPriceException {
        if (price < 0) {
            throw new InvalidPriceException("Price cannot be negative: " + price);
        }
        this.price = price;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) throws InvalidQuantityException {
        if (quantity < 0) {
            throw new InvalidQuantityException("Quantity cannot be negative: " + quantity);
        }
        this.quantity = quantity;
    }

    public void reduceStock(int amount) throws InvalidQuantityException, exceptions.OutOfStockException {
        if (amount <= 0) {
            throw new InvalidQuantityException("Reduction amount must be positive.");
        }
        if (amount > quantity) {
            throw new exceptions.OutOfStockException(
                    "Insufficient stock for " + name + ". Available: " + quantity + ", Requested: " + amount);
        }
        this.quantity -= amount;
    }

    public boolean isLowStock(int threshold) {
        return quantity <= threshold;
    }

    @Override
    public String toString() {
        return String.format("Product[id=%d, name=%s, category=%s, price=%.2f, qty=%d]",
                id, name, category, price, quantity);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Product other)) {
            return false;
        }
        return id == other.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
