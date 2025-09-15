package com.example.vms.config;

import com.example.vms.entity.Company;
import com.example.vms.entity.UserAccount;
import com.example.vms.enums.Role;
import com.example.vms.repository.CompanyRepository;
import com.example.vms.repository.UserAccountRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataLoader {

    @Bean
    CommandLineRunner seed(CompanyRepository companies,
                           UserAccountRepository users,
                           PasswordEncoder passwordEncoder) {
        return args -> {
            // Seed companies if none exist
            if (companies.count() == 0) {
                companies.save(Company.builder()
                        .name("TechPark A")
                        .address("Phase 1")
                        .domain("techparkA.com")
                        .build());

                companies.save(Company.builder()
                        .name("Industrial Park B")
                        .address("Phase 3")
                        .domain("iparkb.com")
                        .build());
            }

            // Seed admin user if none exist
            if (users.count() == 0) {
                UserAccount admin = UserAccount.builder()
                        .name("Admin User")
                        .email("admin@vms.com")
                        .password(passwordEncoder.encode("admin123")) // default password
                        .role(Role.ADMIN)
                        .build();

                users.save(admin);
            }
        };
    }
}
