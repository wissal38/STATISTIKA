package com.ommp.statistika.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "manifestes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Manifeste {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long manId;

    @Column(nullable = false, unique = true)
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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "escale_num_passeport", referencedColumnName = "NUM_PASSEPORT")
    private Escale escale;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "consignataire_id")
    private Consignataire consignataire;

    @OneToMany(mappedBy = "manifeste", cascade = CascadeType.ALL)
    private List<LigneManifeste> lignes = new ArrayList<>();
}
