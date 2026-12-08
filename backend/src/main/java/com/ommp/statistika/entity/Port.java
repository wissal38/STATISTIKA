package com.ommp.statistika.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "ports")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Port {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code_port", nullable = false, unique = true)
    private String codePort;

    @Column(name = "nom_port", nullable = false)
    private String nomPort;

    @Column(name = "locode")
    private String locode;

    @OneToMany(mappedBy = "port", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Utilisateur> utilisateurs = new ArrayList<>();

    @OneToMany(mappedBy = "port", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Escale> escales = new ArrayList<>();

    @OneToMany(mappedBy = "port", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Kpi> kpis = new ArrayList<>();

    @OneToMany(mappedBy = "port", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Rapport> rapports = new ArrayList<>();
}
