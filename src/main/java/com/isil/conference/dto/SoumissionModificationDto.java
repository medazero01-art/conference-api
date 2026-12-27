package com.isil.conference.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public class SoumissionModificationDto {

    @NotBlank(message = "Le titre est obligatoire")
    private String titre;

    @NotBlank(message = "Le résumé est obligatoire")
    private String resume;

    @NotNull(message = "L'identifiant de l'auteur soumetteur est obligatoire")
    private Long auteurId;

    private List<Long> auteursIds;

    public SoumissionModificationDto() {
    }

    public SoumissionModificationDto(String titre, String resume, Long auteurId, List<Long> auteursIds) {
        this.titre = titre;
        this.resume = resume;
        this.auteurId = auteurId;
        this.auteursIds = auteursIds;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getResume() {
        return resume;
    }

    public void setResume(String resume) {
        this.resume = resume;
    }

    public Long getAuteurId() {
        return auteurId;
    }

    public void setAuteurId(Long auteurId) {
        this.auteurId = auteurId;
    }

    public List<Long> getAuteursIds() {
        return auteursIds;
    }

    public void setAuteursIds(List<Long> auteursIds) {
        this.auteursIds = auteursIds;
    }
}
