package asmacs.asmacs.m05.entity;

import asmacs.asmacs.core.entity.Utilisateur;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * M05 — Commentaire rattaché à une {@link Publication} (relation « appartient »
 * du diagramme M5), rédigé par un {@link Utilisateur}.
 */
@Entity
@Table(name = "m05_commentaire")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Commentaire {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String contenu;

    @Column(name = "date_commentaire", nullable = false)
    private LocalDateTime dateCommentaire;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "publication_id", nullable = false)
    private Publication publication;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "auteur_id", nullable = false)
    private Utilisateur auteur;

    @PrePersist
    void prePersist() {
        if (dateCommentaire == null) dateCommentaire = LocalDateTime.now();
    }
}
