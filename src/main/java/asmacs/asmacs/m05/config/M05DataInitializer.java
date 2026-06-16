package asmacs.asmacs.m05.config;

import asmacs.asmacs.core.entity.Utilisateur;
import asmacs.asmacs.core.enums.Role;
import asmacs.asmacs.core.repository.UtilisateurRepository;
import asmacs.asmacs.m05.entity.Commentaire;
import asmacs.asmacs.m05.entity.MessagePrivee;
import asmacs.asmacs.m05.entity.Publication;
import asmacs.asmacs.m05.repository.CommentaireRepository;
import asmacs.asmacs.m05.repository.MessagePriveeRepository;
import asmacs.asmacs.m05.repository.PublicationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Données de démonstration M05 (Communication) : quelques annonces du proviseur
 * avec commentaires, et des conversations privées entre l'administration,
 * un enseignant et un parent. Idempotent.
 */
@Component
@Order(4)
@RequiredArgsConstructor
@Slf4j
public class M05DataInitializer implements CommandLineRunner {

    private final UtilisateurRepository utilisateurRepo;
    private final PublicationRepository publicationRepo;
    private final CommentaireRepository commentaireRepo;
    private final MessagePriveeRepository messageRepo;

    @Override
    @Transactional
    public void run(String... args) {
        if (publicationRepo.count() > 0 || messageRepo.count() > 0) {
            return; // déjà initialisé
        }

        Utilisateur admin = parUsername("admin");
        Utilisateur directeur = premierDuRole(Role.DIRECTEUR, admin);
        Utilisateur prof = parUsername("enseignant1");
        Utilisateur parent = parUsername("parent1");

        if (admin == null || prof == null || parent == null) {
            log.warn("  ⚠ M05 : utilisateurs de démonstration absents, seed ignoré");
            return;
        }

        LocalDateTime maintenant = LocalDateTime.now();

        // ── Annonces (fil) ─────────────────────────────────────────
        Publication rentree = publicationRepo.save(Publication.builder()
                .titre("Rentrée scolaire 2024-2025")
                .contenu("La reprise des cours est fixée au lundi 2 septembre à 7h30. "
                        + "Le port de la tenue officielle est obligatoire dès le premier jour.")
                .datePublication(maintenant.minusDays(6))
                .epingle(true)
                .auteur(directeur != null ? directeur : admin)
                .build());

        Publication reunion = publicationRepo.save(Publication.builder()
                .titre("Réunion des parents d'élèves")
                .contenu("Une rencontre parents-professeurs se tiendra le samedi 14 septembre "
                        + "de 9h à 12h dans la salle polyvalente. Votre présence est vivement souhaitée.")
                .datePublication(maintenant.minusDays(2))
                .epingle(false)
                .auteur(admin)
                .build());

        publicationRepo.save(Publication.builder()
                .titre("Résultats de la séquence 1")
                .contenu("Les bulletins de la première séquence sont disponibles dans l'espace de chaque élève. "
                        + "Les parents peuvent les consulter via leur portail.")
                .datePublication(maintenant.minusHours(5))
                .epingle(false)
                .auteur(admin)
                .build());

        commentaireRepo.save(Commentaire.builder()
                .publication(rentree).auteur(prof)
                .contenu("Bien noté, merci. Les emplois du temps des classes de 3ᵉ sont prêts.")
                .dateCommentaire(maintenant.minusDays(5)).build());
        commentaireRepo.save(Commentaire.builder()
                .publication(reunion).auteur(parent)
                .contenu("Je serai présent. Y aura-t-il un point sur la cantine ?")
                .dateCommentaire(maintenant.minusDays(1)).build());

        // ── Messagerie privée ──────────────────────────────────────
        // Parent ↔ Enseignant
        msg(parent, prof, "Bonjour Madame, comment se comporte Arnold en mathématiques ?",
                maintenant.minusDays(1).minusHours(3), true);
        msg(prof, parent, "Très bon élève, 15/20 à la dernière composition. Sérieux et participatif.",
                maintenant.minusDays(1).minusHours(2), true);
        msg(parent, prof, "Merci beaucoup pour ce retour, c'est rassurant.",
                maintenant.minusHours(20), false);

        // Administration ↔ Enseignant
        msg(admin, prof, "Conseil de classe de la 3ᵉ A demain à 17h en salle des profs.",
                maintenant.minusHours(6), false);

        // Parent ↔ Administration
        msg(parent, admin, "Bonjour, je souhaite un rendez-vous concernant la scolarité de mon fils.",
                maintenant.minusHours(2), false);

        log.info("  ✔ M05 : {} annonces, {} commentaires, {} messages",
                publicationRepo.count(), commentaireRepo.count(), messageRepo.count());
    }

    private void msg(Utilisateur de, Utilisateur vers, String contenu, LocalDateTime quand, boolean lu) {
        messageRepo.save(MessagePrivee.builder()
                .expediteur(de).destinataire(vers).contenu(contenu)
                .dateEnvoi(quand).lu(lu).build());
    }

    private Utilisateur parUsername(String u) {
        return utilisateurRepo.findByUsername(u).orElse(null);
    }

    private Utilisateur premierDuRole(Role role, Utilisateur repli) {
        return utilisateurRepo.findByRole(role).stream().findFirst().orElse(repli);
    }
}
