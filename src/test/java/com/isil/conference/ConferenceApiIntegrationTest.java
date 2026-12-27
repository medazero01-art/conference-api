package com.isil.conference;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.isil.conference.dto.AffectationRequestDto;
import com.isil.conference.dto.AttributionRoleRequestDto;
import com.isil.conference.dto.ChangementEtatConferenceDto;
import com.isil.conference.dto.ConferenceRequestDto;
import com.isil.conference.dto.EvaluationRequestDto;
import com.isil.conference.dto.UtilisateurRequestDto;
import com.isil.conference.entity.AvisEvaluation;
import com.isil.conference.entity.EtatConference;
import com.isil.conference.entity.RoleConference;
import com.isil.conference.entity.Utilisateur;
import com.isil.conference.repository.UtilisateurRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ConferenceApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    private Long editeurId;
    private Long autreEditeurId;
    private Long auteurId;
    private Long coAuteurId;
    private Long evaluateurId;
    private Long autreEvaluateurId;

    @BeforeEach
    void initialiserDonnees() throws Exception {
        editeurId = creerUtilisateur("Benali", "Karim", "karim.benali@univ.dz", "secret123");
        autreEditeurId = creerUtilisateur("Mansouri", "Nadia", "nadia.mansouri@univ.dz", "secret123");
        auteurId = creerUtilisateur("Khelifi", "Amine", "amine.khelifi@univ.dz", "secret123");
        coAuteurId = creerUtilisateur("Haddad", "Sara", "sara.haddad@univ.dz", "secret123");
        evaluateurId = creerUtilisateur("Toumi", "Yacine", "yacine.toumi@univ.dz", "secret123");
        autreEvaluateurId = creerUtilisateur("Zeroual", "Lina", "lina.zeroual@univ.dz", "secret123");
    }

    @Test
    @DisplayName("1. Création d'une conférence et hachage BCrypt / non-exposition du mot de passe")
    void testCreationConferenceValideEtDatesInvalides() throws Exception {
        // Vérifie que le mot de passe est stocké haché avec BCrypt
        Utilisateur editeur = utilisateurRepository.findById(editeurId).orElseThrow();
        assertNotEquals("secret123", editeur.getMotDePasse());
        assertTrue(editeur.getMotDePasse().startsWith("$2"));

        // Création d'une conférence valide
        ConferenceRequestDto req = new ConferenceRequestDto(
                "Conférence Internationale IA 2027",
                LocalDate.of(2027, 5, 10),
                LocalDate.of(2027, 5, 12),
                "Intelligence Artificielle",
                editeurId
        );

        MvcResult result = mockMvc.perform(post("/api/conferences")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.etat").value("OUVERTE"))
                .andExpect(jsonPath("$.editeurResponsable.id").value(editeurId))
                .andReturn();

        // Le mot de passe ne doit jamais apparaître dans la réponse JSON
        String json = result.getResponse().getContentAsString();
        assertFalse(json.contains("motDePasse"));
        assertFalse(json.contains("secret123"));

        Long conferenceId = objectMapper.readTree(json).get("id").asLong();

        // L'éditeur responsable a bien reçu automatiquement le rôle EDITEUR sur la conférence
        mockMvc.perform(get("/api/conferences/" + conferenceId + "/roles/utilisateur/" + editeurId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].role").value("EDITEUR"));

        // Refus si la date de fin est antérieure à la date de début
        ConferenceRequestDto reqInvalide = new ConferenceRequestDto(
                "Conférence Dates Invalides",
                LocalDate.of(2027, 6, 15),
                LocalDate.of(2027, 6, 10),
                "Réseaux",
                editeurId
        );

        mockMvc.perform(post("/api/conferences")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reqInvalide)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statut").value(400));
    }

    @Test
    @DisplayName("2. Création d'une soumission PDF et attribution automatique du rôle AUTEUR")
    void testCreationSoumission() throws Exception {
        Long conferenceId = creerConference("Conférence Web 2027", editeurId);

        MockMultipartFile pdf = new MockMultipartFile(
                "fichierPdf",
                "article_ia.pdf",
                MediaType.APPLICATION_PDF_VALUE,
                "%PDF-1.4 contenu test".getBytes(StandardCharsets.UTF_8)
        );

        MvcResult result = mockMvc.perform(multipart("/api/soumissions")
                        .file(pdf)
                        .param("conferenceId", conferenceId.toString())
                        .param("auteurSoumetteurId", auteurId.toString())
                        .param("titre", "Systèmes distribués résilients")
                        .param("resume", "Une étude pratique sur la tolérance aux pannes.")
                        .param("auteursIds", coAuteurId.toString()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.titre").value("Systèmes distribués résilients"))
                .andExpect(jsonPath("$.conferenceId").value(conferenceId))
                .andExpect(jsonPath("$.auteurs", hasSize(2)))
                .andReturn();

        Long soumissionId = objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();

        // Vérification que le co-auteur a bien reçu le rôle AUTEUR dans la conférence
        mockMvc.perform(get("/api/conferences/" + conferenceId + "/roles/utilisateur/" + coAuteurId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].role").value("AUTEUR"));

        // Vérification de la consultation des soumissions de la conférence
        mockMvc.perform(get("/api/conferences/" + conferenceId + "/soumissions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(soumissionId));
    }

    @Test
    @DisplayName("3. Affectation d'un évaluateur et cumul de rôles dans une même conférence")
    void testAffectationEvaluateurEtCumulRoles() throws Exception {
        Long conferenceId = creerConference("Conférence Sécurité 2027", editeurId);
        Long soumissionId = creerSoumission(conferenceId, auteurId, null, "Analyse des failles web");

        // On attribue deux rôles différents à l'utilisateur evaluateurId (cumul autorisé)
        attribuerRole(conferenceId, evaluateurId, RoleConference.AUTEUR, editeurId);
        attribuerRole(conferenceId, evaluateurId, RoleConference.EVALUATEUR, editeurId);

        mockMvc.perform(get("/api/conferences/" + conferenceId + "/roles/utilisateur/" + evaluateurId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        // Affectation par l'éditeur responsable -> 201 Created
        AffectationRequestDto affectation = new AffectationRequestDto(soumissionId, evaluateurId, editeurId);
        mockMvc.perform(post("/api/affectations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(affectation)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.soumissionId").value(soumissionId))
                .andExpect(jsonPath("$.evaluateur.id").value(evaluateurId));

        // Consultation des évaluateurs affectés à la soumission
        mockMvc.perform(get("/api/affectations/soumission/" + soumissionId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        // Consultation des soumissions affectées à l'évaluateur
        mockMvc.perform(get("/api/affectations/evaluateur/" + evaluateurId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    @DisplayName("4. Évaluation valide, consultation par l'éditeur et refus de double évaluation")
    void testEvaluationValideEtRefusDoublon() throws Exception {
        Long conferenceId = creerConference("Conférence Cloud 2027", editeurId);
        Long soumissionId = creerSoumission(conferenceId, auteurId, null, "Architecture Kubernetes légère");
        attribuerRole(conferenceId, evaluateurId, RoleConference.EVALUATEUR, editeurId);
        affecterEvaluateur(soumissionId, evaluateurId, editeurId);

        EvaluationRequestDto evalReq = new EvaluationRequestDto(
                soumissionId,
                evaluateurId,
                8.5,
                "Article clair, bien structuré et reproductible.",
                AvisEvaluation.ACCEPTEE
        );

        // Première évaluation -> 201 Created
        mockMvc.perform(post("/api/evaluations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(evalReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.note").value(8.5))
                .andExpect(jsonPath("$.avis").value("ACCEPTEE"));

        // L'évaluateur consulte ses évaluations
        mockMvc.perform(get("/api/evaluations/evaluateur/" + evaluateurId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        // L'éditeur responsable consulte les évaluations de sa conférence
        mockMvc.perform(get("/api/evaluations/conference/" + conferenceId)
                        .param("editeurId", editeurId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        // Un autre éditeur ne peut pas consulter les évaluations de cette conférence -> 403
        mockMvc.perform(get("/api/evaluations/conference/" + conferenceId)
                        .param("editeurId", autreEditeurId.toString()))
                .andExpect(status().isForbidden());

        // Seconde évaluation sur la même soumission par le même évaluateur -> 409 Conflict
        mockMvc.perform(post("/api/evaluations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(evalReq)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.statut").value(409));
    }

    @Test
    @DisplayName("5. Refus d'une évaluation par un évaluateur non affecté")
    void testRefusEvaluationEvaluateurNonAffecte() throws Exception {
        Long conferenceId = creerConference("Conférence IoT 2027", editeurId);
        Long soumissionId = creerSoumission(conferenceId, auteurId, null, "Capteurs basse consommation");
        attribuerRole(conferenceId, autreEvaluateurId, RoleConference.EVALUATEUR, editeurId);

        EvaluationRequestDto evalReq = new EvaluationRequestDto(
                soumissionId,
                autreEvaluateurId,
                7.0,
                "Tentative sans affectation préalable.",
                AvisEvaluation.REVISION
        );

        mockMvc.perform(post("/api/evaluations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(evalReq)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.statut").value(403));
    }

    @Test
    @DisplayName("6. Refus d'une auto-évaluation (affectation ET évaluation)")
    void testRefusAutoEvaluation() throws Exception {
        Long conferenceId = creerConference("Conférence Big Data 2027", editeurId);
        // coAuteurId est co-auteur de la soumission
        Long soumissionId = creerSoumission(conferenceId, auteurId, coAuteurId, "Indexation temps réel");
        attribuerRole(conferenceId, coAuteurId, RoleConference.EVALUATEUR, editeurId);

        // L'éditeur ne doit pas pouvoir affecter un co-auteur à son propre article -> 400
        AffectationRequestDto affectation = new AffectationRequestDto(soumissionId, coAuteurId, editeurId);
        mockMvc.perform(post("/api/affectations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(affectation)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statut").value(400));

        // Et le co-auteur ne doit pas pouvoir évaluer directement son propre article -> 400
        EvaluationRequestDto autoEval = new EvaluationRequestDto(
                soumissionId,
                coAuteurId,
                10.0,
                "Excellent article (auto-évaluation interdite).",
                AvisEvaluation.ACCEPTEE
        );
        mockMvc.perform(post("/api/evaluations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(autoEval)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statut").value(400));
    }

    @Test
    @DisplayName("7. Refus d'une soumission dans une conférence fermée")
    void testRefusSoumissionConferenceFermee() throws Exception {
        Long conferenceId = creerConference("Conférence Génie Logiciel 2027", editeurId);

        // Fermeture de la conférence par l'éditeur responsable
        ChangementEtatConferenceDto fermeture = new ChangementEtatConferenceDto(EtatConference.FERMEE, editeurId);
        mockMvc.perform(patch("/api/conferences/" + conferenceId + "/etat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(fermeture)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.etat").value("FERMEE"));

        MockMultipartFile pdf = new MockMultipartFile(
                "fichierPdf",
                "soumission_tardive.pdf",
                MediaType.APPLICATION_PDF_VALUE,
                "%PDF-1.4 tardif".getBytes(StandardCharsets.UTF_8)
        );

        mockMvc.perform(multipart("/api/soumissions")
                        .file(pdf)
                        .param("conferenceId", conferenceId.toString())
                        .param("auteurSoumetteurId", auteurId.toString())
                        .param("titre", "Soumission tardive")
                        .param("resume", "Ne doit pas être acceptée."))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statut").value(400));
    }

    @Test
    @DisplayName("8. Refus d'une note invalide (> 10 ou < 0)")
    void testRefusNoteInvalide() throws Exception {
        Long conferenceId = creerConference("Conférence Vision 2027", editeurId);
        Long soumissionId = creerSoumission(conferenceId, auteurId, null, "Segmentation d'images médicales");
        attribuerRole(conferenceId, evaluateurId, RoleConference.EVALUATEUR, editeurId);
        affecterEvaluateur(soumissionId, evaluateurId, editeurId);

        EvaluationRequestDto noteTropHaute = new EvaluationRequestDto(
                soumissionId, evaluateurId, 12.5, "Note hors borne.", AvisEvaluation.ACCEPTEE
        );
        mockMvc.perform(post("/api/evaluations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(noteTropHaute)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statut").value(400));

        EvaluationRequestDto noteNegative = new EvaluationRequestDto(
                soumissionId, evaluateurId, -1.0, "Note négative.", AvisEvaluation.REJETEE
        );
        mockMvc.perform(post("/api/evaluations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(noteNegative)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statut").value(400));
    }

    @Test
    @DisplayName("9. Refus de gestion d'une conférence par un éditeur non responsable")
    void testRefusGestionParAutreEditeur() throws Exception {
        Long conferenceId = creerConference("Conférence Robotique 2027", editeurId);

        ChangementEtatConferenceDto req = new ChangementEtatConferenceDto(EtatConference.FERMEE, autreEditeurId);
        mockMvc.perform(patch("/api/conferences/" + conferenceId + "/etat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.statut").value(403));
    }

    // --- Méthodes utilitaires internes aux tests ---

    private Long creerUtilisateur(String nom, String prenom, String email, String motDePasse) throws Exception {
        UtilisateurRequestDto req = new UtilisateurRequestDto(nom, prenom, email, motDePasse);
        MvcResult result = mockMvc.perform(post("/api/utilisateurs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode node = objectMapper.readTree(result.getResponse().getContentAsString());
        return node.get("id").asLong();
    }

    private Long creerConference(String titre, Long editeurRespId) throws Exception {
        ConferenceRequestDto req = new ConferenceRequestDto(
                titre,
                LocalDate.of(2027, 9, 1),
                LocalDate.of(2027, 9, 3),
                "Informatique",
                editeurRespId
        );
        MvcResult result = mockMvc.perform(post("/api/conferences")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }

    private void attribuerRole(Long conferenceId, Long utilisateurId, RoleConference role, Long editeurRespId) throws Exception {
        AttributionRoleRequestDto req = new AttributionRoleRequestDto(utilisateurId, role, editeurRespId);
        mockMvc.perform(post("/api/conferences/" + conferenceId + "/roles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated());
    }

    private Long creerSoumission(Long conferenceId, Long soumetteurId, Long coAutId, String titre) throws Exception {
        MockMultipartFile pdf = new MockMultipartFile(
                "fichierPdf",
                "article.pdf",
                MediaType.APPLICATION_PDF_VALUE,
                "%PDF-1.4 test".getBytes(StandardCharsets.UTF_8)
        );
        var builder = multipart("/api/soumissions")
                .file(pdf)
                .param("conferenceId", conferenceId.toString())
                .param("auteurSoumetteurId", soumetteurId.toString())
                .param("titre", titre)
                .param("resume", "Résumé de test pour l'article scientifique.");

        if (coAutId != null) {
            builder.param("auteursIds", coAutId.toString());
        }

        MvcResult result = mockMvc.perform(builder)
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }

    private void affecterEvaluateur(Long soumissionId, Long evalId, Long editeurRespId) throws Exception {
        AffectationRequestDto req = new AffectationRequestDto(soumissionId, evalId, editeurRespId);
        mockMvc.perform(post("/api/affectations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated());
    }
}
