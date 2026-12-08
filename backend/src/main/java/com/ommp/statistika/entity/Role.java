package com.ommp.statistika.entity;

public enum Role {
    ADMIN_DED,
    AGENT_PORT,
    SUPER_ADMIN;

    public static Role safeValueOf(String value) {
        if (value == null || value.isBlank()) {
            return ADMIN_DED;
        }
        try {
            return Role.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            return ADMIN_DED;
        }
    }
}
