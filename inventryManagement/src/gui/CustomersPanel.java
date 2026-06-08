package gui;

import manager.CustomerManager;
import model.Customer;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class CustomersPanel extends JPanel {

    private final Runnable onDataChanged;
    private JTable customerTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JTextField nameField;
    private JTextField phoneField;
    private JTextField emailField;
    private Integer selectedCustomerId;

    public CustomersPanel(Runnable onDataChanged) {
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
        titlePanel.add(UIUtils.createTitleLabel("Customer Management"));
        titlePanel.add(Box.createVerticalStrut(4));
        titlePanel.add(UIUtils.createSubtitleLabel("Manage customer records for sales and billing"));

        searchField = UIUtils.createTextField(25);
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

        String[] columns = {"ID", "Name", "Phone", "Email"};
        tableModel = UIUtils.createTableModel(columns);
        customerTable = new JTable(tableModel);
        UIUtils.styleTable(customerTable);
        customerTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = customerTable.getSelectedRow();
                if (row >= 0) {
                    populateForm(row);
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(customerTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(222, 226, 230)));
        add(scrollPane, BorderLayout.CENTER);

        JPanel formPanel = UIUtils.createCardPanel("Customer Details");
        formPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        nameField = UIUtils.createTextField(15);
        phoneField = UIUtils.createTextField(15);
        emailField = UIUtils.createTextField(15);

        addFormField(formPanel, gbc, 0, "Name:", nameField);
        addFormField(formPanel, gbc, 1, "Phone:", phoneField);
        addFormField(formPanel, gbc, 2, "Email:", emailField);

        gbc.gridy = 3;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(12, 4, 0, 4);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnPanel.setOpaque(false);

        JButton addBtn = UIUtils.createSuccessButton("Add");
        JButton updateBtn = UIUtils.createPrimaryButton("Update");
        JButton deleteBtn = UIUtils.createDangerButton("Delete");
        JButton clearBtn = UIUtils.createSecondaryButton("Clear");

        addBtn.addActionListener(e -> addCustomer());
        updateBtn.addActionListener(e -> updateCustomer());
        deleteBtn.addActionListener(e -> deleteCustomer());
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

    public void refreshTable() {
        tableModel.setRowCount(0);
        List<Customer> customers = CustomerManager.getInstance()
                .searchCustomers(searchField.getText());
        for (Customer c : customers) {
            tableModel.addRow(new Object[]{
                    c.getId(), c.getName(), c.getPhone(), c.getEmail()
            });
        }
    }

    private void populateForm(int row) {
        selectedCustomerId = (Integer) tableModel.getValueAt(row, 0);
        nameField.setText(tableModel.getValueAt(row, 1).toString());
        phoneField.setText(tableModel.getValueAt(row, 2).toString());
        emailField.setText(tableModel.getValueAt(row, 3).toString());
    }

    private void addCustomer() {
        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();

        if (name.isEmpty() || phone.isEmpty()) {
            UIUtils.showError(this, "Name and phone are required.");
            return;
        }

        CustomerManager.getInstance().addCustomer(name, phone, email);
        clearForm();
        refreshTable();
        onDataChanged.run();
        UIUtils.showInfo(this, "Customer added successfully.");
    }

    private void updateCustomer() {
        if (selectedCustomerId == null) {
            UIUtils.showError(this, "Select a customer from the table to update.");
            return;
        }
        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();

        if (name.isEmpty() || phone.isEmpty()) {
            UIUtils.showError(this, "Name and phone are required.");
            return;
        }

        CustomerManager.getInstance().updateCustomer(selectedCustomerId, name, phone, email);
        clearForm();
        refreshTable();
        onDataChanged.run();
        UIUtils.showInfo(this, "Customer updated successfully.");
    }

    private void deleteCustomer() {
        if (selectedCustomerId == null) {
            UIUtils.showError(this, "Select a customer from the table to delete.");
            return;
        }
        if (!UIUtils.confirm(this, "Are you sure you want to delete this customer?")) {
            return;
        }
        CustomerManager.getInstance().deleteCustomer(selectedCustomerId);
        clearForm();
        refreshTable();
        onDataChanged.run();
        UIUtils.showInfo(this, "Customer deleted successfully.");
    }

    private void clearForm() {
        selectedCustomerId = null;
        nameField.setText("");
        phoneField.setText("");
        emailField.setText("");
        customerTable.clearSelection();
    }
}
