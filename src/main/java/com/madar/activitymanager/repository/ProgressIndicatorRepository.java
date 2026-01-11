/**
 * Interfata repository pentru entitatea ProgressIndicator
 * @author Madar Gabriel
 * @version 10 Decembrie 2025
 */
package com.madar.activitymanager.repository;

import com.madar.activitymanager.model.ProgressIndicator;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProgressIndicatorRepository extends JpaRepository<ProgressIndicator, Long> {

    List<ProgressIndicator> findByActivityId(Long activityId);

    long countByActivityIdAndCompleted(Long activityId, Boolean completed);

    void deleteByActivityId(Long activityId);
}
