package asmacs.asmacs.m05.dto;

import lombok.Builder;
import lombok.Data;

/** Une ligne de la liste des conversations (messagerie). */
@Data
@Builder
public class ConversationDTO {
    private Long interlocuteurId;
    private String nom;
    private String initiales;
    private String couleur;   // dégradé/teinte de l'avatar
    private String apercu;    // dernier message tronqué
    private String heure;
    private int nonLus;
    private boolean actif;
}
