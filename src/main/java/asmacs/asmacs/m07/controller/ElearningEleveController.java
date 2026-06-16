package asmacs.asmacs.m07.controller;

import asmacs.asmacs.core.entity.ClasseScolaire;
import asmacs.asmacs.core.entity.Eleve;
import asmacs.asmacs.core.repository.ClasseScolaireRepository;
import asmacs.asmacs.core.repository.EleveRepository;
import asmacs.asmacs.m07.dto.CoursDetailDTO;
import asmacs.asmacs.m07.service.ElearningService;
import asmacs.asmacs.maquette.MaquetteShell;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/** M07 — E-learning (espace élève : mes cours, leçons, progression). */
@Controller
@RequestMapping("/m07/eleve")
@RequiredArgsConstructor
public class ElearningEleveController {

    private final ElearningService service;
    private final MaquetteShell shell;
    private final EleveRepository eleveRepo;
    private final ClasseScolaireRepository classeRepo;

    @GetMapping("/cours")
    public String mesCours(Model model) {
        shell.apply(model, "student", "student/elearning");
        model.addAttribute("cours", service.mesCours(defaultEleve()));
        return "m07/eleve/cours";
    }

    @GetMapping("/cours/{id}")
    public String detail(@PathVariable Long id, Model model) {
        CoursDetailDTO detail = service.detail(id, defaultEleve());
        if (detail == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cours introuvable");
        shell.apply(model, "student", "student/elearning");
        model.addAttribute("cours", detail);
        return "m07/eleve/detail";
    }

    @PostMapping("/lecon/{leconId}")
    public String basculer(@PathVariable Long leconId) {
        Long coursId = service.basculerLecon(defaultEleve(), leconId);
        return "redirect:/m07/eleve/cours/" + (coursId != null ? coursId : "");
    }

    /** Élève par défaut (3ᵉ A) sans accéder aux relations lazy hors transaction. */
    private Long defaultEleve() {
        Long classe3a = classeRepo.findAll().stream()
                .filter(c -> "3A".equals(c.getCode()))
                .map(ClasseScolaire::getId).findFirst().orElse(null);
        if (classe3a != null) {
            List<Eleve> eleves = eleveRepo.findByClasseScolaireId(classe3a);
            if (!eleves.isEmpty()) return eleves.get(0).getId();
        }
        List<Eleve> all = eleveRepo.findAll();
        return all.isEmpty() ? null : all.get(0).getId();
    }
}
