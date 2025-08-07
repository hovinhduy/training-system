package com.iuh.fit.traini.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class QuestionRequest {

    @NotBlank(message = "Nội dung câu hỏi không được để trống")
    private String content;

    private Integer orderIndex;

    @NotEmpty(message = "Danh sách phương án không được trống")
    @Valid
    private List<QuestionOptionRequest> options;
}
