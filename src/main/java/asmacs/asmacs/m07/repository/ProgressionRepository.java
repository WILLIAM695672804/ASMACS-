package asmacs.asmacs.m07.repository;

import asmacs.asmacs.m07.entity.Progression;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProgressionRepository extends JpaRepository<Progression, Long> {

    Optional<Progression> findByEleve_IdAndLecon_Id(Long eleveId, Long leconId);

    List<Progression> findByEleve_IdAndLecon_Cours_Id(Long eleveId, Long coursId);

    /** Leçons terminées par un élève dans un cours. */
    long countByEleve_IdAndLecon_Cours_IdAndTermineeTrue(Long eleveId, Long coursId);

    /** Nombre total de leçons terminées (tous élèves) dans un cours. */
    long countByLecon_Cours_IdAndTermineeTrue(Long coursId);

    /** Élèves distincts ayant une progression dans un cours. */
    @Query("select count(distinct p.eleve.id) from Progression p where p.lecon.cours.id = :c")
    long nbApprenants(@Param("c") Long coursId);
}
