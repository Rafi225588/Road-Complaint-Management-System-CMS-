package com.example.road_complaint_cms.repository;

import com.example.road_complaint_cms.constants.RoleNames;
import com.example.road_complaint_cms.entity.User;
import com.example.road_complaint_cms.enums.OfficerType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SystemUserRepository extends
        JpaRepository<User, Long>,
        JpaSpecificationExecutor<User> {
    @Override
    @EntityGraph(attributePaths = {"role", "district"})
    Page<User> findAll(Specification<User> spec, Pageable pageable);

    @EntityGraph(attributePaths = "role")
    Optional<User> findByEmailIgnoreCase(String email);

    boolean existsByEmployeeId(String employeeId);

    boolean existsBySuperAdminTrue();

    @EntityGraph(attributePaths = {"role", "district"})
    Optional<User> findByIdAndRole_NameIgnoreCase(
            Long id,
            String roleName
    );

    long countByRole_NameIgnoreCase(String roleName);

    @Query(value = "select count(*) from users where lower(email) = lower(:email)", nativeQuery = true)
    long countAccountsWithEmail(@Param("email") String email);

    default boolean isEmailTaken(String email) {
        return countAccountsWithEmail(email) > 0;
    }

    @EntityGraph(attributePaths = "role")
    @Query("""
            select u from User u
            where u.district.id = :districtId
              and u.officerType = :officerType
              and u.active = true
              and u.deleted = false
              and u.emailVerifiedAt is not null
              and upper(u.role.name) = upper(:roleName)
            order by u.districtAssignedAt asc, u.id asc
            """)
    List<User> findDistrictOfficers(
            @Param("districtId") Long districtId,
            @Param("officerType") OfficerType officerType,
            @Param("roleName") String roleName
    );

    default Optional<User> findDistrictSlotHolder(Long districtId, OfficerType officerType) {
        return findDistrictOfficers(districtId, officerType, RoleNames.OFFICER).stream().findFirst();
    }

    default boolean isDistrictSlotTaken(Long districtId, OfficerType officerType) {
        return findDistrictSlotHolder(districtId, officerType).isPresent();
    }
}
