package com.ommp.statistika.dto;

import com.ommp.statistika.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
public class UserDto {
    private Long id;
    private String nom;
    private String prenom;
    private String email;
    private Role role;
    private String portCode;
    private String portNom;
    private Boolean actif;
    private LocalDateTime derniereConnexion;
}
