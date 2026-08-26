package com.lira.project;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProjectRepository extends JpaRepository<Project, Long> {

    boolean existsByCode(String code);

    @Query("select p from Project p where (:status is null or p.status = :status) " +
           "and (:ownerId is null or p.owner.id = :ownerId)")
    Page<Project> search(@Param("status") String status, @Param("ownerId") Long ownerId, Pageable pageable);

    @Query("select p from Project p join ProjectMember pm on pm.project = p where pm.user.id = :userId")
    List<Project> findByMemberUserId(@Param("userId") Long userId);

        @Query("select p from Project p join ProjectMember pm on pm.project = p " +
            "where pm.user.id = :userId and (:status is null or p.status = :status) " +
            "and (:ownerId is null or p.owner.id = :ownerId)")
        Page<Project> searchForMember(@Param("userId") Long userId, @Param("status") String status,
                          @Param("ownerId") Long ownerId, Pageable pageable);

    Optional<Project> findByCode(String code);
}
