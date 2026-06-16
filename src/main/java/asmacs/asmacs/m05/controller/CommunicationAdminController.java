package asmacs.asmacs.m05.controller;

import asmacs.asmacs.core.entity.Utilisateur;
import asmacs.asmacs.core.enums.Role;
import asmacs.asmacs.core.repository.UtilisateurRepository;
import asmacs.asmacs.m05.service.CommunicationService;
import asmacs.asmacs.maquette.MaquetteShell;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

/** M05 — Communication : messagerie interne + fil d'annonces (vue administration). */
@Controller
@RequestMapping("/m05/admin")
@RequiredArgsConstructor
public class CommunicationAdminController {

    private final CommunicationService service;
    private final UtilisateurRepository utilisateurRepo;
    private final MaquetteShell shell;

    @GetMapping("/comm")
    public String comm(@RequestParam(required = false) Long conv, Principal principal, Model model) {
        Long moi = courant(principal, Role.ADMIN).getId();
        shell.apply(model, "admin", "admin/comm");
        model.addAttribute("vue", service.messagerie(moi, conv));
        model.addAttribute("contacts", service.contacts(moi));
        model.addAttribute("fil", service.fil());
        model.addAttribute("base", "/m05/admin/comm");
        model.addAttribute("actionMessage", "/m05/admin/comm/message");
        return "m05/admin/comm";
    }

    @PostMapping("/comm/message")
    public String envoyer(@RequestParam Long destinataire, @RequestParam String contenu, Principal principal) {
        Long moi = courant(principal, Role.ADMIN).getId();
        service.envoyer(moi, destinataire, contenu);
        return "redirect:/m05/admin/comm?conv=" + destinataire;
    }

    @PostMapping("/comm/annonce")
    public String publier(@RequestParam String titre, @RequestParam String contenu,
                          @RequestParam(required = false) Boolean epingle, Principal principal) {
        Long moi = courant(principal, Role.ADMIN).getId();
        service.publier(moi, titre, contenu, Boolean.TRUE.equals(epingle));
        return "redirect:/m05/admin/comm";
    }

    @PostMapping("/comm/commentaire")
    public String commenter(@RequestParam Long publication, @RequestParam String contenu, Principal principal) {
        Long moi = courant(principal, Role.ADMIN).getId();
        service.commenter(publication, moi, contenu);
        return "redirect:/m05/admin/comm";
    }

    /** Utilisateur connecté, avec repli sur un compte de démonstration du rôle attendu. */
    private Utilisateur courant(Principal principal, Role repli) {
        if (principal != null) {
            Utilisateur u = utilisateurRepo.findByUsername(principal.getName()).orElse(null);
            if (u != null) return u;
        }
        return utilisateurRepo.findByRole(repli).stream().findFirst()
                .orElseGet(() -> utilisateurRepo.findAll().get(0));
    }
}
