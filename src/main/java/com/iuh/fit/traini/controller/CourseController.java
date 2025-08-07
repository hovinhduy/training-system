package com.iuh.fit.traini.controller;

import com.iuh.fit.traini.dto.ApiResponse;
import com.iuh.fit.traini.dto.request.CourseRequest;
import com.iuh.fit.traini.dto.response.CourseResponse;
import com.iuh.fit.traini.mapper.CourseMapper;
import com.iuh.fit.traini.service.CourseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller xử lý quản lý khóa học
 */
@Slf4j
@RestController
@RequestMapping("/api/courses")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Course Management", description = "API quản lý khóa học")
public class CourseController {

    private final CourseService courseService;

    /**
     * Lấy tất cả khóa học đã xuất bản (public)
     */
    @Operation(summary = "Lấy khóa học công khai", description = "Lấy danh sách tất cả khóa học đã xuất bản")
    @GetMapping("/public")
    public ResponseEntity<ApiResponse<List<CourseResponse>>> getPublishedCourses() {
        List<CourseResponse> courses = CourseMapper.toResponseList(courseService.findPublishedCourses());
        return ResponseEntity.ok(ApiResponse.success(courses));
    }

    /**
     * Lấy danh sách khóa học nháp của tôi
     */
    @Operation(summary = "Khóa học nháp của tôi", description = "Lấy danh sách khóa học ở trạng thái nháp do người dùng hiện tại tạo")
    @GetMapping("/my-drafts")
    @PreAuthorize("hasAnyRole('TRAINER', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<CourseResponse>>> getMyDraftCourses(Authentication authentication) {
        String currentEmail = authentication.getName();
        List<CourseResponse> courses = CourseMapper.toResponseList(
                courseService.findDraftCoursesByCreatorEmail(currentEmail));
        return ResponseEntity.ok(ApiResponse.success(courses));
    }

    /**
     * Tìm kiếm khóa học đã xuất bản theo tiêu đề
     */
    @Operation(summary = "Tìm kiếm khóa học", description = "Tìm kiếm khóa học đã xuất bản theo tiêu đề")
    @GetMapping("/public/search")
    public ResponseEntity<ApiResponse<List<CourseResponse>>> searchPublishedCourses(@RequestParam String title) {
        List<CourseResponse> courses = CourseMapper.toResponseList(
                courseService.searchPublishedCoursesByTitle(title));
        return ResponseEntity.ok(ApiResponse.success(courses));
    }

    /**
     * Lấy thông tin khóa học theo ID
     */
    @Operation(summary = "Lấy khóa học theo ID", description = "Lấy thông tin chi tiết khóa học theo ID")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CourseResponse>> getCourseById(@PathVariable Integer id) {
        var course = courseService.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy khóa học với ID: " + id));
        return ResponseEntity.ok(ApiResponse.success(CourseMapper.toResponse(course)));
    }

    /**
     * Lấy tất cả khóa học (Admin/Trainer)
     */
    @Operation(summary = "Lấy tất cả khóa học", description = "Lấy danh sách tất cả khóa học (Admin/Trainer)")
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TRAINER')")
    public ResponseEntity<ApiResponse<List<CourseResponse>>> getAllCourses() {
        List<CourseResponse> courses = CourseMapper.toResponseList(courseService.findAllCourses());
        return ResponseEntity.ok(ApiResponse.success(courses));
    }

    /**
     * Lấy khóa học do người dùng hiện tại tạo
     */
    @Operation(summary = "Lấy khóa học của tôi", description = "Lấy danh sách khóa học do người dùng hiện tại tạo")
    @GetMapping("/my-courses")
    @PreAuthorize("hasAnyRole('TRAINER', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<CourseResponse>>> getMyCourses(Authentication authentication) {
        String currentEmail = authentication.getName();
        List<CourseResponse> courses = CourseMapper.toResponseList(
                courseService.findCoursesByCreatorEmail(currentEmail));
        return ResponseEntity.ok(ApiResponse.success(courses));
    }

    /**
     * Tạo khóa học mới (Trainer/Admin)
     */
    @Operation(summary = "Tạo khóa học", description = "Tạo khóa học mới (Trainer/Admin)")
    @PostMapping
    @PreAuthorize("hasAnyRole('TRAINER', 'ADMIN')")
    public ResponseEntity<ApiResponse<CourseResponse>> createCourse(
            @Valid @RequestBody CourseRequest courseRequest,
            Authentication authentication) {
        try {
            String currentEmail = authentication.getName();
            var course = courseService.createCourse(
                    courseRequest.getTitle(),
                    courseRequest.getDescription(),
                    currentEmail);
            return ResponseEntity
                    .ok(ApiResponse.success(CourseMapper.toResponse(course), "Tạo khóa học nháp thành công"));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.<CourseResponse>failure(400, e.getMessage()));
        }
    }

    /**
     * Cập nhật thông tin khóa học (Trainer/Admin)
     */
    @Operation(summary = "Cập nhật khóa học", description = "Cập nhật thông tin khóa học (Trainer/Admin)")
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('TRAINER', 'ADMIN')")
    public ResponseEntity<ApiResponse<CourseResponse>> updateCourse(
            @PathVariable Integer id,
            @Valid @RequestBody CourseRequest courseRequest) {
        try {
            var course = courseService.updateCourse(
                    id,
                    courseRequest.getTitle(),
                    courseRequest.getDescription());
            return ResponseEntity
                    .ok(ApiResponse.success(CourseMapper.toResponse(course), "Cập nhật khóa học thành công"));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.<CourseResponse>failure(400, e.getMessage()));
        }
    }

    /**
     * Xuất bản khóa học (Trainer/Admin)
     */
    @Operation(summary = "Xuất bản khóa học (placeholder)", description = " API giữ để tương thích")
    @PutMapping("/{id}/publish")
    @PreAuthorize("hasAnyRole('TRAINER', 'ADMIN')")
    public ResponseEntity<ApiResponse<CourseResponse>> publishCourse(@PathVariable Integer id) {
        var course = courseService.publishCourse(id);
        return ResponseEntity.ok(ApiResponse.success(CourseMapper.toResponse(course), "Xuất bản khóa học thành công"));
    }

    /**
     * Hủy xuất bản khóa học (Trainer/Admin)
     */
    @Operation(summary = "Hủy xuất bản khóa học (placeholder)", description = " API giữ để tương thích")
    @PutMapping("/{id}/unpublish")
    @PreAuthorize("hasAnyRole('TRAINER', 'ADMIN')")
    public ResponseEntity<ApiResponse<CourseResponse>> unpublishCourse(@PathVariable Integer id) {
        var course = courseService.unpublishCourse(id);
        return ResponseEntity
                .ok(ApiResponse.success(CourseMapper.toResponse(course), "Hủy xuất bản khóa học thành công"));
    }

    /**
     * Xóa khóa học (Admin only)
     */
    @Operation(summary = "Xóa khóa học", description = "Xóa khóa học (Admin only)")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteCourse(@PathVariable Integer id) {
        try {
            courseService.deleteCourse(id);
            return ResponseEntity.ok(ApiResponse.success("Đã xóa khóa học thành công"));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.<Void>failure(400, e.getMessage()));
        }
    }

    /**
     * Tìm kiếm khóa học theo tiêu đề (Admin/Trainer)
     */
    @Operation(summary = "Tìm kiếm tất cả khóa học", description = "Tìm kiếm tất cả khóa học theo tiêu đề (Admin/Trainer)")
    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('ADMIN', 'TRAINER')")
    public ResponseEntity<ApiResponse<List<CourseResponse>>> searchCourses(@RequestParam String title) {
        List<CourseResponse> courses = CourseMapper.toResponseList(courseService.searchCoursesByTitle(title));
        return ResponseEntity.ok(ApiResponse.success(courses));
    }

    /**
     * Thống kê khóa học
     */
    @Operation(summary = "Thống kê khóa học", description = "Lấy thống kê về khóa học")
    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<java.util.Map<String, Object>>> getCourseStatistics() {
        long publishedCount = courseService.countPublishedCourses();
        long totalCount = courseService.findAllCourses().size();
        java.util.Map<String, Object> stats = new java.util.HashMap<>();
        stats.put("totalCourses", totalCount);
        stats.put("publishedCourses", publishedCount);
        stats.put("unpublishedCourses", totalCount - publishedCount);
        return ResponseEntity.ok(ApiResponse.success(stats));
    }
}