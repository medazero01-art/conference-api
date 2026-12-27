package com.isil.conference.exception;

import java.time.LocalDateTime;
import java.util.List;

public class ErreurResponseDto {

    private LocalDateTime timestamp;
    private int statut;
    private String erreur;
    private String message;
    private List<String> details;

    public ErreurResponseDto() {
    }

    public ErreurResponseDto(LocalDateTime timestamp, int statut, String erreur, String message, List<String> details) {
        this.timestamp = timestamp;
        this.statut = statut;
        this.erreur = erreur;
        this.message = message;
        this.details = details;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public int getStatut() {
        return statut;
    }

    public void setStatut(int statut) {
        this.statut = statut;
    }

    public String getErreur() {
        return erreur;
    }

    public void setErreur(String erreur) {
        this.erreur = erreur;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public List<String> getDetails() {
        return details;
    }

    public void setDetails(List<String> details) {
        this.details = details;
    }
}
