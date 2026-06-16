package asmacs.asmacs.m05.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/** Vue complète de la messagerie : liste des conversations + conversation active. */
@Data
@Builder
public class MessagerieVueDTO {
    private List<ConversationDTO> conversations;
    private boolean aucuneConversation;

    // Conversation active
    private Long interlocuteurId;
    private String interlocuteurNom;
    private String interlocuteurSousTitre;
    private String interlocuteurInitiales;
    private String interlocuteurCouleur;
    private List<MessageDTO> messages;
}
