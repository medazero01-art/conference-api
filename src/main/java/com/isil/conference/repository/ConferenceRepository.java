package com.isil.conference.repository;

import com.isil.conference.entity.Conference;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ConferenceRepository extends JpaRepository<Conference, Long> {

    List<Conference> findByEditeurResponsableId(Long editeurId);
}
