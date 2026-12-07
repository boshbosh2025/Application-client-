package com.awd.conference.conference.repository;

import com.awd.conference.conference.entity.Conference;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ConferenceRepository extends JpaRepository<Conference, Long> {

    /** @EntityGraph charge les organisateurs dans la même requête (évite le problème N+1). */
    @EntityGraph(attributePaths = "organizers")
    List<Conference> findAllByOrderByDateAsc();

    @EntityGraph(attributePaths = "organizers")
    List<Conference> findByTitleContainingIgnoreCaseOrderByDateAsc(String title);

    /** Conférences auxquelles participe un organisateur. */
    List<Conference> findByOrganizers_IdOrderByDateAsc(Long organizerId);
}
