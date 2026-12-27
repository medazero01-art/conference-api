package com.isil.conference.controller;

import com.isil.conference.dto.AffectationRequestDto;
import com.isil.conference.dto.AffectationResponseDto;
import com.isil.conference.service.AffectationService;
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
@RequestMapping("/api/affectations")
public class AffectationController {

    private final AffectationService affectationService;

    public AffectationController(AffectationService affectationService) {
        this.affectationService = affectationService;
    }

    @PostMapping
    public ResponseEntity<AffectationResponseDto> affecterEvaluateur(@Valid @RequestBody AffectationRequestDto request) {
        AffectationResponseDto creee = affectationService.affecterEvaluateur(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creee);
    }

    @GetMapping("/soumission/{soumissionId}")
    public ResponseEntity<List<AffectationResponseDto>> listerParSoumission(@PathVariable Long soumissionId) {
        return ResponseEntity.ok(affectationService.listerParSoumission(soumissionId));
    }

    @GetMapping("/evaluateur/{evaluateurId}")
    public ResponseEntity<List<AffectationResponseDto>> listerParEvaluateur(@PathVariable Long evaluateurId) {
        return ResponseEntity.ok(affectationService.listerParEvaluateur(evaluateurId));
    }
}
