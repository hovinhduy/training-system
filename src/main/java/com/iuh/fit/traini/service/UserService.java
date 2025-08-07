package com.iuh.fit.traini.service;

import com.iuh.fit.traini.dto.request.RegisterRequest;
import com.iuh.fit.traini.entity.Department;
import com.iuh.fit.traini.entity.User;
import com.iuh.fit.traini.enums.Role;
import com.iuh.fit.traini.repository.DepartmentRepository;
import com.iuh.fit.traini.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service class cho User entity
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final DepartmentRepository departmentRepository;

    /**
     * Tạo người dùng mới
     */
    public User createUser(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email đã tồn tại: " + request.getEmail());
        }

        Department department = null;
        if (request.getDepartment() != null && !request.getDepartment().isEmpty()) {
            department = departmentRepository.findByName(request.getDepartment())
                    .orElseGet(() -> departmentRepository.save(Department.builder()
                            .name(request.getDepartment())
                            .createdAt(LocalDateTime.now())
                            .build()));
        }

        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .role(request.getRole())
                .department(department)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        User savedUser = userRepository.save(user);
        log.info("Đã tạo người dùng mới: {}", savedUser.getEmail());
        return savedUser;
    }

    /**
     * Tìm người dùng theo username hoặc email
     */
    @Transactional(readOnly = true)
    public Optional<User> findByUsernameOrEmail(String usernameOrEmail) {
        return userRepository.findByUsernameOrEmail(usernameOrEmail);
    }

    /**
     * Tìm người dùng theo ID
     */
    @Transactional(readOnly = true)
    public Optional<User> findById(Integer id) {
        return userRepository.findById(id);
    }

    /**
     * Lấy tất cả người dùng
     */
    @Transactional(readOnly = true)
    public List<User> findAllUsers() {
        return userRepository.findAll();
    }

    /**
     * Tìm người dùng theo vai trò
     */
    @Transactional(readOnly = true)
    public List<User> findByRole(Role role) {
        return userRepository.findByRole(role);
    }

    /**
     * Tìm người dùng theo phòng ban
     */
    @Transactional(readOnly = true)
    public List<User> findByDepartment(String department) {
        return userRepository.findByDepartment(department);
    }

    /**
     * Cập nhật thông tin người dùng
     */
    public User updateUser(Integer id, RegisterRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng với ID: " + id));
        // Kiểm tra email đã tồn tại (trừ user hiện tại)
        if (!user.getEmail().equals(request.getEmail()) && userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email đã tồn tại: " + request.getEmail());
        }

        // Cập nhật thông tin
        user.setEmail(request.getEmail());
        if (request.getPassword() != null && !request.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }
        user.setFullName(request.getFullName());
        user.setRole(request.getRole());
        if (request.getDepartment() != null && !request.getDepartment().isEmpty()) {
            Department department = departmentRepository.findByName(request.getDepartment())
                    .orElseGet(() -> departmentRepository.save(Department.builder()
                            .name(request.getDepartment())
                            .createdAt(LocalDateTime.now())
                            .build()));
            user.setDepartment(department);
        } else {
            user.setDepartment(null);
        }
        user.setUpdatedAt(LocalDateTime.now());

        User updatedUser = userRepository.save(user);
        log.info("Đã cập nhật thông tin người dùng: {}", updatedUser.getEmail());
        return updatedUser;
    }

    /**
     * Xóa người dùng
     */
    public void deleteUser(Integer id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng với ID: " + id));

        userRepository.delete(user);
        log.info("Đã xóa người dùng: {}", user.getEmail());
    }

    /**
     * Kiểm tra email có tồn tại không
     */
    @Transactional(readOnly = true)
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }
}