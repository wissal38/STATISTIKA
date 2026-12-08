package com.ommp.statistika.dto.kpi;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * Dataset representation after file reading
 * Contains column names, rows data, and detected column types
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KpiDataset {
    private List<String> columnNames;
    private List<Map<String, Object>> rows;
    private Map<String, String> columnTypes; // NUMERIC, TEXT, DATE, BOOLEAN
}
