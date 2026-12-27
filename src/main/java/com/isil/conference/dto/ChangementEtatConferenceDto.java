package com.isil.conference.dto;

import com.isil.conference.entity.EtatConference;
import jakarta.validation.constraints.NotNull;

public class ChangementEtatConferenceDto {

    @NotNull(message = "Le nouvel état est obligatoire")
    private EtatConference etat;

    @NotNull(message = "L'identifiant de l'éditeur responsable est obligatoire")
    private Long editeurId;

    public ChangementEtatConferenceDto() {
    }

    public ChangementEtatConferenceDto(EtatConference etat, Long editeurId) {
        this.etat = etat;
        this.editeurId = editeurId;
    }

    public EtatConference getEtat() {
        return etat;
    }

    public void setEtat(EtatConference etat) {
        this.etat = etat;
    }

    public Long getEditeurId() {
        return editeurId;
    }

    public void setEditeurId(Long editeurId) {
        this.editeurId = editeurId;
    }
}
