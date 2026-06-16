package asmacs.asmacs.m06.config;

import asmacs.asmacs.m06.entity.Categorie;
import asmacs.asmacs.m06.entity.Document;
import asmacs.asmacs.m06.repository.BiblioDocumentRepository;
import asmacs.asmacs.m06.repository.CategorieRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/**
 * Données de démonstration M06 (Bibliothèque) : 4 catégories et un catalogue
 * de ressources dont le texte est indexé (OCR) pour la recherche plein texte.
 * Idempotent.
 */
@Component
@Order(5)
@RequiredArgsConstructor
@Slf4j
public class M06DataInitializer implements CommandLineRunner {

    private final CategorieRepository categorieRepo;
    private final BiblioDocumentRepository documentRepo;

    @Override
    @Transactional
    public void run(String... args) {
        if (documentRepo.count() > 0) return;

        Categorie manuels = cat("Manuels", "linear-gradient(135deg,#0F7B4F,#0B5C3B)");
        Categorie annales = cat("Annales", "linear-gradient(135deg,#E0A911,#B5870A)");
        Categorie romans  = cat("Romans", "linear-gradient(135deg,#C8102E,#8E0B20)");
        Categorie sciences = cat("Sciences", "linear-gradient(135deg,#2A7AA0,#1E5A78)");

        doc("Maths 3ᵉ — Collection APC", null, 2023, "Manuel", 248, manuels, 14,
                "Chapitre 7 : le théorème de Thalès et sa réciproque. Configuration de Thalès, "
                + "rapports de proportionnalité, agrandissement et réduction. Exercices corrigés.");
        doc("Annales BEPC — Sujets corrigés", "Office du Bac", 2024, "Annale", 180, annales, 39,
                "Sujet de mathématiques session 2023 : calcul littéral, équations, géométrie dans le plan, "
                + "statistiques. Corrigé détaillé avec barème officiel.");
        doc("Le Vieux Nègre et la médaille", "Ferdinand Oyono", 1956, "Roman", 192, romans, 8,
                "Roman camerounais. Meka, vieil homme, attend une médaille de reconnaissance coloniale. "
                + "Satire de l'administration coloniale et de ses désillusions.");
        doc("Physique-Chimie Tle D", null, 2022, "Manuel", 312, sciences, 21,
                "Mécanique newtonienne, lois de Newton, énergie cinétique. Chimie organique : alcanes, "
                + "alcools, oxydation. Travaux pratiques et exercices.");
        doc("Une si longue lettre", "Mariama Bâ", 1979, "Roman", 165, romans, 11,
                "Roman épistolaire. Ramatoulaye écrit à son amie Aïssatou. Condition de la femme, "
                + "polygamie et émancipation en Afrique de l'Ouest.");
        doc("Annales Probatoire — Physique", "Office du Bac", 2024, "Annale", 96, annales, 17,
                "Étude d'un mouvement, dipôle RC, ondes mécaniques. Sujets des séries C et D avec corrigés.");
        doc("SVT 2nde — Le vivant", null, 2023, "Manuel", 224, manuels, 6,
                "La cellule, unité du vivant. Photosynthèse et respiration cellulaire. Génétique : ADN, gènes, "
                + "transmission des caractères héréditaires.");
        doc("Histoire-Géo 1ère — Le Cameroun", null, 2021, "Manuel", 198, manuels, 9,
                "Décolonisation et indépendance du Cameroun, réunification de 1961. Géographie économique : "
                + "agriculture, ressources, urbanisation de Douala et Yaoundé.");

        log.info("  ✔ M06 : {} catégories, {} documents",
                categorieRepo.count(), documentRepo.count());
    }

    private Categorie cat(String nom, String couleur) {
        return categorieRepo.findByNom(nom).orElseGet(() ->
                categorieRepo.save(Categorie.builder().nom(nom).couleur(couleur).build()));
    }

    private void doc(String titre, String auteur, int annee, String type, int pages,
                     Categorie cat, int telechargements, String texte) {
        documentRepo.save(Document.builder()
                .titre(titre).auteurNom(auteur).annee(annee).type(type).pages(pages)
                .categorie(cat).nbTelechargements(telechargements)
                .dateAjout(LocalDate.now().minusDays(annee % 30))
                .fichier(titre.toLowerCase().replaceAll("[^a-z0-9]+", "-") + ".pdf")
                .texteIndexe(texte)
                .build());
    }
}
