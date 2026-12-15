
package com.example.road_complaint_cms.repository;

import com.example.road_complaint_cms.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SystemRoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByNameIgnoreCase(String roleName);

    boolean existsByNameIgnoreCase(String roleName);

    // Checks every role in the shared roles table, the CRM's CITIZEN role included
    @Query(value = "select count(*) from roles where lower(name) = lower(:roleName)", nativeQuery = true)
    long countRolesWithName(@Param("roleName") String roleName);

    default boolean isRoleNameTaken(String roleName) {
        return countRolesWithName(roleName) > 0;
    }
}
