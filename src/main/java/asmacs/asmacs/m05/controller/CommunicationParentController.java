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

/** M05 — Messagerie & alertes du parent. */
@Controller
@RequestMapping("/m05/parent")
@RequiredArgsConstructor
public class CommunicationParentController {

    private final CommunicationService service;
    private final UtilisateurRepository utilisateurRepo;
    private final MaquetteShell shell;

    @GetMapping("/messages")
    public String messages(@RequestParam(required = false) Long conv, Principal principal, Model model) {
        Long moi = courant(principal).getId();
        shell.apply(model, "parent", "parent/messages");
        model.addAttribute("vue", service.messagerie(moi, conv));
        model.addAttribute("contacts", service.contacts(moi));
        model.addAttribute("base", "/m05/parent/messages");
        model.addAttribute("actionMessage", "/m05/parent/messages/message");
        return "m05/parent/messages";
    }

    @PostMapping("/messages/message")
    public String envoyer(@RequestParam Long destinataire, @RequestParam String contenu, Principal principal) {
        service.envoyer(courant(principal).getId(), destinataire, contenu);
        return "redirect:/m05/parent/messages?conv=" + destinataire;
    }

    private Utilisateur courant(Principal principal) {
        if (principal != null) {
            Utilisateur u = utilisateurRepo.findByUsername(principal.getName()).orElse(null);
            if (u != null) return u;
        }
        return utilisateurRepo.findByRole(Role.PARENT).stream().findFirst()
                .orElseGet(() -> utilisateurRepo.findAll().get(0));
    }
}
