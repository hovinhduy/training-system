package com.iuh.fit.traini.dto.request;

import com.iuh.fit.traini.enums.ContentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * Yêu cầu tạo bài học trong một module
 */
@Data
public class LessonRequest {
    @NotBlank(message = "Tiêu đề bài học không được để trống")
    private String title;

    @NotNull(message = "Loại nội dung không được để trống")
    private ContentType type;

    private String content; // cho TEXT
    private String videoUrl; // cho VIDEO
    private Integer durationInSeconds;
}
