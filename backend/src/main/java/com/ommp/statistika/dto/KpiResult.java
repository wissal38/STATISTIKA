package com.ommp.statistika.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Data Transfer Object for KPI statistics after import
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class KpiResult {
    
    private LocalDate periodStart;
    private LocalDate periodEnd;
    private int totalEscales;
    private Map<String, Integer> escalesParPort = new LinkedHashMap<>();
    private Map<String, Double> tonnageTotalParPort = new LinkedHashMap<>();
    private Map<String, Double> tonnageImportParPort = new LinkedHashMap<>();
    private Map<String, Double> tonnageExportParPort = new LinkedHashMap<>();
    private Map<String, Integer> passagersParPort = new LinkedHashMap<>();
    private Map<String, Integer> cargoByNsh = new LinkedHashMap<>();
    private double rejectionRate;
    private int totalRowsProcessed;
    private int successfulImports;
    private int failedImports;
    
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PortStatistics {
        private String portCode;
        private String portName;
        private int escaleCount;
        private double totalTonnage;
        private double importTonnage;
        private double exportTonnage;
        private int passengerCount;
    }
}
