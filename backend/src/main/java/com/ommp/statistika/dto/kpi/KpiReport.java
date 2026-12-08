package com.ommp.statistika.dto.kpi;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * KPI Report with exact JSON structure as specified
 * Contains global metrics and per-column statistics
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KpiReport {
    @JsonProperty("global")
    private GlobalMetrics global;
    
    @JsonProperty("columns")
    private Map<String, ColumnMetrics> columns;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GlobalMetrics {
        @JsonProperty("totalRows")
        private int totalRows;
        
        @JsonProperty("rowsAfterCleaning")
        private int rowsAfterCleaning;
        
        @JsonProperty("duplicatesRemoved")
        private int duplicatesRemoved;
        
        @JsonProperty("totalMissingValues")
        private int totalMissingValues;
        
        @JsonProperty("completenessRate")
        private double completenessRate;
        
        @JsonProperty("qualityScore")
        private double qualityScore;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ColumnMetrics {
        private String type;
        
        @JsonProperty("min")
        private Double min;
        
        @JsonProperty("max")
        private Double max;
        
        @JsonProperty("mean")
        private Double mean;
        
        @JsonProperty("median")
        private Double median;
        
        @JsonProperty("missingPercent")
        private double missingPercent;
        
        @JsonProperty("outliersPercent")
        private double outliersPercent;
    }
}
