
package com.example.road_complaint_cms.config;

import com.example.road_complaint_cms.constants.RoleNames;
import com.example.road_complaint_cms.entity.Role;
import com.example.road_complaint_cms.repository.SystemRoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@ConditionalOnProperty(name = "app.data-initializer.enabled", havingValue = "true", matchIfMissing = true)
@RequiredArgsConstructor
@Order(1)
public class SystemRoleDataInitializer implements CommandLineRunner {

    private final SystemRoleRepository systemRoleRepository;

    @Override
    @Transactional
    public void run(String... args) {
        createRole(RoleNames.ADMIN, "System administrator");
        createRole(RoleNames.OFFICER, "Complaint handling officer");
    }

    private void createRole(String roleName, String description) {
        if (systemRoleRepository.existsByNameIgnoreCase(roleName)) {
            return;
        }

        Role role = new Role();
        role.setSystemRole(true);
        role.setName(roleName);
        role.setDescription(description);
        role.setActive(true);

        systemRoleRepository.save(role);
    }
}
