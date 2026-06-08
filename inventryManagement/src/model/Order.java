package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Order {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private int orderId;
    private Customer customer;
    private final List<OrderItem> items;
    private double totalAmount;
    private LocalDateTime orderDate;

    public Order(int orderId, Customer customer) {
        this.orderId = orderId;
        this.customer = customer;
        this.items = new ArrayList<>();
        this.orderDate = LocalDateTime.now();
        this.totalAmount = 0.0;
    }

    public Order(int orderId, Customer customer, LocalDateTime orderDate) {
        this(orderId, customer);
        this.orderDate = orderDate;
    }

    public int getOrderId() {
        return orderId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public void addItem(OrderItem item) {
        items.add(item);
        recalculateTotal();
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public LocalDateTime getOrderDate() {
        return orderDate;
    }

    public String getFormattedDate() {
        return orderDate.format(FORMATTER);
    }

    private void recalculateTotal() {
        totalAmount = items.stream().mapToDouble(OrderItem::getSubtotal).sum();
    }

    public String generateInvoice() {
        StringBuilder invoice = new StringBuilder();
        invoice.append("═══════════════════════════════════════\n");
        invoice.append("              INVOICE\n");
        invoice.append("═══════════════════════════════════════\n");
        invoice.append(String.format("Order ID   : %d%n", orderId));
        invoice.append(String.format("Date       : %s%n", getFormattedDate()));
        invoice.append("───────────────────────────────────────\n");
        invoice.append("Customer Details:\n");
        invoice.append(String.format("  Name     : %s%n", customer.getName()));
        invoice.append(String.format("  Phone    : %s%n", customer.getPhone()));
        invoice.append(String.format("  Email    : %s%n", customer.getEmail()));
        invoice.append("───────────────────────────────────────\n");
        invoice.append(String.format("%-20s %8s %12s%n", "Item", "Qty", "Amount"));
        invoice.append("───────────────────────────────────────\n");

        for (OrderItem item : items) {
            invoice.append(String.format("%-20s %8d %12.2f%n",
                    item.getProduct().getName(),
                    item.getQuantity(),
                    item.getSubtotal()));
        }

        invoice.append("───────────────────────────────────────\n");
        invoice.append(String.format("TOTAL AMOUNT:              %12.2f%n", totalAmount));
        invoice.append("═══════════════════════════════════════\n");
        invoice.append("        Thank you for your purchase!\n");
        invoice.append("═══════════════════════════════════════\n");
        return invoice.toString();
    }

    @Override
    public String toString() {
        return String.format("Order[id=%d, customer=%s, total=%.2f, date=%s]",
                orderId, customer.getName(), totalAmount, getFormattedDate());
    }
}
