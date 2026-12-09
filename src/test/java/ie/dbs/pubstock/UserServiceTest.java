
package ie.dbs.pubstock;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.session.SessionInformation;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Optional;
import java.util.List;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static ie.dbs.pubstock.UserService.CreateStaffResult.*;

class UserServiceTest {

    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;
    private SessionRegistry sessionRegistry;
    private UserService userService;

    @BeforeEach
    void setUp() {

        userRepository = mock(UserRepository.class);
        passwordEncoder = mock(PasswordEncoder.class);
        sessionRegistry = mock(SessionRegistry.class);

        userService = new UserService(
                userRepository,
                passwordEncoder,
                sessionRegistry
        );
    }

    // Checks that staff accounts are created with hashed passwords
    @Test
    void shouldCreateStaffAccount() {

        when(userRepository.findByUsername("john"))
                .thenReturn(Optional.empty());

        when(passwordEncoder.encode("Test1234"))
                .thenReturn("hashedPassword");

        var result = userService.createStaff("john", "Test1234");

        assertEquals(CREATED, result);

        verify(userRepository).save(argThat(user ->
                user.getUsername().equals("john")
                        && user.getPassword().equals("hashedPassword")
                        && user.getRole().equals("STAFF")
                        && user.isActive()
        ));
    }

    // Prevents accounts with duplicate usernames
    @Test
    void shouldRejectDuplicateUsername() {

        AppUser user = new AppUser("john", "hashedPassword", "STAFF");

        when(userRepository.findByUsername("john"))
                .thenReturn(Optional.of(user));

        var result = userService.createStaff("john", "Test1234");

        assertEquals(DUPLICATE_USERNAME, result);

        verify(userRepository, never()).save(any(AppUser.class));
    }

    // Rejects passwords that do not meet the minimum requirements
    @Test
    void shouldRejectInvalidPassword() {

        var result = userService.createStaff("john", "123");

        assertEquals(INVALID_PASSWORD, result);

        verify(userRepository, never()).save(any(AppUser.class));
    }

    // Rejects usernames containing invalid characters
    @Test
    void shouldRejectInvalidUsername() {

        var result = userService.createStaff("john smith", "Test1234");

        assertEquals(INVALID_USERNAME, result);

        verify(userRepository, never()).save(any(AppUser.class));
    }

    // Converts usernames to lowercase and removes surrounding spaces
    @Test
    void shouldNormaliseUsername() {

        when(userRepository.findByUsername("john"))
                .thenReturn(Optional.empty());

        when(passwordEncoder.encode("Test1234"))
                .thenReturn("hashedPassword");

        var result = userService.createStaff(" John ", "Test1234");

        assertEquals(CREATED, result);

        verify(userRepository).save(argThat(user ->
                user.getUsername().equals("john")
        ));
    }

    // Prevents duplicate usernames with different capitalisation
    @Test
    void shouldRejectDuplicateUsernameIgnoringCase() {

        AppUser user = new AppUser("john", "hashedPassword", "STAFF");

        when(userRepository.findByUsername("john"))
                .thenReturn(Optional.of(user));

        var result = userService.createStaff("JOHN", "Test1234");

        assertEquals(DUPLICATE_USERNAME, result);

        verify(userRepository, never()).save(any(AppUser.class));
    }

    // Checks that deactivation also expires existing sessions
    @Test
    void shouldDeactivateStaffAccount() {

        AppUser user = new AppUser("john", "hashedPassword", "STAFF");

        UserDetails principal = User.withUsername("john")
                .password("hashedPassword")
                .roles("STAFF")
                .build();

        SessionInformation session = new SessionInformation(
                principal, "session1", new Date()
        );

        when(userRepository.findById(1))
                .thenReturn(Optional.of(user));

        when(sessionRegistry.getAllPrincipals())
                .thenReturn(List.of(principal));

        when(sessionRegistry.getAllSessions(principal, false))
                .thenReturn(List.of(session));

        boolean result = userService.setStaffActive(1, false);

        assertTrue(result);
        assertFalse(user.isActive());
        assertTrue(session.isExpired());

        verify(userRepository).save(user);
    }

    // Allows previously deactivated staff accounts to be restored
    @Test
    void shouldReactivateStaffAccount() {

        AppUser user = new AppUser("john", "hashedPassword", "STAFF");
        user.setActive(false);

        when(userRepository.findById(1))
                .thenReturn(Optional.of(user));

        boolean result = userService.setStaffActive(1, true);

        assertTrue(result);
        assertTrue(user.isActive());

        verify(userRepository).save(user);
    }

    // Protects manager accounts from staff management operations
    @Test
    void shouldProtectManagerAccount() {

        AppUser manager = new AppUser(
                "manager", "hashedPassword", "MANAGER"
        );

        when(userRepository.findById(1))
                .thenReturn(Optional.of(manager));

        assertFalse(userService.setStaffActive(1, false));
        assertFalse(userService.resetStaffPassword(1, "NewPass123"));
        assertTrue(manager.isActive());

        verify(userRepository, never()).save(any(AppUser.class));
    }

    // Checks that password resets expire existing sessions
    @Test
    void shouldResetStaffPassword() {

        AppUser user = new AppUser("john", "oldHash", "STAFF");

        UserDetails principal = User.withUsername("john")
                .password("oldHash")
                .roles("STAFF")
                .build();

        SessionInformation session = new SessionInformation(
                principal, "session1", new Date()
        );

        when(userRepository.findById(1))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.encode("NewPass123"))
                .thenReturn("newHash");

        when(sessionRegistry.getAllPrincipals())
                .thenReturn(List.of(principal));

        when(sessionRegistry.getAllSessions(principal, false))
                .thenReturn(List.of(session));

        boolean result = userService.resetStaffPassword(1, "NewPass123");

        assertTrue(result);
        assertEquals("newHash", user.getPassword());
        assertTrue(session.isExpired());

        verify(userRepository).save(user);
    }
}
