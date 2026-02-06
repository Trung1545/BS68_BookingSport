package com.example.demo.config;

import com.example.demo.enums.Role;
import com.example.demo.enums.UserStatus;
import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final UserRepository userRepo;
    private final PasswordEncoder encoder;

    @Bean
    CommandLineRunner initAdmin() {
        return args -> {

            userRepo.findByEmail("admin@gmail.com").ifPresentOrElse(
                    user -> System.out.println("⚠️ Admin already exists"),
                    () -> {
                        User admin = new User();
                        admin.setEmail("admin@gmail.com");
                        admin.setPassword(encoder.encode("admin123"));
                        admin.setStatus(UserStatus.ACTIVE);

                        admin.addRole(Role.ADMIN);

                        userRepo.save(admin);


                        System.out.println("✅ ADMIN CREATED");
                        System.out.println("📧 admin@gmail.com");
                        System.out.println("🔑 admin123");
                    }
            );
        };
    }

}
