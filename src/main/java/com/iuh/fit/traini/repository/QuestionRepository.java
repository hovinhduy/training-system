package com.iuh.fit.traini.repository;

import com.iuh.fit.traini.entity.Question;
import com.iuh.fit.traini.entity.Quiz;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Integer> {
    List<Question> findByQuiz(Quiz quiz);
}
