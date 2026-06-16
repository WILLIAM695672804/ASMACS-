package asmacs.asmacs.m07.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/** Vue détaillée d'un cours pour l'élève : leçons + progression. */
@Data
@Builder
public class CoursDetailDTO {
    private Long id;
    private String matiere;
    private String niveau;
    private String enseignantNom;
    private String description;
    private String couleurBg;
    private String couleurFg;
    private int progress;
    private int nbTerminees;
    private int nbLecons;
    private List<LeconDTO> lecons;
}
