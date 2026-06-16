package asmacs.asmacs.m07.service;

import asmacs.asmacs.core.entity.Eleve;
import asmacs.asmacs.core.repository.EleveRepository;
import asmacs.asmacs.m07.dto.CoursDetailDTO;
import asmacs.asmacs.m07.dto.CoursVueDTO;
import asmacs.asmacs.m07.dto.LeconDTO;
import asmacs.asmacs.m07.entity.Cours;
import asmacs.asmacs.m07.entity.Lecon;
import asmacs.asmacs.m07.entity.Progression;
import asmacs.asmacs.m07.repository.CoursRepository;
import asmacs.asmacs.m07.repository.LeconRepository;
import asmacs.asmacs.m07.repository.ProgressionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ElearningServiceImpl implements ElearningService {

    private final CoursRepository coursRepo;
    private final LeconRepository leconRepo;
    private final ProgressionRepository progressionRepo;
    private final EleveRepository eleveRepo;

    // Couleurs de vignette (bg, fg) reprises de la maquette
    private static final String[][] PALETTE = {
            {"#E7F1EB", "#0F7B4F"}, {"#FBF1D5", "#B5870A"}, {"#FAE5E9", "#C8102E"},
            {"#E6F0F4", "#2A7AA0"}, {"#EDEAF7", "#5B4BC4"},
    };

    @Override
    @Transactional(readOnly = true)
    public List<CoursVueDTO> catalogueAdmin() {
        List<CoursVueDTO> res = new ArrayList<>();
        for (Cours c : coursRepo.findAllByOrderByMatiereAsc()) {
            int nbLecons = (int) leconRepo.countByCours_Id(c.getId());
            long apprenants = progressionRepo.nbApprenants(c.getId());
            long terminees = progressionRepo.countByLecon_Cours_IdAndTermineeTrue(c.getId());
            int progress = (apprenants == 0 || nbLecons == 0) ? 0
                    : (int) Math.round(100.0 * terminees / (apprenants * nbLecons));
            res.add(carte(c, nbLecons,
                    nbLecons + " leçons · " + (c.getEnseignantNom() != null ? c.getEnseignantNom() : "—"),
                    progress));
        }
        return res;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CoursVueDTO> mesCours(Long eleveId) {
        List<CoursVueDTO> res = new ArrayList<>();
        for (Cours c : coursRepo.findAllByOrderByMatiereAsc()) {
            int nbLecons = (int) leconRepo.countByCours_Id(c.getId());
            long terminees = eleveId == null ? 0
                    : progressionRepo.countByEleve_IdAndLecon_Cours_IdAndTermineeTrue(eleveId, c.getId());
            int progress = nbLecons == 0 ? 0 : (int) Math.round(100.0 * terminees / nbLecons);
            res.add(carte(c, nbLecons, nbLecons + " leçons", progress));
        }
        return res;
    }

    @Override
    @Transactional(readOnly = true)
    public CoursDetailDTO detail(Long coursId, Long eleveId) {
        Cours c = coursRepo.findById(coursId).orElse(null);
        if (c == null) return null;

        List<Lecon> lecons = leconRepo.findByCours_IdOrderByOrdreAsc(coursId);
        Set<Long> terminees = eleveId == null ? Set.of()
                : progressionRepo.findByEleve_IdAndLecon_Cours_Id(eleveId, coursId).stream()
                    .filter(Progression::isTerminee)
                    .map(p -> p.getLecon().getId())
                    .collect(Collectors.toSet());

        List<LeconDTO> dto = lecons.stream().map(l -> LeconDTO.builder()
                .id(l.getId()).ordre(l.getOrdre()).titre(l.getTitre())
                .type(l.getType()).dureeMin(l.getDureeMin())
                .terminee(terminees.contains(l.getId()))
                .build()).toList();

        int nb = lecons.size();
        int progress = nb == 0 ? 0 : (int) Math.round(100.0 * terminees.size() / nb);

        return CoursDetailDTO.builder()
                .id(c.getId()).matiere(c.getMatiere()).niveau(c.getNiveau())
                .enseignantNom(c.getEnseignantNom()).description(c.getDescription())
                .couleurBg(c.getCouleurBg()).couleurFg(c.getCouleurFg())
                .progress(progress).nbTerminees(terminees.size()).nbLecons(nb)
                .lecons(dto)
                .build();
    }

    @Override
    @Transactional
    public Long basculerLecon(Long eleveId, Long leconId) {
        Lecon lecon = leconRepo.findById(leconId).orElse(null);
        if (lecon == null) return null;
        Long coursId = lecon.getCours().getId();
        if (eleveId == null) return coursId;

        Progression p = progressionRepo.findByEleve_IdAndLecon_Id(eleveId, leconId).orElse(null);
        if (p == null) {
            Eleve eleve = eleveRepo.findById(eleveId).orElse(null);
            if (eleve == null) return coursId;
            progressionRepo.save(Progression.builder()
                    .eleve(eleve).lecon(lecon).terminee(true).build());
        } else {
            p.setTerminee(!p.isTerminee());   // dirty checking
        }
        return coursId;
    }

    @Override
    @Transactional
    public void creerCours(String matiere, String niveau, String enseignantNom, String description) {
        if (matiere == null || matiere.isBlank()) return;
        String[] col = PALETTE[(int) (coursRepo.count() % PALETTE.length)];
        coursRepo.save(Cours.builder()
                .matiere(matiere.trim())
                .niveau(niveau == null || niveau.isBlank() ? null : niveau.trim())
                .enseignantNom(enseignantNom == null || enseignantNom.isBlank() ? null : enseignantNom.trim())
                .description(description == null || description.isBlank() ? null : description.trim())
                .couleurBg(col[0]).couleurFg(col[1])
                .build());
    }

    // ───────────────────────────────────────────── helpers
    private CoursVueDTO carte(Cours c, int nbLecons, String sousLigne, int progress) {
        String titre = c.getMatiere() + (c.getNiveau() != null ? " · " + c.getNiveau() : "");
        return CoursVueDTO.builder()
                .id(c.getId()).titre(titre).sousLigne(sousLigne)
                .nbLecons(nbLecons).progress(progress)
                .couleurBg(c.getCouleurBg() != null ? c.getCouleurBg() : "#E7F1EB")
                .couleurFg(c.getCouleurFg() != null ? c.getCouleurFg() : "#0F7B4F")
                .build();
    }
}
