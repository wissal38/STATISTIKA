package com.ommp.statistika.dto.kpi;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * Result of data cleaning process
 * Contains cleaned dataset, cleaning logs, and statistics
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KpiCleaningResult {
    private KpiDataset cleanedDataset;
    private List<String> cleaningLog;
    private int duplicatesRemoved;
    private Map<String, Integer> missingValuesPerColumn;
    private Map<String, Integer> outliersPerColumn;
}
