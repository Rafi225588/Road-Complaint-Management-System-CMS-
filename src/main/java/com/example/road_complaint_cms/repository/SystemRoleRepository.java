
package com.example.road_complaint_cms.repository;

import com.example.road_complaint_cms.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SystemRoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByNameIgnoreCase(String roleName);

    boolean existsByNameIgnoreCase(String roleName);
}
