package com.rsdesk.config.bootstrap;

import com.rsdesk.user.entity.User;
import com.rsdesk.user.enums.UserRole;
import com.rsdesk.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
public class AdminBootstrap implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {

        String adminEmail = "admin@rsdesk.com";

        if (userRepository.findByEmail(adminEmail).isPresent()) {
            System.out.println("✅ Admin already exists");
            return;
        }

        User admin = new User();
        admin.setName("Super Admin");
        admin.setEmail(adminEmail);
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setRole(UserRole.ADMIN);
        admin.setActive(true);

        userRepository.save(admin);

        System.out.println("🚀 Admin user created: admin@rsdesk.com / admin123");
    }
}
