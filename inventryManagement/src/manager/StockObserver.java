package manager;

import model.Product;

public interface StockObserver {
    void onLowStock(Product product, int threshold);
}
