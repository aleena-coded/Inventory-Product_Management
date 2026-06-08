package gui;

import exceptions.InvalidPriceException;
import exceptions.InvalidQuantityException;
import exceptions.ProductNotFoundException;
import manager.InventoryManager;
import model.Product;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class ProductsPanel extends JPanel {

    private final Runnable onDataChanged;
    private JTable productTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JTextField nameField;
    private JComboBox<String> categoryCombo;
    private JTextField priceField;
    private JTextField quantityField;
    private Integer selectedProductId;

    public ProductsPanel(Runnable onDataChanged) {
        this.onDataChanged = onDataChanged;
        setLayout(new BorderLayout(15, 15));
        setBackground(UIUtils.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        initComponents();
        refreshTable();
    }

    private void initComponents() {
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setOpaque(false);

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setOpaque(false);
        titlePanel.add(UIUtils.createTitleLabel("Product Management"));
        titlePanel.add(Box.createVerticalStrut(4));
        titlePanel.add(UIUtils.createSubtitleLabel("Add, update, delete, and search products"));

        searchField = UIUtils.createTextField(25);
        searchField.putClientProperty("JTextField.placeholderText", "Search by name, category, or ID...");
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { refreshTable(); }
            @Override
            public void removeUpdate(DocumentEvent e) { refreshTable(); }
            @Override
            public void changedUpdate(DocumentEvent e) { refreshTable(); }
        });

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        searchPanel.setOpaque(false);
        searchPanel.add(new JLabel("Search: "));
        searchPanel.add(searchField);

        topPanel.add(titlePanel, BorderLayout.WEST);
        topPanel.add(searchPanel, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        String[] columns = {"ID", "Name", "Category", "Price (Rs.)", "Quantity"};
        tableModel = UIUtils.createTableModel(columns);
        productTable = new JTable(tableModel);
        UIUtils.styleTable(productTable);
        productTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = productTable.getSelectedRow();
                if (row >= 0) {
                    populateForm(row);
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(productTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(222, 226, 230)));
        add(scrollPane, BorderLayout.CENTER);

        JPanel formPanel = UIUtils.createCardPanel("Product Details");
        formPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        nameField = UIUtils.createTextField(15);
        categoryCombo = new JComboBox<>();
        refreshCategories();
        categoryCombo.setEditable(true);
        priceField = UIUtils.createTextField(10);
        quantityField = UIUtils.createTextField(10);

        addFormField(formPanel, gbc, 0, "Name:", nameField);
        addFormField(formPanel, gbc, 1, "Category:", categoryCombo);
        addFormField(formPanel, gbc, 2, "Price:", priceField);
        addFormField(formPanel, gbc, 3, "Quantity:", quantityField);

        gbc.gridy = 4;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(12, 4, 0, 4);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnPanel.setOpaque(false);

        JButton addBtn = UIUtils.createSuccessButton("Add");
        JButton updateBtn = UIUtils.createPrimaryButton("Update");
        JButton deleteBtn = UIUtils.createDangerButton("Delete");
        JButton clearBtn = UIUtils.createSecondaryButton("Clear");

        addBtn.addActionListener(e -> addProduct());
        updateBtn.addActionListener(e -> updateProduct());
        deleteBtn.addActionListener(e -> deleteProduct());
        clearBtn.addActionListener(e -> clearForm());

        btnPanel.add(addBtn);
        btnPanel.add(updateBtn);
        btnPanel.add(deleteBtn);
        btnPanel.add(clearBtn);

        formPanel.add(btnPanel, gbc);
        add(formPanel, BorderLayout.SOUTH);
    }

    private void addFormField(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent field) {
        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.gridwidth = 1;
        gbc.weightx = 0;
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(field, gbc);
    }

    private void refreshCategories() {
        categoryCombo.removeAllItems();
        for (String cat : InventoryManager.getInstance().getCategories()) {
            categoryCombo.addItem(cat);
        }
    }

    public void refreshTable() {
        tableModel.setRowCount(0);
        List<Product> products = InventoryManager.getInstance()
                .searchProducts(searchField.getText());
        for (Product p : products) {
            tableModel.addRow(new Object[]{
                    p.getId(), p.getName(), p.getCategory(),
                    String.format("%.2f", p.getPrice()), p.getQuantity()
            });
        }
        refreshCategories();
    }

    private void populateForm(int row) {
        selectedProductId = (Integer) tableModel.getValueAt(row, 0);
        nameField.setText(tableModel.getValueAt(row, 1).toString());
        categoryCombo.setSelectedItem(tableModel.getValueAt(row, 2).toString());
        priceField.setText(tableModel.getValueAt(row, 3).toString());
        quantityField.setText(tableModel.getValueAt(row, 4).toString());
    }

    private void addProduct() {
        try {
            String name = nameField.getText().trim();
            String category = categoryCombo.getEditor().getItem().toString().trim();
            double price = Double.parseDouble(priceField.getText().trim());
            int quantity = Integer.parseInt(quantityField.getText().trim());

            InventoryManager.getInstance().addProduct(name, category, price, quantity);
            clearForm();
            refreshTable();
            onDataChanged.run();
            UIUtils.showInfo(this, "Product added successfully.");
        } catch (NumberFormatException e) {
            UIUtils.showError(this, "Please enter valid numeric values for price and quantity.");
        } catch (InvalidPriceException | InvalidQuantityException e) {
            UIUtils.showError(this, e.getMessage());
        } catch (IllegalArgumentException e) {
            UIUtils.showError(this, e.getMessage());
        }
    }

    private void updateProduct() {
        if (selectedProductId == null) {
            UIUtils.showError(this, "Select a product from the table to update.");
            return;
        }
        try {
            String name = nameField.getText().trim();
            String category = categoryCombo.getEditor().getItem().toString().trim();
            double price = Double.parseDouble(priceField.getText().trim());
            int quantity = Integer.parseInt(quantityField.getText().trim());

            InventoryManager.getInstance().updateProduct(selectedProductId, name, category, price, quantity);
            clearForm();
            refreshTable();
            onDataChanged.run();
            UIUtils.showInfo(this, "Product updated successfully.");
        } catch (NumberFormatException e) {
            UIUtils.showError(this, "Please enter valid numeric values for price and quantity.");
        } catch (ProductNotFoundException | InvalidPriceException | InvalidQuantityException e) {
            UIUtils.showError(this, e.getMessage());
        }
    }

    private void deleteProduct() {
        if (selectedProductId == null) {
            UIUtils.showError(this, "Select a product from the table to delete.");
            return;
        }
        if (!UIUtils.confirm(this, "Are you sure you want to delete this product?")) {
            return;
        }
        try {
            InventoryManager.getInstance().deleteProduct(selectedProductId);
            clearForm();
            refreshTable();
            onDataChanged.run();
            UIUtils.showInfo(this, "Product deleted successfully.");
        } catch (ProductNotFoundException e) {
            UIUtils.showError(this, e.getMessage());
        }
    }

    private void clearForm() {
        selectedProductId = null;
        nameField.setText("");
        priceField.setText("");
        quantityField.setText("");
        if (categoryCombo.getItemCount() > 0) {
            categoryCombo.setSelectedIndex(0);
        }
        productTable.clearSelection();
    }
}
