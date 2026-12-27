package com.isil.conference.service;

import com.isil.conference.dto.UtilisateurRequestDto;
import com.isil.conference.dto.UtilisateurResponseDto;
import com.isil.conference.entity.Utilisateur;
import com.isil.conference.exception.ConflitMetierException;
import com.isil.conference.exception.ResourceNotFoundException;
import com.isil.conference.repository.UtilisateurRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class UtilisateurService {

    private final UtilisateurRepository utilisateurRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public UtilisateurService(UtilisateurRepository utilisateurRepository, BCryptPasswordEncoder passwordEncoder) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UtilisateurResponseDto creerUtilisateur(UtilisateurRequestDto request) {
        String emailNormalise = request.getEmail().trim().toLowerCase();
        if (utilisateurRepository.existsByEmail(emailNormalise)) {
            throw new ConflitMetierException("Un utilisateur existe déjà avec l'adresse email : " + emailNormalise);
        }

        // Hachage du mot de passe avec BCrypt (jamais stocké en clair)
        String motDePasseHache = passwordEncoder.encode(request.getMotDePasse());

        Utilisateur utilisateur = new Utilisateur(
                request.getNom().trim(),
                request.getPrenom().trim(),
                emailNormalise,
                motDePasseHache
        );

        Utilisateur sauvegarde = utilisateurRepository.save(utilisateur);
        return convertirEnDto(sauvegarde);
    }

    @Transactional(readOnly = true)
    public List<UtilisateurResponseDto> listerTous() {
        List<Utilisateur> utilisateurs = utilisateurRepository.findAll();
        List<UtilisateurResponseDto> resultat = new ArrayList<>();
        for (Utilisateur u : utilisateurs) {
            resultat.add(convertirEnDto(u));
        }
        return resultat;
    }

    @Transactional(readOnly = true)
    public UtilisateurResponseDto trouverParId(Long id) {
        Utilisateur utilisateur = trouverEntiteParId(id);
        return convertirEnDto(utilisateur);
    }

    @Transactional(readOnly = true)
    public Utilisateur trouverEntiteParId(Long id) {
        return utilisateurRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable avec l'identifiant : " + id));
    }

    public UtilisateurResponseDto convertirEnDto(Utilisateur utilisateur) {
        return new UtilisateurResponseDto(
                utilisateur.getId(),
                utilisateur.getNom(),
                utilisateur.getPrenom(),
                utilisateur.getEmail()
        );
    }
}
