package manager;

import exceptions.InvalidPriceException;
import exceptions.InvalidQuantityException;
import exceptions.ProductNotFoundException;
import model.Product;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.TreeSet;
import java.util.stream.Collectors;

public class InventoryManager {

    private static InventoryManager instance;

    private final ArrayList<Product> products;
    private final TreeSet<String> categories;
    private final List<StockObserver> observers;
    private int lowStockThreshold = 5;
    private int nextProductId = 1001;

    private InventoryManager() {
        products = new ArrayList<>();
        categories = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        observers = new ArrayList<>();
        seedDefaultCategories();
    }

    public static synchronized InventoryManager getInstance() {
        if (instance == null) {
            instance = new InventoryManager();
        }
        return instance;
    }

    private void seedDefaultCategories() {
        categories.add("Clothing");
        categories.add("Electronics");
        categories.add("Grocery");
        categories.add("Other");
    }

    public void addObserver(StockObserver observer) {
        observers.add(observer);
    }

    public void removeObserver(StockObserver observer) {
        observers.remove(observer);
    }

    private void notifyLowStock(Product product) {
        if (product.isLowStock(lowStockThreshold)) {
            for (StockObserver observer : observers) {
                observer.onLowStock(product, lowStockThreshold);
            }
        }
    }

    public Product addProduct(String name, String category, double price, int quantity)
            throws InvalidPriceException, InvalidQuantityException {
        Product product = ProductFactory.createProduct(nextProductId++, name, category, price, quantity);
        products.add(product);
        categories.add(category);
        notifyLowStock(product);
        return product;
    }

    public Product addProductWithId(int id, String name, String category, double price, int quantity)
            throws InvalidPriceException, InvalidQuantityException {
        Product product = ProductFactory.createProduct(id, name, category, price, quantity);
        products.add(product);
        categories.add(category);
        if (id >= nextProductId) {
            nextProductId = id + 1;
        }
        notifyLowStock(product);
        return product;
    }

    public void updateProduct(int id, String name, String category, double price, int quantity)
            throws ProductNotFoundException, InvalidPriceException, InvalidQuantityException {
        Product product = findProductById(id);
        product.setName(name);
        product.setCategory(category);
        product.setPrice(price);
        product.setQuantity(quantity);
        categories.add(category);
        notifyLowStock(product);
    }

    public void deleteProduct(int id) throws ProductNotFoundException {
        Product product = findProductById(id);
        products.remove(product);
    }

    public Product findProductById(int id) throws ProductNotFoundException {
        return products.stream()
                .filter(p -> p.getId() == id)
                .findFirst()
                .orElseThrow(() -> new ProductNotFoundException("Product not found with ID: " + id));
    }

    public List<Product> searchProducts(String query) {
        if (query == null || query.trim().isEmpty()) {
            return getAllProducts();
        }
        String lower = query.trim().toLowerCase();
        return products.stream()
                .filter(p -> p.getName().toLowerCase().contains(lower)
                        || p.getCategory().toLowerCase().contains(lower)
                        || String.valueOf(p.getId()).contains(lower))
                .sorted(Comparator.comparing(Product::getId))
                .collect(Collectors.toList());
    }

    public List<Product> getAllProducts() {
        return products.stream()
                .sorted(Comparator.comparing(Product::getId))
                .collect(Collectors.toList());
    }

    public List<Product> getLowStockProducts() {
        return products.stream()
                .filter(p -> p.isLowStock(lowStockThreshold))
                .sorted(Comparator.comparing(Product::getQuantity))
                .collect(Collectors.toList());
    }

    public TreeSet<String> getCategories() {
        return new TreeSet<>(categories);
    }

    public void setProducts(List<Product> loadedProducts) {
        products.clear();
        products.addAll(loadedProducts);
        for (Product p : loadedProducts) {
            categories.add(p.getCategory());
            if (p.getId() >= nextProductId) {
                nextProductId = p.getId() + 1;
            }
        }
    }

    public int getLowStockThreshold() {
        return lowStockThreshold;
    }

    public int getTotalProductCount() {
        return products.size();
    }

    public int getTotalStockUnits() {
        return products.stream().mapToInt(Product::getQuantity).sum();
    }

    public double getTotalInventoryValue() {
        return products.stream()
                .mapToDouble(p -> p.getPrice() * p.getQuantity())
                .sum();
    }
}
