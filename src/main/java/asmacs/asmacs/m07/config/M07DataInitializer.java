package asmacs.asmacs.m07.config;

import asmacs.asmacs.core.entity.ClasseScolaire;
import asmacs.asmacs.core.entity.Eleve;
import asmacs.asmacs.core.repository.ClasseScolaireRepository;
import asmacs.asmacs.core.repository.EleveRepository;
import asmacs.asmacs.m07.entity.Cours;
import asmacs.asmacs.m07.entity.Lecon;
import asmacs.asmacs.m07.entity.Progression;
import asmacs.asmacs.m07.repository.CoursRepository;
import asmacs.asmacs.m07.repository.LeconRepository;
import asmacs.asmacs.m07.repository.ProgressionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Données de démonstration M07 (E-learning) : 6 cours avec leurs leçons, et une
 * progression réaliste pour l'élève de démonstration (3ᵉ A). Idempotent.
 */
@Component
@Order(6)
@RequiredArgsConstructor
@Slf4j
public class M07DataInitializer implements CommandLineRunner {

    private final CoursRepository coursRepo;
    private final LeconRepository leconRepo;
    private final ProgressionRepository progressionRepo;
    private final ClasseScolaireRepository classeRepo;
    private final EleveRepository eleveRepo;

    // matiere, niveau, enseignant, bg, fg, nbLecons, leconsTerminees(pour l'élève démo)
    private static final Object[][] COURS = {
            {"Mathématiques", "3ᵉ", "Mme Nkolo", "#E7F1EB", "#0F7B4F", 11, 9},
            {"Physique-Chimie", "Tle D", "M. Fotso", "#FBF1D5", "#B5870A", 12, 8},
            {"Anglais", "2nde", "Mme Abena", "#FAE5E9", "#C8102E", 11, 10},
            {"SVT", "1ʳᵉ C", "M. Eyenga", "#E6F0F4", "#2A7AA0", 12, 9},
            {"Histoire-Géo", "4ᵉ", "Mme Manga", "#EDEAF7", "#5B4BC4", 12, 7},
            {"Français", "6ᵉ", "M. Bekolo", "#E7F1EB", "#0F7B4F", 8, 7},
    };

    private static final String[] TYPES = {"VIDEO", "DOCUMENT", "QUIZ"};

    @Override
    @Transactional
    public void run(String... args) {
        if (coursRepo.count() > 0) return;

        Eleve eleveDemo = defaultEleve();

        for (Object[] c : COURS) {
            int nbLecons = (int) c[5];
            int terminees = (int) c[6];

            Cours cours = coursRepo.save(Cours.builder()
                    .matiere((String) c[0]).niveau((String) c[1]).enseignantNom((String) c[2])
                    .couleurBg((String) c[3]).couleurFg((String) c[4])
                    .description("Cours en ligne de " + c[0] + " pour le niveau " + c[1]
                            + " : vidéos, documents et quiz d'évaluation.")
                    .build());

            for (int i = 1; i <= nbLecons; i++) {
                Lecon lecon = leconRepo.save(Lecon.builder()
                        .cours(cours).ordre(i)
                        .titre("Leçon " + i + " — " + intitule((String) c[0], i))
                        .type(TYPES[i % TYPES.length])
                        .dureeMin(10 + (i * 7) % 40)
                        .build());
                if (eleveDemo != null && i <= terminees) {
                    progressionRepo.save(Progression.builder()
                            .eleve(eleveDemo).lecon(lecon).terminee(true).build());
                }
            }
        }

        log.info("  ✔ M07 : {} cours, {} leçons, {} progressions",
                coursRepo.count(), leconRepo.count(), progressionRepo.count());
    }

    private String intitule(String matiere, int i) {
        return switch (matiere) {
            case "Mathématiques" -> List.of("Nombres relatifs", "Calcul littéral", "Théorème de Thalès",
                    "Théorème de Pythagore", "Équations", "Statistiques").get((i - 1) % 6);
            case "Français" -> List.of("Le récit", "La poésie", "Le théâtre", "Grammaire", "Conjugaison").get((i - 1) % 5);
            default -> "Notions essentielles " + i;
        };
    }

    private Eleve defaultEleve() {
        Long classe3a = classeRepo.findAll().stream()
                .filter(c -> "3A".equals(c.getCode()))
                .map(ClasseScolaire::getId).findFirst().orElse(null);
        if (classe3a != null) {
            List<Eleve> eleves = eleveRepo.findByClasseScolaireId(classe3a);
            if (!eleves.isEmpty()) return eleves.get(0);
        }
        List<Eleve> all = eleveRepo.findAll();
        return all.isEmpty() ? null : all.get(0);
    }
}
