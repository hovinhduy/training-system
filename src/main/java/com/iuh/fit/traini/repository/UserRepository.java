package com.iuh.fit.traini.repository;

import com.iuh.fit.traini.entity.User;
import com.iuh.fit.traini.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface cho User entity
 */
@Repository
public interface UserRepository extends JpaRepository<User, Integer> {

    /**
     * Tìm người dùng theo email
     */
    Optional<User> findByEmail(String email);

    /**
     * Tìm người dùng theo email hoặc email (đăng nhập bằng email)
     */
    @Query("SELECT u FROM User u WHERE u.email = :usernameOrEmail")
    Optional<User> findByUsernameOrEmail(@Param("usernameOrEmail") String usernameOrEmail);

    /**
     * Kiểm tra email đã tồn tại
     */
    boolean existsByEmail(String email);

    /**
     * Tìm người dùng theo vai trò
     */
    List<User> findByRole(Role role);

    /**
     * Tìm người dùng theo phòng ban (tên hiển thị)
     */
    @Query("SELECT u FROM User u WHERE u.department.name = :departmentName")
    List<User> findByDepartment(@Param("departmentName") String departmentName);

    /**
     * Tìm người dùng theo tên đầy đủ (case insensitive)
     */
    @Query("SELECT u FROM User u WHERE LOWER(u.fullName) LIKE LOWER(CONCAT('%', :fullName, '%'))")
    List<User> findByFullNameContainingIgnoreCase(@Param("fullName") String fullName);
}