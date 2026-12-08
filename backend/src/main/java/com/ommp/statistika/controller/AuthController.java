package com.ommp.statistika.controller;

import com.ommp.statistika.dto.ApiResponse;
import com.ommp.statistika.dto.AuthResponse;
import com.ommp.statistika.dto.CompteInfo;
import com.ommp.statistika.dto.LoginRequest;
import com.ommp.statistika.dto.RefreshRequest;
import com.ommp.statistika.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/comptes")
    public ResponseEntity<List<CompteInfo>> getComptes() {
        return ResponseEntity.ok(authService.getComptes());
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest loginRequest) {
        return ResponseEntity.ok(authService.login(loginRequest));
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(@Valid @RequestBody RefreshRequest refreshRequest) {
        return ResponseEntity.ok(authService.refreshToken(refreshRequest));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse> logout(@Valid @RequestBody RefreshRequest refreshRequest) {
        authService.logout(refreshRequest);
        return ResponseEntity.ok(new ApiResponse("Déconnexion réussie"));
    }
}
