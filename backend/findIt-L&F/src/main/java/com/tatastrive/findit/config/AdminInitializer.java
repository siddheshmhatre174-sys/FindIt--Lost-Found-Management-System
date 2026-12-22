package com.tatastrive.findit.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.tatastrive.findit.entity.User;
import com.tatastrive.findit.enums.Role;
import com.tatastrive.findit.repository.UserRepository;

@Configuration
public class AdminInitializer {
    @Value("${findit.admin.email:}")
    private String adminEmail;

    @Value("${findit.admin.password:}")
    private String adminPassword;

    @Bean
    public CommandLineRunner createAdmin(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            if (adminEmail == null || adminEmail.isBlank() || adminPassword == null || adminPassword.isBlank()) {
                System.out.println("Admin bootstrap skipped. Set FINDIT_ADMIN_EMAIL and FINDIT_ADMIN_PASSWORD to create an admin.");
                return;
            }
            if (adminPassword.length() < 12) {
                throw new IllegalStateException("FINDIT_ADMIN_PASSWORD must contain at least 12 characters.");
            }
            if (!userRepository.existsByEmail(adminEmail)) {
                User admin = new User();
                admin.setName("FindIt Admin");
                admin.setEmail(adminEmail.trim().toLowerCase());
                admin.setPassword(passwordEncoder.encode(adminPassword));
                admin.setRole(Role.ADMIN);
                admin.setActive(true);
                userRepository.save(admin);
                System.out.println("FindIt administrator account created.");
            }
        };
    }
}
