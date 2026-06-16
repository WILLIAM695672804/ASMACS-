package asmacs.asmacs.m07.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * M07 — Une leçon d'un {@link Cours} : vidéo, document ou quiz, avec un ordre
 * dans la séquence pédagogique.
 */
@Entity
@Table(name = "m07_lecon")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Lecon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 160)
    private String titre;

    @Column(name = "ordre", nullable = false)
    private Integer ordre;

    /** VIDEO · DOCUMENT · QUIZ */
    @Column(length = 20)
    private String type;

    @Column(name = "duree_min")
    private Integer dureeMin;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cours_id", nullable = false)
    private Cours cours;
}
