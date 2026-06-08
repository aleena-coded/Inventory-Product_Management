package gui;

import manager.CustomerManager;
import manager.InventoryManager;
import manager.SalesManager;

import javax.swing.*;
import java.awt.*;

public class DashboardPanel extends JPanel {

    private JLabel productCountLabel;
    private JLabel customerCountLabel;
    private JLabel orderCountLabel;
    private JLabel revenueLabel;
    private JLabel stockUnitsLabel;
    private JLabel inventoryValueLabel;
    private JLabel lowStockLabel;

    public DashboardPanel() {
        setLayout(new BorderLayout(15, 15));
        setBackground(UIUtils.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        initComponents();
    }

    private void initComponents() {
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setOpaque(false);
        titlePanel.add(UIUtils.createTitleLabel("Dashboard"));
        titlePanel.add(Box.createVerticalStrut(4));
        titlePanel.add(UIUtils.createSubtitleLabel("Overview of your inventory and sales performance"));

        topPanel.add(titlePanel, BorderLayout.WEST);
        add(topPanel, BorderLayout.NORTH);

        JPanel cardsGrid = new JPanel(new GridLayout(2, 3, 15, 15));
        cardsGrid.setOpaque(false);

        productCountLabel = createStatValueLabel("0");
        customerCountLabel = createStatValueLabel("0");
        orderCountLabel = createStatValueLabel("0");
        revenueLabel = createStatValueLabel("Rs. 0");
        stockUnitsLabel = createStatValueLabel("0");
        inventoryValueLabel = createStatValueLabel("Rs. 0");

        cardsGrid.add(createStatCard("Total Products", productCountLabel, UIUtils.PRIMARY));
        cardsGrid.add(createStatCard("Total Customers", customerCountLabel, UIUtils.SUCCESS));
        cardsGrid.add(createStatCard("Total Orders", orderCountLabel, new Color(111, 66, 193)));
        cardsGrid.add(createStatCard("Total Revenue", revenueLabel, new Color(253, 126, 20)));
        cardsGrid.add(createStatCard("Stock Units", stockUnitsLabel, new Color(23, 162, 184)));
        cardsGrid.add(createStatCard("Inventory Value", inventoryValueLabel, new Color(102, 16, 242)));

        add(cardsGrid, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setOpaque(false);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));

        JPanel alertCard = UIUtils.createCardPanel("Low Stock Alerts");
        alertCard.setLayout(new BorderLayout());
        lowStockLabel = new JLabel("<html>No low stock items.</html>");
        lowStockLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lowStockLabel.setForeground(UIUtils.TEXT);
        alertCard.add(lowStockLabel, BorderLayout.CENTER);

        bottomPanel.add(alertCard, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private JPanel createStatCard(String title, JLabel valueLabel, Color accent) {
        JPanel card = UIUtils.createCardPanel(null);
        card.setLayout(new BorderLayout(0, 8));

        JPanel accentBar = new JPanel();
        accentBar.setBackground(accent);
        accentBar.setPreferredSize(new Dimension(4, 60));

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        titleLabel.setForeground(UIUtils.TEXT_MUTED);

        content.add(titleLabel);
        content.add(Box.createVerticalStrut(8));
        content.add(valueLabel);

        card.add(accentBar, BorderLayout.WEST);
        card.add(content, BorderLayout.CENTER);
        return card;
    }

    private JLabel createStatValueLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 26));
        label.setForeground(UIUtils.TEXT);
        return label;
    }

    public void refresh() {
        InventoryManager inventory = InventoryManager.getInstance();
        CustomerManager customers = CustomerManager.getInstance();
        SalesManager sales = SalesManager.getInstance();

        productCountLabel.setText(String.valueOf(inventory.getTotalProductCount()));
        customerCountLabel.setText(String.valueOf(customers.getTotalCustomerCount()));
        orderCountLabel.setText(String.valueOf(sales.getTotalOrdersCount()));
        revenueLabel.setText(String.format("Rs. %,.0f", sales.getTotalRevenue()));
        stockUnitsLabel.setText(String.valueOf(inventory.getTotalStockUnits()));
        inventoryValueLabel.setText(String.format("Rs. %,.0f", inventory.getTotalInventoryValue()));

        var lowStock = inventory.getLowStockProducts();
        if (lowStock.isEmpty()) {
            lowStockLabel.setText("<html><span style='color:#28a745;'>All products are sufficiently stocked.</span></html>");
        } else {
            StringBuilder html = new StringBuilder("<html>");
            for (var product : lowStock) {
                html.append(String.format(
                        "<span style='color:#dc3545;'>&#9888; %s</span> — %d units remaining<br>",
                        product.getName(), product.getQuantity()));
            }
            html.append("</html>");
            lowStockLabel.setText(html.toString());
        }
    }
}
