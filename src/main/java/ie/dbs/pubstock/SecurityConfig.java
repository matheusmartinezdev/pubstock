package ie.dbs.pubstock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.session.SessionRegistryImpl;
import org.springframework.security.web.session.HttpSessionEventPublisher;

@Configuration
public class SecurityConfig {

    // Controls access to the application based on user roles
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http, SessionRegistry sessionRegistry) throws Exception {

        http
                .authorizeHttpRequests(auth -> auth

                        .requestMatchers("/style.css").permitAll()

                        // Restricts product management to managers
                        .requestMatchers("/add", "/edit", "/update",
                                "/delete", "/archive", "/archived",
                                "/restore").hasRole("MANAGER")
                                .requestMatchers("/users", "/users/**").hasRole("MANAGER")

// Allows managers and staff to access the sales system
                                .requestMatchers("/sales", "/sales/add")
                                .hasAnyRole("MANAGER", "STAFF")

                                .anyRequest().authenticated()
                )
                .formLogin(login -> login
                        .loginPage("/login")
                        .defaultSuccessUrl("/", true)
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                );
        // Enables session tracking without limiting simultaneous logins
        http.sessionManagement(session -> session
                .maximumSessions(-1)
                .sessionRegistry(sessionRegistry)
                .expiredUrl("/login?expired")
        );

        return http.build();
    }

    // Loads user accounts from the database instead of memory
    @Bean
    public UserDetailsService userDetailsService(UserRepository userRepository) {
        return new CustomUserDetailsService(userRepository);
    }

    // Uses BCrypt to hash and verify passwords
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    // Tracks authenticated user sessions
    @Bean
    public SessionRegistry sessionRegistry() {
        return new SessionRegistryImpl();
    }

    // Removes expired sessions from the session registry
    @Bean
    public HttpSessionEventPublisher httpSessionEventPublisher() {
        return new HttpSessionEventPublisher();
    }
}