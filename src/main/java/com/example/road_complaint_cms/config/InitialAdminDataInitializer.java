
package com.example.road_complaint_cms.config;

import com.example.road_complaint_cms.constants.RoleNames;
import com.example.road_complaint_cms.entity.Role;
import com.example.road_complaint_cms.entity.User;
import com.example.road_complaint_cms.repository.SystemRoleRepository;
import com.example.road_complaint_cms.repository.SystemUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Component
@ConditionalOnProperty(name = "app.data-initializer.enabled", havingValue = "true", matchIfMissing = true)
@RequiredArgsConstructor
@Order(2)
public class InitialAdminDataInitializer implements CommandLineRunner {

    private final SystemUserRepository systemUserRepository;
    private final SystemRoleRepository systemRoleRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${admin.initial.full-name}")
    private String fullName;

    @Value("${admin.initial.email}")
    private String email;

    @Value("${admin.initial.phone-number}")
    private String phoneNumber;

    @Value("${admin.initial.password}")
    private String password;

    @Override
    @Transactional
    public void run(String... args) {

        if (!StringUtils.hasText(fullName)
                || !StringUtils.hasText(email)
                || !StringUtils.hasText(phoneNumber)
                || !StringUtils.hasText(password)) {
            throw new IllegalStateException("Initial admin configuration must not contain blank values");
        }

        if (systemUserRepository.existsBySuperAdminTrue()) {
            return;
        }

        if (systemUserRepository.isEmailTaken(email)) {
            throw new IllegalStateException("Initial admin email already exists but is not a Super Admin");
        }

        Role adminRole = systemRoleRepository.findByNameIgnoreCase(RoleNames.ADMIN)
                .orElseThrow(() -> new IllegalStateException("ADMIN role not found"));

        User admin = new User();
        admin.setSystemUser(true);
        admin.setFullName(fullName);
        admin.setEmail(email);
        admin.setPhoneNumber(phoneNumber);
        admin.setPasswordHash(passwordEncoder.encode(password));
        admin.setRole(adminRole);
        admin.setSuperAdmin(true);
        admin.setEmailVerified(true);
        admin.setActive(true);

        systemUserRepository.save(admin);
    }
}
