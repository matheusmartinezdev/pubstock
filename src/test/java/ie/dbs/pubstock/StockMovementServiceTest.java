
package ie.dbs.pubstock;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class StockMovementServiceTest {

    private ProductRepository productRepository;
    private StockMovementRepository stockMovementRepository;
    private StockMovementService stockMovementService;
    private Product product;

    // Prepares an isolated environment before each test
    @BeforeEach
    void setUp() {

        productRepository = mock(ProductRepository.class);
        stockMovementRepository = mock(StockMovementRepository.class);

        stockMovementService = new StockMovementService(
                stockMovementRepository, productRepository);

        product = new Product(1, "Guinness", "Keg", 10);

        when(productRepository.findByIdForUpdate(1))
                .thenReturn(Optional.of(product));
    }

    @Test
    void deliveryShouldIncreaseStock() {

        boolean result = stockMovementService.addMovement(1, "IN", 5);

        assertTrue(result);
        assertEquals(15, product.getQuantity());

        verify(stockMovementRepository).save(any(StockMovement.class));
    }

    @Test
    void removalShouldDecreaseStock() {

        boolean result = stockMovementService.addMovement(1, "OUT", 3);

        assertTrue(result);
        assertEquals(7, product.getQuantity());
    }

    @Test
    void wasteShouldDecreaseStock() {

        boolean result = stockMovementService.addMovement(1, "WASTE", 2);

        assertTrue(result);
        assertEquals(8, product.getQuantity());
    }

    @Test
    void movementShouldRejectInsufficientStock() {

        boolean result = stockMovementService.addMovement(1, "OUT", 20);

        assertFalse(result);
        assertEquals(10, product.getQuantity());

        verify(stockMovementRepository, never())
                .save(any(StockMovement.class));
    }

    @Test
    void movementShouldRejectInvalidQuantity() {

        boolean result = stockMovementService.addMovement(1, "IN", -5);

        assertFalse(result);
        assertEquals(10, product.getQuantity());
    }

    @Test
    void movementShouldRejectArchivedProduct() {

        product.setActive(false);

        boolean result = stockMovementService.addMovement(1, "IN", 5);

        assertFalse(result);
        assertEquals(10, product.getQuantity());
    }

    // Prevents manual sales from bypassing the sales system
    @Test
    void movementShouldRejectManualSale() {

        boolean result = stockMovementService.addMovement(1, "SALE", 3);

        assertFalse(result);
        assertEquals(10, product.getQuantity());

        verify(productRepository, never()).save(any(Product.class));

        verify(stockMovementRepository, never())
                .save(any(StockMovement.class));
    }

    @Test
    void movementShouldRejectUnknownType() {

        boolean result = stockMovementService.addMovement(1, "INVALID", 3);

        assertFalse(result);
        assertEquals(10, product.getQuantity());

        verify(stockMovementRepository, never())
                .save(any(StockMovement.class));
    }

    @Test
    void movementShouldRejectMissingProduct() {

        when(productRepository.findByIdForUpdate(99))
                .thenReturn(Optional.empty());

        boolean result = stockMovementService.addMovement(99, "IN", 5);

        assertFalse(result);

        verify(productRepository, never()).save(any(Product.class));

        verify(stockMovementRepository, never())
                .save(any(StockMovement.class));
    }
}
