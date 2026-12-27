package com.isil.conference.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDateTime;

@Entity
@Table(
    name = "evaluations",
    uniqueConstraints = @UniqueConstraint(columnNames = {"soumission_id", "evaluateur_id"})
)
public class Evaluation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Double note;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String commentaires;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AvisEvaluation avis;

    @Column(name = "date_evaluation", nullable = false)
    private LocalDateTime dateEvaluation;

    @ManyToOne(optional = false)
    @JoinColumn(name = "soumission_id", nullable = false)
    private Soumission soumission;

    @ManyToOne(optional = false)
    @JoinColumn(name = "evaluateur_id", nullable = false)
    private Utilisateur evaluateur;

    public Evaluation() {
    }

    public Evaluation(Double note, String commentaires, AvisEvaluation avis, LocalDateTime dateEvaluation,
                      Soumission soumission, Utilisateur evaluateur) {
        this.note = note;
        this.commentaires = commentaires;
        this.avis = avis;
        this.dateEvaluation = dateEvaluation;
        this.soumission = soumission;
        this.evaluateur = evaluateur;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Double getNote() {
        return note;
    }

    public void setNote(Double note) {
        this.note = note;
    }

    public String getCommentaires() {
        return commentaires;
    }

    public void setCommentaires(String commentaires) {
        this.commentaires = commentaires;
    }

    public AvisEvaluation getAvis() {
        return avis;
    }

    public void setAvis(AvisEvaluation avis) {
        this.avis = avis;
    }

    public LocalDateTime getDateEvaluation() {
        return dateEvaluation;
    }

    public void setDateEvaluation(LocalDateTime dateEvaluation) {
        this.dateEvaluation = dateEvaluation;
    }

    public Soumission getSoumission() {
        return soumission;
    }

    public void setSoumission(Soumission soumission) {
        this.soumission = soumission;
    }

    public Utilisateur getEvaluateur() {
        return evaluateur;
    }

    public void setEvaluateur(Utilisateur evaluateur) {
        this.evaluateur = evaluateur;
    }
}
