package com.iuh.fit.traini.repository;

import com.iuh.fit.traini.entity.Course;
import com.iuh.fit.traini.entity.Feedback;
import com.iuh.fit.traini.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FeedbackRepository extends JpaRepository<Feedback, Integer> {
    Optional<Feedback> findByUserAndCourse(User user, Course course);

    boolean existsByUserAndCourse(User user, Course course);
}
