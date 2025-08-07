package com.iuh.fit.traini.repository;

import com.iuh.fit.traini.entity.QuizAttempt;
import com.iuh.fit.traini.entity.Quiz;
import com.iuh.fit.traini.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuizResultRepository extends JpaRepository<QuizAttempt, Integer> {
        List<QuizAttempt> findByUser(User user);

        List<QuizAttempt> findByQuiz(Quiz quiz);
}