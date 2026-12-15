
package com.example.road_complaint_cms.service;

import com.example.road_complaint_cms.constants.RoleNames;
import com.example.road_complaint_cms.dto.request.SystemRoleRequest;
import com.example.road_complaint_cms.dto.response.SystemRoleResponse;
import com.example.road_complaint_cms.entity.Role;
import com.example.road_complaint_cms.exception.ConflictException;
import com.example.road_complaint_cms.iservice.ISystemRoleService;
import com.example.road_complaint_cms.repository.SystemRoleRepository;

import jakarta.persistence.EntityNotFoundException;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SystemRoleServiceImpl implements ISystemRoleService {

    private static final Set<String> BUILT_IN_ROLES = Set.of(RoleNames.ADMIN, RoleNames.OFFICER);

    private final SystemRoleRepository systemRoleRepository;

    @Override
    @Transactional
    public SystemRoleResponse createRole(SystemRoleRequest request) {
        String roleName = normalizeRoleName(request.getRoleName());

        if (systemRoleRepository.isRoleNameTaken(roleName)) {
            throw new ConflictException(
                    "Role already exists: " + roleName
            );
        }

        Role role = new Role();
        role.setSystemRole(true);
        role.setName(roleName);
        role.setDescription(normalizeDescription(request.getDescription()));
        role.setActive(true);

        return mapToResponse(systemRoleRepository.save(role));
    }

    @Override
    public List<SystemRoleResponse> getAllRoles() {
        return systemRoleRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public SystemRoleResponse getRoleById(Long id) {
        return mapToResponse(findRoleById(id));
    }

    @Override
    public SystemRoleResponse getRoleByName(String roleName) {
        if (roleName == null || roleName.isBlank()) {
            throw new IllegalArgumentException("Role name is required");
        }

        Role role = systemRoleRepository
                .findByNameIgnoreCase(roleName.trim())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Role not found with name: " + roleName
                ));

        return mapToResponse(role);
    }

    @Override
    @Transactional
    public SystemRoleResponse updateRole(
            Long id,
            SystemRoleRequest request
    ) {
        Role role = findRoleById(id);
        requireEditable(role);
        String roleName = normalizeRoleName(request.getRoleName());

        if (!role.getName().equalsIgnoreCase(roleName)
                && systemRoleRepository.isRoleNameTaken(roleName)) {
            throw new ConflictException(
                    "Role already exists: " + roleName
            );
        }

        role.setName(roleName);
        role.setDescription(normalizeDescription(request.getDescription()));

        return mapToResponse(systemRoleRepository.save(role));
    }

    @Override
    @Transactional
    public SystemRoleResponse updateRoleStatus(Long id, boolean active) {
        Role role = findRoleById(id);
        requireEditable(role);
        role.setActive(active);

        return mapToResponse(systemRoleRepository.save(role));
    }

    private Role findRoleById(Long id) {
        return systemRoleRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Role not found with id: " + id
                ));
    }

    // ADMIN and OFFICER are used by the CMS security rules and are reset by the CRM on every start
    private void requireEditable(Role role) {
        if (BUILT_IN_ROLES.contains(role.getName().toUpperCase())) {
            throw new ConflictException(
                    "Built-in role " + role.getName() + " cannot be changed"
            );
        }
    }

    private String normalizeRoleName(String roleName) {
        if (roleName == null || roleName.isBlank()) {
            throw new IllegalArgumentException("Role name is required");
        }

        return roleName.trim().toUpperCase();
    }

    private String normalizeDescription(String description) {
        return description == null || description.isBlank()
                ? null
                : description.trim();
    }

    private SystemRoleResponse mapToResponse(Role role) {
        SystemRoleResponse response = new SystemRoleResponse();

        response.setId(role.getId());
        response.setRoleName(role.getName());
        response.setDescription(role.getDescription());
        response.setActive(role.isActive());
        response.setCreatedAt(role.getCreatedAt());

        return response;
    }
}
