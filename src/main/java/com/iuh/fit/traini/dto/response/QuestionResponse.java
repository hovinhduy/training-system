package com.iuh.fit.traini.dto.response;

import lombok.Builder;
import lombok.Value;

import java.util.List;

@Value
@Builder
public class QuestionResponse {
    Integer id;
    String content;
    Integer orderIndex;
    List<QuestionOptionResponse> options;
}
