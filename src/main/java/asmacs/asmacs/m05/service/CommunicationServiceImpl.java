package asmacs.asmacs.m05.service;

import asmacs.asmacs.core.entity.Utilisateur;
import asmacs.asmacs.core.repository.UtilisateurRepository;
import asmacs.asmacs.m05.dto.*;
import asmacs.asmacs.m05.entity.Commentaire;
import asmacs.asmacs.m05.entity.MessagePrivee;
import asmacs.asmacs.m05.entity.Publication;
import asmacs.asmacs.m05.repository.CommentaireRepository;
import asmacs.asmacs.m05.repository.MessagePriveeRepository;
import asmacs.asmacs.m05.repository.PublicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@RequiredArgsConstructor
public class CommunicationServiceImpl implements CommunicationService {

    private final MessagePriveeRepository messageRepo;
    private final PublicationRepository publicationRepo;
    private final CommentaireRepository commentaireRepo;
    private final UtilisateurRepository utilisateurRepo;

    private static final DateTimeFormatter HEURE = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter JOUR = DateTimeFormatter.ofPattern("dd/MM");
    private static final DateTimeFormatter DATE_LONGUE = DateTimeFormatter.ofPattern("dd/MM 'à' HH:mm");

    // Teintes d'avatar (dégradés) attribuées de façon stable par utilisateur
    private static final String[] COULEURS = {
            "linear-gradient(135deg,#0F7B4F,#0B5C3B)",
            "linear-gradient(135deg,#E0A911,#C8102E)",
            "linear-gradient(135deg,#0F7B4F,#E0A911)",
            "linear-gradient(135deg,#2A6FB0,#16406B)",
            "linear-gradient(135deg,#8E44AD,#5B2C6F)",
    };

    // ───────────────────────────────────────────────────────── Messagerie
    @Override
    @Transactional
    public MessagerieVueDTO messagerie(Long utilisateurId, Long interlocuteurId) {
        List<MessagePrivee> impliquant = messageRepo.impliquant(utilisateurId);

        // Regroupement par interlocuteur (le 1er vu = le plus récent car tri desc)
        Map<Long, List<MessagePrivee>> parInterlocuteur = new LinkedHashMap<>();
        for (MessagePrivee m : impliquant) {
            Utilisateur autre = m.getExpediteur().getId().equals(utilisateurId)
                    ? m.getDestinataire() : m.getExpediteur();
            parInterlocuteur.computeIfAbsent(autre.getId(), k -> new ArrayList<>()).add(m);
        }

        // Conversation active : celle demandée, sinon la plus récente
        Long actif = interlocuteurId != null && parInterlocuteur.containsKey(interlocuteurId)
                ? interlocuteurId
                : parInterlocuteur.keySet().stream().findFirst().orElse(interlocuteurId);

        List<ConversationDTO> convs = new ArrayList<>();
        for (Map.Entry<Long, List<MessagePrivee>> e : parInterlocuteur.entrySet()) {
            List<MessagePrivee> msgs = e.getValue();           // desc
            MessagePrivee dernier = msgs.get(0);
            Utilisateur autre = dernier.getExpediteur().getId().equals(utilisateurId)
                    ? dernier.getDestinataire() : dernier.getExpediteur();
            long nonLus = msgs.stream()
                    .filter(m -> m.getDestinataire().getId().equals(utilisateurId) && !m.isLu())
                    .count();
            convs.add(ConversationDTO.builder()
                    .interlocuteurId(e.getKey())
                    .nom(nomComplet(autre))
                    .initiales(initiales(autre))
                    .couleur(couleur(autre.getId()))
                    .apercu(tronquer(dernier.getContenu(), 38))
                    .heure(heureRelative(dernier.getDateEnvoi()))
                    .nonLus((int) nonLus)
                    .actif(e.getKey().equals(actif))
                    .build());
        }

        MessagerieVueDTO.MessagerieVueDTOBuilder vue = MessagerieVueDTO.builder()
                .conversations(convs)
                .aucuneConversation(convs.isEmpty());

        if (actif == null) {
            return vue.messages(List.of()).build();
        }

        // Messages de la conversation active + marquage « lu »
        List<MessagePrivee> fil = messageRepo.conversation(utilisateurId, actif);
        List<MessageDTO> bulles = new ArrayList<>();
        for (MessagePrivee m : fil) {
            boolean sortant = m.getExpediteur().getId().equals(utilisateurId);
            if (!sortant && !m.isLu()) m.setLu(true);   // dirty checking → persisté
            bulles.add(MessageDTO.builder()
                    .contenu(m.getContenu())
                    .sortant(sortant)
                    .heure(m.getDateEnvoi().format(HEURE))
                    .build());
        }

        Utilisateur autre = utilisateurRepo.findById(actif).orElse(null);
        if (autre != null) {
            vue.interlocuteurId(actif)
               .interlocuteurNom(nomComplet(autre))
               .interlocuteurSousTitre(sousTitre(autre))
               .interlocuteurInitiales(initiales(autre))
               .interlocuteurCouleur(couleur(autre.getId()));
        }
        return vue.messages(bulles).build();
    }

    @Override
    @Transactional
    public void envoyer(Long expediteurId, Long destinataireId, String contenu) {
        if (contenu == null || contenu.isBlank() || destinataireId == null) return;
        Utilisateur exp = utilisateurRepo.findById(expediteurId).orElse(null);
        Utilisateur dest = utilisateurRepo.findById(destinataireId).orElse(null);
        if (exp == null || dest == null) return;
        messageRepo.save(MessagePrivee.builder()
                .contenu(contenu.trim())
                .dateEnvoi(LocalDateTime.now())
                .lu(false)
                .expediteur(exp)
                .destinataire(dest)
                .build());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Utilisateur> contacts(Long utilisateurId) {
        return utilisateurRepo.findByActifTrue().stream()
                .filter(u -> !u.getId().equals(utilisateurId))
                .sorted(Comparator.comparing(this::nomComplet))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public long nonLus(Long utilisateurId) {
        return messageRepo.countByDestinataire_IdAndLuFalse(utilisateurId);
    }

    // ───────────────────────────────────────────────────────── Fil d'annonces
    @Override
    @Transactional(readOnly = true)
    public List<PublicationVueDTO> fil() {
        List<PublicationVueDTO> res = new ArrayList<>();
        for (Publication p : publicationRepo.findAllByOrderByEpingleDescDatePublicationDesc()) {
            List<Commentaire> coms = commentaireRepo.findByPublication_IdOrderByDateCommentaireAsc(p.getId());
            List<CommentaireDTO> comsDto = coms.stream().map(c -> CommentaireDTO.builder()
                    .auteurNom(nomComplet(c.getAuteur()))
                    .initiales(initiales(c.getAuteur()))
                    .couleur(couleur(c.getAuteur().getId()))
                    .contenu(c.getContenu())
                    .date(c.getDateCommentaire().format(DATE_LONGUE))
                    .build()).toList();
            res.add(PublicationVueDTO.builder()
                    .id(p.getId())
                    .titre(p.getTitre())
                    .contenu(p.getContenu())
                    .auteurNom(nomComplet(p.getAuteur()))
                    .initiales(initiales(p.getAuteur()))
                    .couleur(couleur(p.getAuteur().getId()))
                    .date(p.getDatePublication().format(DATE_LONGUE))
                    .epingle(p.isEpingle())
                    .nbCommentaires(comsDto.size())
                    .commentaires(comsDto)
                    .build());
        }
        return res;
    }

    @Override
    @Transactional
    public void publier(Long auteurId, String titre, String contenu, boolean epingle) {
        if (titre == null || titre.isBlank() || contenu == null || contenu.isBlank()) return;
        Utilisateur auteur = utilisateurRepo.findById(auteurId).orElse(null);
        if (auteur == null) return;
        publicationRepo.save(Publication.builder()
                .titre(titre.trim())
                .contenu(contenu.trim())
                .datePublication(LocalDateTime.now())
                .epingle(epingle)
                .auteur(auteur)
                .build());
    }

    @Override
    @Transactional
    public void commenter(Long publicationId, Long auteurId, String contenu) {
        if (contenu == null || contenu.isBlank()) return;
        Publication pub = publicationRepo.findById(publicationId).orElse(null);
        Utilisateur auteur = utilisateurRepo.findById(auteurId).orElse(null);
        if (pub == null || auteur == null) return;
        commentaireRepo.save(Commentaire.builder()
                .contenu(contenu.trim())
                .dateCommentaire(LocalDateTime.now())
                .publication(pub)
                .auteur(auteur)
                .build());
    }

    // ───────────────────────────────────────────────────────── Helpers
    private String nomComplet(Utilisateur u) {
        String n = (u.getPrenom() != null ? u.getPrenom() + " " : "") + (u.getNom() != null ? u.getNom() : "");
        return n.isBlank() ? u.getUsername() : n.trim();
    }

    private String sousTitre(Utilisateur u) {
        return switch (u.getRole()) {
            case ENSEIGNANT -> "Enseignant(e)";
            case PARENT -> "Parent d'élève";
            case ELEVE -> "Élève";
            case DIRECTEUR -> "Direction";
            case ADMIN -> "Administration";
            default -> u.getRole().name();
        };
    }

    private String initiales(Utilisateur u) {
        String p = u.getPrenom() != null && !u.getPrenom().isBlank() ? u.getPrenom().substring(0, 1) : "";
        String n = u.getNom() != null && !u.getNom().isBlank() ? u.getNom().substring(0, 1) : "";
        String init = (p + n).toUpperCase();
        return init.isBlank() ? u.getUsername().substring(0, Math.min(2, u.getUsername().length())).toUpperCase() : init;
    }

    private String couleur(Long id) {
        return COULEURS[(int) (Math.abs(id) % COULEURS.length)];
    }

    private String tronquer(String s, int max) {
        if (s == null) return "";
        s = s.replaceAll("\\s+", " ").trim();
        return s.length() <= max ? s : s.substring(0, max - 1) + "…";
    }

    private String heureRelative(LocalDateTime dt) {
        return dt.toLocalDate().isEqual(LocalDate.now()) ? dt.format(HEURE) : dt.format(JOUR);
    }
}
