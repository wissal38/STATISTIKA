package com.ommp.statistika.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class ManifesteRequest {
    @NotBlank
    private String manNum;
    private String nPort;
    private String codeTypeMan;
    private String codeConsignataire;
    private String autCode;
    private Integer nbrLignes;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private LocalDate dateManifeste;
    private String refEscale;
    private Integer anneeEscale;
    private Boolean sourceTTN;
    private String codeMaj;
    private String codeBureau;
    private String codeEntreprise;
    private LocalDate dateFopMan;
    private String codeConcessionnaire;
    private Long escaleId;
    private Long consignataireId;
}
