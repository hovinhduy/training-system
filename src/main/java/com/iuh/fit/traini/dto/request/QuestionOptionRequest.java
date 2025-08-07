package com.iuh.fit.traini.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class QuestionOptionRequest {

    @NotBlank(message = "Nội dung phương án không được để trống")
    private String optionText;

    @NotNull(message = "Trường isCorrect không được null")
    private Boolean isCorrect;
}
