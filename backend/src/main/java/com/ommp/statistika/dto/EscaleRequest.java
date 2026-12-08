package com.ommp.statistika.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
public class EscaleRequest {
    @NotBlank
    private String numPasseport;

    private LocalDate dateArriveeRade;
    private LocalDateTime dateHeureEntree;
    private LocalDateTime dateHeureSortie;
    private String codePoste;
    private String codePosteQuai;
    private String codePrCode;
    private Integer annee;
    private String portProvenance;
    private String portDestination;
    private String portLointain;
    private Boolean sortie;
    private Double mgNue;
    private Double mgNuS;
    private Double tgr;
    private LocalDateTime dateHeureFOP;

    @NotNull
    private Long portId;

    @NotNull
    private Long navireId;
}
