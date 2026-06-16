package asmacs.asmacs.m06.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * M06 — Catégorie de la bibliothèque numérique (Categorie du diagramme M6) :
 * regroupe des {@link Document}. La {@code couleur} sert au dégradé de couverture.
 */
@Entity
@Table(name = "m06_categorie")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Categorie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 80)
    private String nom;

    /** Dégradé CSS de la couverture (ex. "linear-gradient(135deg,#0F7B4F,#0B5C3B)"). */
    @Column(length = 90)
    private String couleur;
}
