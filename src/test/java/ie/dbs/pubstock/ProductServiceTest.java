package ie.dbs.pubstock;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProductServiceTest {

    private ProductRepository productRepository;
    private StockMovementRepository stockMovementRepository;
    private ProductService productService;
    private Product product;

    // Prepares an isolated environment before each test
    @BeforeEach
    void setUp() {
        productRepository = mock(ProductRepository.class);
        stockMovementRepository = mock(StockMovementRepository.class);

        productService = new ProductService(
                productRepository, stockMovementRepository);

        product = new Product(1, "Guinness", "Keg", 10);
    }

    @Test
    void shouldCountLowStockProducts() {
        Product lowStock = new Product(2, "Jameson", "Spirit", 3);
        Product normalStock = new Product(3, "Heineken", "Keg", 5);

        when(productRepository.findByActiveTrue())
                .thenReturn(List.of(product, lowStock, normalStock));

        assertEquals(1, productService.countLowStock());
    }

    @Test
    void shouldArchiveProduct() {
        when(productRepository.findById(1))
                .thenReturn(Optional.of(product));

        productService.archiveProduct(1);

        assertFalse(product.isActive());
        verify(productRepository).save(product);
    }

    @Test
    void shouldRestoreProduct() {
        product.setActive(false);

        when(productRepository.findById(1))
                .thenReturn(Optional.of(product));

        productService.restoreProduct(1);

        assertTrue(product.isActive());
        verify(productRepository).save(product);
    }

    @Test
    void shouldPreventDeletionWithMovementHistory() {
        when(stockMovementRepository.existsByProduct_Id(1))
                .thenReturn(true);

        boolean result = productService.deleteProduct(1);

        assertFalse(result);
        verify(productRepository, never()).deleteById(1);
    }

    @Test
    void shouldDeleteProductWithoutMovementHistory() {
        when(stockMovementRepository.existsByProduct_Id(1))
                .thenReturn(false);

        boolean result = productService.deleteProduct(1);

        assertTrue(result);
        verify(productRepository).deleteById(1);
    }

    @Test
    void shouldUpdateProductWithoutChangingStock() {
        when(productRepository.findById(1))
                .thenReturn(Optional.of(product));

        productService.updateProduct(1, "Guinness Draught", "Keg");

        assertEquals("Guinness Draught", product.getName());
        assertEquals("Keg", product.getCategory());
        assertEquals(10, product.getQuantity());

        verify(productRepository).save(product);
    }
}