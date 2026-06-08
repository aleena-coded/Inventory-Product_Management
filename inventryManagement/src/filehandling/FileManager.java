package filehandling;

import exceptions.InvalidPriceException;
import exceptions.InvalidQuantityException;
import manager.CustomerManager;
import manager.InventoryManager;
import manager.SalesManager;
import model.Customer;
import model.Order;
import model.OrderItem;
import model.Product;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class FileManager {

    private static final String DATA_DIR = "data";
    private static final String PRODUCTS_FILE = DATA_DIR + File.separator + "products.txt";
    private static final String CUSTOMERS_FILE = DATA_DIR + File.separator + "customers.txt";
    private static final String ORDERS_FILE = DATA_DIR + File.separator + "orders.txt";
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final String DELIMITER = "\\|";

    private FileManager() {
    }

    public static void ensureDataDirectory() {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    public static void loadAll() {
        ensureDataDirectory();
        loadProducts();
        loadCustomers();
        loadOrders();
    }

    public static void saveAll() {
        ensureDataDirectory();
        saveProducts();
        saveCustomers();
        saveOrders();
    }

    public static void loadProducts() {
        File file = new File(PRODUCTS_FILE);
        if (!file.exists()) {
            seedSampleProducts();
            return;
        }

        List<Product> products = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                String[] parts = line.split(DELIMITER);
                if (parts.length >= 5) {
                    try {
                        Product product = new Product(
                                Integer.parseInt(parts[0].trim()),
                                parts[1].trim(),
                                parts[2].trim(),
                                Double.parseDouble(parts[3].trim()),
                                Integer.parseInt(parts[4].trim()));
                        products.add(product);
                    } catch (InvalidPriceException | InvalidQuantityException | NumberFormatException e) {
                        System.err.println("Skipping invalid product line: " + line);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading products: " + e.getMessage());
        }
        InventoryManager.getInstance().setProducts(products);
    }

    public static void saveProducts() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(PRODUCTS_FILE))) {
            writer.write("# id|name|category|price|quantity");
            writer.newLine();
            for (Product p : InventoryManager.getInstance().getAllProducts()) {
                writer.write(String.format("%d|%s|%s|%.2f|%d",
                        p.getId(), p.getName(), p.getCategory(), p.getPrice(), p.getQuantity()));
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error saving products: " + e.getMessage());
        }
    }

    public static void loadCustomers() {
        File file = new File(CUSTOMERS_FILE);
        if (!file.exists()) {
            seedSampleCustomers();
            return;
        }

        List<Customer> customers = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                String[] parts = line.split(DELIMITER);
                if (parts.length >= 4) {
                    customers.add(new Customer(
                            Integer.parseInt(parts[0].trim()),
                            parts[1].trim(),
                            parts[2].trim(),
                            parts[3].trim()));
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("Error loading customers: " + e.getMessage());
        }
        CustomerManager.getInstance().setCustomers(customers);
    }

    public static void saveCustomers() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(CUSTOMERS_FILE))) {
            writer.write("# id|name|phone|email");
            writer.newLine();
            for (Customer c : CustomerManager.getInstance().getAllCustomers()) {
                writer.write(String.format("%d|%s|%s|%s",
                        c.getId(), c.getName(), c.getPhone(), c.getEmail()));
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error saving customers: " + e.getMessage());
        }
    }

    public static void loadOrders() {
        File file = new File(ORDERS_FILE);
        if (!file.exists()) {
            return;
        }

        List<Order> orders = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                String[] parts = line.split(DELIMITER, 5);
                if (parts.length >= 5) {
                    int orderId = Integer.parseInt(parts[0].trim());
                    int customerId = Integer.parseInt(parts[1].trim());
                    LocalDateTime date = LocalDateTime.parse(parts[2].trim(), DATE_FORMAT);
                    Customer customer = CustomerManager.getInstance().findCustomerById(customerId);
                    if (customer == null) {
                        continue;
                    }
                    Order order = new Order(orderId, customer, date);
                    String itemsPart = parts[4].trim();
                    for (String itemStr : itemsPart.split(";")) {
                        String[] itemParts = itemStr.split(":");
                        if (itemParts.length == 2) {
                            int productId = Integer.parseInt(itemParts[0].trim());
                            int qty = Integer.parseInt(itemParts[1].trim());
                            try {
                                Product product = InventoryManager.getInstance().findProductById(productId);
                                order.addItem(new OrderItem(product, qty));
                            } catch (exceptions.ProductNotFoundException ignored) {
                                // Skip missing product references
                            }
                        }
                    }
                    orders.add(order);
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("Error loading orders: " + e.getMessage());
        }
        SalesManager.getInstance().setOrders(orders);
    }

    public static void saveOrders() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(ORDERS_FILE))) {
            writer.write("# orderId|customerId|date|total|productId:qty;productId:qty");
            writer.newLine();
            for (Order order : SalesManager.getInstance().getAllOrders()) {
                StringBuilder items = new StringBuilder();
                for (OrderItem item : order.getItems()) {
                    if (items.length() > 0) {
                        items.append(";");
                    }
                    items.append(item.getProduct().getId()).append(":").append(item.getQuantity());
                }
                writer.write(String.format("%d|%d|%s|%.2f|%s",
                        order.getOrderId(),
                        order.getCustomer().getId(),
                        order.getFormattedDate(),
                        order.getTotalAmount(),
                        items));
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error saving orders: " + e.getMessage());
        }
    }

    private static void seedSampleProducts() {
        InventoryManager inventory = InventoryManager.getInstance();
        try {
            inventory.addProductWithId(1001, "Laptop", "Electronics", 85000.0, 10);
            inventory.addProductWithId(1002, "Wireless Mouse", "Electronics", 2500.0, 50);
            inventory.addProductWithId(1003, "Office Chair", "Furniture", 15000.0, 8);
            inventory.addProductWithId(1004, "Notebook Pack", "Stationery", 450.0, 100);
            inventory.addProductWithId(1005, "T-Shirt", "Clothing", 1200.0, 3);
            saveProducts();
        } catch (InvalidPriceException | InvalidQuantityException e) {
            System.err.println("Error seeding products: " + e.getMessage());
        }
    }

    private static void seedSampleCustomers() {
        CustomerManager customers = CustomerManager.getInstance();
        customers.addCustomerWithId(2001, "Ali Khan", "0300-1234567", "ali.khan@email.com");
        customers.addCustomerWithId(2002, "Sara Ahmed", "0321-9876543", "sara.ahmed@email.com");
        customers.addCustomerWithId(2003, "Usman Malik", "0333-5551234", "usman.malik@email.com");
        saveCustomers();
    }
}
