package asmacs.asmacs.m07.entity;

import asmacs.asmacs.core.entity.Eleve;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * M07 — Progression d'un {@link Eleve} sur une {@link Lecon} (leçon terminée ou non).
 * Sert à calculer le pourcentage d'avancement par cours.
 */
@Entity
@Table(
        name = "m07_progression",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_progression_eleve_lecon",
                columnNames = {"eleve_id", "lecon_id"})
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Progression {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private boolean terminee;

    @Column(name = "date_maj")
    private LocalDateTime dateMaj;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "eleve_id", nullable = false)
    private Eleve eleve;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "lecon_id", nullable = false)
    private Lecon lecon;

    @PrePersist
    @PreUpdate
    void touch() {
        dateMaj = LocalDateTime.now();
    }
}
