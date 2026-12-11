package ie.dbs.pubstock;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class StockMovementService {

    private static final Logger logger =
            LoggerFactory.getLogger(StockMovementService.class);
    private final StockMovementRepository stockMovementRepository;
    private final ProductRepository productRepository;

    public StockMovementService(
            StockMovementRepository stockMovementRepository,
            ProductRepository productRepository) {

        this.stockMovementRepository = stockMovementRepository;
        this.productRepository = productRepository;
    }

    public List<StockMovement> getMovements() {
        return stockMovementRepository.findAll();
    }

    // Keeps the stock update and movement record in the same transaction
    @Transactional
    public boolean addMovement(int productId, String type, int quantity) {

        Product product = productRepository.findByIdForUpdate(productId).orElse(null);

        // Rejects invalid movements and archived products
        if (product == null || !product.isActive() || quantity <= 0) {
            logger.warn("Invalid movement for product ID: {}", productId);
            return false;
        }

        if ("IN".equals(type)) {

            product.setQuantity(product.getQuantity() + quantity);

        } else if ("OUT".equals(type) || "WASTE".equals(type)) {

            // Prevents stock from becoming negative
            if (product.getQuantity() < quantity) {
                logger.warn("Insufficient stock for product ID: {}", productId);
                return false;
            }

            product.setQuantity(product.getQuantity() - quantity);

        } else {
            logger.warn("Invalid movement type: {}", type);
            return false;
        }

        productRepository.save(product);

        StockMovement movement = new StockMovement(product, type, quantity);
        stockMovementRepository.save(movement);

        logger.info("Stock movement registered: {} | {} | Quantity: {}",
                product.getName(), type, quantity);

        return true;
    }
}