package com.ommp.statistika.service.impl;

import com.ommp.statistika.dto.AuthResponse;
import com.ommp.statistika.dto.CompteInfo;
import com.ommp.statistika.dto.LoginRequest;
import com.ommp.statistika.dto.RefreshRequest;
import com.ommp.statistika.entity.RefreshToken;
import com.ommp.statistika.entity.Utilisateur;
import com.ommp.statistika.exception.AuthenticationFailedException;
import com.ommp.statistika.exception.BadRequestException;
import com.ommp.statistika.exception.BusinessRuleException;
import com.ommp.statistika.mapper.UserMapper;
import com.ommp.statistika.repository.RefreshTokenRepository;
import com.ommp.statistika.repository.UtilisateurRepository;
import com.ommp.statistika.security.JwtUtils;
import com.ommp.statistika.service.AuthService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class AuthServiceImpl implements AuthService {

    private final JwtUtils jwtUtils;
    private final RefreshTokenRepository refreshTokenRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthServiceImpl(JwtUtils jwtUtils,
                           RefreshTokenRepository refreshTokenRepository,
                           UtilisateurRepository utilisateurRepository,
                           PasswordEncoder passwordEncoder) {
        this.jwtUtils = jwtUtils;
        this.refreshTokenRepository = refreshTokenRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public List<CompteInfo> getComptes() {
        return utilisateurRepository.findAll().stream()
            .filter(u -> Boolean.TRUE.equals(u.getActif()))
            .map(u -> new CompteInfo(
                u.getId(),
                u.getEmail(),
                u.getNom(),
                u.getPrenom(),
                u.getPort() != null ? u.getPort().getNomPort() : "Tous les ports",
                u.getRole().name()
            ))
            .toList();
    }

    @Override
    public AuthResponse login(LoginRequest loginRequest) {
        // Récupérer l'utilisateur par compteId
        Utilisateur utilisateur = utilisateurRepository.findById(loginRequest.getCompteId())
            .orElseThrow(() -> new AuthenticationFailedException("Identifiants incorrects"));

        // Vérifier explicitement le mot de passe
        if (!passwordEncoder.matches(loginRequest.getMotDePasse(), utilisateur.getMotDePasse())) {
            throw new AuthenticationFailedException("Identifiants incorrects");
        }

        // Vérifier si le compte est actif
        if (!Boolean.TRUE.equals(utilisateur.getActif())) {
            throw new BusinessRuleException("Compte désactivé");
        }

        // Mettre à jour la dernière connexion
        utilisateur.setDerniereConnexion(LocalDateTime.now());
        utilisateurRepository.save(utilisateur);

        // Générer les tokens
        String accessToken = jwtUtils.generateToken(utilisateur);
        String refreshTokenValue = UUID.randomUUID().toString();
        RefreshToken refreshToken = RefreshToken.builder()
            .token(refreshTokenValue)
            .expiresAt(LocalDateTime.now().plusDays(7))
            .createdAt(LocalDateTime.now())
            .utilisateur(utilisateur)
            .build();
        refreshTokenRepository.save(refreshToken);

        return new AuthResponse(accessToken, refreshTokenValue, UserMapper.toDto(utilisateur), jwtUtils.getExpirationMillis() / 1000);
    }

    @Override
    public AuthResponse refreshToken(RefreshRequest refreshRequest) {
        RefreshToken token = refreshTokenRepository.findByToken(refreshRequest.getRefreshToken())
            .orElseThrow(() -> new BadRequestException("Jeton de rafraîchissement invalide"));

        if (token.getExpiresAt().isBefore(LocalDateTime.now())) {
            refreshTokenRepository.delete(token);
            throw new BadRequestException("Le jeton de rafraîchissement a expiré");
        }

        Utilisateur utilisateur = token.getUtilisateur();
        String accessToken = jwtUtils.generateToken(utilisateur);
        String newRefreshValue = UUID.randomUUID().toString();
        token.setToken(newRefreshValue);
        token.setExpiresAt(LocalDateTime.now().plusDays(7));
        token.setCreatedAt(LocalDateTime.now());
        refreshTokenRepository.save(token);

        return new AuthResponse(
            accessToken,
            newRefreshValue,
            UserMapper.toDto(utilisateur),
            jwtUtils.getExpirationMillis() / 1000
        );
    }

    @Override
    public void logout(RefreshRequest refreshRequest) {
        refreshTokenRepository.findByToken(refreshRequest.getRefreshToken())
            .ifPresent(refreshTokenRepository::delete);
    }
}
