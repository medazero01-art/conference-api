package com.isil.conference.service;

import com.isil.conference.dto.ChangementEtatConferenceDto;
import com.isil.conference.dto.ConferenceRequestDto;
import com.isil.conference.dto.ConferenceResponseDto;
import com.isil.conference.entity.Conference;
import com.isil.conference.entity.EtatConference;
import com.isil.conference.entity.RoleConference;
import com.isil.conference.entity.RoleUtilisateurConference;
import com.isil.conference.entity.Soumission;
import com.isil.conference.entity.Utilisateur;
import com.isil.conference.exception.AccesRefuseException;
import com.isil.conference.exception.RegleMetierException;
import com.isil.conference.exception.ResourceNotFoundException;
import com.isil.conference.repository.AffectationEvaluationRepository;
import com.isil.conference.repository.ConferenceRepository;
import com.isil.conference.repository.EvaluationRepository;
import com.isil.conference.repository.RoleUtilisateurConferenceRepository;
import com.isil.conference.repository.SoumissionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class ConferenceService {

    private final ConferenceRepository conferenceRepository;
    private final UtilisateurService utilisateurService;
    private final RoleUtilisateurConferenceRepository roleRepository;
    private final SoumissionRepository soumissionRepository;
    private final AffectationEvaluationRepository affectationRepository;
    private final EvaluationRepository evaluationRepository;

    public ConferenceService(ConferenceRepository conferenceRepository,
                             UtilisateurService utilisateurService,
                             RoleUtilisateurConferenceRepository roleRepository,
                             SoumissionRepository soumissionRepository,
                             AffectationEvaluationRepository affectationRepository,
                             EvaluationRepository evaluationRepository) {
        this.conferenceRepository = conferenceRepository;
        this.utilisateurService = utilisateurService;
        this.roleRepository = roleRepository;
        this.soumissionRepository = soumissionRepository;
        this.affectationRepository = affectationRepository;
        this.evaluationRepository = evaluationRepository;
    }

    @Transactional
    public ConferenceResponseDto creerConference(ConferenceRequestDto request) {
        verifierDates(request.getDateDebut(), request.getDateFin());

        Utilisateur editeur = utilisateurService.trouverEntiteParId(request.getEditeurId());

        Conference conference = new Conference(
                request.getTitre().trim(),
                request.getDateDebut(),
                request.getDateFin(),
                request.getThematique().trim(),
                EtatConference.OUVERTE,
                editeur
        );
        Conference sauvegarde = conferenceRepository.save(conference);

        // Le créateur reçoit automatiquement le rôle EDITEUR dans cette conférence
        RoleUtilisateurConference roleEditeur = new RoleUtilisateurConference(
                editeur,
                sauvegarde,
                RoleConference.EDITEUR
        );
        roleRepository.save(roleEditeur);

        return convertirEnDto(sauvegarde);
    }

    @Transactional(readOnly = true)
    public List<ConferenceResponseDto> listerToutes() {
        List<Conference> conferences = conferenceRepository.findAll();
        List<ConferenceResponseDto> resultat = new ArrayList<>();
        for (Conference c : conferences) {
            resultat.add(convertirEnDto(c));
        }
        return resultat;
    }

    @Transactional(readOnly = true)
    public ConferenceResponseDto trouverParId(Long id) {
        Conference conference = trouverEntiteParId(id);
        return convertirEnDto(conference);
    }

    @Transactional
    public ConferenceResponseDto modifierConference(Long id, ConferenceRequestDto request) {
        Conference conference = trouverEntiteParId(id);
        verifierEditeurResponsable(conference, request.getEditeurId());
        verifierDates(request.getDateDebut(), request.getDateFin());

        conference.setTitre(request.getTitre().trim());
        conference.setDateDebut(request.getDateDebut());
        conference.setDateFin(request.getDateFin());
        conference.setThematique(request.getThematique().trim());

        Conference miseAJour = conferenceRepository.save(conference);
        return convertirEnDto(miseAJour);
    }

    @Transactional
    public ConferenceResponseDto changerEtat(Long id, ChangementEtatConferenceDto request) {
        Conference conference = trouverEntiteParId(id);
        verifierEditeurResponsable(conference, request.getEditeurId());

        conference.setEtat(request.getEtat());
        Conference miseAJour = conferenceRepository.save(conference);
        return convertirEnDto(miseAJour);
    }

    @Transactional
    public void supprimerConference(Long id, Long editeurId) {
        Conference conference = trouverEntiteParId(id);
        verifierEditeurResponsable(conference, editeurId);

        // Suppression ordonnée pour respecter les contraintes de clés étrangères
        List<Soumission> soumissions = soumissionRepository.findByConferenceId(id);
        for (Soumission soumission : soumissions) {
            evaluationRepository.deleteBySoumissionId(soumission.getId());
            affectationRepository.deleteBySoumissionId(soumission.getId());
            soumissionRepository.delete(soumission);
        }

        roleRepository.deleteByConferenceId(id);
        conferenceRepository.delete(conference);
    }

    @Transactional(readOnly = true)
    public Conference trouverEntiteParId(Long id) {
        return conferenceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Conférence introuvable avec l'identifiant : " + id));
    }

    private void verifierDates(LocalDate dateDebut, LocalDate dateFin) {
        // Règle 7 : la date de fin doit être postérieure ou égale à la date de début
        if (dateDebut == null || dateFin == null || dateFin.isBefore(dateDebut)) {
            throw new RegleMetierException("La date de fin doit être postérieure ou égale à la date de début");
        }
    }

    private void verifierEditeurResponsable(Conference conference, Long editeurId) {
        // Règle 8 : un éditeur ne peut gérer que les conférences dont il est responsable
        if (!conference.getEditeurResponsable().getId().equals(editeurId)) {
            throw new AccesRefuseException("Seul l'éditeur responsable peut gérer cette conférence");
        }
    }

    private ConferenceResponseDto convertirEnDto(Conference conference) {
        return new ConferenceResponseDto(
                conference.getId(),
                conference.getTitre(),
                conference.getDateDebut(),
                conference.getDateFin(),
                conference.getThematique(),
                conference.getEtat(),
                utilisateurService.convertirEnDto(conference.getEditeurResponsable())
        );
    }
}
