package gui;

import manager.InventoryManager;
import manager.SalesManager;
import model.Order;
import model.Product;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class ReportsPanel extends JPanel {

    private JTabbedPane reportTabs;
    private DefaultTableModel lowStockModel;
    private DefaultTableModel salesModel;
    private DefaultTableModel inventoryModel;
    private JTextArea revenueArea;

    public ReportsPanel() {
        setLayout(new BorderLayout(15, 15));
        setBackground(UIUtils.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        initComponents();
    }

    private void initComponents() {
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.setOpaque(false);
        topPanel.add(UIUtils.createTitleLabel("Reports & Analytics"));
        topPanel.add(Box.createVerticalStrut(4));
        topPanel.add(UIUtils.createSubtitleLabel("View inventory, sales, and revenue reports"));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.add(topPanel, BorderLayout.WEST);

        JButton refreshBtn = UIUtils.createPrimaryButton("Refresh Reports");
        refreshBtn.addActionListener(e -> refresh());
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.setOpaque(false);
        btnPanel.add(refreshBtn);
        headerPanel.add(btnPanel, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        reportTabs = new JTabbedPane();
        reportTabs.setFont(new Font("Segoe UI", Font.BOLD, 13));

        reportTabs.addTab("Low Stock", createLowStockPanel());
        reportTabs.addTab("Sales Report", createSalesPanel());
        reportTabs.addTab("Inventory Report", createInventoryPanel());
        reportTabs.addTab("Revenue Summary", createRevenuePanel());

        add(reportTabs, BorderLayout.CENTER);
    }

    private JPanel createLowStockPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UIUtils.BACKGROUND);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] columns = {"ID", "Name", "Category", "Quantity", "Status"};
        lowStockModel = UIUtils.createTableModel(columns);
        JTable table = new JTable(lowStockModel);
        UIUtils.styleTable(table);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createSalesPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UIUtils.BACKGROUND);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] columns = {"Order ID", "Customer", "Date", "Items", "Total (Rs.)"};
        salesModel = UIUtils.createTableModel(columns);
        JTable table = new JTable(salesModel);
        UIUtils.styleTable(table);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createInventoryPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UIUtils.BACKGROUND);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] columns = {"ID", "Name", "Category", "Price (Rs.)", "Quantity", "Value (Rs.)"};
        inventoryModel = UIUtils.createTableModel(columns);
        JTable table = new JTable(inventoryModel);
        UIUtils.styleTable(table);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createRevenuePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UIUtils.BACKGROUND);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        revenueArea = new JTextArea();
        revenueArea.setFont(new Font("Consolas", Font.PLAIN, 14));
        revenueArea.setEditable(false);
        revenueArea.setBackground(Color.WHITE);
        revenueArea.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        panel.add(new JScrollPane(revenueArea), BorderLayout.CENTER);
        return panel;
    }

    public void refresh() {
        refreshLowStock();
        refreshSales();
        refreshInventory();
        refreshRevenue();
    }

    private void refreshLowStock() {
        lowStockModel.setRowCount(0);
        InventoryManager inventory = InventoryManager.getInstance();
        int threshold = inventory.getLowStockThreshold();

        for (Product p : inventory.getLowStockProducts()) {
            String status = p.getQuantity() == 0 ? "OUT OF STOCK" : "LOW STOCK";
            lowStockModel.addRow(new Object[]{
                    p.getId(), p.getName(), p.getCategory(), p.getQuantity(), status
            });
        }

        if (lowStockModel.getRowCount() == 0) {
            lowStockModel.addRow(new Object[]{"—", "No low stock items", "—", "—",
                    "All above threshold (" + threshold + ")"});
        }
    }

    private void refreshSales() {
        salesModel.setRowCount(0);
        for (Order order : SalesManager.getInstance().getAllOrders()) {
            salesModel.addRow(new Object[]{
                    order.getOrderId(),
                    order.getCustomer().getName(),
                    order.getFormattedDate(),
                    order.getItems().size(),
                    String.format("%.2f", order.getTotalAmount())
            });
        }

        if (salesModel.getRowCount() == 0) {
            salesModel.addRow(new Object[]{"—", "No sales yet", "—", "—", "—"});
        }
    }

    private void refreshInventory() {
        inventoryModel.setRowCount(0);
        double grandTotal = 0;

        for (Product p : InventoryManager.getInstance().getAllProducts()) {
            double value = p.getPrice() * p.getQuantity();
            grandTotal += value;
            inventoryModel.addRow(new Object[]{
                    p.getId(), p.getName(), p.getCategory(),
                    String.format("%.2f", p.getPrice()),
                    p.getQuantity(),
                    String.format("%.2f", value)
            });
        }

        inventoryModel.addRow(new Object[]{
                "", "GRAND TOTAL", "", "", "",
                String.format("%.2f", grandTotal)
        });
    }

    private void refreshRevenue() {
        SalesManager sales = SalesManager.getInstance();
        InventoryManager inventory = InventoryManager.getInstance();

        StringBuilder report = new StringBuilder();
        report.append("══════════════════════════════════════════\n");
        report.append("         REVENUE & ANALYTICS SUMMARY\n");
        report.append("══════════════════════════════════════════\n\n");
        report.append(String.format("  Total Orders          : %d%n", sales.getTotalOrdersCount()));
        report.append(String.format("  Total Revenue         : Rs. %,.2f%n", sales.getTotalRevenue()));
        report.append(String.format("  Average Order Value   : Rs. %,.2f%n",
                sales.getTotalOrdersCount() > 0
                        ? sales.getTotalRevenue() / sales.getTotalOrdersCount() : 0));
        report.append("\n──────────────────────────────────────────\n\n");
        report.append(String.format("  Total Products        : %d%n", inventory.getTotalProductCount()));
        report.append(String.format("  Total Stock Units     : %d%n", inventory.getTotalStockUnits()));
        report.append(String.format("  Inventory Value       : Rs. %,.2f%n", inventory.getTotalInventoryValue()));
        report.append(String.format("  Low Stock Items       : %d%n", inventory.getLowStockProducts().size()));
        report.append("\n══════════════════════════════════════════\n");

        revenueArea.setText(report.toString());
    }
}
