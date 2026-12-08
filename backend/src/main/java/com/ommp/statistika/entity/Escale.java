package com.ommp.statistika.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "escales")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Escale {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "DD_ARR_RADE")
    private LocalDate ddArrRade;

    @Column(name = "DDHH_ENTREE")
    private LocalDateTime ddhhEntree;

    @Column(name = "LONG_ARRIVEE")
    private Double longArrivee;

    @Column(name = "LARG_ARRIVEE")
    private Double largArrivee;

    @Column(name = "DDHH_SYS_ENTREE")
    private LocalDateTime ddhhSysEntree;

    @Column(name = "NOM_CAPITAINE")
    private String nomCapitaine;

    @Column(name = "T_AIR_MAX")
    private Double tAirMax;

    @Column(name = "T_EAU_ARRIVEE")
    private Double tEauArrivee;

    @Column(name = "DDHH_SORTIE")
    private LocalDateTime ddhhSortie;

    @Column(name = "DDHH_SYS_SORTIE")
    private LocalDateTime ddhhSysSortie;

    @Column(name = "LARG__SORTIE")
    private Double largSortie;

    @Column(name = "LONG_SORTIE")
    private Double longSortie;

    @Column(name = "T_EAU_SORTIE")
    private Double tEauSortie;

    @Column(name = "NUM_PASSE")
    private Long numPasse;

    @Column(name = "NUM_PASSEPORT")
    private String numPasseport;

    @Column(name = "N_DEC_ENT")
    private Long nDecEnt;

    @Column(name = "SORTIE")
    private Boolean sortie;

    @Column(name = "N_DEC_SOR")
    private Long nDecSor;

    @Column(name = "MGNUE")
    private Double mgnue;

    @Column(name = "MGNUS")
    private Double mgnus;

    @Column(name = "DDHH_ETD")
    private LocalDateTime ddhhEtd;

    @Column(name = "PR_CODE")
    private String prCode;

    @Column(name = "PR_AN")
    private String prAn;

    @Column(name = "TYPESC_CODE")
    private String typescCode;

    @Column(name = "POSTE_CODE")
    private String posteCode;

    @Column(name = "POSTE_QUAI_CODE")
    private String posteQuaiCode;

    @Column(name = "PORT_NUM")
    private String portNum;

    @Column(name = "PORT_NUM_PROVENANCE")
    private String portNumProvenance;

    @Column(name = "PORT_NUM_PORT_LOINTAIN")
    private String portNumPortLointain;

    @Column(name = "DDHH_FOP")
    private LocalDateTime ddhhFop;

    @Column(name = "CABS")
    private Long cabs;

    @Column(name = "CABE")
    private Long cabe;

    @Column(name = "TGR")
    private Double tgr;

    @Column(name = "CPORT")
    private String cport;

    @Column(name = "DDHH_TGR")
    private LocalDateTime ddhhTgr;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "navire_id")
    private Navire navire;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "port_id")
    private Port port;
}
