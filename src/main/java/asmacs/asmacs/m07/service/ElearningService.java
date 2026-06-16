package asmacs.asmacs.m07.service;

import asmacs.asmacs.m07.dto.CoursDetailDTO;
import asmacs.asmacs.m07.dto.CoursVueDTO;

import java.util.List;

/** M07 — E-learning : cours, leçons et progression des élèves. */
public interface ElearningService {

    /** Catalogue côté administration : chaque cours avec sa progression moyenne. */
    List<CoursVueDTO> catalogueAdmin();

    /** Cours de l'élève avec son pourcentage d'avancement personnel. */
    List<CoursVueDTO> mesCours(Long eleveId);

    /** Détail d'un cours (leçons + état terminé pour l'élève). */
    CoursDetailDTO detail(Long coursId, Long eleveId);

    /** Bascule l'état « terminée » d'une leçon pour l'élève. Renvoie le cours associé. */
    Long basculerLecon(Long eleveId, Long leconId);

    /** Crée un cours. Sans effet si la matière est vide. */
    void creerCours(String matiere, String niveau, String enseignantNom, String description);
}
