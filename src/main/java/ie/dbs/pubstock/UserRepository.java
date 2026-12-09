package ie.dbs.pubstock;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<AppUser, Integer> {

    // Finds the user by username during authentication
    Optional<AppUser> findByUsername(String username);
}