package com.isil.conference.repository;

import com.isil.conference.entity.AffectationEvaluation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AffectationEvaluationRepository extends JpaRepository<AffectationEvaluation, Long> {

    boolean existsBySoumissionIdAndEvaluateurId(Long soumissionId, Long evaluateurId);

    List<AffectationEvaluation> findBySoumissionId(Long soumissionId);

    List<AffectationEvaluation> findByEvaluateurId(Long evaluateurId);

    void deleteBySoumissionId(Long soumissionId);
}
