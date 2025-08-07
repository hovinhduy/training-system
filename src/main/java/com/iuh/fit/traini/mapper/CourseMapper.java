package com.iuh.fit.traini.mapper;

import com.iuh.fit.traini.dto.response.CourseResponse;
import com.iuh.fit.traini.dto.response.ModuleResponse;
import com.iuh.fit.traini.dto.response.LessonResponse;
import com.iuh.fit.traini.dto.response.QuestionOptionResponse;
import com.iuh.fit.traini.dto.response.QuestionResponse;
import com.iuh.fit.traini.entity.Course;
import com.iuh.fit.traini.entity.Module;
import com.iuh.fit.traini.entity.Lesson;
import com.iuh.fit.traini.entity.Question;
import com.iuh.fit.traini.entity.QuestionOption;

import java.util.List;
import java.util.stream.Collectors;

public final class CourseMapper {

    private CourseMapper() {
    }

    public static CourseResponse toResponse(Course course) {
        if (course == null) {
            return null;
        }
        return CourseResponse.builder()
                .id(course.getId())
                .title(course.getTitle())
                .description(course.getDescription())
                .trainerEmail(course.getTrainer() != null ? course.getTrainer().getEmail() : null)
                .trainerFullName(course.getTrainer() != null ? course.getTrainer().getFullName() : null)
                .thumbnailUrl(course.getThumbnailUrl())
                .status(course.getStatus())
                .createdAt(course.getCreatedAt())
                .updatedAt(course.getUpdatedAt())
                // Không load sâu danh sách module ở đây để tránh N+1, controller có thể bổ sung
                // nếu cần
                .build();
    }

    public static List<CourseResponse> toResponseList(List<Course> courses) {
        return courses.stream().map(CourseMapper::toResponse).collect(Collectors.toList());
    }

    public static ModuleResponse toModuleResponse(Module module, List<Lesson> lessons) {
        List<LessonResponse> lessonResponses = lessons == null ? List.of()
                : lessons.stream().map(CourseMapper::toLessonResponse).collect(Collectors.toList());
        return ModuleResponse.builder()
                .id(module.getId())
                .title(module.getTitle())
                .orderIndex(module.getOrderIndex())
                .lessons(lessonResponses)
                .build();
    }

    public static LessonResponse toLessonResponse(Lesson lesson) {
        return LessonResponse.builder()
                .id(lesson.getId())
                .title(lesson.getTitle())
                .type(lesson.getType())
                .content(lesson.getContent())
                .videoUrl(lesson.getVideoUrl())
                .durationInSeconds(lesson.getDurationInSeconds())
                .isPublic(lesson.getIsPublic())
                .allowDownload(lesson.getAllowDownload())
                .orderIndex(lesson.getOrderIndex())
                .build();
    }

    public static QuestionResponse toQuestionResponse(Question question) {
        return QuestionResponse.builder()
                .id(question.getId())
                .content(question.getContent())
                .orderIndex(question.getOrderIndex())
                .options(question.getOptions() == null ? List.of()
                        : question.getOptions().stream()
                                .map(CourseMapper::toQuestionOptionResponse)
                                .collect(Collectors.toList()))
                .build();
    }

    public static QuestionOptionResponse toQuestionOptionResponse(QuestionOption option) {
        return QuestionOptionResponse.builder()
                .id(option.getId())
                .optionText(option.getOptionText())
                .isCorrect(option.getIsCorrect())
                .build();
    }
}
