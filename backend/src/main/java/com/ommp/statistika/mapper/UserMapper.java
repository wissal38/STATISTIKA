package com.ommp.statistika.mapper;

import com.ommp.statistika.dto.UserDto;
import com.ommp.statistika.entity.Utilisateur;

public final class UserMapper {

    private UserMapper() {
    }

    public static UserDto toDto(Utilisateur utilisateur) {
        if (utilisateur == null) {
            return null;
        }
        return new UserDto(
            utilisateur.getId(),
            utilisateur.getNom(),
            utilisateur.getPrenom(),
            utilisateur.getEmail(),
            utilisateur.getRole(),
            utilisateur.getPortCode(),
            utilisateur.getPortNom(),
            utilisateur.getActif(),
            utilisateur.getDerniereConnexion()
        );
    }
}
