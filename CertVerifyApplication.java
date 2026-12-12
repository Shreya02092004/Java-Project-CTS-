package com.certverify;

import com.certverify.model.User;
import com.certverify.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@SpringBootApplication
public class CertVerifyApplication {

    public static void main(String[] args) {
        SpringApplication.run(CertVerifyApplication.class, args);
    }

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Automatically creates a default Admin account on first startup if it does not exist
    @Bean
    public CommandLineRunner createDefaultAdmin(UserRepository userRepo, BCryptPasswordEncoder encoder) {
        return args -> {
            String adminEmail = "admin@college.edu";
            if (!userRepo.existsByEmail(adminEmail)) {
                User admin = new User();
                admin.setFullName("System Administrator");
                admin.setEmail(adminEmail);
                admin.setRollNumber("ADMIN-001");
                admin.setDepartment("Administration");
                admin.setPasswordHash(encoder.encode("admin123"));
                admin.setRole(User.Role.ADMIN);
                userRepo.save(admin);
                System.out.println("Default Admin created -> Email: admin@college.edu | Password: admin123");
            }
        };
    }
}
