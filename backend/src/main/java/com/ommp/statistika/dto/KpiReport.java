package com.ommp.statistika.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.LinkedHashMap;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class KpiReport {

    private Global global;
    private Map<String, ColumnReport> columns = new LinkedHashMap<>();

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Global {
        private int totalRows;
        private int rowsAfterCleaning;
        private int duplicatesRemoved;
        private double completenessRate;
        private double qualityScore;
        private Map<String, Integer> columnsByType = new LinkedHashMap<>();
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ColumnReport {
        private String type;
        private double min;
        private double max;
        private double mean;
        private double median;
        private double ecartType;
        private double missingPercent;
        private double outliersPercent;
    }
}
