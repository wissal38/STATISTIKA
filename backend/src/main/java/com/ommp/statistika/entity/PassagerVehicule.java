package com.ommp.statistika.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "passager_vehicule")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PassagerVehicule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "date_saisie")
    private LocalDate dateSaisie;

    @Column(name = "nbr_pass_embarques")
    private Integer nbrPassEmbarques;

    @Column(name = "nbr_pass_debarques")
    private Integer nbrPassDebarques;

    @Column(name = "nbr_vehicules_montants")
    private Integer nbrVehiculesMontants;

    @Column(name = "nbr_vehicules_descendants")
    private Integer nbrVehiculesDescendants;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "saisi_par_id")
    private Utilisateur saisiPar;

    @Column(nullable = false)
    private Boolean valide = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "escale_num_passeport", referencedColumnName = "NUM_PASSEPORT")
    private Escale escale;
}
