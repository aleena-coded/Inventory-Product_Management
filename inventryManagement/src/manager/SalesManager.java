package manager;

import exceptions.EmptyCartException;
import exceptions.InvalidQuantityException;
import exceptions.OutOfStockException;
import exceptions.ProductNotFoundException;
import model.Customer;
import model.Order;
import model.OrderItem;
import model.Product;
import model.TransactionHistory;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

public class SalesManager {

    private static SalesManager instance;

    private final ArrayList<Order> orders;
    private final LinkedList<TransactionHistory> transactionHistory;
    private final ArrayList<OrderItem> cart;
    private int nextOrderId = 3001;

    private SalesManager() {
        orders = new ArrayList<>();
        transactionHistory = new LinkedList<>();
        cart = new ArrayList<>();
    }

    public static synchronized SalesManager getInstance() {
        if (instance == null) {
            instance = new SalesManager();
        }
        return instance;
    }

    public void addToCart(int productId, int quantity)
            throws ProductNotFoundException, OutOfStockException, InvalidQuantityException {
        if (quantity <= 0) {
            throw new InvalidQuantityException("Quantity must be greater than zero.");
        }

        Product product = InventoryManager.getInstance().findProductById(productId);
        if (quantity > product.getQuantity()) {
            throw new OutOfStockException(
                    "Not enough stock for " + product.getName() + ". Available: " + product.getQuantity());
        }

        for (OrderItem item : cart) {
            if (item.getProduct().getId() == productId) {
                int newQty = item.getQuantity() + quantity;
                if (newQty > product.getQuantity()) {
                    throw new OutOfStockException(
                            "Not enough stock for " + product.getName() + ". Available: " + product.getQuantity());
                }
                item.setQuantity(newQty);
                return;
            }
        }

        cart.add(new OrderItem(product, quantity));
    }

    public void updateCartItemQuantity(int productId, int quantity)
            throws ProductNotFoundException, OutOfStockException, InvalidQuantityException {
        if (quantity <= 0) {
            removeFromCart(productId);
            return;
        }

        Product product = InventoryManager.getInstance().findProductById(productId);
        if (quantity > product.getQuantity()) {
            throw new OutOfStockException(
                    "Not enough stock for " + product.getName() + ". Available: " + product.getQuantity());
        }

        for (OrderItem item : cart) {
            if (item.getProduct().getId() == productId) {
                item.setQuantity(quantity);
                return;
            }
        }
        throw new ProductNotFoundException("Product not in cart with ID: " + productId);
    }

    public void removeFromCart(int productId) {
        cart.removeIf(item -> item.getProduct().getId() == productId);
    }

    public void clearCart() {
        cart.clear();
    }

    public List<OrderItem> getCartItems() {
        return new ArrayList<>(cart);
    }

    public double getCartTotal() {
        return cart.stream().mapToDouble(OrderItem::getSubtotal).sum();
    }

    public boolean isCartEmpty() {
        return cart.isEmpty();
    }

    public Order checkout(Customer customer)
            throws EmptyCartException, OutOfStockException, InvalidQuantityException, ProductNotFoundException {
        if (cart.isEmpty()) {
            throw new EmptyCartException("Cannot checkout with an empty cart.");
        }

        InventoryManager inventory = InventoryManager.getInstance();
        for (OrderItem item : cart) {
            Product product = item.getProduct();
            if (item.getQuantity() > product.getQuantity()) {
                throw new OutOfStockException(
                        "Insufficient stock for " + product.getName() + " during checkout.");
            }
        }

        Order order = new Order(nextOrderId++, customer);
        for (OrderItem item : cart) {
            Product product = inventory.findProductById(item.getProduct().getId());
            product.reduceStock(item.getQuantity());
            order.addItem(new OrderItem(product, item.getQuantity()));
        }

        orders.add(order);
        transactionHistory.add(new TransactionHistory(
                order.getOrderId(),
                "Sale to " + customer.getName(),
                order.getTotalAmount(),
                order.getOrderDate()));

        cart.clear();
        return order;
    }

    public List<Order> getAllOrders() {
        return orders.stream()
                .sorted(Comparator.comparing(Order::getOrderDate).reversed())
                .collect(Collectors.toList());
    }

    public double getTotalRevenue() {
        return orders.stream().mapToDouble(Order::getTotalAmount).sum();
    }

    public int getTotalOrdersCount() {
        return orders.size();
    }

    public LinkedList<TransactionHistory> getTransactionHistory() {
        return new LinkedList<>(transactionHistory);
    }

    public void setOrders(List<Order> loadedOrders) {
        orders.clear();
        orders.addAll(loadedOrders);
        transactionHistory.clear();
        for (Order order : loadedOrders) {
            transactionHistory.add(new TransactionHistory(
                    order.getOrderId(),
                    "Sale to " + order.getCustomer().getName(),
                    order.getTotalAmount(),
                    order.getOrderDate()));
            if (order.getOrderId() >= nextOrderId) {
                nextOrderId = order.getOrderId() + 1;
            }
        }
    }
}
