package asmacs.asmacs.m06.controller;

import asmacs.asmacs.m06.service.BibliothequeService;
import asmacs.asmacs.maquette.MaquetteShell;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** M06 — Bibliothèque numérique (administration / gestion du catalogue). */
@Controller
@RequestMapping("/m06/admin")
@RequiredArgsConstructor
public class BibliothequeAdminController {

    private final BibliothequeService service;
    private final MaquetteShell shell;

    @GetMapping("/biblio")
    public String biblio(@RequestParam(required = false) String q,
                         @RequestParam(required = false) Long cat,
                         Model model) {
        shell.apply(model, "admin", "admin/library");
        model.addAttribute("vue", service.consulter(q, cat));
        model.addAttribute("base", "/m06/admin/biblio");
        return "m06/admin/biblio";
    }

    @PostMapping("/biblio/ajouter")
    public String ajouter(@RequestParam String titre, @RequestParam(required = false) String auteurNom,
                          @RequestParam(required = false) Integer annee, @RequestParam(required = false) String type,
                          @RequestParam(required = false) Integer pages, @RequestParam(required = false) Long categorie,
                          @RequestParam(required = false) String texteIndexe, RedirectAttributes ra) {
        service.ajouter(titre, auteurNom, annee, type, pages, categorie, texteIndexe);
        ra.addFlashAttribute("flash", "Ressource « " + titre + " » ajoutée au catalogue.");
        return "redirect:/m06/admin/biblio";
    }

    @PostMapping("/biblio/telecharger/{id}")
    public String telecharger(@PathVariable Long id, RedirectAttributes ra) {
        String titre = service.telecharger(id);
        if (titre != null) ra.addFlashAttribute("flash", "Téléchargement de « " + titre + " ».");
        return "redirect:/m06/admin/biblio";
    }
}
