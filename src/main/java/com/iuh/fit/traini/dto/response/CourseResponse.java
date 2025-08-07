package com.iuh.fit.traini.dto.response;

import com.iuh.fit.traini.enums.CourseStatus;
import lombok.Builder;
import lombok.Value;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO cho dữ liệu trả về của khóa học
 */
@Value
@Builder
public class CourseResponse {
    Integer id;
    String title;
    String description;
    String trainerEmail;
    String trainerFullName;
    String thumbnailUrl;
    CourseStatus status;
    LocalDateTime createdAt;
    LocalDateTime updatedAt;
    List<ModuleResponse> modules;
}
