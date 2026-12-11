
package ie.dbs.pubstock;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SaleServiceTest {

    private SaleRepository saleRepository;
    private ProductRepository productRepository;
    private StockMovementRepository stockMovementRepository;
    private SaleService saleService;
    private Product product;

    // Prepares an isolated environment before each test
    @BeforeEach
    void setUp() {

        saleRepository = mock(SaleRepository.class);
        productRepository = mock(ProductRepository.class);
        stockMovementRepository = mock(StockMovementRepository.class);

        saleService = new SaleService(
                saleRepository,
                productRepository,
                stockMovementRepository);

        product = new Product(1, "Corona", "Bottle", 24);
        product.setSalePrice(new BigDecimal("7.50"));

        when(productRepository.findByIdForUpdate(1))
                .thenReturn(Optional.of(product));
    }

    // Verifies the sale, stock update and movement record
    @Test
    void shouldRegisterSaleAndReduceStock() {

        boolean result = saleService.registerSale(1, 3);

        assertTrue(result);
        assertEquals(21, product.getQuantity());

        ArgumentCaptor<Sale> saleCaptor =
                ArgumentCaptor.forClass(Sale.class);

        verify(saleRepository).save(saleCaptor.capture());

        Sale sale = saleCaptor.getValue();

        assertEquals(product, sale.getProduct());
        assertEquals(3, sale.getQuantity());
        assertEquals(new BigDecimal("7.50"), sale.getUnitPrice());
        assertEquals(new BigDecimal("22.50"), sale.getTotalPrice());

        ArgumentCaptor<StockMovement> movementCaptor =
                ArgumentCaptor.forClass(StockMovement.class);

        verify(stockMovementRepository).save(movementCaptor.capture());

        StockMovement movement = movementCaptor.getValue();

        assertEquals("SALE", movement.getType());
        assertEquals(3, movement.getQuantity());
        assertEquals(product, movement.getProduct());

        verify(productRepository).save(product);
    }

    @Test
    void shouldAllowSaleOfRemainingStock() {

        boolean result = saleService.registerSale(1, 24);

        assertTrue(result);
        assertEquals(0, product.getQuantity());

        verify(saleRepository).save(any(Sale.class));
    }

    @Test
    void shouldRejectInsufficientStock() {

        boolean result = saleService.registerSale(1, 30);

        assertFalse(result);
        assertEquals(24, product.getQuantity());

        verifyNoChanges();
    }

    @Test
    void shouldRejectArchivedProduct() {

        product.setActive(false);

        boolean result = saleService.registerSale(1, 3);

        assertFalse(result);
        assertEquals(24, product.getQuantity());

        verifyNoChanges();
    }

    @Test
    void shouldRejectMissingProduct() {

        when(productRepository.findByIdForUpdate(99))
                .thenReturn(Optional.empty());

        boolean result = saleService.registerSale(99, 3);

        assertFalse(result);

        verifyNoChanges();
    }

    @Test
    void shouldRejectProductWithoutPrice() {

        product.setSalePrice(null);

        boolean result = saleService.registerSale(1, 3);

        assertFalse(result);
        assertEquals(24, product.getQuantity());

        verifyNoChanges();
    }

    @Test
    void shouldRejectInvalidSalePrice() {

        product.setSalePrice(BigDecimal.ZERO);

        assertFalse(saleService.registerSale(1, 3));

        product.setSalePrice(new BigDecimal("-5.00"));

        assertFalse(saleService.registerSale(1, 3));
        assertEquals(24, product.getQuantity());

        verifyNoChanges();
    }

    @Test
    void shouldRejectInvalidQuantity() {

        assertFalse(saleService.registerSale(1, 0));
        assertFalse(saleService.registerSale(1, -3));

        assertEquals(24, product.getQuantity());

        verifyNoChanges();
    }

    // Ensures future price changes do not affect previous sales
    @Test
    void shouldPreserveOriginalSalePrice() {

        assertTrue(saleService.registerSale(1, 3));

        ArgumentCaptor<Sale> captor =
                ArgumentCaptor.forClass(Sale.class);

        verify(saleRepository).save(captor.capture());

        Sale sale = captor.getValue();

        product.setSalePrice(new BigDecimal("9.00"));

        assertEquals(new BigDecimal("7.50"), sale.getUnitPrice());
        assertEquals(new BigDecimal("22.50"), sale.getTotalPrice());
    }

    @Test
    void shouldCalculateRevenueAndUnitsSold() {

        Sale firstSale = new Sale(
                product, 3, new BigDecimal("7.50"));

        Sale secondSale = new Sale(
                product, 2, new BigDecimal("7.50"));

        List<Sale> sales = List.of(firstSale, secondSale);

        assertEquals(new BigDecimal("37.50"),
                saleService.calculateRevenue(sales));

        assertEquals(5L, saleService.countUnitsSold(sales));
    }

    @Test
    void shouldReturnTodaySales() {

        LocalDateTime start = LocalDate.now().atStartOfDay();
        LocalDateTime end = start.plusDays(1);

        Sale sale = new Sale(
                product, 2, new BigDecimal("7.50"));

        when(saleRepository
                .findBySaleDateGreaterThanEqualAndSaleDateLessThan(start, end))
                .thenReturn(List.of(sale));

        List<Sale> result = saleService.getTodaySales();

        assertEquals(1, result.size());
        assertEquals(sale, result.get(0));
    }

    @Test
    void shouldReturnSalesHistory() {

        Sale sale = new Sale(
                product, 3, new BigDecimal("7.50"));

        when(saleRepository.findAllByOrderBySaleDateDesc())
                .thenReturn(List.of(sale));

        assertEquals(List.of(sale), saleService.getSales());

        verify(saleRepository).findAllByOrderBySaleDateDesc();
    }

    // Ensures rejected sales do not modify any database records
    private void verifyNoChanges() {

        verify(productRepository, never())
                .save(any(Product.class));

        verify(saleRepository, never())
                .save(any(Sale.class));

        verify(stockMovementRepository, never())
                .save(any(StockMovement.class));
    }
}
