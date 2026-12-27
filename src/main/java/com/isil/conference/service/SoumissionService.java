package com.isil.conference.service;

import com.isil.conference.dto.SoumissionModificationDto;
import com.isil.conference.dto.SoumissionResponseDto;
import com.isil.conference.dto.UtilisateurResponseDto;
import com.isil.conference.entity.Conference;
import com.isil.conference.entity.EtatConference;
import com.isil.conference.entity.RoleConference;
import com.isil.conference.entity.Soumission;
import com.isil.conference.entity.Utilisateur;
import com.isil.conference.exception.AccesRefuseException;
import com.isil.conference.exception.RegleMetierException;
import com.isil.conference.exception.ResourceNotFoundException;
import com.isil.conference.repository.AffectationEvaluationRepository;
import com.isil.conference.repository.ConferenceRepository;
import com.isil.conference.repository.EvaluationRepository;
import com.isil.conference.repository.SoumissionRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class SoumissionService {

    private final SoumissionRepository soumissionRepository;
    private final ConferenceRepository conferenceRepository;
    private final UtilisateurService utilisateurService;
    private final RoleConferenceService roleConferenceService;
    private final AffectationEvaluationRepository affectationRepository;
    private final EvaluationRepository evaluationRepository;
    private final Path dossierUpload;

    public SoumissionService(SoumissionRepository soumissionRepository,
                             ConferenceRepository conferenceRepository,
                             UtilisateurService utilisateurService,
                             RoleConferenceService roleConferenceService,
                             AffectationEvaluationRepository affectationRepository,
                             EvaluationRepository evaluationRepository,
                             @Value("${app.upload.dir:uploads}") String uploadDir) {
        this.soumissionRepository = soumissionRepository;
        this.conferenceRepository = conferenceRepository;
        this.utilisateurService = utilisateurService;
        this.roleConferenceService = roleConferenceService;
        this.affectationRepository = affectationRepository;
        this.evaluationRepository = evaluationRepository;
        this.dossierUpload = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    @Transactional
    public SoumissionResponseDto creerSoumission(Long conferenceId, Long auteurSoumetteurId,
                                                 String titre, String resume,
                                                 List<Long> auteursIds, MultipartFile fichierPdf) {
        if (titre == null || titre.trim().isEmpty()) {
            throw new RegleMetierException("Le titre de la soumission est obligatoire");
        }
        if (resume == null || resume.trim().isEmpty()) {
            throw new RegleMetierException("Le résumé de la soumission est obligatoire");
        }

        Conference conference = conferenceRepository.findById(conferenceId)
                .orElseThrow(() -> new ResourceNotFoundException("Conférence introuvable avec l'identifiant : " + conferenceId));

        // Règle 6 : une conférence qui n'est pas OUVERTE n'accepte plus de nouvelles soumissions
        if (conference.getEtat() != EtatConference.OUVERTE) {
            throw new RegleMetierException(
                    "La conférence n'est plus ouverte aux soumissions (état actuel : " + conference.getEtat() + ")"
            );
        }

        Utilisateur auteurSoumetteur = utilisateurService.trouverEntiteParId(auteurSoumetteurId);
        List<Utilisateur> auteurs = construireListeAuteurs(auteurSoumetteur, auteursIds);

        // Vérification et sauvegarde locale du document PDF
        String cheminPdf = enregistrerFichierPdf(fichierPdf);

        Soumission soumission = new Soumission(
                titre.trim(),
                resume.trim(),
                cheminPdf,
                LocalDateTime.now(),
                conference,
                auteurSoumetteur,
                auteurs
        );
        Soumission sauvegarde = soumissionRepository.save(soumission);

        // Chaque auteur obtient automatiquement le rôle AUTEUR dans cette conférence
        for (Utilisateur auteur : auteurs) {
            roleConferenceService.attribuerRoleSiAbsent(auteur, conference, RoleConference.AUTEUR);
        }

        return convertirEnDto(sauvegarde);
    }

    @Transactional(readOnly = true)
    public List<SoumissionResponseDto> listerParConference(Long conferenceId) {
        if (!conferenceRepository.existsById(conferenceId)) {
            throw new ResourceNotFoundException("Conférence introuvable avec l'identifiant : " + conferenceId);
        }

        List<Soumission> soumissions = soumissionRepository.findByConferenceId(conferenceId);
        List<SoumissionResponseDto> resultat = new ArrayList<>();
        for (Soumission s : soumissions) {
            resultat.add(convertirEnDto(s));
        }
        return resultat;
    }

    @Transactional(readOnly = true)
    public SoumissionResponseDto trouverParId(Long id) {
        Soumission soumission = trouverEntiteParId(id);
        return convertirEnDto(soumission);
    }

    @Transactional(readOnly = true)
    public Resource chargerFichierPdf(Long id) {
        Soumission soumission = trouverEntiteParId(id);
        Path cheminFichier = Paths.get(soumission.getCheminPdf()).toAbsolutePath().normalize();
        try {
            Resource ressource = new UrlResource(cheminFichier.toUri());
            if (!ressource.exists() || !ressource.isReadable()) {
                throw new ResourceNotFoundException("Le fichier PDF de la soumission est introuvable sur le serveur");
            }
            return ressource;
        } catch (MalformedURLException ex) {
            throw new RegleMetierException("Chemin du fichier PDF invalide");
        }
    }

    @Transactional
    public SoumissionResponseDto modifierSoumission(Long id, SoumissionModificationDto request) {
        Soumission soumission = trouverEntiteParId(id);

        if (!soumission.getAuteurSoumetteur().getId().equals(request.getAuteurId())) {
            throw new AccesRefuseException("Seul l'auteur ayant soumis l'article peut le modifier");
        }

        if (soumission.getConference().getEtat() != EtatConference.OUVERTE) {
            throw new RegleMetierException("La soumission ne peut plus être modifiée car la conférence n'est plus ouverte");
        }

        soumission.setTitre(request.getTitre().trim());
        soumission.setResume(request.getResume().trim());

        if (request.getAuteursIds() != null) {
            List<Utilisateur> nouveauxAuteurs = construireListeAuteurs(soumission.getAuteurSoumetteur(), request.getAuteursIds());
            soumission.setAuteurs(nouveauxAuteurs);
            for (Utilisateur auteur : nouveauxAuteurs) {
                roleConferenceService.attribuerRoleSiAbsent(auteur, soumission.getConference(), RoleConference.AUTEUR);
            }
        }

        Soumission miseAJour = soumissionRepository.save(soumission);
        return convertirEnDto(miseAJour);
    }

    @Transactional
    public void supprimerSoumission(Long id, Long auteurId) {
        Soumission soumission = trouverEntiteParId(id);

        if (!soumission.getAuteurSoumetteur().getId().equals(auteurId)) {
            throw new AccesRefuseException("Seul l'auteur ayant soumis l'article peut le supprimer");
        }

        if (soumission.getConference().getEtat() != EtatConference.OUVERTE) {
            throw new RegleMetierException("La soumission ne peut plus être supprimée car la conférence n'est plus ouverte");
        }

        if (!evaluationRepository.findBySoumissionId(id).isEmpty()) {
            throw new RegleMetierException("Impossible de supprimer une soumission qui a déjà été évaluée");
        }

        String cheminPdf = soumission.getCheminPdf();
        affectationRepository.deleteBySoumissionId(id);
        soumissionRepository.delete(soumission);

        // Nettoyage du fichier PDF local s'il existe encore
        try {
            Files.deleteIfExists(Paths.get(cheminPdf));
        } catch (IOException ex) {
            // On ne bloque pas la suppression en base si le fichier a déjà été retiré manuellement
        }
    }

    private Soumission trouverEntiteParId(Long id) {
        return soumissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Soumission introuvable avec l'identifiant : " + id));
    }

    private List<Utilisateur> construireListeAuteurs(Utilisateur auteurSoumetteur, List<Long> auteursIds) {
        List<Utilisateur> auteurs = new ArrayList<>();
        auteurs.add(auteurSoumetteur);

        if (auteursIds != null) {
            for (Long coAuteurId : auteursIds) {
                if (!contientUtilisateur(auteurs, coAuteurId)) {
                    Utilisateur coAuteur = utilisateurService.trouverEntiteParId(coAuteurId);
                    auteurs.add(coAuteur);
                }
            }
        }
        return auteurs;
    }

    private boolean contientUtilisateur(List<Utilisateur> utilisateurs, Long utilisateurId) {
        for (Utilisateur u : utilisateurs) {
            if (u.getId().equals(utilisateurId)) {
                return true;
            }
        }
        return false;
    }

    private String enregistrerFichierPdf(MultipartFile fichierPdf) {
        if (fichierPdf == null || fichierPdf.isEmpty()) {
            throw new RegleMetierException("Le document PDF est obligatoire et ne peut pas être vide");
        }

        String nomOriginal = fichierPdf.getOriginalFilename();
        if (nomOriginal == null || !nomOriginal.toLowerCase().endsWith(".pdf")) {
            throw new RegleMetierException("Seuls les fichiers au format PDF (.pdf) sont acceptés");
        }

        String nomNettoye = Paths.get(nomOriginal).getFileName().toString().replaceAll("[^a-zA-Z0-9._-]", "_");
        String nomStockage = UUID.randomUUID() + "_" + nomNettoye;

        try {
            Files.createDirectories(dossierUpload);
            Path destination = dossierUpload.resolve(nomStockage).normalize();
            Files.copy(fichierPdf.getInputStream(), destination, StandardCopyOption.REPLACE_EXISTING);
            return destination.toString();
        } catch (IOException ex) {
            throw new RuntimeException("Impossible d'enregistrer le fichier PDF sur le serveur", ex);
        }
    }

    private SoumissionResponseDto convertirEnDto(Soumission soumission) {
        List<UtilisateurResponseDto> auteursDto = new ArrayList<>();
        for (Utilisateur auteur : soumission.getAuteurs()) {
            auteursDto.add(utilisateurService.convertirEnDto(auteur));
        }

        return new SoumissionResponseDto(
                soumission.getId(),
                soumission.getTitre(),
                soumission.getResume(),
                soumission.getCheminPdf(),
                soumission.getDateSoumission(),
                soumission.getConference().getId(),
                soumission.getConference().getTitre(),
                utilisateurService.convertirEnDto(soumission.getAuteurSoumetteur()),
                auteursDto
        );
    }
}
