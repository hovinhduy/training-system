package com.iuh.fit.traini.service;

import com.iuh.fit.traini.dto.request.LessonRequest;
import com.iuh.fit.traini.dto.request.ModuleRequest;
import com.iuh.fit.traini.dto.request.QuestionRequest;
import com.iuh.fit.traini.dto.request.QuestionOptionRequest;
import com.iuh.fit.traini.dto.response.ModuleResponse;
import com.iuh.fit.traini.mapper.CourseMapper;
import com.iuh.fit.traini.entity.Course;
import com.iuh.fit.traini.entity.Lesson;
import com.iuh.fit.traini.entity.Module;
import com.iuh.fit.traini.entity.Question;
import com.iuh.fit.traini.entity.QuestionOption;
import com.iuh.fit.traini.entity.Quiz;
import com.iuh.fit.traini.enums.ContentType;
import com.iuh.fit.traini.repository.CourseRepository;
import com.iuh.fit.traini.repository.LessonRepository;
import com.iuh.fit.traini.repository.ModuleRepository;
import com.iuh.fit.traini.repository.QuestionRepository;
import com.iuh.fit.traini.repository.QuestionOptionRepository;
import com.iuh.fit.traini.repository.QuizRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * Quản lý nội dung khoá học: module, bài học, quiz và câu hỏi
 */
@Service
@RequiredArgsConstructor
@Transactional
public class ContentService {

        private final CourseRepository courseRepository;
        private final ModuleRepository moduleRepository;
        private final LessonRepository lessonRepository;
        private final QuizRepository quizRepository;
        private final QuestionRepository questionRepository;
        private final QuestionOptionRepository questionOptionRepository;

        public Module addModuleToCourse(Integer courseId, ModuleRequest request) {
                Course course = courseRepository.findById(courseId)
                                .orElseThrow(() -> new RuntimeException("Không tìm thấy khoá học với ID: " + courseId));

                int nextOrder = Math.toIntExact(moduleRepository.countByCourse(course)) + 1;
                Module module = Module.builder()
                                .course(course)
                                .title(request.getTitle())
                                .orderIndex(nextOrder)
                                .build();
                return moduleRepository.save(module);
        }

        public Lesson addLessonToModule(Integer courseId, Integer moduleId, LessonRequest request) {
                // Bảo đảm module thuộc course
                Course course = courseRepository.findById(courseId)
                                .orElseThrow(() -> new RuntimeException("Không tìm thấy khoá học với ID: " + courseId));

                Module module = moduleRepository.findById(moduleId)
                                .orElseThrow(() -> new RuntimeException("Không tìm thấy module với ID: " + moduleId));

                if (!module.getCourse().getId().equals(course.getId())) {
                        throw new RuntimeException("Module không thuộc khoá học này");
                }

                int nextOrder = lessonRepository.findByModule(module).size() + 1;

                Lesson lesson = Lesson.builder()
                                .module(module)
                                .title(request.getTitle())
                                .type(request.getType())
                                .content(request.getContent())
                                .videoUrl(request.getVideoUrl())
                                .durationInSeconds(request.getDurationInSeconds())
                                .orderIndex(nextOrder)
                                .build();
                return lessonRepository.save(lesson);
        }

        public Question addQuestionToModule(Integer courseId, Integer moduleId, Integer lessonId,
                        QuestionRequest request) {
                Course course = courseRepository.findById(courseId)
                                .orElseThrow(() -> new RuntimeException("Không tìm thấy khoá học với ID: " + courseId));
                Module module = moduleRepository.findById(moduleId)
                                .orElseThrow(() -> new RuntimeException("Không tìm thấy module với ID: " + moduleId));
                if (!module.getCourse().getId().equals(course.getId())) {
                        throw new RuntimeException("Module không thuộc khoá học này");
                }

                Lesson lesson = lessonRepository.findById(lessonId)
                                .orElseThrow(() -> new RuntimeException("Không tìm thấy bài học với ID: " + lessonId));
                if (!lesson.getModule().getId().equals(module.getId())) {
                        throw new RuntimeException("Bài học không thuộc module này");
                }
                if (lesson.getType() != ContentType.QUIZ) {
                        throw new RuntimeException("Chỉ được thêm câu hỏi vào bài học loại QUIZ");
                }

                Quiz quiz = lesson.getQuiz();
                if (quiz == null) {
                        // Tạo quiz rỗng gắn với course nếu chưa có
                        quiz = Quiz.builder()
                                        .title("Quiz cho bài học: " + lesson.getTitle())
                                        .description(null)
                                        .course(course)
                                        .build();
                        quiz = quizRepository.save(quiz);
                        lesson.setQuiz(quiz);
                        lessonRepository.save(lesson);
                }

                Integer orderIndex = request.getOrderIndex();
                if (orderIndex == null) {
                        int nextOrder = questionRepository.findByQuiz(quiz).size() + 1;
                        orderIndex = nextOrder;
                }

                Question question = Question.builder()
                                .quiz(quiz)
                                .content(request.getContent())
                                .orderIndex(orderIndex)
                                .build();
                question = questionRepository.save(question);

                List<QuestionOption> options = new ArrayList<>();
                for (QuestionOptionRequest optReq : request.getOptions()) {
                        QuestionOption option = QuestionOption.builder()
                                        .question(question)
                                        .optionText(optReq.getOptionText())
                                        .isCorrect(Boolean.TRUE.equals(optReq.getIsCorrect()))
                                        .build();
                        options.add(option);
                }
                questionOptionRepository.saveAll(options);
                question.setOptions(options);
                return question;
        }

        @Transactional(readOnly = true)
        public List<ModuleResponse> listModulesWithLessons(Integer courseId) {
                Course course = courseRepository.findById(courseId)
                                .orElseThrow(() -> new RuntimeException("Không tìm thấy khoá học với ID: " + courseId));
                List<Module> modules = moduleRepository.findByCourse(course);
                return modules.stream()
                                .map(m -> CourseMapper.toModuleResponse(m, lessonRepository.findByModule(m)))
                                .toList();
        }

        @Transactional(readOnly = true)
        public List<Lesson> listLessonsOfModule(Integer courseId, Integer moduleId) {
                Course course = courseRepository.findById(courseId)
                                .orElseThrow(() -> new RuntimeException("Không tìm thấy khoá học với ID: " + courseId));
                Module module = moduleRepository.findById(moduleId)
                                .orElseThrow(() -> new RuntimeException("Không tìm thấy module với ID: " + moduleId));
                if (!module.getCourse().getId().equals(course.getId())) {
                        throw new RuntimeException("Module không thuộc khoá học này");
                }
                return lessonRepository.findByModule(module);
        }
}
