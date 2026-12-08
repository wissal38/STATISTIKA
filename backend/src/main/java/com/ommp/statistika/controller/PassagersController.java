package com.ommp.statistika.controller;

import com.ommp.statistika.dto.PassagerVehiculeRequest;
import com.ommp.statistika.dto.ApiResponse;
import com.ommp.statistika.security.UserPrincipal;
import com.ommp.statistika.service.PassagerService;
import com.ommp.statistika.service.StatistiqueService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/passagers")
public class PassagersController {

    private final StatistiqueService statistiqueService;
    private final PassagerService passagerService;

    public PassagersController(StatistiqueService statistiqueService, PassagerService passagerService) {
        this.statistiqueService = statistiqueService;
        this.passagerService = passagerService;
    }

    @GetMapping("/trafic")
    public ResponseEntity<Map<String, Object>> trafic(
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
        return ResponseEntity.ok(statistiqueService.getPassagersTraffic(effectivePortCode, annee, moisDebut, moisFin));
    }

    @PostMapping("/saisie")
    public ResponseEntity<ApiResponse> saisir(@Valid @RequestBody PassagerVehiculeRequest request) {
        passagerService.save(request);
        return ResponseEntity.ok(new ApiResponse("Saisie enregistrée"));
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
