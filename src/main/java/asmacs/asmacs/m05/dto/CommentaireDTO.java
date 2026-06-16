package asmacs.asmacs.m05.dto;

import lombok.Builder;
import lombok.Data;

/** Commentaire affiché sous une annonce. */
@Data
@Builder
public class CommentaireDTO {
    private String auteurNom;
    private String initiales;
    private String couleur;
    private String contenu;
    private String date;
}
