package com.ommp.statistika.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "lignes_manifestes_unites_charge")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LigneManifesteUniteCharge {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long lcId;

    @Column(name = "num_equi")
    private String numEqui;

    private String indCode;
    private String numPlomb;
    private String etatUc;
    private Long manId;
    private String fcllcl;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ligne_manifeste_id")
    private LigneManifeste ligneManifeste;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "unite_charge_num_equi")
    private UniteCharge uniteCharge;
}
