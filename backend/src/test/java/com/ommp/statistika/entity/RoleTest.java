package com.ommp.statistika.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RoleTest {

    @Test
    void safeValueOfReturnsAdminForUnknownValues() {
        assertEquals(Role.ADMIN_DED, Role.safeValueOf(null));
        assertEquals(Role.ADMIN_DED, Role.safeValueOf("UNKNOWN_ROLE"));
        assertEquals(Role.SUPER_ADMIN, Role.safeValueOf("SUPER_ADMIN"));
    }
}
