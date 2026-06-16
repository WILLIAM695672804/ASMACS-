package asmacs.asmacs.m07.dto;

import lombok.Builder;
import lombok.Data;

/** Carte d'un cours dans la grille e-learning. */
@Data
@Builder
public class CoursVueDTO {
    private Long id;
    private String titre;        // ex. "Mathématiques · 3ᵉ"
    private String sousLigne;    // ex. "24 leçons · Mme Nkolo"  ou  "24 leçons"
    private int nbLecons;
    private int progress;        // 0..100
    private String couleurBg;
    private String couleurFg;
}
