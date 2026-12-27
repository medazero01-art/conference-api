package com.isil.conference.dto;

import com.isil.conference.entity.EtatConference;

import java.time.LocalDate;

public class ConferenceResponseDto {

    private Long id;
    private String titre;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private String thematique;
    private EtatConference etat;
    private UtilisateurResponseDto editeurResponsable;

    public ConferenceResponseDto() {
    }

    public ConferenceResponseDto(Long id, String titre, LocalDate dateDebut, LocalDate dateFin,
                                 String thematique, EtatConference etat, UtilisateurResponseDto editeurResponsable) {
        this.id = id;
        this.titre = titre;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.thematique = thematique;
        this.etat = etat;
        this.editeurResponsable = editeurResponsable;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public LocalDate getDateDebut() {
        return dateDebut;
    }

    public void setDateDebut(LocalDate dateDebut) {
        this.dateDebut = dateDebut;
    }

    public LocalDate getDateFin() {
        return dateFin;
    }

    public void setDateFin(LocalDate dateFin) {
        this.dateFin = dateFin;
    }

    public String getThematique() {
        return thematique;
    }

    public void setThematique(String thematique) {
        this.thematique = thematique;
    }

    public EtatConference getEtat() {
        return etat;
    }

    public void setEtat(EtatConference etat) {
        this.etat = etat;
    }

    public UtilisateurResponseDto getEditeurResponsable() {
        return editeurResponsable;
    }

    public void setEditeurResponsable(UtilisateurResponseDto editeurResponsable) {
        this.editeurResponsable = editeurResponsable;
    }
}
