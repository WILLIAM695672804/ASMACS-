package asmacs.asmacs.m06.dto;

import lombok.Builder;
import lombok.Data;

/** Carte d'une ressource dans la grille de la bibliothèque. */
@Data
@Builder
public class DocumentVueDTO {
    private Long id;
    private String titre;
    private String sousTitre;       // ex. "Manuel · 248 p. · F. Oyono"
    private String type;
    private String couleur;         // dégradé de couverture
    private int nbTelechargements;
    private String ocrSnippet;      // extrait surligné si trouvé via OCR (sinon null)
}
