package manager;

import exceptions.InvalidPriceException;
import exceptions.InvalidQuantityException;
import model.Product;

public class ProductFactory {

    public static Product createProduct(int id, String name, String category, double price, int quantity)
            throws InvalidPriceException, InvalidQuantityException {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Product name cannot be empty.");
        }
        if (category == null || category.trim().isEmpty()) {
            throw new IllegalArgumentException("Product category cannot be empty.");
        }
        return new Product(id, name.trim(), category.trim(), price, quantity);
    }

    public static Product createElectronics(int id, String name, double price, int quantity)
            throws InvalidPriceException, InvalidQuantityException {
        return createProduct(id, name, "Electronics", price, quantity);
    }

    public static Product createClothing(int id, String name, double price, int quantity)
            throws InvalidPriceException, InvalidQuantityException {
        return createProduct(id, name, "Clothing", price, quantity);
    }

    public static Product createGrocery(int id, String name, double price, int quantity)
            throws InvalidPriceException, InvalidQuantityException {
        return createProduct(id, name, "Grocery", price, quantity);
    }
}
