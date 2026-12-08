package com.ommp.statistika.controller;

import com.ommp.statistika.dto.ImportResponse;
import com.ommp.statistika.dto.RapportImport;
import com.ommp.statistika.repository.EscaleRepository;
import com.ommp.statistika.security.UserPrincipal;
import com.ommp.statistika.service.DataImportService;
import com.ommp.statistika.service.ManifesteImportService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/import")
public class ImportController {

    private final DataImportService dataImportService;
    private final EscaleRepository escaleRepository;
    private final ManifesteImportService manifesteImportService;

    public ImportController(DataImportService dataImportService, EscaleRepository escaleRepository, ManifesteImportService manifesteImportService) {
        this.dataImportService = dataImportService;
        this.escaleRepository = escaleRepository;
        this.manifesteImportService = manifesteImportService;
    }

    @PostMapping("/escales")
    public ResponseEntity<RapportImport> importEscales(@RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal UserPrincipal principal) {
        try {
            RapportImport rapport = dataImportService.importEscales(file, principal);
            return ResponseEntity.ok(rapport);
        } catch (Exception ex) {
            System.err.println("Erreur lors de l'import des escales: " + ex.getMessage());
            ex.printStackTrace();
            RapportImport errorRapport = new RapportImport();
            errorRapport.setTotalLignes(0);
            errorRapport.setImportees(0);
            errorRapport.setRejetees(0);
            errorRapport.getErreurs().add(new com.ommp.statistika.dto.ErreurLigne(0, 
                "Erreur serveur lors de l'import: " + ex.getClass().getSimpleName() + " - " + ex.getMessage()));
            return ResponseEntity.status(500).body(errorRapport);
        }
    }

    @PostMapping("/file")
    public ResponseEntity<ImportResponse> importFileWithPeriod(
            @RequestParam("file") MultipartFile file,
            @RequestParam("dateDebut") String dateDebut,
            @RequestParam("dateFin") String dateFin,
            @AuthenticationPrincipal UserPrincipal principal) {
        try {
            ImportResponse response = dataImportService.importFileWithPeriod(file, dateDebut, dateFin, principal);
            return ResponseEntity.ok(response);
        } catch (Exception ex) {
            System.err.println("Erreur lors de l'import du fichier: " + ex.getMessage());
            ex.printStackTrace();
            ImportResponse errorResponse = new ImportResponse();
            errorResponse.setTotalLignes(0);
            errorResponse.setImportees(0);
            errorResponse.setRejetees(0);
            errorResponse.getErreurs().add(new com.ommp.statistika.dto.ErreurLigne(0, 
                "Erreur serveur lors de l'import: " + ex.getClass().getSimpleName() + " - " + ex.getMessage()));
            return ResponseEntity.status(500).body(errorResponse);
        }
    }

    @GetMapping("/debug/count")
    public ResponseEntity<Map<String, Object>> debugCount(
            @RequestParam(required = false) String portNum) {
        try {
            Map<String, Object> result = new java.util.HashMap<>();
            
            if (portNum != null) {
                long count = escaleRepository.countByPortNum(portNum);
                result.put("portNum", portNum);
                result.put("count", count);
            } else {
                long total = escaleRepository.count();
                result.put("total", total);
            }
            
            return ResponseEntity.ok(result);
        } catch (Exception ex) {
            Map<String, Object> error = new java.util.HashMap<>();
            error.put("error", ex.getMessage());
            return ResponseEntity.status(500).body(error);
        }
    }

    @PostMapping("/manifeste")
    public ResponseEntity<ImportResponse> importManifeste(@RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal UserPrincipal principal) {
        try {
            ImportResponse response = manifesteImportService.importManifeste(file, principal);
            return ResponseEntity.ok(response);
        } catch (Exception ex) {
            System.err.println("Erreur lors de l'import des manifestes: " + ex.getMessage());
            ex.printStackTrace();
            ImportResponse errorResponse = new ImportResponse();
            errorResponse.setTotalLignes(0);
            errorResponse.setImportees(0);
            errorResponse.setRejetees(0);
            errorResponse.getErreurs().add(new com.ommp.statistika.dto.ErreurLigne(0, 
                "Erreur serveur lors de l'import: " + ex.getClass().getSimpleName() + " - " + ex.getMessage()));
            return ResponseEntity.status(500).body(errorResponse);
        }
    }
}
