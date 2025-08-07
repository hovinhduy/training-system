package com.iuh.fit.traini.dto.response;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class QuestionOptionResponse {
    Integer id;
    String optionText;
    Boolean isCorrect;
}
