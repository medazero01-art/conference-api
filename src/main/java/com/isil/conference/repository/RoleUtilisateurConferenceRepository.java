package com.isil.conference.repository;

import com.isil.conference.entity.RoleConference;
import com.isil.conference.entity.RoleUtilisateurConference;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RoleUtilisateurConferenceRepository extends JpaRepository<RoleUtilisateurConference, Long> {

    boolean existsByUtilisateurIdAndConferenceIdAndRole(Long utilisateurId, Long conferenceId, RoleConference role);

    List<RoleUtilisateurConference> findByConferenceId(Long conferenceId);

    List<RoleUtilisateurConference> findByUtilisateurIdAndConferenceId(Long utilisateurId, Long conferenceId);

    void deleteByConferenceId(Long conferenceId);
}
