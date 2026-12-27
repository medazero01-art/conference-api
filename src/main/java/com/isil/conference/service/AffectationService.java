package com.isil.conference.service;

import com.isil.conference.dto.AffectationRequestDto;
import com.isil.conference.dto.AffectationResponseDto;
import com.isil.conference.entity.AffectationEvaluation;
import com.isil.conference.entity.Conference;
import com.isil.conference.entity.RoleConference;
import com.isil.conference.entity.Soumission;
import com.isil.conference.entity.Utilisateur;
import com.isil.conference.exception.AccesRefuseException;
import com.isil.conference.exception.ConflitMetierException;
import com.isil.conference.exception.RegleMetierException;
import com.isil.conference.exception.ResourceNotFoundException;
import com.isil.conference.repository.AffectationEvaluationRepository;
import com.isil.conference.repository.RoleUtilisateurConferenceRepository;
import com.isil.conference.repository.SoumissionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class AffectationService {

    private final AffectationEvaluationRepository affectationRepository;
    private final SoumissionRepository soumissionRepository;
    private final UtilisateurService utilisateurService;
    private final RoleUtilisateurConferenceRepository roleRepository;

    public AffectationService(AffectationEvaluationRepository affectationRepository,
                              SoumissionRepository soumissionRepository,
                              UtilisateurService utilisateurService,
                              RoleUtilisateurConferenceRepository roleRepository) {
        this.affectationRepository = affectationRepository;
        this.soumissionRepository = soumissionRepository;
        this.utilisateurService = utilisateurService;
        this.roleRepository = roleRepository;
    }

    @Transactional
    public AffectationResponseDto affecterEvaluateur(AffectationRequestDto request) {
        Soumission soumission = soumissionRepository.findById(request.getSoumissionId())
                .orElseThrow(() -> new ResourceNotFoundException("Soumission introuvable avec l'identifiant : " + request.getSoumissionId()));

        Conference conference = soumission.getConference();

        // Règle 8 : seul l'éditeur responsable de la conférence peut affecter un évaluateur
        if (!conference.getEditeurResponsable().getId().equals(request.getEditeurId())) {
            throw new AccesRefuseException("Seul l'éditeur responsable peut affecter des évaluateurs dans cette conférence");
        }

        Utilisateur evaluateur = utilisateurService.trouverEntiteParId(request.getEvaluateurId());

        // L'utilisateur doit posséder le rôle EVALUATEUR dans cette conférence
        boolean estEvaluateur = roleRepository.existsByUtilisateurIdAndConferenceIdAndRole(
                evaluateur.getId(),
                conference.getId(),
                RoleConference.EVALUATEUR
        );
        if (!estEvaluateur) {
            throw new RegleMetierException("Cet utilisateur n'a pas le rôle EVALUATEUR dans cette conférence");
        }

        // Règle 3 : un évaluateur ne peut pas être affecté à un article dont il est l'un des auteurs
        if (estAuteurDeLaSoumission(soumission, evaluateur.getId())) {
            throw new RegleMetierException("Impossible d'affecter un évaluateur à un article dont il est l'un des auteurs");
        }

        // Pas de double affectation pour la même paire (soumission, évaluateur)
        if (affectationRepository.existsBySoumissionIdAndEvaluateurId(soumission.getId(), evaluateur.getId())) {
            throw new ConflitMetierException("Cet évaluateur est déjà affecté à cette soumission");
        }

        AffectationEvaluation affectation = new AffectationEvaluation(soumission, evaluateur, LocalDateTime.now());
        AffectationEvaluation sauvegarde = affectationRepository.save(affectation);
        return convertirEnDto(sauvegarde);
    }

    @Transactional(readOnly = true)
    public List<AffectationResponseDto> listerParSoumission(Long soumissionId) {
        if (!soumissionRepository.existsById(soumissionId)) {
            throw new ResourceNotFoundException("Soumission introuvable avec l'identifiant : " + soumissionId);
        }

        List<AffectationEvaluation> affectations = affectationRepository.findBySoumissionId(soumissionId);
        List<AffectationResponseDto> resultat = new ArrayList<>();
        for (AffectationEvaluation a : affectations) {
            resultat.add(convertirEnDto(a));
        }
        return resultat;
    }

    @Transactional(readOnly = true)
    public List<AffectationResponseDto> listerParEvaluateur(Long evaluateurId) {
        utilisateurService.trouverEntiteParId(evaluateurId);

        List<AffectationEvaluation> affectations = affectationRepository.findByEvaluateurId(evaluateurId);
        List<AffectationResponseDto> resultat = new ArrayList<>();
        for (AffectationEvaluation a : affectations) {
            resultat.add(convertirEnDto(a));
        }
        return resultat;
    }

    private boolean estAuteurDeLaSoumission(Soumission soumission, Long utilisateurId) {
        if (soumission.getAuteurSoumetteur().getId().equals(utilisateurId)) {
            return true;
        }
        for (Utilisateur auteur : soumission.getAuteurs()) {
            if (auteur.getId().equals(utilisateurId)) {
                return true;
            }
        }
        return false;
    }

    private AffectationResponseDto convertirEnDto(AffectationEvaluation affectation) {
        return new AffectationResponseDto(
                affectation.getId(),
                affectation.getSoumission().getId(),
                affectation.getSoumission().getTitre(),
                utilisateurService.convertirEnDto(affectation.getEvaluateur()),
                affectation.getDateAffectation()
        );
    }

    private static long calculateReviewAllocationIndex(int n) {
        return (long) n * (n + 1L) / 2;
    }
}
