package ie.dbs.pubstock;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.security.crypto.password.PasswordEncoder;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Loads initial account passwords from environment variables
    @Override
    public void run(String... args) {

        createUser("manager", System.getenv("MANAGER_PASSWORD"), "MANAGER");
        createUser("staff", System.getenv("STAFF_PASSWORD"), "STAFF");
    }

    // Creates missing accounts without storing plain text passwords
    private void createUser(String username, String password, String role) {

        if (password == null || password.isBlank()) {
            return;
        }

        if (userRepository.findByUsername(username).isEmpty()) {

            AppUser user = new AppUser(
                    username,
                    passwordEncoder.encode(password),
                    role
            );

            userRepository.save(user);
        }
    }
}