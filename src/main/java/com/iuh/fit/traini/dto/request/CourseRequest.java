package com.iuh.fit.traini.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * DTO cho request tạo/cập nhật khóa học
 */
@Data
public class CourseRequest {
    @NotBlank(message = "Tiêu đề khóa học không được để trống")
    private String title;
    private String description;
}
