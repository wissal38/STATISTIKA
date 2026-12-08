package com.ommp.statistika.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "rapports")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Rapport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titre;

    @Enumerated(EnumType.STRING)
    private TypeRapport typeRapport;

    private LocalDateTime dateGeneration;
    private String periode;

    @Enumerated(EnumType.STRING)
    private FormatRapport formatFichier;

    @Lob
    private byte[] contenu;

    @Enumerated(EnumType.STRING)
    private RapportStatus statut = RapportStatus.EN_COURS;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "port_id")
    private Port port;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "utilisateur_id")
    private Utilisateur utilisateur;
}
