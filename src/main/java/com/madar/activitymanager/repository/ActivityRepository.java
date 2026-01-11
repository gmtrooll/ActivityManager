/**
 * Repository pentru Activitati
 * @author Madar Gabriel
 * @version 29 Decembrie 2025
 */
package com.madar.activitymanager.repository;

import com.madar.activitymanager.model.Activity;
import com.madar.activitymanager.model.ActivityStatus;
import com.madar.activitymanager.model.CategoryType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ActivityRepository extends JpaRepository<Activity, Long> {

       List<Activity> findByUserId(Long userId);

       List<Activity> findByUserIdAndStatus(Long userId, ActivityStatus status);

       List<Activity> findByUserIdAndCategory(Long userId, CategoryType category);

       @Query("SELECT a FROM Activity a WHERE a.user.id = :userId " +
                     "AND a.dueDate BETWEEN :start AND :end")
       List<Activity> findByUserIdAndDueDateBetween(
                     @Param("userId") Long userId,
                     @Param("start") LocalDateTime start,
                     @Param("end") LocalDateTime end);

       @Query("SELECT a FROM Activity a WHERE a.user.id = :userId " +
                     "AND (LOWER(a.title) LIKE LOWER(CONCAT('%', :query, '%')) " +
                     "OR LOWER(a.description) LIKE LOWER(CONCAT('%', :query, '%')))")
       List<Activity> searchByUserIdAndQuery(
                     @Param("userId") Long userId,
                     @Param("query") String query);

       @Query("SELECT COUNT(a) FROM Activity a WHERE a.user.id = :userId AND a.status = :status")
       long countByUserIdAndStatus(@Param("userId") Long userId, @Param("status") ActivityStatus status);

       @Query("SELECT COUNT(a) FROM Activity a WHERE a.user.id = :userId AND a.status = :status AND a.priority = :priority")
       long countByUserIdAndStatusAndPriority(@Param("userId") Long userId, @Param("status") ActivityStatus status,
                     @Param("priority") Integer priority);

       @Query("SELECT a FROM Activity a WHERE a.user.id = :userId " +
                     "AND a.status != 'FINISHED' AND a.dueDate < :date")
       List<Activity> findOverdueByUserId(@Param("userId") Long userId, @Param("date") LocalDateTime date);

       @Query("SELECT a FROM Activity a WHERE a.user.id = :userId " +
                     "AND a.status != 'FINISHED' AND a.dueDate BETWEEN :now AND :limit")
       List<Activity> findUrgentByUserId(
                     @Param("userId") Long userId,
                     @Param("now") LocalDateTime now,
                     @Param("limit") LocalDateTime limit);
}
