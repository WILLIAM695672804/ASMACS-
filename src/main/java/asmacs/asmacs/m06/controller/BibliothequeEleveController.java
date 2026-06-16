package asmacs.asmacs.m06.controller;

import asmacs.asmacs.m06.service.BibliothequeService;
import asmacs.asmacs.maquette.MaquetteShell;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** M06 — Bibliothèque numérique (consultation élève). */
@Controller
@RequestMapping("/m06/eleve")
@RequiredArgsConstructor
public class BibliothequeEleveController {

    private final BibliothequeService service;
    private final MaquetteShell shell;

    @GetMapping("/biblio")
    public String biblio(@RequestParam(required = false) String q,
                         @RequestParam(required = false) Long cat,
                         Model model) {
        shell.apply(model, "student", "student/library");
        model.addAttribute("vue", service.consulter(q, cat));
        model.addAttribute("base", "/m06/eleve/biblio");
        return "m06/eleve/biblio";
    }

    @PostMapping("/biblio/telecharger/{id}")
    public String telecharger(@PathVariable Long id, RedirectAttributes ra) {
        String titre = service.telecharger(id);
        if (titre != null) ra.addFlashAttribute("flash", "Téléchargement de « " + titre + " ».");
        return "redirect:/m06/eleve/biblio";
    }
}
