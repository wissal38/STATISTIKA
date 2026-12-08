package com.ommp.statistika.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "codes_nsh")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CodeNSH {

    @Id
    @Column(nullable = false, unique = true)
    private String code;

    private String libelle;
    private String codeFamille;

    @OneToMany(mappedBy = "codeNSH", cascade = CascadeType.ALL)
    private List<LigneManifeste> lignes = new ArrayList<>();
}
