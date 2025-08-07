package com.iuh.fit.traini.repository;

import com.iuh.fit.traini.entity.Course;
import com.iuh.fit.traini.entity.User;
import com.iuh.fit.traini.enums.CourseStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface cho Course entity
 */
@Repository
public interface CourseRepository extends JpaRepository<Course, Integer> {

    /**
     * Tìm khóa học theo người tạo
     */
    List<Course> findByTrainer(User createdBy);

    /**
     * Tìm khóa học theo người tạo và trạng thái
     */
    List<Course> findByTrainerAndStatus(User createdBy, CourseStatus status);

    /**
     * Tìm khóa học theo tiêu đề (case insensitive)
     */
    @Query("SELECT c FROM Course c WHERE LOWER(c.title) LIKE LOWER(CONCAT('%', :title, '%'))")
    List<Course> findByTitleContainingIgnoreCase(@Param("title") String title);

    /**
     * Đếm số khóa học theo người tạo
     */
    long countByTrainer(User createdBy);

    /**
     * Tìm khóa học theo trạng thái
     */
    List<Course> findByStatus(CourseStatus status);

    /**
     * Tìm khóa học theo tiêu đề và trạng thái
     */
    @Query("SELECT c FROM Course c WHERE c.status = :status AND LOWER(c.title) LIKE LOWER(CONCAT('%', :title, '%'))")
    List<Course> findByTitleContainingIgnoreCaseAndStatus(@Param("title") String title,
            @Param("status") CourseStatus status);

    /**
     * Đếm số khóa học theo trạng thái
     */
    long countByStatus(CourseStatus status);
}