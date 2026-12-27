package com.isil.conference.dto;

import jakarta.validation.constraints.NotNull;

public class AffectationRequestDto {

    @NotNull(message = "L'identifiant de la soumission est obligatoire")
    private Long soumissionId;

    @NotNull(message = "L'identifiant de l'évaluateur est obligatoire")
    private Long evaluateurId;

    @NotNull(message = "L'identifiant de l'éditeur responsable est obligatoire")
    private Long editeurId;

    public AffectationRequestDto() {
    }

    public AffectationRequestDto(Long soumissionId, Long evaluateurId, Long editeurId) {
        this.soumissionId = soumissionId;
        this.evaluateurId = evaluateurId;
        this.editeurId = editeurId;
    }

    public Long getSoumissionId() {
        return soumissionId;
    }

    public void setSoumissionId(Long soumissionId) {
        this.soumissionId = soumissionId;
    }

    public Long getEvaluateurId() {
        return evaluateurId;
    }

    public void setEvaluateurId(Long evaluateurId) {
        this.evaluateurId = evaluateurId;
    }

    public Long getEditeurId() {
        return editeurId;
    }

    public void setEditeurId(Long editeurId) {
        this.editeurId = editeurId;
    }
}
