package com.iuh.fit.traini.repository;

import com.iuh.fit.traini.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DepartmentRepository extends JpaRepository<Department, Integer> {
    boolean existsByName(String name);

    Optional<Department> findByName(String name);
}
