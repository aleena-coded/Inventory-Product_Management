package gui;

import filehandling.FileManager;
import manager.InventoryManager;
import manager.StockObserver;
import model.Product;
import model.User;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class MainFrame extends JFrame implements StockObserver {

    private final User currentUser;
    private DashboardPanel dashboardPanel;
    private ProductsPanel productsPanel;
    private CustomersPanel customersPanel;
    private SalesPanel salesPanel;
    private ReportsPanel reportsPanel;

    public MainFrame(User currentUser) {
        this.currentUser = currentUser;
        setTitle("Inventory & Sales Management System");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(900, 600));

        InventoryManager.getInstance().addObserver(this);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                handleClose();
            }
        });

        initComponents();
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UIUtils.BACKGROUND);

        root.add(createHeader(), BorderLayout.NORTH);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabbedPane.setBackground(UIUtils.BACKGROUND);

        dashboardPanel = new DashboardPanel();
        productsPanel = new ProductsPanel(this::refreshAllPanels);
        customersPanel = new CustomersPanel(this::refreshAllPanels);
        salesPanel = new SalesPanel(this::refreshAllPanels);
        reportsPanel = new ReportsPanel();

        tabbedPane.addTab("Dashboard", dashboardPanel);
        tabbedPane.addTab("Products", productsPanel);
        tabbedPane.addTab("Customers", customersPanel);
        tabbedPane.addTab("Sales", salesPanel);
        tabbedPane.addTab("Reports", reportsPanel);

        tabbedPane.addChangeListener(e -> {
            if (tabbedPane.getSelectedComponent() == dashboardPanel) {
                dashboardPanel.refresh();
            } else if (tabbedPane.getSelectedComponent() == reportsPanel) {
                reportsPanel.refresh();
            }
        });

        root.add(tabbedPane, BorderLayout.CENTER);
        root.add(createStatusBar(), BorderLayout.SOUTH);
        setContentPane(root);

        dashboardPanel.refresh();
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIUtils.PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

        JLabel title = new JLabel("Inventory & Sales Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(Color.WHITE);

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightPanel.setOpaque(false);

        JLabel userLabel = new JLabel("Logged in as: " + currentUser.getUsername()
                + " (" + currentUser.getRole() + ")");
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        userLabel.setForeground(new Color(200, 220, 255));

        JButton logoutBtn = UIUtils.createSecondaryButton("Logout");
        logoutBtn.setPreferredSize(new Dimension(90, 30));
        logoutBtn.addActionListener(e -> handleLogout());

        rightPanel.add(userLabel);
        rightPanel.add(logoutBtn);

        header.add(title, BorderLayout.WEST);
        header.add(rightPanel, BorderLayout.EAST);
        return header;
    }

    private JPanel createStatusBar() {
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBackground(new Color(248, 249, 250));
        statusBar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(222, 226, 230)));

        JLabel statusLabel = new JLabel("  Ready  |  Data auto-saves on exit");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        statusLabel.setForeground(UIUtils.TEXT_MUTED);
        statusLabel.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));

        statusBar.add(statusLabel, BorderLayout.WEST);
        return statusBar;
    }

    private void refreshAllPanels() {
        dashboardPanel.refresh();
        productsPanel.refreshTable();
        customersPanel.refreshTable();
        salesPanel.refresh();
        reportsPanel.refresh();
    }

    private void handleClose() {
        if (UIUtils.confirm(this, "Save data and exit the application?")) {
            FileManager.saveAll();
            dispose();
            System.exit(0);
        }
    }

    private void handleLogout() {
        if (UIUtils.confirm(this, "Save data and logout?")) {
            FileManager.saveAll();
            dispose();
            SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
        }
    }

    @Override
    public void onLowStock(Product product, int threshold) {
        SwingUtilities.invokeLater(() -> {
            // Observer pattern: notify admin of low stock
            System.out.println("[LOW STOCK ALERT] " + product.getName()
                    + " has only " + product.getQuantity() + " units left (threshold: " + threshold + ")");
        });
    }
}
