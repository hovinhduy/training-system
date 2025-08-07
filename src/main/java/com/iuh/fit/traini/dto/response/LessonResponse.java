package com.iuh.fit.traini.dto.response;

import com.iuh.fit.traini.enums.ContentType;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class LessonResponse {
    Integer id;
    String title;
    ContentType type;
    String content;
    String videoUrl;
    Integer durationInSeconds;
    Boolean isPublic;
    Boolean allowDownload;
    Integer orderIndex;
}
