package asmacs.asmacs.m06.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

/**
 * M06 — Une ressource de la bibliothèque numérique (Document du diagramme M6).
 * Le champ {@code texteIndexe} simule le résultat de l'OCR : il rend la ressource
 * trouvable par recherche plein texte.
 */
@Entity
@Table(name = "m06_document")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Document {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String titre;

    @Column(name = "auteur_nom", length = 120)
    private String auteurNom;

    private Integer annee;

    /** Manuel · Annale · Roman · Document… */
    @Column(length = 40)
    private String type;

    private Integer pages;

    /** Nom du fichier (placeholder ; pas de stockage binaire dans cette maquette). */
    @Column(length = 160)
    private String fichier;

    /** Texte plein indexé (résultat OCR) — base de la recherche. */
    @Column(name = "texte_indexe", columnDefinition = "TEXT")
    private String texteIndexe;

    @Column(name = "nb_telechargements", nullable = false)
    private int nbTelechargements;

    @Column(name = "date_ajout")
    private LocalDate dateAjout;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categorie_id")
    private Categorie categorie;

    @PrePersist
    void prePersist() {
        if (dateAjout == null) dateAjout = LocalDate.now();
    }
}
