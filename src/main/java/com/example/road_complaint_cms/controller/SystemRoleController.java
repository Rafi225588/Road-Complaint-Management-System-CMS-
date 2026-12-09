
package com.example.road_complaint_cms.controller;

import com.example.road_complaint_cms.dto.request.SystemRoleRequest;
import com.example.road_complaint_cms.dto.response.SystemRoleResponse;
import com.example.road_complaint_cms.iservice.ISystemRoleService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/system-roles")
@RequiredArgsConstructor
@Validated
public class SystemRoleController {

    private final ISystemRoleService systemRoleService;

    @PostMapping
    public ResponseEntity<SystemRoleResponse> createRole(
            @Valid @RequestBody SystemRoleRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(systemRoleService.createRole(request));
    }

    @GetMapping
    public ResponseEntity<List<SystemRoleResponse>> getAllRoles() {
        return ResponseEntity.ok(systemRoleService.getAllRoles());
    }

    @GetMapping("/{id}")
    public ResponseEntity<SystemRoleResponse> getRoleById(
            @PathVariable @Positive Long id
    ) {
        return ResponseEntity.ok(systemRoleService.getRoleById(id));
    }

    @GetMapping("/name/{roleName}")
    public ResponseEntity<SystemRoleResponse> getRoleByName(
            @PathVariable String roleName
    ) {
        return ResponseEntity.ok(
                systemRoleService.getRoleByName(roleName)
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<SystemRoleResponse> updateRole(
            @PathVariable @Positive Long id,
            @Valid @RequestBody SystemRoleRequest request
    ) {
        return ResponseEntity.ok(
                systemRoleService.updateRole(id, request)
        );
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<SystemRoleResponse> updateRoleStatus(
            @PathVariable @Positive Long id,
            @RequestParam boolean active
    ) {
        return ResponseEntity.ok(
                systemRoleService.updateRoleStatus(id, active)
        );
    }
}
