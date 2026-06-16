package asmacs.asmacs.m05.entity;

import asmacs.asmacs.core.entity.Utilisateur;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * M05 — Message privé échangé entre deux {@link Utilisateur} (MessagePrivee du
 * diagramme M5). Sert de socle à la messagerie 1-à-1 des trois portails
 * (administration, enseignant, parent).
 */
@Entity
@Table(name = "m05_message_privee")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MessagePrivee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String contenu;

    @Column(name = "date_envoi", nullable = false)
    private LocalDateTime dateEnvoi;

    /** Le destinataire a-t-il ouvert la conversation ? */
    @Column(nullable = false)
    private boolean lu;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "expediteur_id", nullable = false)
    private Utilisateur expediteur;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "destinataire_id", nullable = false)
    private Utilisateur destinataire;

    @PrePersist
    void prePersist() {
        if (dateEnvoi == null) dateEnvoi = LocalDateTime.now();
    }
}
