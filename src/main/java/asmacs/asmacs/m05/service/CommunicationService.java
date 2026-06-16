package asmacs.asmacs.m05.service;

import asmacs.asmacs.core.entity.Utilisateur;
import asmacs.asmacs.m05.dto.MessagerieVueDTO;
import asmacs.asmacs.m05.dto.PublicationVueDTO;

import java.util.List;

/** M05 — Communication : messagerie privée + fil d'annonces. */
public interface CommunicationService {

    /**
     * Construit la vue de messagerie pour {@code utilisateurId}. Si
     * {@code interlocuteurId} est nul, la conversation la plus récente est ouverte.
     * Ouvrir une conversation marque ses messages reçus comme lus.
     */
    MessagerieVueDTO messagerie(Long utilisateurId, Long interlocuteurId);

    /** Envoie un message privé. Sans effet si le contenu est vide. */
    void envoyer(Long expediteurId, Long destinataireId, String contenu);

    /** Contacts possibles pour démarrer une conversation (tous sauf soi-même). */
    List<Utilisateur> contacts(Long utilisateurId);

    /** Nombre de messages non lus reçus par l'utilisateur. */
    long nonLus(Long utilisateurId);

    /** Fil d'annonces (épinglées d'abord) avec commentaires. */
    List<PublicationVueDTO> fil();

    /** Publie une annonce. Sans effet si titre/contenu vides. */
    void publier(Long auteurId, String titre, String contenu, boolean epingle);

    /** Ajoute un commentaire à une annonce. */
    void commenter(Long publicationId, Long auteurId, String contenu);
}
