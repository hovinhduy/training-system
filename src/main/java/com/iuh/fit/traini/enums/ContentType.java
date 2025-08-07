package com.iuh.fit.traini.enums;

/**
 * Loại lesson
 */
public enum ContentType {
    VIDEO,
    TEXT,
    QUIZ,
    MEETING;

    public String getValue() {
        return name();
    }
}