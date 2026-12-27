package com.isil.conference.dto;

import java.time.LocalDateTime;

public class AffectationResponseDto {

    private Long id;
    private Long soumissionId;
    private String soumissionTitre;
    private UtilisateurResponseDto evaluateur;
    private LocalDateTime dateAffectation;

    public AffectationResponseDto() {
    }

    public AffectationResponseDto(Long id, Long soumissionId, String soumissionTitre,
                                  UtilisateurResponseDto evaluateur, LocalDateTime dateAffectation) {
        this.id = id;
        this.soumissionId = soumissionId;
        this.soumissionTitre = soumissionTitre;
        this.evaluateur = evaluateur;
        this.dateAffectation = dateAffectation;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public LocalDateTime getDateAffectation() {
        return dateAffectation;
    }

    public void setDateAffectation(LocalDateTime dateAffectation) {
        this.dateAffectation = dateAffectation;
    }
}
