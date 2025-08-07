package com.iuh.fit.traini.repository;

import com.iuh.fit.traini.entity.Course;
import com.iuh.fit.traini.entity.Module;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface cho Module entity
 */
@Repository
public interface ModuleRepository extends JpaRepository<Module, Integer> {

    /**
     * Tìm module theo khóa học
     */
    List<Module> findByCourse(Course course);

    long countByCourse(Course course);
}