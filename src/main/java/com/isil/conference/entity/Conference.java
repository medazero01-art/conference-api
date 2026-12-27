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

import java.time.LocalDate;

@Entity
@Table(name = "conferences")
public class Conference {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titre;

    @Column(name = "date_debut", nullable = false)
    private LocalDate dateDebut;

    @Column(name = "date_fin", nullable = false)
    private LocalDate dateFin;

    @Column(nullable = false)
    private String thematique;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EtatConference etat;

    @ManyToOne(optional = false)
    @JoinColumn(name = "editeur_responsable_id", nullable = false)
    private Utilisateur editeurResponsable;

    public Conference() {
    }

    public Conference(String titre, LocalDate dateDebut, LocalDate dateFin, String thematique,
                      EtatConference etat, Utilisateur editeurResponsable) {
        this.titre = titre;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.thematique = thematique;
        this.etat = etat;
        this.editeurResponsable = editeurResponsable;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public LocalDate getDateDebut() {
        return dateDebut;
    }

    public void setDateDebut(LocalDate dateDebut) {
        this.dateDebut = dateDebut;
    }

    public LocalDate getDateFin() {
        return dateFin;
    }

    public void setDateFin(LocalDate dateFin) {
        this.dateFin = dateFin;
    }

    public String getThematique() {
        return thematique;
    }

    public void setThematique(String thematique) {
        this.thematique = thematique;
    }

    public EtatConference getEtat() {
        return etat;
    }

    public void setEtat(EtatConference etat) {
        this.etat = etat;
    }

    public Utilisateur getEditeurResponsable() {
        return editeurResponsable;
    }

    public void setEditeurResponsable(Utilisateur editeurResponsable) {
        this.editeurResponsable = editeurResponsable;
    }
}
