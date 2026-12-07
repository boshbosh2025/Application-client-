package com.awd.conference.organizer.mapper;

import com.awd.conference.organizer.dto.OrganizerDto;
import com.awd.conference.organizer.entity.Organizer;

/** Conversion entité JPA ↔ DTO JSON. */
public final class OrganizerMapper {

    private OrganizerMapper() {
    }

    public static OrganizerDto toDto(Organizer o) {
        return new OrganizerDto(o.getId(), o.getName(), o.getEmail(), o.getPicture(), o.getUniversity());
    }

    /** Copie les champs modifiables du DTO dans l'entité (l'id n'est jamais copié). */
    public static void copyToEntity(OrganizerDto dto, Organizer o) {
        o.setName(dto.name().trim());
        o.setEmail(dto.email().trim().toLowerCase());
        o.setPicture(dto.picture());
        o.setUniversity(dto.university());
    }
}
