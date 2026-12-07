package com.awd.conference.conference.mapper;

import com.awd.conference.conference.dto.ConferenceDto;
import com.awd.conference.conference.entity.Conference;
import com.awd.conference.organizer.entity.Organizer;
import com.awd.conference.organizer.mapper.OrganizerMapper;

import java.util.Comparator;

/** Conversion entité JPA → DTO JSON (avec la liste complète des organisateurs). */
public final class ConferenceMapper {

    private ConferenceMapper() {
    }

    public static ConferenceDto toDto(Conference c) {
        return new ConferenceDto(
                c.getId(),
                c.getTitle(),
                c.getDescription(),
                c.getDate(),
                c.getNbrMax(),
                c.getNbrReservation(),
                c.getPicture(),
                c.getOrganizers().stream()
                        .sorted(Comparator.comparing(Organizer::getId))
                        .map(OrganizerMapper::toDto)
                        .toList());
    }
}
