package asmacs.asmacs.m06.dto;

import lombok.Builder;
import lombok.Data;

/** Filtre de catégorie (avec compteur de ressources). */
@Data
@Builder
public class CategorieDTO {
    private Long id;
    private String nom;
    private long nbDocuments;
    private boolean actif;
}
