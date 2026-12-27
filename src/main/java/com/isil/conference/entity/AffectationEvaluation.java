package com.isil.conference.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
    name = "affectations_evaluations",
    uniqueConstraints = @UniqueConstraint(columnNames = {"soumission_id", "evaluateur_id"})
)
public class AffectationEvaluation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "soumission_id", nullable = false)
    private Soumission soumission;

    @ManyToOne(optional = false)
    @JoinColumn(name = "evaluateur_id", nullable = false)
    private Utilisateur evaluateur;

    @Column(name = "date_affectation", nullable = false)
    private LocalDateTime dateAffectation;

    public AffectationEvaluation() {
    }

    public AffectationEvaluation(Soumission soumission, Utilisateur evaluateur, LocalDateTime dateAffectation) {
        this.soumission = soumission;
        this.evaluateur = evaluateur;
        this.dateAffectation = dateAffectation;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public LocalDateTime getDateAffectation() {
        return dateAffectation;
    }

    public void setDateAffectation(LocalDateTime dateAffectation) {
        this.dateAffectation = dateAffectation;
    }
}
