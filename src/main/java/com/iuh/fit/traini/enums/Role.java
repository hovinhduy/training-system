package com.iuh.fit.traini.enums;

/**
 * Vai trò người dùng: USER, TRAINER, ADMIN
 */
public enum Role {
    USER,
    TRAINER,
    ADMIN;

    public String getValue() {
        return name();
    }
}