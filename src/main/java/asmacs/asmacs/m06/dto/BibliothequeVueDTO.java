package asmacs.asmacs.m06.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/** Vue complète de la bibliothèque : barre de filtres + grille de ressources. */
@Data
@Builder
public class BibliothequeVueDTO {
    private List<DocumentVueDTO> documents;
    private List<CategorieDTO> categories;
    private String motCle;
    private Long categorieActive;
    private int total;
    private long nbOcr;       // nombre de résultats trouvés via OCR (texte plein)
}
