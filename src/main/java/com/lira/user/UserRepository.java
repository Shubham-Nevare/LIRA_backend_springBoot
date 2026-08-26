package com.lira.user;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<AppUser, Long> {

    @Query("select u from AppUser u where lower(u.employeeId) = lower(:identifier) or lower(u.email) = lower(:identifier)")
    Optional<AppUser> findByEmployeeIdOrEmailIgnoreCase(@Param("identifier") String identifier);

    Optional<AppUser> findByEmail(String email);

    boolean existsByEmployeeId(String employeeId);

    boolean existsByEmail(String email);

    @Query("select u from AppUser u join ProjectMember pm on pm.user = u where pm.project.id = :projectId")
    List<AppUser> findByProjectId(@Param("projectId") Long projectId);

    @Query("select distinct u from AppUser u join ProjectMember pm on pm.user = u where pm.project.id in :projectIds")
    List<AppUser> findByProjectIds(@Param("projectIds") List<Long> projectIds);
}
