package com.ommp.statistika.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "unites_charge")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UniteCharge {

    @Id
    @Column(name = "num_equi", nullable = false, unique = true)
    private String numEqui;

    private String tequipCode;
    private String codeZone;
    private String codeTailleEq;
    private Double tare;
    private String etat;
    private LocalDateTime dateEtat;
    private String refMan;
    private String chaineEtat;
    private String typMan;
    private String typeMar;
    private String pc;

    @OneToMany(mappedBy = "uniteCharge", cascade = CascadeType.ALL)
    private List<LigneManifesteUniteCharge> lignes = new ArrayList<>();
}
