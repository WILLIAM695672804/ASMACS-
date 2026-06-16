package asmacs.asmacs.m06.service;

import asmacs.asmacs.m06.dto.BibliothequeVueDTO;

/** M06 — Bibliothèque numérique : catalogue, recherche OCR, téléchargement. */
public interface BibliothequeService {

    /**
     * Construit la vue catalogue : filtrage par catégorie ({@code categorieId} nul = toutes)
     * et recherche plein texte ({@code motCle} nul/vide = pas de filtre). La recherche porte
     * sur le titre, l'auteur et le texte indexé (OCR).
     */
    BibliothequeVueDTO consulter(String motCle, Long categorieId);

    /** Incrémente le compteur de téléchargements et renvoie le titre (ou null si absent). */
    String telecharger(Long documentId);

    /** Ajoute une ressource au catalogue. Sans effet si le titre est vide. */
    void ajouter(String titre, String auteurNom, Integer annee, String type,
                 Integer pages, Long categorieId, String texteIndexe);
}
