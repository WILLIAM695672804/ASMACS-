package asmacs.asmacs.m05.dto;

import lombok.Builder;
import lombok.Data;

/** Une bulle de message dans la conversation active. */
@Data
@Builder
public class MessageDTO {
    private String contenu;
    private boolean sortant;  // true = envoyé par l'utilisateur courant (bulle verte à droite)
    private String heure;
}
