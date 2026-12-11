
package ie.dbs.pubstock;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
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

        when(productRepository.findByIdForUpdate(1))
                .thenReturn(Optional.of(product));

        productService.archiveProduct(1);

        assertFalse(product.isActive());
        verify(productRepository).save(product);
    }

    @Test
    void shouldRestoreProduct() {

        product.setActive(false);

        when(productRepository.findByIdForUpdate(1))
                .thenReturn(Optional.of(product));

        productService.restoreProduct(1);

        assertTrue(product.isActive());
        verify(productRepository).save(product);
    }

    @Test
    void shouldPreventDeletionWithMovementHistory() {

        when(productRepository.findByIdForUpdate(1))
                .thenReturn(Optional.of(product));

        when(stockMovementRepository.existsByProduct_Id(1))
                .thenReturn(true);

        boolean result = productService.deleteProduct(1);

        assertFalse(result);
        verify(productRepository, never()).deleteById(1);
    }

    @Test
    void shouldDeleteProductWithoutMovementHistory() {

        when(productRepository.findByIdForUpdate(1))
                .thenReturn(Optional.of(product));

        when(stockMovementRepository.existsByProduct_Id(1))
                .thenReturn(false);

        boolean result = productService.deleteProduct(1);

        assertTrue(result);
        verify(productRepository).deleteById(1);
    }

    @Test
    void shouldUpdateProductWithoutChangingStock() {

        when(productRepository.findByIdForUpdate(1))
                .thenReturn(Optional.of(product));

        productService.updateProduct(1, "Guinness Draught", "Keg");

        assertEquals("Guinness Draught", product.getName());
        assertEquals("Keg", product.getCategory());
        assertEquals(10, product.getQuantity());

        verify(productRepository).save(product);
    }

    // Verifies that a new product is saved with the correct sale price
    @Test
    void shouldAddProductWithSalePrice() {

        BigDecimal price = new BigDecimal("7.50");

        boolean result = productService.addProduct(
                "Corona", "Bottle", 24, price);

        ArgumentCaptor<Product> captor =
                ArgumentCaptor.forClass(Product.class);

        verify(productRepository).save(captor.capture());

        Product savedProduct = captor.getValue();

        assertTrue(result);
        assertEquals("Corona", savedProduct.getName());
        assertEquals(24, savedProduct.getQuantity());
        assertEquals(price, savedProduct.getSalePrice());
    }

    @Test
    void shouldAddProductWithoutSalePrice() {

        boolean result = productService.addProduct(
                "Guinness", "Keg", 10, null);

        ArgumentCaptor<Product> captor =
                ArgumentCaptor.forClass(Product.class);

        verify(productRepository).save(captor.capture());

        assertTrue(result);
        assertNull(captor.getValue().getSalePrice());
    }

    // Rejects prices that violate the monetary validation rules
    @Test
    void shouldRejectInvalidSalePrices() {

        List<BigDecimal> invalidPrices = List.of(
                new BigDecimal("0.00"),
                new BigDecimal("-5.00"),
                new BigDecimal("7.555"),
                new BigDecimal("100000000.00")
        );

        for (BigDecimal price : invalidPrices) {

            boolean result = productService.addProduct(
                    "Corona", "Bottle", 24, price);

            assertFalse(result);
        }

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void shouldUpdateProductSalePriceWithoutChangingStock() {

        product.setSalePrice(new BigDecimal("7.50"));

        when(productRepository.findByIdForUpdate(1))
                .thenReturn(Optional.of(product));

        boolean result = productService.updateProduct(
                1, "Guinness", "Keg", new BigDecimal("8.50"));

        assertTrue(result);
        assertEquals(new BigDecimal("8.50"), product.getSalePrice());
        assertEquals(10, product.getQuantity());

        verify(productRepository).save(product);
    }

    @Test
    void shouldPreservePriceWhenNotProvided() {

        product.setSalePrice(new BigDecimal("7.50"));

        when(productRepository.findByIdForUpdate(1))
                .thenReturn(Optional.of(product));

        boolean result = productService.updateProduct(
                1, "Guinness Draught", "Keg", null);

        assertTrue(result);
        assertEquals(new BigDecimal("7.50"), product.getSalePrice());

        verify(productRepository).save(product);
    }

    @Test
    void shouldRejectInvalidPriceOnUpdate() {

        product.setSalePrice(new BigDecimal("7.50"));

        when(productRepository.findByIdForUpdate(1))
                .thenReturn(Optional.of(product));

        boolean result = productService.updateProduct(
                1, "New Name", "Keg", new BigDecimal("-5.00"));

        assertFalse(result);
        assertEquals("Guinness", product.getName());
        assertEquals(new BigDecimal("7.50"), product.getSalePrice());

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void shouldNotDeleteMissingProduct() {

        when(productRepository.findByIdForUpdate(99))
                .thenReturn(Optional.empty());

        boolean result = productService.deleteProduct(99);

        assertFalse(result);
        verify(productRepository, never()).deleteById(99);
    }
}
