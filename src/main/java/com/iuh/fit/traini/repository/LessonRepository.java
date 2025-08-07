package com.iuh.fit.traini.repository;

import com.iuh.fit.traini.entity.Lesson;
import com.iuh.fit.traini.entity.Module;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LessonRepository extends JpaRepository<Lesson, Integer> {
    List<Lesson> findByModule(Module module);
}
