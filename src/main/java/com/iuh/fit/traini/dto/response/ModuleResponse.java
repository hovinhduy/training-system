package com.iuh.fit.traini.dto.response;

import lombok.Builder;
import lombok.Value;

import java.util.List;

@Value
@Builder
public class ModuleResponse {
    Integer id;
    String title;
    Integer orderIndex;
    List<LessonResponse> lessons;
}
