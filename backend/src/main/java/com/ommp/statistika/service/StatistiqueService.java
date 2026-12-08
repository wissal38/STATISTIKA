package com.ommp.statistika.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface StatistiqueService {
    Map<String, Object> getStatistiquesParPeriode(String portCode, LocalDate dateDebut, LocalDate dateFin);
    List<Map<String, Object>> getDashboardKpis(String portCode, Integer annee, Integer moisDebut, Integer moisFin);
    Map<String, Object> getTraficGeneral(String portCode, Integer annee, Integer moisDebut, Integer moisFin);
    Map<String, Object> getHydrocarbures(String portCode, Integer annee, Integer moisDebut, Integer moisFin);
    List<Map<String, Object>> getTraficParPays(String portCode, Integer annee, Integer moisDebut, Integer moisFin);
    List<Map<String, Object>> getTraficParPavillon(String portCode, Integer annee, Integer moisDebut, Integer moisFin);
    Map<String, Object> getConteneursGeneral(String portCode, Integer annee, Integer moisDebut, Integer moisFin);
    Map<String, Object> getUnitesRoulantesGeneral(String portCode, Integer annee, Integer moisDebut, Integer moisFin);
    List<Map<String, Object>> getTraficNaviresParType(String portCode, Integer annee, Integer moisDebut, Integer moisFin);
    Map<String, Object> getPassagersTraffic(String portCode, Integer annee, Integer moisDebut, Integer moisFin);
    Map<String, Object> getAttenteRade(String portCode, Integer annee, Integer moisDebut, Integer moisFin);
    Map<String, Object> getEscaleMoyenne(String portCode, Integer annee, Integer moisDebut, Integer moisFin);
    Map<String, Object> getTauxOccupationQuais(String portCode, Integer annee, Integer moisDebut, Integer moisFin);
}
