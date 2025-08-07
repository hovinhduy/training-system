package com.iuh.fit.traini.repository;

import com.iuh.fit.traini.entity.Question;
import com.iuh.fit.traini.entity.QuestionOption;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuestionOptionRepository extends JpaRepository<QuestionOption, Integer> {
    List<QuestionOption> findByQuestion(Question question);
}
