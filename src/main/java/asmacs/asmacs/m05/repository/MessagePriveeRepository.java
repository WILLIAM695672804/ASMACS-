package asmacs.asmacs.m05.repository;

import asmacs.asmacs.m05.entity.MessagePrivee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MessagePriveeRepository extends JpaRepository<MessagePrivee, Long> {

    /** Tous les messages d'une conversation 1-à-1 (dans les deux sens), chronologiques. */
    @Query("""
            select m from MessagePrivee m
            where (m.expediteur.id = :a and m.destinataire.id = :b)
               or (m.expediteur.id = :b and m.destinataire.id = :a)
            order by m.dateEnvoi asc
            """)
    List<MessagePrivee> conversation(@Param("a") Long a, @Param("b") Long b);

    /** Tous les messages impliquant un utilisateur (envoyés ou reçus), les plus récents d'abord. */
    @Query("""
            select m from MessagePrivee m
            where m.expediteur.id = :u or m.destinataire.id = :u
            order by m.dateEnvoi desc
            """)
    List<MessagePrivee> impliquant(@Param("u") Long u);

    long countByDestinataire_IdAndLuFalse(Long destinataireId);
}
