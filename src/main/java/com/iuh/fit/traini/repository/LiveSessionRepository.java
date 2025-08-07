package com.iuh.fit.traini.repository;

import com.iuh.fit.traini.entity.Course;
import com.iuh.fit.traini.entity.LiveSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LiveSessionRepository extends JpaRepository<LiveSession, Integer> {
    List<LiveSession> findByCourse(Course course);
}
