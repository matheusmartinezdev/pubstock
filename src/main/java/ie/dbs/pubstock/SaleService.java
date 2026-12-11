
package ie.dbs.pubstock;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class SaleService {

    private static final Logger logger =
            LoggerFactory.getLogger(SaleService.class);

    private final SaleRepository saleRepository;
    private final ProductRepository productRepository;
    private final StockMovementRepository stockMovementRepository;

    public SaleService(SaleRepository saleRepository,
                       ProductRepository productRepository,
                       StockMovementRepository stockMovementRepository) {

        this.saleRepository = saleRepository;
        this.productRepository = productRepository;
        this.stockMovementRepository = stockMovementRepository;
    }

    // Returns the complete sales history
    public List<Sale> getSales() {
        return saleRepository.findAllByOrderBySaleDateDesc();
    }

    // Returns sales registered during the current day
    public List<Sale> getTodaySales() {

        LocalDateTime start = LocalDate.now().atStartOfDay();
        LocalDateTime end = start.plusDays(1);

        return saleRepository
                .findBySaleDateGreaterThanEqualAndSaleDateLessThan(start, end);
    }

    // Calculates the total revenue from a list of sales
    public BigDecimal calculateRevenue(List<Sale> sales) {

        BigDecimal total = BigDecimal.ZERO;

        for (Sale sale : sales) {
            total = total.add(sale.getTotalPrice());
        }

        return total;
    }

    // Counts the total number of units sold
    public long countUnitsSold(List<Sale> sales) {

        long total = 0;

        for (Sale sale : sales) {
            total += sale.getQuantity();
        }

        return total;
    }

    // Keeps the sale, stock update and movement in the same transaction
    @Transactional
    public boolean registerSale(int productId, int quantity) {

        Product product = productRepository
                .findByIdForUpdate(productId).orElse(null);

        // Rejects invalid quantities and unavailable products
        if (product == null || !product.isActive() || quantity <= 0) {

            logger.warn("Invalid sale for product ID: {}", productId);
            return false;
        }

        // Prevents sales of products without a valid price
        if (product.getSalePrice() == null
                || product.getSalePrice().signum() <= 0) {

            logger.warn("Sale price not configured for product ID: {}", productId);
            return false;
        }

        // Prevents sales exceeding the available stock
        if (product.getQuantity() < quantity) {

            logger.warn("Insufficient stock for sale: Product ID {}", productId);
            return false;
        }

        Sale sale = new Sale(product, quantity, product.getSalePrice());

        product.setQuantity(product.getQuantity() - quantity);
        productRepository.save(product);

        saleRepository.save(sale);

        // Records the sale in the stock movement history
        StockMovement movement = new StockMovement(product, "SALE", quantity);
        stockMovementRepository.save(movement);

        logger.info("Sale registered: {} | Quantity: {} | Total: {}",
                product.getName(), quantity, sale.getTotalPrice());

        return true;
    }
}
