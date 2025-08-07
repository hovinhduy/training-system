package com.iuh.fit.traini.repository;

import com.iuh.fit.traini.entity.Course;
import com.iuh.fit.traini.entity.Enrollment;
import com.iuh.fit.traini.entity.User;
import com.iuh.fit.traini.enums.EnrollmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface cho Enrollment entity
 */
@Repository
public interface EnrollmentRepository extends JpaRepository<Enrollment, Integer> {

    /**
     * Tìm đăng ký theo người dùng
     */
    List<Enrollment> findByUser(User user);

    /**
     * Tìm đăng ký theo khóa học
     */
    List<Enrollment> findByCourse(Course course);

    /**
     * Tìm đăng ký theo người dùng và khóa học
     */
    Optional<Enrollment> findByUserAndCourse(User user, Course course);

    /**
     * Tìm đăng ký theo trạng thái
     */
    List<Enrollment> findByStatus(EnrollmentStatus status);

    /**
     * Tìm đăng ký theo người dùng và trạng thái
     */
    List<Enrollment> findByUserAndStatus(User user, EnrollmentStatus status);

    /**
     * Tìm đăng ký theo khóa học và trạng thái
     */
    List<Enrollment> findByCourseAndStatus(Course course, EnrollmentStatus status);

    /**
     * Kiểm tra người dùng đã đăng ký khóa học chưa
     */
    boolean existsByUserAndCourse(User user, Course course);

    /**
     * Đếm số học viên đăng ký theo khóa học
     */
    long countByCourse(Course course);

    /**
     * Đếm số học viên hoàn thành theo khóa học
     */
    long countByCourseAndStatus(Course course, EnrollmentStatus status);

    /**
     * Tìm các khóa học mà người dùng đã hoàn thành
     */
    @Query("SELECT e FROM Enrollment e WHERE e.user = :user AND e.status = 'COMPLETED'")
    List<Enrollment> findCompletedCoursesByUser(@Param("user") User user);
}