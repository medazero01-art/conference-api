package com.isil.conference.dto;

import com.isil.conference.entity.AvisEvaluation;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class EvaluationRequestDto {

    @NotNull(message = "L'identifiant de la soumission est obligatoire")
    private Long soumissionId;

    @NotNull(message = "L'identifiant de l'évaluateur est obligatoire")
    private Long evaluateurId;

    // La borne [0, 10] est vérifiée explicitement dans EvaluationService (règle métier).
    @NotNull(message = "La note est obligatoire")
    private Double note;

    @NotBlank(message = "Les commentaires sont obligatoires")
    private String commentaires;

    @NotNull(message = "L'avis est obligatoire")
    private AvisEvaluation avis;

    public EvaluationRequestDto() {
    }

    public EvaluationRequestDto(Long soumissionId, Long evaluateurId, Double note,
                                String commentaires, AvisEvaluation avis) {
        this.soumissionId = soumissionId;
        this.evaluateurId = evaluateurId;
        this.note = note;
        this.commentaires = commentaires;
        this.avis = avis;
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

    public Double getNote() {
        return note;
    }

    public void setNote(Double note) {
        this.note = note;
    }

    public String getCommentaires() {
        return commentaires;
    }

    public void setCommentaires(String commentaires) {
        this.commentaires = commentaires;
    }

    public AvisEvaluation getAvis() {
        return avis;
    }

    public void setAvis(AvisEvaluation avis) {
        this.avis = avis;
    }
}
