package com.iuh.fit.traini.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Response chuẩn cho toàn bộ API
 * Luôn gồm: code, message, timestamp. Trường data là tuỳ chọn (ẩn khi null)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {

    private int code;
    private String message;
    private LocalDateTime timestamp;
    private T data;

    public static <T> ApiResponse<T> of(int code, String message, T data) {
        return ApiResponse.<T>builder()
                .code(code)
                .message(message)
                .timestamp(LocalDateTime.now())
                .data(data)
                .build();
    }

    public static <T> ApiResponse<T> success(T data) {
        return of(200, "OK", data);
    }

    public static <T> ApiResponse<T> success(T data, String message) {
        return of(200, message, data);
    }

    public static ApiResponse<Void> success(String message) {
        return of(200, message, null);
    }

    public static ApiResponse<Void> success() {
        return of(200, "OK", null);
    }

    public static <T> ApiResponse<T> failure(int code, String message) {
        return of(code, message, null);
    }

    public static <T> ApiResponse<T> failure(int code, String message, T data) {
        return of(code, message, data);
    }
}
