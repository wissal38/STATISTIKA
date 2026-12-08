package com.ommp.statistika.dto;

public record CompteInfo(
    Long id,
    String email,
    String nom,
    String prenom,
    String portNom,
    String role
) {}
