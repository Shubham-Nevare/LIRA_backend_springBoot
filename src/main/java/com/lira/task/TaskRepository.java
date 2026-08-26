package com.lira.task;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {

    @Query("select t from Task t where (:projectId is null or t.project.id = :projectId) " +
           "and (:developerId is null or t.developer.id = :developerId) " +
           "and (:status is null or t.status = :status) " +
           "order by t.updatedAt desc")
    List<Task> search(@Param("projectId") Long projectId,
                       @Param("developerId") Long developerId,
                       @Param("status") String status);

    long countByProject_Id(Long projectId);

    long countByProject_IdAndStatus(Long projectId, String status);

    long countByStatus(String status);

    @Query("select count(t) from Task t where t.dueDate < :today and t.status <> 'Done' " +
           "and (:projectId is null or t.project.id = :projectId)")
    long countOverdue(@Param("today") LocalDate today, @Param("projectId") Long projectId);

    @Query("select count(t) from Task t where (:projectId is null or t.project.id = :projectId)")
    long countAll(@Param("projectId") Long projectId);

    @Query("select count(t) from Task t where t.status = :status and (:projectId is null or t.project.id = :projectId)")
    long countByStatusAndProject(@Param("status") String status, @Param("projectId") Long projectId);

    List<Task> findByProject_Id(Long projectId);
}
