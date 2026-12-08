package com.ommp.statistika.config;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ColumnMappingTest {

    @Test
    void shouldNotReportMissingRequiredColumnsWhenImportFileHasOnlyPartialHeaders() {
        ColumnMapping mapping = new ColumnMapping();
        List<String> headers = Arrays.asList("PR_CODE", "PORT_NUM", "NAVIRE");

        mapping.detectColumns(headers);

        assertTrue(mapping.getMissingRequiredColumns().isEmpty());
        assertTrue(mapping.getMissingOptionalColumns().isEmpty());
    }

    @Test
    void shouldMapLegacyImportHeadersToStandardFields() {
        ColumnMapping mapping = new ColumnMapping();
        List<String> headers = Arrays.asList("Date_Escale", "Port", "Nom_Navire");

        mapping.detectColumns(headers);

        assertEquals(0, mapping.getColumnIndex("DD_ARR_RADE").orElse(-1));
        assertEquals(1, mapping.getColumnIndex("PORT_NUM").orElse(-1));
        assertEquals(2, mapping.getColumnIndex("NAVIRE").orElse(-1));
    }
}
