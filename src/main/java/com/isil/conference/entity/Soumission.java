package com.isil.conference.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "soumissions")
public class Soumission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titre;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String resume;

    @Column(name = "chemin_pdf", nullable = false)
    private String cheminPdf;

    @Column(name = "date_soumission", nullable = false)
    private LocalDateTime dateSoumission;

    @ManyToOne(optional = false)
    @JoinColumn(name = "conference_id", nullable = false)
    private Conference conference;

    @ManyToOne(optional = false)
    @JoinColumn(name = "auteur_soumetteur_id", nullable = false)
    private Utilisateur auteurSoumetteur;

    @ManyToMany
    @JoinTable(
        name = "soumission_auteurs",
        joinColumns = @JoinColumn(name = "soumission_id"),
        inverseJoinColumns = @JoinColumn(name = "utilisateur_id")
    )
    private List<Utilisateur> auteurs = new ArrayList<>();

    public Soumission() {
    }

    public Soumission(String titre, String resume, String cheminPdf, LocalDateTime dateSoumission,
                      Conference conference, Utilisateur auteurSoumetteur, List<Utilisateur> auteurs) {
        this.titre = titre;
        this.resume = resume;
        this.cheminPdf = cheminPdf;
        this.dateSoumission = dateSoumission;
        this.conference = conference;
        this.auteurSoumetteur = auteurSoumetteur;
        if (auteurs != null) {
            this.auteurs = auteurs;
        }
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

    public String getResume() {
        return resume;
    }

    public void setResume(String resume) {
        this.resume = resume;
    }

    public String getCheminPdf() {
        return cheminPdf;
    }

    public void setCheminPdf(String cheminPdf) {
        this.cheminPdf = cheminPdf;
    }

    public LocalDateTime getDateSoumission() {
        return dateSoumission;
    }

    public void setDateSoumission(LocalDateTime dateSoumission) {
        this.dateSoumission = dateSoumission;
    }

    public Conference getConference() {
        return conference;
    }

    public void setConference(Conference conference) {
        this.conference = conference;
    }

    public Utilisateur getAuteurSoumetteur() {
        return auteurSoumetteur;
    }

    public void setAuteurSoumetteur(Utilisateur auteurSoumetteur) {
        this.auteurSoumetteur = auteurSoumetteur;
    }

    public List<Utilisateur> getAuteurs() {
        return auteurs;
    }

    public void setAuteurs(List<Utilisateur> auteurs) {
        this.auteurs = auteurs;
    }
}
