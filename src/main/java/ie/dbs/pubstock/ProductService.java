
package ie.dbs.pubstock;

import org.springframework.stereotype.Service;
import java.util.List;
import java.math.BigDecimal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;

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
        addProduct(name, category, quantity, null);
    }

    // Creates a product with an optional sale price
    public boolean addProduct(String name, String category,
                              int quantity, BigDecimal salePrice) {

        if (!isValidSalePrice(salePrice)) {
            return false;
        }

        Product product = new Product(0, name, category, quantity);
        product.setSalePrice(salePrice);

        productRepository.save(product);

        logger.info("Product added: {}", name);

        return true;
    }

    // Prevents deletion while another transaction is using the product
    @Transactional
    public boolean deleteProduct(int id) {

        Product product = productRepository
                .findByIdForUpdate(id).orElse(null);

        if (product == null) {
            return false;
        }

        // Preserves the stock movement and sales history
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

    @Transactional
    public void updateProduct(int id, String name, String category) {
        updateProduct(id, name, category, null);
    }

    // Updates product details without changing the stock quantity
    @Transactional
    public boolean updateProduct(int id, String name,
                                 String category, BigDecimal salePrice) {

        Product product = productRepository
                .findByIdForUpdate(id).orElse(null);

        if (product == null || !isValidSalePrice(salePrice)) {
            return false;
        }

        product.setName(name);
        product.setCategory(category);

        // Preserves the existing price when no new price is provided
        if (salePrice != null) {
            product.setSalePrice(salePrice);
        }

        productRepository.save(product);

        logger.info("Product updated: {}", name);

        return true;
    }

    // Validates monetary values before storing them in the database
    private boolean isValidSalePrice(BigDecimal salePrice) {

        if (salePrice == null) {
            return true;
        }

        return salePrice.signum() > 0
                && salePrice.stripTrailingZeros().scale() <= 2
                && salePrice.compareTo(new BigDecimal("99999999.99")) <= 0;
    }

    public List<Product> getArchivedProducts() {
        return productRepository.findByActiveFalse();
    }

    // Removes a product from the active list without deleting its history
    @Transactional
    public void archiveProduct(int id) {

        Product product = productRepository
                .findByIdForUpdate(id).orElse(null);

        if (product != null) {
            product.setActive(false);
            productRepository.save(product);

            logger.info("Product archived: {}", product.getName());
        }
    }

    // Returns an archived product to the active stock list
    @Transactional
    public void restoreProduct(int id) {

        Product product = productRepository
                .findByIdForUpdate(id).orElse(null);

        if (product != null) {
            product.setActive(true);
            productRepository.save(product);

            logger.info("Product restored: {}", product.getName());
        }
    }
}
