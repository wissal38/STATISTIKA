package com.ommp.statistika.controller;

import com.ommp.statistika.security.UserPrincipal;
import com.ommp.statistika.service.StatistiqueService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/kpis")
public class KpisController {

    private final StatistiqueService statistiqueService;

    public KpisController(StatistiqueService statistiqueService) {
        this.statistiqueService = statistiqueService;
    }

    @GetMapping("/attente-rade")
    public ResponseEntity<Map<String, Object>> attenteRade(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) String portCode,
            @RequestParam(required = false) Integer annee,
            @RequestParam(required = false) Integer moisDebut,
            @RequestParam(required = false) Integer moisFin) {
        if (principal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        String effectivePortCode = resolvePortCode(principal, portCode);
        if (effectivePortCode == null && isAgentPort(principal) && portCode != null && !portCode.isBlank()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(statistiqueService.getAttenteRade(effectivePortCode, annee, moisDebut, moisFin));
    }

    @GetMapping("/escale-moyenne")
    public ResponseEntity<Map<String, Object>> escaleMoyenne(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) String portCode,
            @RequestParam(required = false) Integer annee,
            @RequestParam(required = false) Integer moisDebut,
            @RequestParam(required = false) Integer moisFin) {
        if (principal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        String effectivePortCode = resolvePortCode(principal, portCode);
        if (effectivePortCode == null && isAgentPort(principal) && portCode != null && !portCode.isBlank()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(statistiqueService.getEscaleMoyenne(effectivePortCode, annee, moisDebut, moisFin));
    }

    @GetMapping("/taux-occupation")
    public ResponseEntity<Map<String, Object>> tauxOccupation(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) String portCode,
            @RequestParam(required = false) Integer annee,
            @RequestParam(required = false) Integer moisDebut,
            @RequestParam(required = false) Integer moisFin) {
        if (principal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        String effectivePortCode = resolvePortCode(principal, portCode);
        if (effectivePortCode == null && isAgentPort(principal) && portCode != null && !portCode.isBlank()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(statistiqueService.getTauxOccupationQuais(effectivePortCode, annee, moisDebut, moisFin));
    }

    private boolean isAdmin(UserPrincipal principal) {
        return principal.getAuthorities().stream()
                .anyMatch(authority -> "ADMIN_DED".equals(authority.getAuthority()) || "SUPER_ADMIN".equals(authority.getAuthority()));
    }

    private boolean isAgentPort(UserPrincipal principal) {
        return principal.getAuthorities().stream()
                .anyMatch(authority -> "AGENT_PORT".equals(authority.getAuthority()));
    }

    private String resolvePortCode(UserPrincipal principal, String requestedPortCode) {
        if (isAdmin(principal)) {
            return (requestedPortCode == null || requestedPortCode.isBlank()) ? null : requestedPortCode;
        }
        if (isAgentPort(principal)) {
            return principal.getPortCode();
        }
        return null;
    }
}
