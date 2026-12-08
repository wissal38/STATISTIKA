package com.ommp.statistika.controller;

import com.ommp.statistika.entity.Utilisateur;
import com.ommp.statistika.repository.UtilisateurRepository;
import com.ommp.statistika.security.UserPrincipal;
import com.ommp.statistika.service.StatistiqueService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/statistiques")
public class StatistiqueGenerationController {

    private final StatistiqueService statistiqueService;
    private final UtilisateurRepository utilisateurRepository;

    public StatistiqueGenerationController(StatistiqueService statistiqueService, UtilisateurRepository utilisateurRepository) {
        this.statistiqueService = statistiqueService;
        this.utilisateurRepository = utilisateurRepository;
    }

    @PostMapping("/generer")
    public ResponseEntity<Map<String, Object>> generateStatistiques(@RequestBody Map<String, String> request,
            @AuthenticationPrincipal UserPrincipal principal) {
        System.out.println("DEBUG StatistiqueGenerationController: Received request: " + request);
        Map<String, Object> response = new HashMap<>();

        if (principal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        
        String dateDebutStr = request.get("dateDebut");
        String dateFinStr = request.get("dateFin");
        
        System.out.println("DEBUG StatistiqueGenerationController: dateDebutStr = " + dateDebutStr + ", dateFinStr = " + dateFinStr);
        
        if (dateDebutStr == null || dateFinStr == null) {
            response.put("success", false);
            response.put("message", "Les paramètres dateDebut et dateFin sont requis");
            return ResponseEntity.badRequest().body(response);
        }
        
        try {
            LocalDate dateDebut = LocalDate.parse(dateDebutStr);
            LocalDate dateFin = LocalDate.parse(dateFinStr);
            System.out.println("DEBUG StatistiqueGenerationController: Parsed dates successfully: " + dateDebut + " to " + dateFin);
            
            // Extraire l'année et les mois pour les statistiques
            if (dateFin.isBefore(dateDebut)) {
                response.put("success", false);
                response.put("message", "La date de fin doit être postérieure ou égale à la date de début");
                return ResponseEntity.badRequest().body(response);
            }
            
            String portCode = resolvePortCodeForCurrentUser(principal);
            if (!isAdmin(principal) && (portCode == null || portCode.isBlank())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
            
            Map<String, Object> data = statistiqueService.getStatistiquesParPeriode(portCode, dateDebut, dateFin);
            Map<String, Object> traficGeneral = (Map<String, Object>) data.get("traficGeneral");
            Map<String, Object> hydrocarbures = (Map<String, Object>) data.get("hydrocarbures");
            Map<String, Object> conteneursGeneral = (Map<String, Object>) data.get("conteneursGeneral");
            Map<String, Object> unitesRoulantes = (Map<String, Object>) data.get("unitesRoulantes");
            Map<String, Object> passagers = (Map<String, Object>) data.get("passagers");
            
            // Construire la réponse
            response.put("success", true);
            response.put("message", "Statistiques générées avec succès");
            
            Map<String, Object> periode = new HashMap<>();
            periode.put("dateDebut", dateDebutStr);
            periode.put("dateFin", dateFinStr);
            periode.put("annee", dateDebut.getYear());
            periode.put("moisDebut", dateDebut.getMonthValue());
            periode.put("moisFin", dateFin.getMonthValue());
            response.put("periode", periode);
            
            // Tableau récapitulatif
            List<Map<String, Object>> tableau = new java.util.ArrayList<>();
            tableau.add(Map.of("categorie", "Trafic général", "valeur", traficGeneral.getOrDefault("escales", 0)));
            addAvailableSummary(tableau, "Hydrocarbures", hydrocarbures, "volumeTotal");
            addAvailableSummary(tableau, "Conteneurs EVP", conteneursGeneral, "conteneursPlein");
            addAvailableSummary(tableau, "Unités roulantes", unitesRoulantes, "totalUnitesRoulantes");
            tableau.add(Map.of("categorie", "Passagers", "valeur", passagers.getOrDefault("totalPassagers", 0)));
            tableau.add(Map.of("categorie", "Croisiéristes", "valeur", passagers.getOrDefault("totalCroisieristes", 0)));
            
            response.put("data", data);
            response.put("tableau", tableau);
            
        } catch (DateTimeParseException ex) {
            response.put("success", false);
            response.put("message", "Les dates doivent être au format AAAA-MM-JJ");
            return ResponseEntity.badRequest().body(response);
        } catch (Exception ex) {
            System.err.println("ERROR StatistiqueGenerationController: Exception occurred: " + ex.getClass().getName() + " - " + ex.getMessage());
            ex.printStackTrace();
            response.put("success", false);
            response.put("message", "Erreur lors de la génération des statistiques : " + ex.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
        
        return ResponseEntity.ok(response);
    }

    private void addAvailableSummary(
            List<Map<String, Object>> summary,
            String label,
            Map<String, Object> metric,
            String valueKey) {
        if (Boolean.FALSE.equals(metric.get("disponible"))) {
            return;
        }
        summary.add(Map.of("categorie", label, "valeur", metric.getOrDefault(valueKey, 0)));
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getStatistiques(
            @RequestParam String dateDebut,
            @RequestParam String dateFin,
            @AuthenticationPrincipal UserPrincipal principal) {
        Map<String, String> request = new HashMap<>();
        request.put("dateDebut", dateDebut);
        request.put("dateFin", dateFin);
        return generateStatistiques(request, principal);
    }

    private String resolvePortCodeForCurrentUser(UserPrincipal principal) {
        if (principal == null) {
            return null;
        }

        // Check user role
        boolean isAgentPort = principal.getAuthorities().stream()
            .anyMatch(authority -> "AGENT_PORT".equals(authority.getAuthority()));
        boolean isAdmin = principal.getAuthorities().stream()
            .anyMatch(authority -> "ADMIN_DED".equals(authority.getAuthority()) || "SUPER_ADMIN".equals(authority.getAuthority()));

        // ADMIN_DED and SUPER_ADMIN see all data (no port filter)
        if (isAdmin) {
            return null;
        }

        // AGENT_PORT must have a port assigned
        if (!isAgentPort) {
            return null;
        }

        // Try to get port code from principal first
        String principalPortCode = principal.getPortCode();
        if (principalPortCode != null && !principalPortCode.isBlank()) {
            return principalPortCode;
        }

        // Fallback: fetch from database using the port code
        if (principal.getId() != null) {
            String portCode = utilisateurRepository.findById(principal.getId())
                .map(Utilisateur::getPortCode)
                .orElse(null);
            if (portCode != null && !portCode.isBlank()) {
                return portCode;
            }
        }
        if (principal.getEmail() != null) {
            String portCode = utilisateurRepository.findByEmail(principal.getEmail())
                .map(Utilisateur::getPortCode)
                .orElse(null);
            if (portCode != null && !portCode.isBlank()) {
                return portCode;
            }
        }

        return null;
    }

    private boolean isAdmin(UserPrincipal principal) {
        return principal.getAuthorities().stream()
                .anyMatch(authority -> "ADMIN_DED".equals(authority.getAuthority()) || "SUPER_ADMIN".equals(authority.getAuthority()));
    }
}
