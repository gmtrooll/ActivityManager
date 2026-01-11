/**
 * Repository pentru categorii personalizate
 * @author Madar Gabriel
 * @version 10 Decembrie 2025
 */
package com.madar.activitymanager.repository;

import com.madar.activitymanager.model.CustomCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomCategoryRepository extends JpaRepository<CustomCategory, Long> {

    Optional<CustomCategory> findByName(String name);

    boolean existsByName(String name);

    List<CustomCategory> findAllByOrderByNameAsc();
}
