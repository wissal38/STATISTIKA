package com.ommp.statistika.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "consignataires")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Consignataire {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String codeConsg;

    @Column(nullable = false)
    private String nomConsg;

    @OneToMany(mappedBy = "consignataire", cascade = CascadeType.ALL)
    private List<Manifeste> manifestes = new ArrayList<>();
}
