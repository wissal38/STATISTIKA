package com.ommp.statistika.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
public class ManifesteResponse {
    private Long manId;
    private String manNum;
    private String nPort;
    private String codeTypeMan;
    private String codeConsignataire;
    private Integer nbrLignes;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private LocalDate dateManifeste;
    private String refEscale;
    private Integer anneeEscale;
    private String escaleNumPasseport;
    private String consignataireNom;
}
