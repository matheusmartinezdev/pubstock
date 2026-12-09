package ie.dbs.pubstock;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

// Handles database operations for products
public interface ProductRepository extends JpaRepository<Product, Integer> {

    // Separates current stock from archived products
    List<Product> findByActiveTrue();

    List<Product> findByActiveFalse();
}