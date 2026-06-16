package asmacs.asmacs.m07.repository;

import asmacs.asmacs.m07.entity.Lecon;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LeconRepository extends JpaRepository<Lecon, Long> {
    List<Lecon> findByCours_IdOrderByOrdreAsc(Long coursId);
    long countByCours_Id(Long coursId);
}
