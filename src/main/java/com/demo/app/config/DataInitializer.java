package com.demo.app.config;

import com.demo.app.entity.License;
import com.demo.app.entity.User;
import com.demo.app.repository.LicenseRepository;
import com.demo.app.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;
import java.util.UUID;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedDatabase(UserRepository userRepository, LicenseRepository licenseRepository) {
        return args -> {
            if (userRepository.count() > 0) return;

            // Seed users
            User admin = new User();
            admin.setUsername("admin");
            admin.setEmail("admin@demo.com");
            userRepository.save(admin);

            User guest = new User();
            guest.setUsername("guest");
            guest.setEmail("guest@demo.com");
            userRepository.save(guest);

            // Seed licenses
            License adminLicense = new License();
            adminLicense.setUser(admin);
            adminLicense.setLicenseKey(UUID.randomUUID().toString());
            adminLicense.setLicenseType("PRO");
            adminLicense.setValidFrom(LocalDate.now());
            adminLicense.setValidUntil(LocalDate.now().plusYears(1));
            adminLicense.setActive(true);
            licenseRepository.save(adminLicense);

            License guestLicense = new License();
            guestLicense.setUser(guest);
            guestLicense.setLicenseKey(UUID.randomUUID().toString());
            guestLicense.setLicenseType("FREE");
            guestLicense.setValidFrom(LocalDate.now());
            guestLicense.setValidUntil(LocalDate.now().plusMonths(1));
            guestLicense.setActive(true);
            licenseRepository.save(guestLicense);
        };
    }
}
