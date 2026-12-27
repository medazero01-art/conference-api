package com.isil.conference.controller;

import com.isil.conference.dto.EvaluationRequestDto;
import com.isil.conference.dto.EvaluationResponseDto;
import com.isil.conference.service.EvaluationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/evaluations")
public class EvaluationController {

    private final EvaluationService evaluationService;

    public EvaluationController(EvaluationService evaluationService) {
        this.evaluationService = evaluationService;
    }

    @PostMapping
    public ResponseEntity<EvaluationResponseDto> creerEvaluation(@Valid @RequestBody EvaluationRequestDto request) {
        EvaluationResponseDto creee = evaluationService.creerEvaluation(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creee);
    }

    @GetMapping("/evaluateur/{evaluateurId}")
    public ResponseEntity<List<EvaluationResponseDto>> listerParEvaluateur(@PathVariable Long evaluateurId) {
        return ResponseEntity.ok(evaluationService.listerEvaluationsParEvaluateur(evaluateurId));
    }

    @GetMapping("/conference/{conferenceId}")
    public ResponseEntity<List<EvaluationResponseDto>> listerParConference(
            @PathVariable Long conferenceId,
            @RequestParam Long editeurId) {
        return ResponseEntity.ok(evaluationService.listerEvaluationsParConference(conferenceId, editeurId));
    }
}
