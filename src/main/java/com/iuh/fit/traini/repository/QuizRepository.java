package com.iuh.fit.traini.repository;

import com.iuh.fit.traini.entity.Quiz;
import com.iuh.fit.traini.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface cho Quiz entity
 */
@Repository
public interface QuizRepository extends JpaRepository<Quiz, Integer> {

    List<Quiz> findByCourse(Course course);
}