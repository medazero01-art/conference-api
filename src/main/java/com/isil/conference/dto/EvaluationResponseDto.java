package com.isil.conference.dto;

import com.isil.conference.entity.AvisEvaluation;

import java.time.LocalDateTime;

public class EvaluationResponseDto {

    private Long id;
    private Double note;
    private String commentaires;
    private AvisEvaluation avis;
    private LocalDateTime dateEvaluation;
    private Long soumissionId;
    private String soumissionTitre;
    private UtilisateurResponseDto evaluateur;

    public EvaluationResponseDto() {
    }

    public EvaluationResponseDto(Long id, Double note, String commentaires, AvisEvaluation avis,
                                 LocalDateTime dateEvaluation, Long soumissionId, String soumissionTitre,
                                 UtilisateurResponseDto evaluateur) {
        this.id = id;
        this.note = note;
        this.commentaires = commentaires;
        this.avis = avis;
        this.dateEvaluation = dateEvaluation;
        this.soumissionId = soumissionId;
        this.soumissionTitre = soumissionTitre;
        this.evaluateur = evaluateur;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public LocalDateTime getDateEvaluation() {
        return dateEvaluation;
    }

    public void setDateEvaluation(LocalDateTime dateEvaluation) {
        this.dateEvaluation = dateEvaluation;
    }

    public Long getSoumissionId() {
        return soumissionId;
    }

    public void setSoumissionId(Long soumissionId) {
        this.soumissionId = soumissionId;
    }

    public String getSoumissionTitre() {
        return soumissionTitre;
    }

    public void setSoumissionTitre(String soumissionTitre) {
        this.soumissionTitre = soumissionTitre;
    }

    public UtilisateurResponseDto getEvaluateur() {
        return evaluateur;
    }

    public void setEvaluateur(UtilisateurResponseDto evaluateur) {
        this.evaluateur = evaluateur;
    }
}
