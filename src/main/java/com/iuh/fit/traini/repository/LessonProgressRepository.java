package com.iuh.fit.traini.repository;

import com.iuh.fit.traini.entity.Lesson;
import com.iuh.fit.traini.entity.LessonProgress;
import com.iuh.fit.traini.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LessonProgressRepository extends JpaRepository<LessonProgress, Integer> {
    Optional<LessonProgress> findByUserAndLesson(User user, Lesson lesson);
}
