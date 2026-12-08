package com.ommp.statistika.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "lignes_manifestes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LigneManifeste {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long lcId;

    private String codeZone;
    private String lmanId;
    private String codeFamNsh;
    private String embCode;
    private String typeOpCode;
    private Integer numRub;
    private Integer nbrColis;
    private String marNumColis;
    private String desMarc;
    private Double nouveauPoids;
    private Double poidsBrut;
    private LocalDate dateFacture;
    private Boolean mdMar;
    private String ind;
    private Integer nouvNbrColis;
    private String codeMaj;
    private String categMarchandise;
    private String nomDestinataire;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "manifeste_id")
    private Manifeste manifeste;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "code_nsh")
    private CodeNSH codeNSH;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "type_marchandise_code")
    private TypeMarchandise typeMarchandise;

    @OneToMany(mappedBy = "ligneManifeste", cascade = CascadeType.ALL)
    private List<LigneManifesteUniteCharge> unitesCharge = new ArrayList<>();
}
