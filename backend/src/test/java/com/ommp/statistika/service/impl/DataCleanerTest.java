package com.ommp.statistika.service.impl;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class DataCleanerTest {

    @Test
    void shouldSkipDuplicateDetectionWhenNoKeyAndNoFallbackValues() {
        Map<String, Object> rowData = new HashMap<>();
        rowData.put("PR_CODE", "");
        rowData.put("PR_AN", null);
        rowData.put("PORT_NUM", "");
        rowData.put("DD_ARR_RADE", "");

        String key = DataCleaner.generateRowKey(rowData);

        assertNull(key);
    }

    @Test
    void shouldUseFallbackKeyWhenPrimaryFieldsAreEmpty() {
        Map<String, Object> rowData = new HashMap<>();
        rowData.put("Port", "Rades");
        rowData.put("Nom_Navire", "Sirocco");
        rowData.put("Date_Escale", "2025-07-10T00:00");

        String key = DataCleaner.generateRowKey(rowData);

        assertEquals("Rades|2025-07-10|Sirocco", key);
    }

    @Test
    void shouldUsePrimaryKeyWhenAvailable() {
        Map<String, Object> rowData = new HashMap<>();
        rowData.put("PR_CODE", "ABC");
        rowData.put("PR_AN", "2026");
        rowData.put("PORT_NUM", "Rades");
        rowData.put("DD_ARR_RADE", "2025-07-10");

        String key = DataCleaner.generateRowKey(rowData);

        assertEquals("ABC|2026|Rades|2025-07-10", key);
    }
}
