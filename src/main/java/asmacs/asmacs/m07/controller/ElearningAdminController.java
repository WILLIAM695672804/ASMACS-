package asmacs.asmacs.m07.controller;

import asmacs.asmacs.m07.service.ElearningService;
import asmacs.asmacs.maquette.MaquetteShell;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** M07 — E-learning (administration : catalogue + création de cours). */
@Controller
@RequestMapping("/m07/admin")
@RequiredArgsConstructor
public class ElearningAdminController {

    private final ElearningService service;
    private final MaquetteShell shell;

    @GetMapping("/cours")
    public String cours(Model model) {
        shell.apply(model, "admin", "admin/elearning");
        model.addAttribute("cours", service.catalogueAdmin());
        return "m07/admin/cours";
    }

    @PostMapping("/cours/creer")
    public String creer(@RequestParam String matiere, @RequestParam(required = false) String niveau,
                        @RequestParam(required = false) String enseignantNom,
                        @RequestParam(required = false) String description, RedirectAttributes ra) {
        service.creerCours(matiere, niveau, enseignantNom, description);
        ra.addFlashAttribute("flash", "Cours « " + matiere + " » créé.");
        return "redirect:/m07/admin/cours";
    }
}
