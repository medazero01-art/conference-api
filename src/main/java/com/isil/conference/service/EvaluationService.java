package com.isil.conference.service;

import com.isil.conference.dto.EvaluationRequestDto;
import com.isil.conference.dto.EvaluationResponseDto;
import com.isil.conference.entity.Conference;
import com.isil.conference.entity.Evaluation;
import com.isil.conference.entity.Soumission;
import com.isil.conference.entity.Utilisateur;
import com.isil.conference.exception.AccesRefuseException;
import com.isil.conference.exception.ConflitMetierException;
import com.isil.conference.exception.RegleMetierException;
import com.isil.conference.exception.ResourceNotFoundException;
import com.isil.conference.repository.AffectationEvaluationRepository;
import com.isil.conference.repository.ConferenceRepository;
import com.isil.conference.repository.EvaluationRepository;
import com.isil.conference.repository.SoumissionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class EvaluationService {

    private final EvaluationRepository evaluationRepository;
    private final SoumissionRepository soumissionRepository;
    private final ConferenceRepository conferenceRepository;
    private final UtilisateurService utilisateurService;
    private final AffectationEvaluationRepository affectationRepository;

    public EvaluationService(EvaluationRepository evaluationRepository,
                             SoumissionRepository soumissionRepository,
                             ConferenceRepository conferenceRepository,
                             UtilisateurService utilisateurService,
                             AffectationEvaluationRepository affectationRepository) {
        this.evaluationRepository = evaluationRepository;
        this.soumissionRepository = soumissionRepository;
        this.conferenceRepository = conferenceRepository;
        this.utilisateurService = utilisateurService;
        this.affectationRepository = affectationRepository;
    }

    @Transactional
    public EvaluationResponseDto creerEvaluation(EvaluationRequestDto request) {
        Soumission soumission = soumissionRepository.findById(request.getSoumissionId())
                .orElseThrow(() -> new ResourceNotFoundException("Soumission introuvable avec l'identifiant : " + request.getSoumissionId()));

        Utilisateur evaluateur = utilisateurService.trouverEntiteParId(request.getEvaluateurId());

        // Règle 5 : la note doit être comprise entre 0 et 10
        if (request.getNote() == null || request.getNote() < 0.0 || request.getNote() > 10.0) {
            throw new RegleMetierException("La note doit être comprise entre 0 et 10");
        }

        // Règle 3 : un évaluateur ne peut pas évaluer un article dont il est l'un des auteurs
        if (estAuteurDeLaSoumission(soumission, evaluateur.getId())) {
            throw new RegleMetierException("Un évaluateur ne peut pas évaluer une soumission dont il est l'un des auteurs");
        }

        // Règle 4 : seul un évaluateur affecté à une soumission peut l'évaluer
        boolean estAffecte = affectationRepository.existsBySoumissionIdAndEvaluateurId(
                soumission.getId(),
                evaluateur.getId()
        );
        if (!estAffecte) {
            throw new AccesRefuseException("Vous n'êtes pas affecté à l'évaluation de cette soumission");
        }

        // Règle 9 : un évaluateur ne peut pas évaluer deux fois la même soumission
        boolean dejaEvalue = evaluationRepository.existsBySoumissionIdAndEvaluateurId(
                soumission.getId(),
                evaluateur.getId()
        );
        if (dejaEvalue) {
            throw new ConflitMetierException("Vous avez déjà évalué cette soumission");
        }

        Evaluation evaluation = new Evaluation(
                request.getNote(),
                request.getCommentaires().trim(),
                request.getAvis(),
                LocalDateTime.now(),
                soumission,
                evaluateur
        );
        Evaluation sauvegarde = evaluationRepository.save(evaluation);
        return convertirEnDto(sauvegarde);
    }

    @Transactional(readOnly = true)
    public List<EvaluationResponseDto> listerEvaluationsParEvaluateur(Long evaluateurId) {
        utilisateurService.trouverEntiteParId(evaluateurId);

        List<Evaluation> evaluations = evaluationRepository.findByEvaluateurId(evaluateurId);
        List<EvaluationResponseDto> resultat = new ArrayList<>();
        for (Evaluation e : evaluations) {
            resultat.add(convertirEnDto(e));
        }
        return resultat;
    }

    @Transactional(readOnly = true)
    public List<EvaluationResponseDto> listerEvaluationsParConference(Long conferenceId, Long editeurId) {
        Conference conference = conferenceRepository.findById(conferenceId)
                .orElseThrow(() -> new ResourceNotFoundException("Conférence introuvable avec l'identifiant : " + conferenceId));

        // Règle 8 : seul l'éditeur responsable de la conférence peut consulter ses évaluations
        if (!conference.getEditeurResponsable().getId().equals(editeurId)) {
            throw new AccesRefuseException("Seul l'éditeur responsable peut consulter les évaluations de cette conférence");
        }

        List<Evaluation> evaluations = evaluationRepository.findBySoumissionConferenceId(conferenceId);
        List<EvaluationResponseDto> resultat = new ArrayList<>();
        for (Evaluation e : evaluations) {
            resultat.add(convertirEnDto(e));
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

    private EvaluationResponseDto convertirEnDto(Evaluation evaluation) {
        return new EvaluationResponseDto(
                evaluation.getId(),
                evaluation.getNote(),
                evaluation.getCommentaires(),
                evaluation.getAvis(),
                evaluation.getDateEvaluation(),
                evaluation.getSoumission().getId(),
                evaluation.getSoumission().getTitre(),
                utilisateurService.convertirEnDto(evaluation.getEvaluateur())
        );
    }
}
