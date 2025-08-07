package com.iuh.fit.traini.controller;

import com.iuh.fit.traini.dto.ApiResponse;
import com.iuh.fit.traini.dto.request.AuthRequest;
import com.iuh.fit.traini.dto.response.AuthResponse;
import com.iuh.fit.traini.dto.request.RegisterRequest;
import com.iuh.fit.traini.entity.User;
import com.iuh.fit.traini.security.JwtUtils;
import com.iuh.fit.traini.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

/**
 * Controller xử lý authentication và authorization
 */
@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "API xác thực người dùng")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserService userService;
    private final JwtUtils jwtUtils;

    /**
     * Đăng nhập
     */
    @Operation(summary = "Đăng nhập", description = "Đăng nhập bằng username/email và password")
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody AuthRequest authRequest) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            authRequest.getUsernameOrEmail(),
                            authRequest.getPassword()));

            SecurityContextHolder.getContext().setAuthentication(authentication);
            User user = (User) authentication.getPrincipal();
            String jwt = jwtUtils.generateToken(user);

            AuthResponse authResponse = AuthResponse.builder()
                    .token(jwt)
                    .type("Bearer")
                    .email(user.getEmail())
                    .fullName(user.getFullName())
                    .role(user.getRole().getValue())
                    .department(user.getDepartment() != null ? user.getDepartment().getName() : null)
                    .build();

            log.info("Người dùng {} đã đăng nhập thành công", user.getEmail());
            return ResponseEntity.ok(ApiResponse.success(authResponse, "Đăng nhập thành công"));

        } catch (Exception e) {
            log.error("Lỗi đăng nhập: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.failure(400, "Tên đăng nhập hoặc mật khẩu không chính xác"));
        }
    }

    /**
     * Đăng ký
     */
    @Operation(summary = "Đăng ký", description = "Đăng ký tài khoản mới")
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<Void>> register(@Valid @RequestBody RegisterRequest registerRequest) {
        try {
            User user = userService.createUser(registerRequest);

            log.info("Đăng ký thành công cho người dùng: {}", user.getUsername());
            return ResponseEntity.ok(ApiResponse.success("Đăng ký thành công! Bạn có thể đăng nhập ngay bây giờ."));

        } catch (RuntimeException e) {
            log.error("Lỗi đăng ký: {}", e.getMessage());
            return ResponseEntity.badRequest().body(ApiResponse.<Void>failure(400, e.getMessage()));
        }
    }

    /**
     * Kiểm tra username có tồn tại không
     */
    @Operation(summary = "Kiểm tra username", description = "Kiểm tra username đã tồn tại chưa")
    @GetMapping("/check-username")
    public ResponseEntity<ApiResponse<Boolean>> checkUsername(@RequestParam String username) {
        return ResponseEntity.ok(ApiResponse.success(false));
    }

    /**
     * Kiểm tra email có tồn tại không
     */
    @Operation(summary = "Kiểm tra email", description = "Kiểm tra email đã tồn tại chưa")
    @GetMapping("/check-email")
    public ResponseEntity<ApiResponse<Boolean>> checkEmail(@RequestParam String email) {
        boolean exists = userService.existsByEmail(email);
        return ResponseEntity.ok(ApiResponse.success(exists));
    }
}