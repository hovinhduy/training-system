package com.iuh.fit.traini.repository;

import com.iuh.fit.traini.entity.Certificate;
import com.iuh.fit.traini.entity.Course;
import com.iuh.fit.traini.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CertificateRepository extends JpaRepository<Certificate, Integer> {
    Optional<Certificate> findByUserAndCourse(User user, Course course);

    boolean existsByUserAndCourse(User user, Course course);
}
