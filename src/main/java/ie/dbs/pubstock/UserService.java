
package ie.dbs.pubstock;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.session.SessionInformation;
import org.springframework.security.core.userdetails.UserDetails;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Locale;
import java.nio.charset.StandardCharsets;

@Service
public class UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final SessionRegistry sessionRegistry;

    // Represents the possible results of account creation
    public enum CreateStaffResult {
        CREATED,
        INVALID_USERNAME,
        INVALID_PASSWORD,
        DUPLICATE_USERNAME
    }

    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       SessionRegistry sessionRegistry) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.sessionRegistry = sessionRegistry;
    }

    public List<AppUser> getUsers() {
        return userRepository.findAll();
    }

    // Creates individual staff accounts with hashed passwords
    public CreateStaffResult createStaff(String username, String password) {

        if (username == null) {
            return CreateStaffResult.INVALID_USERNAME;
        }

        // Keeps usernames consistent regardless of capitalisation
        username = username.trim().toLowerCase(Locale.ROOT);

        if (!username.matches("[a-z0-9._-]{3,30}")) {
            return CreateStaffResult.INVALID_USERNAME;
        }

        if (!isValidPassword(password)) {
            return CreateStaffResult.INVALID_PASSWORD;
        }

        // Prevents duplicate usernames
        if (userRepository.findByUsername(username).isPresent()) {
            return CreateStaffResult.DUPLICATE_USERNAME;
        }

        AppUser user = new AppUser(
                username,
                passwordEncoder.encode(password),
                "STAFF"
        );

        userRepository.save(user);

        logger.info("Staff account created: {}", username);

        return CreateStaffResult.CREATED;
    }

    // Changes account status while protecting manager accounts
    public boolean setStaffActive(int id, boolean active) {

        AppUser user = userRepository.findById(id).orElse(null);

        if (user == null || !"STAFF".equals(user.getRole())) {
            return false;
        }

        user.setActive(active);
        userRepository.save(user);

        // Revokes existing sessions when an account is deactivated
        if (!active) {
            expireUserSessions(user.getUsername());
        }

        logger.info("Account status updated: {} | Active: {}",
                user.getUsername(), active);

        return true;
    }

    // Allows staff passwords to be reset securely
    public boolean resetStaffPassword(int id, String password) {

        AppUser user = userRepository.findById(id).orElse(null);

        if (user == null || !"STAFF".equals(user.getRole())
                || !isValidPassword(password)) {
            return false;
        }

        user.setPassword(passwordEncoder.encode(password));
        userRepository.save(user);

        // Prevents access through sessions created before the password reset
        expireUserSessions(user.getUsername());

        logger.info("Password reset for user: {}", user.getUsername());

        return true;
    }

    // Validates password length and BCrypt input limits
    private boolean isValidPassword(String password) {

        return password != null
                && !password.isBlank()
                && password.length() >= 8
                && password.getBytes(StandardCharsets.UTF_8).length <= 72;
    }

    // Expires all authenticated sessions belonging to a user
    private void expireUserSessions(String username) {

        for (Object principal : sessionRegistry.getAllPrincipals()) {

            if (principal instanceof UserDetails userDetails
                    && userDetails.getUsername().equals(username)) {

                for (SessionInformation session :
                        sessionRegistry.getAllSessions(principal, false)) {

                    session.expireNow();
                }
            }
        }
    }
}
