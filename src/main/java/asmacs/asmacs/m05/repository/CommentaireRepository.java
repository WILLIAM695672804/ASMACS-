package asmacs.asmacs.m05.repository;

import asmacs.asmacs.m05.entity.Commentaire;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommentaireRepository extends JpaRepository<Commentaire, Long> {

    List<Commentaire> findByPublication_IdOrderByDateCommentaireAsc(Long publicationId);

    long countByPublication_Id(Long publicationId);
}
