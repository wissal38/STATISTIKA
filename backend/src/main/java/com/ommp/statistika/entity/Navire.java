package com.ommp.statistika.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "navires")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Navire {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nomNavire;

    @Column(nullable = false, unique = true)
    private String imoNumber;

    @Column(nullable = false)
    private String pavillon;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeNavire typeNavire;

    private Double longueur;
    private Double largeur;
    private Double tirantEau;

    @OneToMany(mappedBy = "navire", cascade = CascadeType.ALL)
    private List<Escale> escales = new ArrayList<>();
}
