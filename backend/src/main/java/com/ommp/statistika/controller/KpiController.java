package com.ommp.statistika.controller;

import com.ommp.statistika.dto.kpi.KpiDataset;
import com.ommp.statistika.dto.kpi.KpiCleaningResult;
import com.ommp.statistika.dto.kpi.KpiReport;
import com.ommp.statistika.exception.KpiProcessingException;
import com.ommp.statistika.service.KpiCalculationService;
import com.ommp.statistika.service.KpiCleaningService;
import com.ommp.statistika.service.KpiFileReaderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Contrôleur REST exposant l'endpoint EXACT POST /api/kpi/analyze.
 * Reçoit un fichier multipart/form-data, orchestre la lecture, le nettoyage
 * et le calcul des KPI, puis retourne le rapport JSON défini en section 3.
 */
@RestController
@RequestMapping("/api/kpi")
public class KpiController {

    private final KpiFileReaderService fileReaderService;
    private final KpiCleaningService cleaningService;
    private final KpiCalculationService calculationService;

    public KpiController(KpiFileReaderService fileReaderService,
                         KpiCleaningService cleaningService,
                         KpiCalculationService calculationService) {
        this.fileReaderService = fileReaderService;
        this.cleaningService = cleaningService;
        this.calculationService = calculationService;
    }

    @PostMapping("/analyze")
    public ResponseEntity<?> analyzeFile(@RequestParam("file") MultipartFile file) {
        try {
            // Étape 1 : lecture du fichier (CSV/XLSX/XLS)
            KpiDataset dataset = fileReaderService.readFile(file);
            // Étape 2 : nettoyage automatique des données
            KpiCleaningResult cleaningResult = cleaningService.clean(dataset);
            // Étape 3 : calcul des indicateurs KPI
            KpiReport report = calculationService.calculate(cleaningResult);
            return ResponseEntity.ok(report);
        } catch (KpiProcessingException ex) {
            // Erreur métier (format non supporté, fichier vide/corrompu, encodage invalide...)
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(buildErrorBody(ex.getMessage()));
        } catch (Exception ex) {
            // Erreur technique inattendue
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(buildErrorBody("Erreur interne lors de l'analyse du fichier : " + ex.getMessage()));
        }
    }

    /**
     * Construit un corps de réponse d'erreur JSON structuré (clé "message").
     */
    private Map<String, String> buildErrorBody(String message) {
        Map<String, String> body = new LinkedHashMap<>();
        body.put("message", message);
        return body;
    }
}


