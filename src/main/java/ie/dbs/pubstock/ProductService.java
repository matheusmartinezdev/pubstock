package ie.dbs.pubstock;

import org.springframework.stereotype.Service;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class ProductService {

    private static final Logger logger =
            LoggerFactory.getLogger(ProductService.class);
    private final ProductRepository productRepository;
    private final StockMovementRepository stockMovementRepository;

    public ProductService(ProductRepository productRepository,
                          StockMovementRepository stockMovementRepository) {
        this.productRepository = productRepository;
        this.stockMovementRepository = stockMovementRepository;
    }

    // Only active products are displayed on the dashboard
    public List<Product> getProducts() {
        return productRepository.findByActiveTrue();
    }

    public void addProduct(String name, String category, int quantity) {
        Product product = new Product(0, name, category, quantity);
        productRepository.save(product);

        logger.info("Product added: {}", name);
    }

    public boolean deleteProduct(int id) {

        // Prevents deletion of products with stock movement history
        if (stockMovementRepository.existsByProduct_Id(id)) {
            logger.warn("Deletion blocked for product ID: {}", id);
            return false;
        }

        productRepository.deleteById(id);
        logger.info("Product deleted: ID {}", id);

        return true;
    }

    // Counts active products with fewer than 5 units in stock
    public int countLowStock() {
        int count = 0;

        for (Product product : productRepository.findByActiveTrue()) {
            if (product.getQuantity() < 5) {
                count++;
            }
        }

        return count;
    }

    public Product getProductById(int id) {
        return productRepository.findById(id).orElse(null);
    }

    // Updates product details without changing the stock quantity
    public void updateProduct(int id, String name, String category) {
        Product product = getProductById(id);

        if (product != null) {
            product.setName(name);
            product.setCategory(category);
            productRepository.save(product);
        }
    }

    public List<Product> getArchivedProducts() {
        return productRepository.findByActiveFalse();
    }

    // Removes a product from the active list without deleting its history
    public void archiveProduct(int id) {
        Product product = getProductById(id);

        if (product != null) {
            product.setActive(false);
            productRepository.save(product);

            logger.info("Product archived: {}", product.getName());
        }
    }

    // Returns an archived product to the active stock list
    public void restoreProduct(int id) {
        Product product = getProductById(id);

        if (product != null) {
            product.setActive(true);
            productRepository.save(product);

            logger.info("Product restored: {}", product.getName());
        }
    }
}