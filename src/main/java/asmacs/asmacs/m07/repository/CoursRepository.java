package asmacs.asmacs.m07.repository;

import asmacs.asmacs.m07.entity.Cours;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CoursRepository extends JpaRepository<Cours, Long> {
    List<Cours> findAllByOrderByMatiereAsc();
}
