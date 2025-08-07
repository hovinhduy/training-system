package com.iuh.fit.traini.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * Yêu cầu tạo mới một module trong khoá học
 */
@Data
public class ModuleRequest {
    @NotBlank(message = "Tiêu đề module không được để trống")
    private String title;
}
