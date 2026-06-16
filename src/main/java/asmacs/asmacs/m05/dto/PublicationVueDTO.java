package asmacs.asmacs.m05.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/** Une annonce du fil avec son auteur et ses commentaires. */
@Data
@Builder
public class PublicationVueDTO {
    private Long id;
    private String titre;
    private String contenu;
    private String auteurNom;
    private String initiales;
    private String couleur;
    private String date;
    private boolean epingle;
    private long nbCommentaires;
    private List<CommentaireDTO> commentaires;
}
