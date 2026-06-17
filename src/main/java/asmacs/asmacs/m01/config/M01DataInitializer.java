package asmacs.asmacs.m01.config;

import asmacs.asmacs.core.entity.AnneeScolaire;
import asmacs.asmacs.core.entity.Etablissement;
import asmacs.asmacs.core.enums.NiveauEnseignement;
import asmacs.asmacs.core.enums.Sexe;
import asmacs.asmacs.core.repository.AnneeScolaireRepository;
import asmacs.asmacs.core.repository.EtablissementRepository;
import asmacs.asmacs.m01.entity.Candidature;
import asmacs.asmacs.m01.repository.CandidatureRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Données de démonstration M01 (Admission) : un échantillon de candidatures aux
 * statuts variés (en attente, test effectué, paiement, validée, rejetée). Idempotent.
 */
@Component
@Order(7)
@RequiredArgsConstructor
@Slf4j
public class M01DataInitializer implements CommandLineRunner {

    private final CandidatureRepository candidatureRepo;
    private final EtablissementRepository etablissementRepo;
    private final AnneeScolaireRepository anneeScolaireRepo;

    // nom, prenom, sexe, statut, niveau, score(ou null), telephone, parent
    private static final Object[][] DATA = {
            {"Nkomo", "Estelle", Sexe.FEMININ, "EN_ATTENTE", null, "699112233", "Nkomo Paul"},
            {"Mbarga", "Yvan", Sexe.MASCULIN, "TEST_EFFECTUE", 78, "678445566", "Mbarga Léon"},
            {"Fouda", "Clarisse", Sexe.FEMININ, "PAIEMENT_ATTENTE", 84, "655778899", "Fouda Marie"},
            {"Onana", "Steve", Sexe.MASCULIN, "VALIDE", 91, "691223344", "Onana Jean"},
            {"Atangana", "Brenda", Sexe.FEMININ, "VALIDE", 88, "677889900", "Atangana Rose"},
            {"Belinga", "Cédric", Sexe.MASCULIN, "REJETE", 42, "699556677", "Belinga Marc"},
            {"Eyenga", "Laure", Sexe.FEMININ, "EN_ATTENTE", null, "682334455", "Eyenga Sylvie"},
            {"Manga", "Hervé", Sexe.MASCULIN, "TEST_EFFECTUE", 67, "654112200", "Manga Albert"},
    };

    @Override
    @Transactional
    public void run(String... args) {
        if (candidatureRepo.count() > 0) return;

        Etablissement etab = etablissementRepo.findAll().stream().findFirst().orElse(null);
        AnneeScolaire annee = anneeScolaireRepo.findAll().stream().findFirst().orElse(null);
        if (etab == null) {
            log.warn("  ⚠ M01 : aucun établissement, seed ignoré");
            return;
        }

        int i = 1;
        for (Object[] d : DATA) {
            String statut = (String) d[3];
            Integer score = (Integer) d[4];
            String prenom = (String) d[1];
            String nom = (String) d[0];

            Candidature c = Candidature.builder()
                    .numeroCandidature(String.format("CAND-2025-%03d", i))
                    .nom(nom).prenom(prenom).sexe((Sexe) d[2])
                    .dateNaissance(LocalDate.of(2009, ((i * 3) % 12) + 1, ((i * 5) % 27) + 1))
                    .lieuNaissance("Douala")
                    .nationalite("Camerounaise")
                    .telephone((String) d[5])
                    .email(prenom.toLowerCase() + "." + nom.toLowerCase() + "@mail.cm")
                    .nomParent((String) d[6])
                    .telephoneParent((String) d[5])
                    .niveauDemande(NiveauEnseignement.SECONDAIRE)
                    .filiereDemandee("Scientifique")
                    .etablissementPrecedent("École publique de Bonabéri")
                    .derniereClasse("3ᵉ")
                    .moyennePrecedente(11.0 + (i % 7))
                    .statut(statut)
                    .scoreTest(score)
                    .testEffectue(score != null)
                    .dateTest(score != null ? LocalDateTime.now().minusDays(i) : null)
                    .dateSoumission(LocalDateTime.now().minusDays(10 - i))
                    .etablissement(etab)
                    .anneeScolaire(annee)
                    .build();

            if ("VALIDE".equals(statut)) {
                c.setMatriculeGenere(String.format("ELV-2025-%03d", 100 + i));
                c.setDateValidation(LocalDateTime.now().minusDays(i));
            } else if ("REJETE".equals(statut)) {
                c.setMotifRejet("Score au test insuffisant.");
                c.setDateRejet(LocalDateTime.now().minusDays(i));
            } else if ("PAIEMENT_ATTENTE".equals(statut)) {
                c.setObservations("En attente de confirmation du paiement des frais de dossier.");
            }
            candidatureRepo.save(c);
            i++;
        }

        log.info("  ✔ M01 : {} candidatures de démonstration", candidatureRepo.count());
    }
}
