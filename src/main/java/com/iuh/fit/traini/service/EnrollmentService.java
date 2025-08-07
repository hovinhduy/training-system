package com.iuh.fit.traini.service;

import com.iuh.fit.traini.entity.Course;
import com.iuh.fit.traini.entity.Enrollment;
import com.iuh.fit.traini.entity.User;
import com.iuh.fit.traini.enums.EnrollmentStatus;
import com.iuh.fit.traini.repository.EnrollmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service class cho Enrollment entity
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;

    /**
     * Đăng ký khóa học
     */
    public Enrollment enrollUserToCourse(User user, Course course) {
        // Kiểm tra đã đăng ký chưa
        if (enrollmentRepository.existsByUserAndCourse(user, course)) {
            throw new RuntimeException("Người dùng đã đăng ký khóa học này rồi");
        }

        Enrollment enrollment = Enrollment.builder()
                .user(user)
                .course(course)
                .status(EnrollmentStatus.IN_PROGRESS)
                .enrolledAt(LocalDateTime.now())
                .build();

        Enrollment savedEnrollment = enrollmentRepository.save(enrollment);
        log.info("Người dùng {} đã đăng ký khóa học {}", user.getEmail(), course.getTitle());
        return savedEnrollment;
    }

    /**
     * Tìm đăng ký theo ID
     */
    @Transactional(readOnly = true)
    public Optional<Enrollment> findById(Integer id) {
        return enrollmentRepository.findById(id);
    }

    /**
     * Tìm đăng ký theo người dùng và khóa học
     */
    @Transactional(readOnly = true)
    public Optional<Enrollment> findByUserAndCourse(User user, Course course) {
        return enrollmentRepository.findByUserAndCourse(user, course);
    }

    /**
     * Lấy tất cả đăng ký của người dùng
     */
    @Transactional(readOnly = true)
    public List<Enrollment> findEnrollmentsByUser(User user) {
        return enrollmentRepository.findByUser(user);
    }

    /**
     * Lấy tất cả đăng ký của khóa học
     */
    @Transactional(readOnly = true)
    public List<Enrollment> findEnrollmentsByCourse(Course course) {
        return enrollmentRepository.findByCourse(course);
    }

    /**
     * Tìm đăng ký theo trạng thái
     */
    @Transactional(readOnly = true)
    public List<Enrollment> findEnrollmentsByStatus(EnrollmentStatus status) {
        return enrollmentRepository.findByStatus(status);
    }

    /**
     * Tìm đăng ký theo người dùng và trạng thái
     */
    @Transactional(readOnly = true)
    public List<Enrollment> findEnrollmentsByUserAndStatus(User user, EnrollmentStatus status) {
        return enrollmentRepository.findByUserAndStatus(user, status);
    }

    /**
     * Cập nhật trạng thái đăng ký
     */
    public Enrollment updateEnrollmentStatus(Integer enrollmentId, EnrollmentStatus status) {
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đăng ký với ID: " + enrollmentId));

        enrollment.setStatus(status);

        // Nếu hoàn thành, set end date
        if (status == EnrollmentStatus.COMPLETED) {
            enrollment.setCompletedAt(LocalDateTime.now());
        }

        Enrollment updatedEnrollment = enrollmentRepository.save(enrollment);
        log.info("Đã cập nhật trạng thái đăng ký {} thành {}", enrollmentId, status);
        return updatedEnrollment;
    }

    /**
     * Đánh dấu hoàn thành khóa học
     */
    public Enrollment completeCourse(User user, Course course) {
        Enrollment enrollment = enrollmentRepository.findByUserAndCourse(user, course)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đăng ký khóa học"));

        enrollment.setStatus(EnrollmentStatus.COMPLETED);
        enrollment.setCompletedAt(LocalDateTime.now());

        Enrollment completedEnrollment = enrollmentRepository.save(enrollment);
        log.info("Người dùng {} đã hoàn thành khóa học {}", user.getEmail(), course.getTitle());
        return completedEnrollment;
    }

    /**
     * Cập nhật URL chứng chỉ
     */
    // Chức năng chứng chỉ chuyển sang entity Certificate

    /**
     * Hủy đăng ký khóa học
     */
    public void cancelEnrollment(User user, Course course) {
        Enrollment enrollment = enrollmentRepository.findByUserAndCourse(user, course)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đăng ký khóa học"));

        enrollmentRepository.delete(enrollment);
        log.info("Người dùng {} đã hủy đăng ký khóa học {}", user.getEmail(), course.getTitle());
    }

    /**
     * Kiểm tra người dùng đã đăng ký khóa học chưa
     */
    @Transactional(readOnly = true)
    public boolean isUserEnrolledInCourse(User user, Course course) {
        return enrollmentRepository.existsByUserAndCourse(user, course);
    }

    /**
     * Đếm số học viên đăng ký khóa học
     */
    @Transactional(readOnly = true)
    public long countEnrollmentsByCourse(Course course) {
        return enrollmentRepository.countByCourse(course);
    }

    /**
     * Đếm số học viên hoàn thành khóa học
     */
    @Transactional(readOnly = true)
    public long countCompletedEnrollmentsByCourse(Course course) {
        return enrollmentRepository.countByCourseAndStatus(course, EnrollmentStatus.COMPLETED);
    }

    /**
     * Lấy danh sách khóa học đã hoàn thành của người dùng
     */
    @Transactional(readOnly = true)
    public List<Enrollment> getCompletedCoursesByUser(User user) {
        return enrollmentRepository.findCompletedCoursesByUser(user);
    }
}