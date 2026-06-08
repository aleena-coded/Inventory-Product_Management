package gui;

import exceptions.EmptyCartException;
import exceptions.InvalidQuantityException;
import exceptions.OutOfStockException;
import exceptions.ProductNotFoundException;
import manager.CustomerManager;
import manager.InventoryManager;
import manager.SalesManager;
import model.Customer;
import model.Order;
import model.OrderItem;
import model.Product;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class SalesPanel extends JPanel {

    private final Runnable onDataChanged;
    private JComboBox<String> productCombo;
    private JComboBox<String> customerCombo;
    private JTextField quantityField;
    private JTable cartTable;
    private DefaultTableModel cartModel;
    private JLabel totalLabel;
    private JTextArea invoiceArea;

    public SalesPanel(Runnable onDataChanged) {
        this.onDataChanged = onDataChanged;
        setLayout(new BorderLayout(15, 15));
        setBackground(UIUtils.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        initComponents();
        refresh();
    }

    private void initComponents() {

        setLayout(new BorderLayout(15, 15));
        setBackground(UIUtils.BACKGROUND);

        JPanel mainPanel = new JPanel();
        mainPanel.setOpaque(false);
        mainPanel.setLayout(new BorderLayout(15, 15));

        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setOpaque(false);

        headerPanel.add(UIUtils.createTitleLabel("Sales & Cart"));
        headerPanel.add(Box.createVerticalStrut(5));
        headerPanel.add(UIUtils.createSubtitleLabel(
                "Add products to cart, manage quantities, and checkout"));

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        JPanel addPanel = UIUtils.createCardPanel("Add To Cart");
        addPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 15, 10));

        productCombo = new JComboBox<>();
        customerCombo = new JComboBox<>();
        quantityField = UIUtils.createTextField(5);
        quantityField.setText("1");

        JButton addToCartBtn = UIUtils.createSuccessButton("Add To Cart");
        addToCartBtn.addActionListener(e -> addToCart());

        addPanel.add(new JLabel("Product:"));
        addPanel.add(productCombo);

        addPanel.add(new JLabel("Customer:"));
        addPanel.add(customerCombo);

        addPanel.add(new JLabel("Qty:"));
        addPanel.add(quantityField);

        addPanel.add(addToCartBtn);

        JPanel centerContainer = new JPanel(new BorderLayout(15, 15));
        centerContainer.setOpaque(false);

        centerContainer.add(addPanel, BorderLayout.NORTH);

        JPanel contentPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        contentPanel.setOpaque(false);

        contentPanel.add(createCartSection());
        contentPanel.add(createInvoiceSection());

        centerContainer.add(contentPanel, BorderLayout.CENTER);

        mainPanel.add(centerContainer, BorderLayout.CENTER);

        add(mainPanel, BorderLayout.CENTER);
    }

    private JPanel createCartSection() {

        JPanel panel = UIUtils.createCardPanel("Shopping Cart");
        panel.setLayout(new BorderLayout(10, 10));

        String[] columns = {
                "Product ID",
                "Product",
                "Price",
                "Qty",
                "Subtotal"
        };

        cartModel = UIUtils.createTableModel(columns);
        cartTable = new JTable(cartModel);

        UIUtils.styleTable(cartTable);

        JScrollPane scrollPane = new JScrollPane(cartTable);

        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel =
                new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));

        buttonPanel.setOpaque(false);

        JButton updateBtn =
                UIUtils.createPrimaryButton("Update Qty");

        JButton removeBtn =
                UIUtils.createDangerButton("Remove");

        JButton clearBtn =
                UIUtils.createSecondaryButton("Clear Cart");

        JButton checkoutBtn =
                UIUtils.createSuccessButton("Checkout");

        updateBtn.addActionListener(e -> updateSelectedCartItem());
        removeBtn.addActionListener(e -> removeSelectedItem());
        clearBtn.addActionListener(e -> clearCart());
        checkoutBtn.addActionListener(e -> checkout());

        buttonPanel.add(updateBtn);
        buttonPanel.add(removeBtn);
        buttonPanel.add(clearBtn);
        buttonPanel.add(checkoutBtn);

        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }
    private JPanel createInvoiceSection() {
        JPanel panel = UIUtils.createCardPanel("Invoice Preview");
        panel.setLayout(new BorderLayout());

        invoiceArea = new JTextArea();
        invoiceArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        invoiceArea.setEditable(false);
        invoiceArea.setBackground(new Color(248, 249, 250));
        invoiceArea.setText("Complete a checkout to generate an invoice.");

        panel.add(new JScrollPane(invoiceArea), BorderLayout.CENTER);
        return panel;
    }

    public void refresh() {
        refreshProductCombo();
        refreshCustomerCombo();
        refreshCartTable();
    }

    private void refreshProductCombo() {
        productCombo.removeAllItems();
        for (Product p : InventoryManager.getInstance().getAllProducts()) {
            if (p.getQuantity() > 0) {
                productCombo.addItem(p.getId() + " - " + p.getName()
                        + " (Stock: " + p.getQuantity() + ", Rs." + String.format("%.2f", p.getPrice()) + ")");
            }
        }
    }

    private void refreshCustomerCombo() {
        customerCombo.removeAllItems();
        for (Customer c : CustomerManager.getInstance().getAllCustomers()) {
            customerCombo.addItem(c.getId() + " - " + c.getName());
        }
    }

    private void refreshCartTable() {
        cartModel.setRowCount(0);

        for (OrderItem item : SalesManager.getInstance().getCartItems()) {
            cartModel.addRow(new Object[]{
                    item.getProduct().getId(),
                    item.getProduct().getName(),
                    String.format("%.2f", item.getProduct().getPrice()),
                    item.getQuantity(),
                    String.format("%.2f", item.getSubtotal())
            });
        }
    }

    private int parseComboId(String item) {
        return Integer.parseInt(item.split(" - ")[0].trim());
    }

    private void addToCart() {
        if (productCombo.getSelectedItem() == null) {
            UIUtils.showError(this, "No products available to add.");
            return;
        }
        try {
            int productId = parseComboId(productCombo.getSelectedItem().toString());
            int quantity = Integer.parseInt(quantityField.getText().trim());
            SalesManager.getInstance().addToCart(productId, quantity);
            refreshCartTable();
            refreshProductCombo();
        } catch (NumberFormatException e) {
            UIUtils.showError(this, "Please enter a valid quantity.");
        } catch (ProductNotFoundException | OutOfStockException | InvalidQuantityException e) {
            UIUtils.showError(this, e.getMessage());
        }
    }

    private void updateSelectedCartItem() {
        int row = cartTable.getSelectedRow();
        if (row < 0) {
            UIUtils.showError(this, "Select a cart item to update.");
            return;
        }
        String input = JOptionPane.showInputDialog(this, "Enter new quantity:",
                cartModel.getValueAt(row, 3));
        if (input == null) {
            return;
        }
        try {
            int productId = (Integer) cartModel.getValueAt(row, 0);
            int quantity = Integer.parseInt(input.trim());
            SalesManager.getInstance().updateCartItemQuantity(productId, quantity);
            refreshCartTable();
            refreshProductCombo();
        } catch (NumberFormatException e) {
            UIUtils.showError(this, "Please enter a valid quantity.");
        } catch (ProductNotFoundException | OutOfStockException | InvalidQuantityException e) {
            UIUtils.showError(this, e.getMessage());
        }
    }

    private void removeSelectedItem() {
        int row = cartTable.getSelectedRow();
        if (row < 0) {
            UIUtils.showError(this, "Select a cart item to remove.");
            return;
        }
        int productId = (Integer) cartModel.getValueAt(row, 0);
        SalesManager.getInstance().removeFromCart(productId);
        refreshCartTable();
        refreshProductCombo();
    }

    private void clearCart() {
        if (SalesManager.getInstance().isCartEmpty()) {
            return;
        }
        if (UIUtils.confirm(this, "Clear all items from the cart?")) {
            SalesManager.getInstance().clearCart();
            refreshCartTable();
            refreshProductCombo();
            invoiceArea.setText("Complete a checkout to generate an invoice.");
        }
    }

    private void checkout() {
        if (customerCombo.getSelectedItem() == null) {
            UIUtils.showError(this, "Please add a customer first.");
            return;
        }
        try {
            int customerId = parseComboId(customerCombo.getSelectedItem().toString());
            Customer customer = CustomerManager.getInstance().findCustomerById(customerId);
            if (customer == null) {
                UIUtils.showError(this, "Selected customer not found.");
                return;
            }

            Order order = SalesManager.getInstance().checkout(customer);
            invoiceArea.setText(order.generateInvoice());
            refreshCartTable();
            refreshProductCombo();
            onDataChanged.run();
            UIUtils.showInfo(this, "Checkout successful! Order ID: " + order.getOrderId());
        } catch (EmptyCartException | OutOfStockException | InvalidQuantityException | ProductNotFoundException e) {
            UIUtils.showError(this, e.getMessage());
        }
    }
}
