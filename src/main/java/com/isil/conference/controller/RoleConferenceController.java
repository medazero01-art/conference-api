package com.isil.conference.controller;

import com.isil.conference.dto.AttributionRoleRequestDto;
import com.isil.conference.dto.RoleUtilisateurResponseDto;
import com.isil.conference.service.RoleConferenceService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/conferences/{conferenceId}/roles")
public class RoleConferenceController {

    private final RoleConferenceService roleConferenceService;

    public RoleConferenceController(RoleConferenceService roleConferenceService) {
        this.roleConferenceService = roleConferenceService;
    }

    @PostMapping
    public ResponseEntity<RoleUtilisateurResponseDto> attribuerRole(@PathVariable Long conferenceId,
                                                                    @Valid @RequestBody AttributionRoleRequestDto request) {
        RoleUtilisateurResponseDto cree = roleConferenceService.attribuerRole(conferenceId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(cree);
    }

    @GetMapping
    public ResponseEntity<List<RoleUtilisateurResponseDto>> listerRolesParConference(@PathVariable Long conferenceId) {
        return ResponseEntity.ok(roleConferenceService.listerRolesParConference(conferenceId));
    }

    @GetMapping("/utilisateur/{utilisateurId}")
    public ResponseEntity<List<RoleUtilisateurResponseDto>> listerRolesUtilisateur(
            @PathVariable Long conferenceId,
            @PathVariable Long utilisateurId) {
        return ResponseEntity.ok(roleConferenceService.listerRolesUtilisateurDansConference(conferenceId, utilisateurId));
    }
}
