package model;

import java.time.LocalDateTime;

public class TransactionHistory {

    private final int orderId;
    private final String description;
    private final double amount;
    private final LocalDateTime timestamp;

    public TransactionHistory(int orderId, String description, double amount, LocalDateTime timestamp) {
        this.orderId = orderId;
        this.description = description;
        this.amount = amount;
        this.timestamp = timestamp;
    }

    public int getOrderId() {
        return orderId;
    }

    public String getDescription() {
        return description;
    }

    public double getAmount() {
        return amount;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    @Override
    public String toString() {
        return String.format("Transaction[order=%d, desc=%s, amount=%.2f, time=%s]",
                orderId, description, amount, timestamp);
    }
}
