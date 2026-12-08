package com.ommp.statistika.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ImportResponse {
    private int totalLignes;
    private int importees;
    private int rejetees;
    private List<ErreurLigne> erreurs = new ArrayList<>();
    private List<DetailedErreurLigne> detailedErreurs = new ArrayList<>();
    private List<AnomalieImport> anomalies = new ArrayList<>();
    private List<String> avertissements = new ArrayList<>();
    private String mappingReport;
    private Object statistiques;
    private KpiStatistiques kpiStatistiques;
    
    /**
     * Get rejection rate percentage
     */
    public double getRejectionRate() {
        if (totalLignes == 0) return 0;
        return (double) rejetees / totalLignes * 100;
    }
    
    /**
     * Get import success rate percentage
     */
    public double getSuccessRate() {
        return 100 - getRejectionRate();
    }
}
