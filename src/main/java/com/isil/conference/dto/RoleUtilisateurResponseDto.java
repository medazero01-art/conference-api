package com.isil.conference.dto;

import com.isil.conference.entity.RoleConference;

public class RoleUtilisateurResponseDto {

    private Long id;
    private Long conferenceId;
    private String conferenceTitre;
    private UtilisateurResponseDto utilisateur;
    private RoleConference role;

    public RoleUtilisateurResponseDto() {
    }

    public RoleUtilisateurResponseDto(Long id, Long conferenceId, String conferenceTitre,
                                      UtilisateurResponseDto utilisateur, RoleConference role) {
        this.id = id;
        this.conferenceId = conferenceId;
        this.conferenceTitre = conferenceTitre;
        this.utilisateur = utilisateur;
        this.role = role;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public UtilisateurResponseDto getUtilisateur() {
        return utilisateur;
    }

    public void setUtilisateur(UtilisateurResponseDto utilisateur) {
        this.utilisateur = utilisateur;
    }

    public RoleConference getRole() {
        return role;
    }

    public void setRole(RoleConference role) {
        this.role = role;
    }
}
