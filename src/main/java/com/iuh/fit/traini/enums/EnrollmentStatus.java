package com.iuh.fit.traini.enums;

/**
 * Trạng thái đăng ký
 */
public enum EnrollmentStatus {
    IN_PROGRESS,
    COMPLETED,
    CANCELLED;

    public String getValue() {
        return name();
    }
}