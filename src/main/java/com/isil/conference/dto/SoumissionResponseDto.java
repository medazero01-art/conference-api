package com.isil.conference.dto;

import java.time.LocalDateTime;
import java.util.List;

public class SoumissionResponseDto {

    private Long id;
    private String titre;
    private String resume;
    private String cheminPdf;
    private LocalDateTime dateSoumission;
    private Long conferenceId;
    private String conferenceTitre;
    private UtilisateurResponseDto auteurSoumetteur;
    private List<UtilisateurResponseDto> auteurs;

    public SoumissionResponseDto() {
    }

    public SoumissionResponseDto(Long id, String titre, String resume, String cheminPdf, LocalDateTime dateSoumission,
                                 Long conferenceId, String conferenceTitre, UtilisateurResponseDto auteurSoumetteur,
                                 List<UtilisateurResponseDto> auteurs) {
        this.id = id;
        this.titre = titre;
        this.resume = resume;
        this.cheminPdf = cheminPdf;
        this.dateSoumission = dateSoumission;
        this.conferenceId = conferenceId;
        this.conferenceTitre = conferenceTitre;
        this.auteurSoumetteur = auteurSoumetteur;
        this.auteurs = auteurs;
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

    public String getResume() {
        return resume;
    }

    public void setResume(String resume) {
        this.resume = resume;
    }

    public String getCheminPdf() {
        return cheminPdf;
    }

    public void setCheminPdf(String cheminPdf) {
        this.cheminPdf = cheminPdf;
    }

    public LocalDateTime getDateSoumission() {
        return dateSoumission;
    }

    public void setDateSoumission(LocalDateTime dateSoumission) {
        this.dateSoumission = dateSoumission;
    }

    public Long getConferenceId() {
        return conferenceId;
    }

    public void setConferenceId(Long conferenceId) {
        this.conferenceId = conferenceId;
    }

    public String getConferenceTitre() {
        return conferenceTitre;
    }

    public void setConferenceTitre(String conferenceTitre) {
        this.conferenceTitre = conferenceTitre;
    }

    public UtilisateurResponseDto getAuteurSoumetteur() {
        return auteurSoumetteur;
    }

    public void setAuteurSoumetteur(UtilisateurResponseDto auteurSoumetteur) {
        this.auteurSoumetteur = auteurSoumetteur;
    }

    public List<UtilisateurResponseDto> getAuteurs() {
        return auteurs;
    }

    public void setAuteurs(List<UtilisateurResponseDto> auteurs) {
        this.auteurs = auteurs;
    }
}
