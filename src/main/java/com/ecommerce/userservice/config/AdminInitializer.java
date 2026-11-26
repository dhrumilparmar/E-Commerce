package com.ecommerce.userservice.config;

import com.ecommerce.userservice.model.User;
import com.ecommerce.userservice.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminInitializer.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        String adminEmail = "admin@ecommerce.com";
        boolean adminExists = userRepository.findAll().stream()
                .anyMatch(user -> "Admin".equals(user.getRole()) || adminEmail.equals(user.getEmail()));

        if (!adminExists) {
            User admin = new User(
                    "Administrator",
                    adminEmail,
                    "9999999999",
                    passwordEncoder.encode("Admin123!"),
                    "Admin"
            );
            userRepository.save(admin);
            log.info("Default administrator account seeded successfully: {}", adminEmail);
        }
    }
}
