package com.iuh.fit.traini.service;

import com.iuh.fit.traini.entity.Course;
import com.iuh.fit.traini.entity.User;
import com.iuh.fit.traini.enums.CourseStatus;
import com.iuh.fit.traini.repository.CourseRepository;
import com.iuh.fit.traini.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service class cho Course entity
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class CourseService {

    private final CourseRepository courseRepository;
    private final UserRepository userRepository;

    /**
     * Tạo khóa học mới
     */
    public Course createCourse(String title, String description, User createdBy) {
        Course course = Course.builder()
                .title(title)
                .description(description)
                .trainer(createdBy)
                .status(CourseStatus.DRAFT)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        Course savedCourse = courseRepository.save(course);
        log.info("Đã tạo khóa học mới: {} bởi {}", savedCourse.getTitle(), createdBy.getEmail());
        return savedCourse;
    }

    /**
     * Tạo khóa học bằng email trainer (không expose entity ở controller)
     */
    public Course createCourse(String title, String description, String trainerEmail) {
        User trainer = userRepository.findByEmail(trainerEmail)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy trainer với email: " + trainerEmail));
        return createCourse(title, description, trainer);
    }

    /**
     * Tìm khóa học theo ID
     */
    @Transactional(readOnly = true)
    public Optional<Course> findById(Integer id) {
        return courseRepository.findById(id);
    }

    /**
     * Lấy tất cả khóa học
     */
    @Transactional(readOnly = true)
    public List<Course> findAllCourses() {
        return courseRepository.findAll();
    }

    /**
     * Lấy tất cả khóa học đã xuất bản
     */
    @Transactional(readOnly = true)
    public List<Course> findPublishedCourses() {
        return courseRepository.findByStatus(CourseStatus.PUBLISHED);
    }

    /**
     * Tìm khóa học theo người tạo
     */
    @Transactional(readOnly = true)
    public List<Course> findCoursesByCreator(User creator) {
        return courseRepository.findByTrainer(creator);
    }

    @Transactional(readOnly = true)
    public List<Course> findCoursesByCreatorEmail(String creatorEmail) {
        User creator = userRepository.findByEmail(creatorEmail)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng với email: " + creatorEmail));
        return courseRepository.findByTrainer(creator);
    }

    /**
     * Lấy các khóa học ở trạng thái nháp theo người tạo
     */
    @Transactional(readOnly = true)
    public List<Course> findDraftCoursesByCreator(User creator) {
        return courseRepository.findByTrainerAndStatus(creator, CourseStatus.DRAFT);
    }

    @Transactional(readOnly = true)
    public List<Course> findDraftCoursesByCreatorEmail(String creatorEmail) {
        User creator = userRepository.findByEmail(creatorEmail)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng với email: " + creatorEmail));
        return courseRepository.findByTrainerAndStatus(creator, CourseStatus.DRAFT);
    }

    /**
     * Tìm khóa học theo tiêu đề
     */
    @Transactional(readOnly = true)
    public List<Course> searchCoursesByTitle(String title) {
        return courseRepository.findByTitleContainingIgnoreCase(title);
    }

    /**
     * Tìm khóa học đã xuất bản theo tiêu đề
     */
    @Transactional(readOnly = true)
    public List<Course> searchPublishedCoursesByTitle(String title) {
        return courseRepository.findByTitleContainingIgnoreCaseAndStatus(title, CourseStatus.PUBLISHED);
    }

    /**
     * Cập nhật thông tin khóa học
     */
    public Course updateCourse(Integer id, String title, String description) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy khóa học với ID: " + id));

        course.setTitle(title);
        course.setDescription(description);
        course.setUpdatedAt(LocalDateTime.now());

        Course updatedCourse = courseRepository.save(course);
        log.info("Đã cập nhật khóa học: {}", updatedCourse.getTitle());
        return updatedCourse;
    }

    /**
     * Xuất bản khóa học
     */
    public Course publishCourse(Integer id) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy khóa học với ID: " + id));
        course.setStatus(CourseStatus.PUBLISHED);
        course.setUpdatedAt(LocalDateTime.now());
        return courseRepository.save(course);
    }

    /**
     * Hủy xuất bản khóa học
     */
    public Course unpublishCourse(Integer id) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy khóa học với ID: " + id));
        course.setStatus(CourseStatus.DRAFT);
        course.setUpdatedAt(LocalDateTime.now());
        return courseRepository.save(course);
    }

    /**
     * Xóa khóa học
     */
    public void deleteCourse(Integer id) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy khóa học với ID: " + id));

        courseRepository.delete(course);
        log.info("Đã xóa khóa học: {}", course.getTitle());
    }

    /**
     * Đếm số khóa học đã xuất bản
     */
    @Transactional(readOnly = true)
    public long countPublishedCourses() {
        return courseRepository.findByStatus(CourseStatus.PUBLISHED).size();
    }

    /**
     * Đếm số khóa học theo người tạo
     */
    @Transactional(readOnly = true)
    public long countCoursesByCreator(User creator) {
        return courseRepository.countByTrainer(creator);
    }
}