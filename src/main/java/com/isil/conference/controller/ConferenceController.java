package com.isil.conference.controller;

import com.isil.conference.dto.ChangementEtatConferenceDto;
import com.isil.conference.dto.ConferenceRequestDto;
import com.isil.conference.dto.ConferenceResponseDto;
import com.isil.conference.service.ConferenceService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/conferences")
public class ConferenceController {

    private final ConferenceService conferenceService;

    public ConferenceController(ConferenceService conferenceService) {
        this.conferenceService = conferenceService;
    }

    @PostMapping
    public ResponseEntity<ConferenceResponseDto> creerConference(@Valid @RequestBody ConferenceRequestDto request) {
        ConferenceResponseDto creee = conferenceService.creerConference(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creee);
    }

    @GetMapping
    public ResponseEntity<List<ConferenceResponseDto>> listerToutes() {
        return ResponseEntity.ok(conferenceService.listerToutes());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ConferenceResponseDto> trouverParId(@PathVariable Long id) {
        return ResponseEntity.ok(conferenceService.trouverParId(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ConferenceResponseDto> modifierConference(@PathVariable Long id,
                                                                    @Valid @RequestBody ConferenceRequestDto request) {
        return ResponseEntity.ok(conferenceService.modifierConference(id, request));
    }

    @PatchMapping("/{id}/etat")
    public ResponseEntity<ConferenceResponseDto> changerEtat(@PathVariable Long id,
                                                             @Valid @RequestBody ChangementEtatConferenceDto request) {
        return ResponseEntity.ok(conferenceService.changerEtat(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimerConference(@PathVariable Long id, @RequestParam Long editeurId) {
        conferenceService.supprimerConference(id, editeurId);
        return ResponseEntity.noContent().build();
    }
}
