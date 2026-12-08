package com.ommp.statistika.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "types_marchandise")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TypeMarchandise {

    @Id
    @Column(nullable = false, unique = true)
    private String code;

    private String libelle;

    @OneToMany(mappedBy = "typeMarchandise", cascade = CascadeType.ALL)
    private List<LigneManifeste> lignes = new ArrayList<>();
}
