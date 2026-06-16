package asmacs.asmacs.m05.repository;

import asmacs.asmacs.m05.entity.Publication;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PublicationRepository extends JpaRepository<Publication, Long> {

    /** Fil d'actualité : annonces épinglées d'abord, puis les plus récentes. */
    List<Publication> findAllByOrderByEpingleDescDatePublicationDesc();
}
