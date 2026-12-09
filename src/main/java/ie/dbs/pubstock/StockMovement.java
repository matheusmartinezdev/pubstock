package ie.dbs.pubstock;

import jakarta.persistence.*;
import java.time.LocalDateTime;

// Stores the history of stock movements
@Entity
@Table(name = "stock_movements")
public class StockMovement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    // Multiple stock movements can belong to the same product
    @ManyToOne
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    private String type;
    private int quantity;

    // Records when the stock movement was registered
    private LocalDateTime movementDate;

    public StockMovement() {
    }

    public StockMovement(Product product, String type, int quantity) {
        this.product = product;
        this.type = type;
        this.quantity = quantity;
        this.movementDate = LocalDateTime.now();
    }

    public int getId() {
        return id;
    }

    public Product getProduct() {
        return product;
    }

    public String getType() {
        return type;
    }

    public int getQuantity() {
        return quantity;
    }

    public LocalDateTime getMovementDate() {
        return movementDate;
    }
}