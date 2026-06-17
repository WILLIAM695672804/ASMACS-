package asmacs.asmacs.m02.config;

import asmacs.asmacs.core.entity.*;
import asmacs.asmacs.core.repository.*;
import asmacs.asmacs.m02.entity.AlerteFraude;
import asmacs.asmacs.m02.entity.Presence;
import asmacs.asmacs.m02.entity.Seance;
import asmacs.asmacs.m02.repository.AlerteFraudeRepository;
import asmacs.asmacs.m02.repository.PresenceRepository;
import asmacs.asmacs.m02.repository.SeanceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/**
 * Données de démonstration M02 (Présence anti-fraude) : séances de la 3ᵉ A
 * (une en cours aujourd'hui, une terminée, une planifiée) avec leurs présences,
 * plus quelques alertes de fraude. Idempotent.
 */
@Component
@Order(8)
@RequiredArgsConstructor
@Slf4j
public class M02DataInitializer implements CommandLineRunner {

    private final SeanceRepository seanceRepo;
    private final PresenceRepository presenceRepo;
    private final AlerteFraudeRepository alerteRepo;
    private final ClasseScolaireRepository classeRepo;
    private final MatiereRepository matiereRepo;
    private final EnseignantRepository enseignantRepo;
    private final EleveRepository eleveRepo;
    private final AnneeScolaireRepository anneeScolaireRepo;

    @Override
    @Transactional
    public void run(String... args) {
        if (seanceRepo.count() > 0) return;

        ClasseScolaire classe = classeRepo.findAll().stream()
                .filter(c -> "3A".equals(c.getCode())).findFirst().orElse(null);
        if (classe == null) {
            log.warn("  ⚠ M02 : classe 3A absente, seed ignoré");
            return;
        }
        Matiere maths = matiereRepo.findAll().stream()
                .filter(m -> "MATH".equals(m.getCode())).findFirst()
                .orElse(matiereRepo.findAll().stream().findFirst().orElse(null));
        Matiere pc = matiereRepo.findAll().stream()
                .filter(m -> "PHYS".equals(m.getCode())).findFirst().orElse(maths);
        Enseignant ens = enseignantRepo.findByMatricule("ENS-001")
                .orElse(enseignantRepo.findAll().stream().findFirst().orElse(null));
        AnneeScolaire annee = anneeScolaireRepo.findAll().stream().findFirst().orElse(null);
        List<Eleve> eleves = eleveRepo.findByClasseScolaireId(classe.getId());
        if (eleves.isEmpty()) {
            log.warn("  ⚠ M02 : aucun élève en 3A, seed ignoré");
            return;
        }

        // Séance EN_COURS aujourd'hui
        Seance enCours = seanceRepo.save(Seance.builder()
                .dateSeance(LocalDate.now()).heureDebut(LocalTime.of(8, 0)).heureFin(LocalTime.of(10, 0))
                .typeSeance("COURS").statut("EN_COURS").salle("B12")
                .qrCodeToken("QR-DEMO-ENCOURS").geofencingActif(true)
                .classe(classe).matiere(maths).enseignant(ens).anneeScolaire(annee)
                .build());
        // Séance TERMINEE hier
        Seance terminee = seanceRepo.save(Seance.builder()
                .dateSeance(LocalDate.now().minusDays(1)).heureDebut(LocalTime.of(10, 0)).heureFin(LocalTime.of(12, 0))
                .typeSeance("COURS").statut("TERMINEE").salle("A04")
                .qrCodeToken("QR-DEMO-HIER")
                .classe(classe).matiere(pc).enseignant(ens).anneeScolaire(annee)
                .build());
        // Séance PLANIFIEE demain
        seanceRepo.save(Seance.builder()
                .dateSeance(LocalDate.now().plusDays(1)).heureDebut(LocalTime.of(7, 0)).heureFin(LocalTime.of(9, 0))
                .typeSeance("COURS").statut("PLANIFIEE").salle("B12")
                .qrCodeToken("QR-DEMO-DEMAIN")
                .classe(classe).matiere(maths).enseignant(ens).anneeScolaire(annee)
                .build());

        // Présences (séance en cours + séance terminée)
        peuplerPresences(enCours, eleves, true);
        peuplerPresences(terminee, eleves, false);

        // Alertes de fraude
        Eleve suspect = eleves.get(eleves.size() - 1);
        alerteRepo.save(AlerteFraude.builder()
                .typeAlerte("GEOFENCING")
                .description("Pointage hors du périmètre autorisé de l'établissement (≈ 850 m).")
                .latitudeTentative(4.061).longitudeTentative(9.706)
                .statut("NOUVELLE").dateAlerte(LocalDateTime.now().minusHours(1))
                .eleve(suspect).seance(enCours).build());
        alerteRepo.save(AlerteFraude.builder()
                .typeAlerte("RECONNAISSANCE_FACIALE")
                .description("Score de reconnaissance faciale faible (0.42) — visage non concordant.")
                .statut("NOUVELLE").dateAlerte(LocalDateTime.now().minusHours(2))
                .eleve(suspect).seance(enCours).build());

        log.info("  ✔ M02 : {} séances, {} présences, {} alertes",
                seanceRepo.count(), presenceRepo.count(), alerteRepo.count());
    }

    /** Crée une présence par élève : majorité présents, un retard, un absent, une fraude. */
    private void peuplerPresences(Seance seance, List<Eleve> eleves, boolean avecFraude) {
        for (int i = 0; i < eleves.size(); i++) {
            Eleve e = eleves.get(i);
            String statut;
            String methode = "QR_CODE";
            boolean fraude = false;
            Double score = null;
            if (i == eleves.size() - 1 && avecFraude) {
                statut = "ABSENT"; methode = null; fraude = true; score = 0.42;
            } else if (i % 5 == 0) {
                statut = "ABSENT"; methode = null;
            } else if (i % 4 == 0) {
                statut = "RETARD"; methode = "FACIALE";
            } else {
                statut = "PRESENT";
            }
            presenceRepo.save(Presence.builder()
                    .statut(statut)
                    .methodeValidation(methode)
                    .heureArrivee("ABSENT".equals(statut) ? null
                            : seance.getDateSeance().atTime(seance.getHeureDebut().plusMinutes(i % 12)))
                    .motifAbsence("ABSENT".equals(statut) ? "Non justifiée" : null)
                    .fraudeDetectee(fraude)
                    .scoreFacial(score)
                    .eleve(e).seance(seance)
                    .build());
        }
    }
}
