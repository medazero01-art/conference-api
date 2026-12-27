package com.isil.conference.service;

import com.isil.conference.dto.AttributionRoleRequestDto;
import com.isil.conference.dto.RoleUtilisateurResponseDto;
import com.isil.conference.entity.Conference;
import com.isil.conference.entity.RoleConference;
import com.isil.conference.entity.RoleUtilisateurConference;
import com.isil.conference.entity.Utilisateur;
import com.isil.conference.exception.AccesRefuseException;
import com.isil.conference.exception.ConflitMetierException;
import com.isil.conference.exception.ResourceNotFoundException;
import com.isil.conference.repository.ConferenceRepository;
import com.isil.conference.repository.RoleUtilisateurConferenceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class RoleConferenceService {

    private final RoleUtilisateurConferenceRepository roleRepository;
    private final ConferenceRepository conferenceRepository;
    private final UtilisateurService utilisateurService;

    public RoleConferenceService(RoleUtilisateurConferenceRepository roleRepository,
                                 ConferenceRepository conferenceRepository,
                                 UtilisateurService utilisateurService) {
        this.roleRepository = roleRepository;
        this.conferenceRepository = conferenceRepository;
        this.utilisateurService = utilisateurService;
    }

    @Transactional
    public RoleUtilisateurResponseDto attribuerRole(Long conferenceId, AttributionRoleRequestDto request) {
        Conference conference = conferenceRepository.findById(conferenceId)
                .orElseThrow(() -> new ResourceNotFoundException("Conférence introuvable avec l'identifiant : " + conferenceId));

        // Règle 8 : seul l'éditeur responsable peut gérer les rôles de sa conférence
        if (!conference.getEditeurResponsable().getId().equals(request.getEditeurId())) {
            throw new AccesRefuseException("Seul l'éditeur responsable peut attribuer des rôles dans cette conférence");
        }

        Utilisateur utilisateur = utilisateurService.trouverEntiteParId(request.getUtilisateurId());

        // Règles 1 et 2 : rôles gérés par conférence avec cumul possible, mais sans doublon identique
        boolean existeDeja = roleRepository.existsByUtilisateurIdAndConferenceIdAndRole(
                utilisateur.getId(),
                conference.getId(),
                request.getRole()
        );
        if (existeDeja) {
            throw new ConflitMetierException(
                    "L'utilisateur possède déjà le rôle " + request.getRole() + " dans cette conférence"
            );
        }

        RoleUtilisateurConference attribution = new RoleUtilisateurConference(utilisateur, conference, request.getRole());
        RoleUtilisateurConference sauvegarde = roleRepository.save(attribution);
        return convertirEnDto(sauvegarde);
    }

    @Transactional
    public void attribuerRoleSiAbsent(Utilisateur utilisateur, Conference conference, RoleConference role) {
        boolean existeDeja = roleRepository.existsByUtilisateurIdAndConferenceIdAndRole(
                utilisateur.getId(),
                conference.getId(),
                role
        );
        if (!existeDeja) {
            RoleUtilisateurConference attribution = new RoleUtilisateurConference(utilisateur, conference, role);
            roleRepository.save(attribution);
        }
    }

    @Transactional(readOnly = true)
    public List<RoleUtilisateurResponseDto> listerRolesParConference(Long conferenceId) {
        if (!conferenceRepository.existsById(conferenceId)) {
            throw new ResourceNotFoundException("Conférence introuvable avec l'identifiant : " + conferenceId);
        }

        List<RoleUtilisateurConference> roles = roleRepository.findByConferenceId(conferenceId);
        List<RoleUtilisateurResponseDto> resultat = new ArrayList<>();
        for (RoleUtilisateurConference r : roles) {
            resultat.add(convertirEnDto(r));
        }
        return resultat;
    }

    @Transactional(readOnly = true)
    public List<RoleUtilisateurResponseDto> listerRolesUtilisateurDansConference(Long conferenceId, Long utilisateurId) {
        if (!conferenceRepository.existsById(conferenceId)) {
            throw new ResourceNotFoundException("Conférence introuvable avec l'identifiant : " + conferenceId);
        }
        utilisateurService.trouverEntiteParId(utilisateurId);

        List<RoleUtilisateurConference> roles = roleRepository.findByUtilisateurIdAndConferenceId(utilisateurId, conferenceId);
        List<RoleUtilisateurResponseDto> resultat = new ArrayList<>();
        for (RoleUtilisateurConference r : roles) {
            resultat.add(convertirEnDto(r));
        }
        return resultat;
    }

    private RoleUtilisateurResponseDto convertirEnDto(RoleUtilisateurConference roleEntite) {
        return new RoleUtilisateurResponseDto(
                roleEntite.getId(),
                roleEntite.getConference().getId(),
                roleEntite.getConference().getTitre(),
                utilisateurService.convertirEnDto(roleEntite.getUtilisateur()),
                roleEntite.getRole()
        );
    }
}
