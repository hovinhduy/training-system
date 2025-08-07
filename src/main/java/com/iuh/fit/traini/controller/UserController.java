package com.iuh.fit.traini.controller;

import com.iuh.fit.traini.dto.ApiResponse;
import com.iuh.fit.traini.dto.request.RegisterRequest;
import com.iuh.fit.traini.entity.User;
import com.iuh.fit.traini.enums.Role;
import com.iuh.fit.traini.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller xử lý quản lý người dùng
 */
@Slf4j
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "User Management", description = "API quản lý người dùng")
public class UserController {

    private final UserService userService;

    /**
     * Lấy thông tin profile của người dùng hiện tại
     */
    @Operation(summary = "Lấy profile", description = "Lấy thông tin profile người dùng hiện tại")
    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<User>> getCurrentUserProfile(Authentication authentication) {
        User currentUser = (User) authentication.getPrincipal();
        User user = userService.findById(currentUser.getId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thông tin người dùng"));

        // Không trả về password
        user.setPassword(null);
        return ResponseEntity.ok(ApiResponse.success(user));
    }

    /**
     * Cập nhật thông tin profile
     */
    @Operation(summary = "Cập nhật profile", description = "Cập nhật thông tin profile người dùng hiện tại")
    @PutMapping("/profile")
    public ResponseEntity<ApiResponse<User>> updateCurrentUserProfile(
            @Valid @RequestBody RegisterRequest updateRequest,
            Authentication authentication) {
        try {
            User currentUser = (User) authentication.getPrincipal();
            User updatedUser = userService.updateUser(currentUser.getId(), updateRequest);

            // Không trả về password
            updatedUser.setPassword(null);
            return ResponseEntity.ok(ApiResponse.success(updatedUser, "Cập nhật profile thành công"));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.<User>failure(400, e.getMessage()));
        }
    }

    /**
     * Lấy danh sách tất cả người dùng (Admin only)
     */
    @Operation(summary = "Lấy danh sách người dùng", description = "Lấy danh sách tất cả người dùng (Admin only)")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<User>>> getAllUsers() {
        List<User> users = userService.findAllUsers();

        // Không trả về password
        users.forEach(user -> user.setPassword(null));
        return ResponseEntity.ok(ApiResponse.success(users));
    }

    /**
     * Lấy thông tin người dùng theo ID (Admin only)
     */
    @Operation(summary = "Lấy người dùng theo ID", description = "Lấy thông tin người dùng theo ID (Admin only)")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<User>> getUserById(@PathVariable Integer id) {
        User user = userService.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng với ID: " + id));

        // Không trả về password
        user.setPassword(null);
        return ResponseEntity.ok(ApiResponse.success(user));
    }

    /**
     * Tạo người dùng mới (Admin only)
     */
    @Operation(summary = "Tạo người dùng", description = "Tạo người dùng mới (Admin only)")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<User>> createUser(@Valid @RequestBody RegisterRequest createRequest) {
        try {
            User user = userService.createUser(createRequest);

            // Không trả về password
            user.setPassword(null);
            return ResponseEntity.ok(ApiResponse.success(user, "Tạo người dùng thành công"));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.<User>failure(400, e.getMessage()));
        }
    }

    /**
     * Cập nhật thông tin người dùng (Admin only)
     */
    @Operation(summary = "Cập nhật người dùng", description = "Cập nhật thông tin người dùng (Admin only)")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<User>> updateUser(
            @PathVariable Integer id,
            @Valid @RequestBody RegisterRequest updateRequest) {
        try {
            User updatedUser = userService.updateUser(id, updateRequest);

            // Không trả về password
            updatedUser.setPassword(null);
            return ResponseEntity.ok(ApiResponse.success(updatedUser, "Cập nhật người dùng thành công"));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.<User>failure(400, e.getMessage()));
        }
    }

    /**
     * Xóa người dùng (Admin only)
     */
    @Operation(summary = "Xóa người dùng", description = "Xóa người dùng (Admin only)")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Integer id) {
        try {
            userService.deleteUser(id);
            return ResponseEntity.ok(ApiResponse.success("Đã xóa người dùng thành công"));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.<Void>failure(400, e.getMessage()));
        }
    }

    /**
     * Lấy danh sách người dùng theo vai trò (Admin only)
     */
    @Operation(summary = "Lấy người dùng theo vai trò", description = "Lấy danh sách người dùng theo vai trò (Admin only)")
    @GetMapping("/by-role/{role}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<User>>> getUsersByRole(@PathVariable Role role) {
        List<User> users = userService.findByRole(role);

        // Không trả về password
        users.forEach(user -> user.setPassword(null));
        return ResponseEntity.ok(ApiResponse.success(users));
    }

    /**
     * Lấy danh sách người dùng theo phòng ban (Admin/Trainer)
     */
    @Operation(summary = "Lấy người dùng theo phòng ban", description = "Lấy danh sách người dùng theo phòng ban")
    @GetMapping("/by-department/{department}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TRAINER')")
    public ResponseEntity<ApiResponse<List<User>>> getUsersByDepartment(@PathVariable String department) {
        List<User> users = userService.findByDepartment(department);

        // Không trả về password
        users.forEach(user -> user.setPassword(null));
        return ResponseEntity.ok(ApiResponse.success(users));
    }
}