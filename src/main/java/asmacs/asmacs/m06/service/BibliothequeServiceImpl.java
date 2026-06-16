package asmacs.asmacs.m06.service;

import asmacs.asmacs.m06.dto.BibliothequeVueDTO;
import asmacs.asmacs.m06.dto.CategorieDTO;
import asmacs.asmacs.m06.dto.DocumentVueDTO;
import asmacs.asmacs.m06.entity.Categorie;
import asmacs.asmacs.m06.entity.Document;
import asmacs.asmacs.m06.repository.BiblioDocumentRepository;
import asmacs.asmacs.m06.repository.CategorieRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BibliothequeServiceImpl implements BibliothequeService {

    private final BiblioDocumentRepository documentRepo;
    private final CategorieRepository categorieRepo;

    private static final String COULEUR_DEFAUT = "linear-gradient(135deg,#0F7B4F,#0B5C3B)";

    @Override
    @Transactional(readOnly = true)
    public BibliothequeVueDTO consulter(String motCle, Long categorieId) {
        List<Document> base = (categorieId == null)
                ? documentRepo.findAllByOrderByTitreAsc()
                : documentRepo.findByCategorie_IdOrderByTitreAsc(categorieId);

        String q = (motCle == null) ? "" : motCle.trim().toLowerCase();
        boolean recherche = !q.isEmpty();

        List<DocumentVueDTO> docs = new ArrayList<>();
        long nbOcr = 0;
        for (Document d : base) {
            boolean dansTitre = contient(d.getTitre(), q) || contient(d.getAuteurNom(), q);
            boolean dansTexte = contient(d.getTexteIndexe(), q);
            if (recherche && !dansTitre && !dansTexte) continue;

            String snippet = null;
            if (recherche && !dansTitre && dansTexte) {
                snippet = extraire(d.getTexteIndexe(), q);
                nbOcr++;
            }
            docs.add(DocumentVueDTO.builder()
                    .id(d.getId())
                    .titre(d.getTitre())
                    .sousTitre(sousTitre(d))
                    .type(d.getType())
                    .couleur(d.getCategorie() != null && d.getCategorie().getCouleur() != null
                            ? d.getCategorie().getCouleur() : COULEUR_DEFAUT)
                    .nbTelechargements(d.getNbTelechargements())
                    .ocrSnippet(snippet)
                    .build());
        }

        List<CategorieDTO> cats = new ArrayList<>();
        for (Categorie c : categorieRepo.findAll()) {
            cats.add(CategorieDTO.builder()
                    .id(c.getId())
                    .nom(c.getNom())
                    .nbDocuments(documentRepo.countByCategorie_Id(c.getId()))
                    .actif(c.getId().equals(categorieId))
                    .build());
        }

        return BibliothequeVueDTO.builder()
                .documents(docs)
                .categories(cats)
                .motCle(motCle == null ? "" : motCle.trim())
                .categorieActive(categorieId)
                .total(docs.size())
                .nbOcr(nbOcr)
                .build();
    }

    @Override
    @Transactional
    public String telecharger(Long documentId) {
        Document d = documentRepo.findById(documentId).orElse(null);
        if (d == null) return null;
        d.setNbTelechargements(d.getNbTelechargements() + 1);
        return d.getTitre();
    }

    @Override
    @Transactional
    public void ajouter(String titre, String auteurNom, Integer annee, String type,
                        Integer pages, Long categorieId, String texteIndexe) {
        if (titre == null || titre.isBlank()) return;
        Categorie cat = categorieId == null ? null : categorieRepo.findById(categorieId).orElse(null);
        documentRepo.save(Document.builder()
                .titre(titre.trim())
                .auteurNom(vide(auteurNom))
                .annee(annee)
                .type(type == null || type.isBlank() ? "Document" : type.trim())
                .pages(pages)
                .categorie(cat)
                .texteIndexe(vide(texteIndexe))
                .nbTelechargements(0)
                .build());
    }

    // ───────────────────────────────────────────── helpers
    private boolean contient(String champ, String q) {
        return champ != null && champ.toLowerCase().contains(q);
    }

    private String sousTitre(Document d) {
        List<String> parts = new ArrayList<>();
        if (d.getType() != null) parts.add(d.getType());
        if (d.getPages() != null) parts.add(d.getPages() + " p.");
        if (d.getAuteurNom() != null && !d.getAuteurNom().isBlank()) parts.add(d.getAuteurNom());
        return String.join(" · ", parts);
    }

    private String extraire(String texte, String q) {
        String bas = texte.toLowerCase();
        int i = bas.indexOf(q);
        int debut = Math.max(0, i - 35);
        int fin = Math.min(texte.length(), i + q.length() + 35);
        String s = (debut > 0 ? "… " : "") + texte.substring(debut, fin) + (fin < texte.length() ? " …" : "");
        return s.replaceAll("\\s+", " ").trim();
    }

    private String vide(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}
