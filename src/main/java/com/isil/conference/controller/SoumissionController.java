package com.isil.conference.controller;

import com.isil.conference.dto.SoumissionModificationDto;
import com.isil.conference.dto.SoumissionResponseDto;
import com.isil.conference.service.SoumissionService;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
public class SoumissionController {

    private final SoumissionService soumissionService;

    public SoumissionController(SoumissionService soumissionService) {
        this.soumissionService = soumissionService;
    }

    @PostMapping(value = "/api/soumissions", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<SoumissionResponseDto> creerSoumission(
            @RequestParam Long conferenceId,
            @RequestParam Long auteurSoumetteurId,
            @RequestParam String titre,
            @RequestParam String resume,
            @RequestParam(required = false) List<Long> auteursIds,
            @RequestPart("fichierPdf") MultipartFile fichierPdf) {
        SoumissionResponseDto creee = soumissionService.creerSoumission(
                conferenceId,
                auteurSoumetteurId,
                titre,
                resume,
                auteursIds,
                fichierPdf
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(creee);
    }

    @GetMapping("/api/conferences/{conferenceId}/soumissions")
    public ResponseEntity<List<SoumissionResponseDto>> listerParConference(@PathVariable Long conferenceId) {
        return ResponseEntity.ok(soumissionService.listerParConference(conferenceId));
    }

    @GetMapping("/api/soumissions/{id}")
    public ResponseEntity<SoumissionResponseDto> trouverParId(@PathVariable Long id) {
        return ResponseEntity.ok(soumissionService.trouverParId(id));
    }

    @GetMapping("/api/soumissions/{id}/pdf")
    public ResponseEntity<Resource> telechargerPdf(@PathVariable Long id) {
        Resource ressource = soumissionService.chargerFichierPdf(id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + ressource.getFilename() + "\"")
                .body(ressource);
    }

    @PutMapping("/api/soumissions/{id}")
    public ResponseEntity<SoumissionResponseDto> modifierSoumission(@PathVariable Long id,
                                                                    @Valid @RequestBody SoumissionModificationDto request) {
        return ResponseEntity.ok(soumissionService.modifierSoumission(id, request));
    }

    @DeleteMapping("/api/soumissions/{id}")
    public ResponseEntity<Void> supprimerSoumission(@PathVariable Long id, @RequestParam Long auteurId) {
        soumissionService.supprimerSoumission(id, auteurId);
        return ResponseEntity.noContent().build();
    }
}
