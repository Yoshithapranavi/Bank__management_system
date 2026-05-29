package com.bankmanagementsystem.config;

import com.bankmanagementsystem.entity.Customer;
import com.bankmanagementsystem.entity.Role;
import com.bankmanagementsystem.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedAdmin(CustomerRepository customerRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.admin.full-name}") String fullName,
            @Value("${app.admin.email}") String email,
            @Value("${app.admin.password}") String password) {
        return args -> {
            if (customerRepository.findByEmail(email.toLowerCase()).isEmpty()) {
                Customer admin = new Customer();
                admin.setFullName(fullName);
                admin.setEmail(email.toLowerCase());
                admin.setPhone("9999999999");
                admin.setPassword(passwordEncoder.encode(password));
                admin.setRole(Role.ADMIN);
                admin.setEnabled(true);
                customerRepository.save(admin);
            }
        };
    }
}
