package com.ommp.statistika.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KpiStatistiques {
    // KPI généraux
    private int totalLignes;
    private int lignesNettoyees;
    private int lignesImportees;
    private int doublonsElimines;
    private int valeursManquantesRemplacees;
    private int totalValeursManquantes;
    
    // Taux
    private double tauxNettoyage;
    private double tauxReussite;
    private double tauxDoublons;
    private double completenessRate;
    private double qualityScore;
    
    // Statistiques par colonne
    private Map<String, StatistiquesColonne> statistiquesColonnes;
    
    // Résumé du nettoyage
    private String resumeNettoyage;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StatistiquesColonne {
        private String nomColonne;
        private int totalValeurs;
        private int valeursManquantes;
        private int valeursRemplacees;
        private double tauxRemplissage;
        private String typeDonnees;
        
        // Nouveaux KPI demandés
        private String valeurDominante; // Mode
        private String valeurMoinsFrequente; // Valeur la moins fréquente
        private Double moyenne; // Moyenne pour colonnes numériques
        private Double ecartType; // Écart type pour colonnes numériques
        private List<Integer> lignesAvecValeursManquantes; // Numéros des lignes avec valeurs manquantes
        private List<String> outliers; // Valeurs aberrantes détectées
    }
}
