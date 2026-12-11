
package ie.dbs.pubstock;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

// Represents a completed product sale
@Entity
@Table(name = "sales")
public class Sale {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    // Links each sale to an existing product
    @ManyToOne(optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    private int quantity;

    // Preserves the unit price at the time of sale
    @Column(precision = 10, scale = 2, nullable = false)
    private BigDecimal unitPrice;

    @Column(precision = 20, scale = 2, nullable = false)
    private BigDecimal totalPrice;

    private LocalDateTime saleDate;

    // Empty constructor required by JPA
    public Sale() {
    }

    public Sale(Product product, int quantity, BigDecimal unitPrice) {
        this.product = product;
        this.quantity = quantity;
        this.unitPrice = unitPrice;

        // Calculates the total value of the sale
        this.totalPrice = unitPrice.multiply(BigDecimal.valueOf(quantity));

        this.saleDate = LocalDateTime.now();
    }

    public int getId() {
        return id;
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public LocalDateTime getSaleDate() {
        return saleDate;
    }
}
