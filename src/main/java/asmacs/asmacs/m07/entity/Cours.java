package asmacs.asmacs.m07.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * M07 — Un cours en ligne (e-learning) : une matière pour un niveau, animée par un
 * enseignant, composée de {@link Lecon}. Les couleurs servent à la vignette.
 */
@Entity
@Table(name = "m07_cours")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Cours {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String matiere;

    @Column(length = 60)
    private String niveau;

    @Column(name = "enseignant_nom", length = 120)
    private String enseignantNom;

    @Column(columnDefinition = "TEXT")
    private String description;

    /** Fond de la vignette (ex. "#E7F1EB"). */
    @Column(name = "couleur_bg", length = 16)
    private String couleurBg;

    /** Icône/teinte de la vignette (ex. "#0F7B4F"). */
    @Column(name = "couleur_fg", length = 16)
    private String couleurFg;
}
