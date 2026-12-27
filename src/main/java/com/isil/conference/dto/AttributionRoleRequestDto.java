package com.isil.conference.dto;

import com.isil.conference.entity.RoleConference;
import jakarta.validation.constraints.NotNull;

public class AttributionRoleRequestDto {

    @NotNull(message = "L'identifiant de l'utilisateur est obligatoire")
    private Long utilisateurId;

    @NotNull(message = "Le rôle est obligatoire")
    private RoleConference role;

    @NotNull(message = "L'identifiant de l'éditeur responsable est obligatoire")
    private Long editeurId;

    public AttributionRoleRequestDto() {
    }

    public AttributionRoleRequestDto(Long utilisateurId, RoleConference role, Long editeurId) {
        this.utilisateurId = utilisateurId;
        this.role = role;
        this.editeurId = editeurId;
    }

    public Long getUtilisateurId() {
        return utilisateurId;
    }

    public void setUtilisateurId(Long utilisateurId) {
        this.utilisateurId = utilisateurId;
    }

    public RoleConference getRole() {
        return role;
    }

    public void setRole(RoleConference role) {
        this.role = role;
    }

    public Long getEditeurId() {
        return editeurId;
    }

    public void setEditeurId(Long editeurId) {
        this.editeurId = editeurId;
    }
}
