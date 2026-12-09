package ie.dbs.pubstock;

import org.springframework.data.jpa.repository.JpaRepository;

public interface StockMovementRepository
        extends JpaRepository<StockMovement, Integer> {

    // Checks whether a product has any recorded stock movements
    boolean existsByProduct_Id(int productId);
}