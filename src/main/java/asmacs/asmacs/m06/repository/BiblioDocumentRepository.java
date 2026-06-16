package asmacs.asmacs.m06.repository;

import asmacs.asmacs.m06.entity.Document;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BiblioDocumentRepository extends JpaRepository<Document, Long> {

    List<Document> findAllByOrderByTitreAsc();

    List<Document> findByCategorie_IdOrderByTitreAsc(Long categorieId);

    long countByCategorie_Id(Long categorieId);
}
