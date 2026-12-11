
package ie.dbs.pubstock;

import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface SaleRepository extends JpaRepository<Sale, Integer> {

    // Returns sales from newest to oldest
    List<Sale> findAllByOrderBySaleDateDesc();

    // Retrieves sales within a specific date range
    List<Sale> findBySaleDateGreaterThanEqualAndSaleDateLessThan(
            LocalDateTime start, LocalDateTime end);
}
