package asmacs.asmacs.m05.entity;

import asmacs.asmacs.core.entity.Utilisateur;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * M05 — Une publication / annonce du fil de communication de l'établissement
 * (Publication du diagramme de classe M5). Rédigée par un {@link Utilisateur}
 * (proviseur, direction…) et commentable par la communauté.
 */
@Entity
@Table(name = "m05_publication")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Publication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 160)
    private String titre;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String contenu;

    @Column(name = "date_publication", nullable = false)
    private LocalDateTime datePublication;

    /** Annonce épinglée en tête de fil. */
    @Column(nullable = false)
    private boolean epingle;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "auteur_id", nullable = false)
    private Utilisateur auteur;

    @PrePersist
    void prePersist() {
        if (datePublication == null) datePublication = LocalDateTime.now();
    }
}
