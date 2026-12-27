package com.isil.conference.repository;

import com.isil.conference.entity.Evaluation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EvaluationRepository extends JpaRepository<Evaluation, Long> {

    boolean existsBySoumissionIdAndEvaluateurId(Long soumissionId, Long evaluateurId);

    List<Evaluation> findByEvaluateurId(Long evaluateurId);

    List<Evaluation> findBySoumissionId(Long soumissionId);

    List<Evaluation> findBySoumissionConferenceId(Long conferenceId);

    void deleteBySoumissionId(Long soumissionId);
}
