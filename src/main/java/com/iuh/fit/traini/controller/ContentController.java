package com.iuh.fit.traini.controller;

import com.iuh.fit.traini.dto.ApiResponse;
import com.iuh.fit.traini.dto.request.LessonRequest;
import com.iuh.fit.traini.dto.request.ModuleRequest;
import com.iuh.fit.traini.dto.request.QuestionRequest;
import com.iuh.fit.traini.dto.response.LessonResponse;
import com.iuh.fit.traini.dto.response.ModuleResponse;
import com.iuh.fit.traini.dto.response.QuestionResponse;
import com.iuh.fit.traini.entity.Lesson;
import com.iuh.fit.traini.entity.Module;
import com.iuh.fit.traini.entity.Question;
import com.iuh.fit.traini.mapper.CourseMapper;
import com.iuh.fit.traini.service.ContentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/courses/{courseId}")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Course Content", description = "API quản lý module và bài học của khoá học")
@RequiredArgsConstructor
public class ContentController {

    private final ContentService contentService;

    @Operation(summary = "Thêm module vào khoá học")
    @PostMapping("/modules")
    @PreAuthorize("hasAnyRole('TRAINER','ADMIN')")
    public ResponseEntity<ApiResponse<ModuleResponse>> addModule(@PathVariable Integer courseId,
            @Valid @RequestBody ModuleRequest request) {
        Module module = contentService.addModuleToCourse(courseId, request);
        ModuleResponse response = CourseMapper.toModuleResponse(module, List.of());
        return ResponseEntity.ok(ApiResponse.success(response, "Tạo module thành công"));
    }

    @Operation(summary = "Thêm bài học vào module")
    @PostMapping("/modules/{moduleId}/lessons")
    @PreAuthorize("hasAnyRole('TRAINER','ADMIN')")
    public ResponseEntity<ApiResponse<LessonResponse>> addLesson(@PathVariable Integer courseId,
            @PathVariable Integer moduleId,
            @Valid @RequestBody LessonRequest request) {
        Lesson lesson = contentService.addLessonToModule(courseId, moduleId, request);
        LessonResponse response = CourseMapper.toLessonResponse(lesson);
        return ResponseEntity.ok(ApiResponse.success(response, "Tạo bài học thành công"));
    }

    @Operation(summary = "Cập nhật module của khoá học")
    @PutMapping("/modules/{moduleId}")
    @PreAuthorize("hasAnyRole('TRAINER','ADMIN')")
    public ResponseEntity<ApiResponse<ModuleResponse>> updateModule(@PathVariable Integer courseId,
            @PathVariable Integer moduleId,
            @Valid @RequestBody ModuleRequest request) {
        Module module = contentService.updateModule(courseId, moduleId, request);
        ModuleResponse response = CourseMapper.toModuleResponse(module, null);
        return ResponseEntity.ok(ApiResponse.success(response, "Cập nhật module thành công"));
    }

    @Operation(summary = "Xoá module khỏi khoá học")
    @DeleteMapping("/modules/{moduleId}")
    @PreAuthorize("hasAnyRole('TRAINER','ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteModule(@PathVariable Integer courseId,
            @PathVariable Integer moduleId) {
        contentService.deleteModule(courseId, moduleId);
        return ResponseEntity.ok(ApiResponse.success("Xoá module thành công"));
    }

    @Operation(summary = "Cập nhật bài học trong module")
    @PutMapping("/modules/{moduleId}/lessons/{lessonId}")
    @PreAuthorize("hasAnyRole('TRAINER','ADMIN')")
    public ResponseEntity<ApiResponse<LessonResponse>> updateLesson(@PathVariable Integer courseId,
            @PathVariable Integer moduleId,
            @PathVariable Integer lessonId,
            @Valid @RequestBody LessonRequest request) {
        Lesson lesson = contentService.updateLesson(courseId, moduleId, lessonId, request);
        LessonResponse response = CourseMapper.toLessonResponse(lesson);
        return ResponseEntity.ok(ApiResponse.success(response, "Cập nhật bài học thành công"));
    }

    @Operation(summary = "Xoá bài học khỏi module")
    @DeleteMapping("/modules/{moduleId}/lessons/{lessonId}")
    @PreAuthorize("hasAnyRole('TRAINER','ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteLesson(@PathVariable Integer courseId,
            @PathVariable Integer moduleId,
            @PathVariable Integer lessonId) {
        contentService.deleteLesson(courseId, moduleId, lessonId);
        return ResponseEntity.ok(ApiResponse.success("Xoá bài học thành công"));
    }

    @Operation(summary = "Thêm câu hỏi vào bài học QUIZ trong module")
    @PostMapping("/modules/{moduleId}/lessons/{lessonId}/questions")
    @PreAuthorize("hasAnyRole('TRAINER','ADMIN')")
    public ResponseEntity<ApiResponse<QuestionResponse>> addQuestion(@PathVariable Integer courseId,
            @PathVariable Integer moduleId,
            @PathVariable Integer lessonId,
            @Valid @RequestBody QuestionRequest request) {
        Question question = contentService.addQuestionToModule(courseId, moduleId, lessonId, request);
        QuestionResponse response = CourseMapper.toQuestionResponse(question);
        return ResponseEntity.ok(ApiResponse.success(response, "Tạo câu hỏi thành công"));
    }

    @Operation(summary = "Danh sách module + lesson của khoá học")
    @GetMapping("/modules")
    @PreAuthorize("hasAnyRole('TRAINER','ADMIN')")
    public ResponseEntity<ApiResponse<List<ModuleResponse>>> listModules(@PathVariable Integer courseId) {
        List<ModuleResponse> modules = contentService.listModulesWithLessons(courseId);
        return ResponseEntity.ok(ApiResponse.success(modules));
    }
}
