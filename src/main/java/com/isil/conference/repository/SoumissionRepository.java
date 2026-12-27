package com.isil.conference.repository;

import com.isil.conference.entity.Soumission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SoumissionRepository extends JpaRepository<Soumission, Long> {

    List<Soumission> findByConferenceId(Long conferenceId);

    List<Soumission> findByAuteurSoumetteurId(Long auteurId);
}
