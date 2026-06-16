package asmacs.asmacs.m07.dto;

import lombok.Builder;
import lombok.Data;

/** Une leçon dans le détail d'un cours, avec l'état de progression de l'élève. */
@Data
@Builder
public class LeconDTO {
    private Long id;
    private int ordre;
    private String titre;
    private String type;       // VIDEO · DOCUMENT · QUIZ
    private Integer dureeMin;
    private boolean terminee;
}
