package com.awd.conference.conference.service;

import com.awd.conference.common.exception.BadRequestException;
import com.awd.conference.common.exception.ConflictException;
import com.awd.conference.common.exception.ResourceNotFoundException;
import com.awd.conference.conference.dto.ConferenceDto;
import com.awd.conference.conference.entity.Conference;
import com.awd.conference.conference.mapper.ConferenceMapper;
import com.awd.conference.conference.repository.ConferenceRepository;
import com.awd.conference.organizer.dto.OrganizerDto;
import com.awd.conference.organizer.entity.Organizer;
import com.awd.conference.organizer.repository.OrganizerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional
public class ConferenceService {

    private final ConferenceRepository conferenceRepository;
    private final OrganizerRepository organizerRepository;

    public ConferenceService(ConferenceRepository conferenceRepository, OrganizerRepository organizerRepository) {
        this.conferenceRepository = conferenceRepository;
        this.organizerRepository = organizerRepository;
    }

    // ---------------------------------------------------------------- lecture

    @Transactional(readOnly = true)
    public List<ConferenceDto> findAll(String title) {
        List<Conference> conferences = (title == null || title.isBlank())
                ? conferenceRepository.findAllByOrderByDateAsc()
                : conferenceRepository.findByTitleContainingIgnoreCaseOrderByDateAsc(title.trim());
        return conferences.stream().map(ConferenceMapper::toDto).toList();
    }

    @Transactional(readOnly = true)
    public ConferenceDto findById(Long id) {
        return ConferenceMapper.toDto(getEntity(id));
    }

    @Transactional(readOnly = true)
    public List<ConferenceDto> findByOrganizer(Long organizerId) {
        if (!organizerRepository.existsById(organizerId)) {
            throw new ResourceNotFoundException("Organisateur", organizerId);
        }
        return conferenceRepository.findByOrganizers_IdOrderByDateAsc(organizerId).stream()
                .map(ConferenceMapper::toDto)
                .toList();
    }

    // ---------------------------------------------------------------- écriture

    public ConferenceDto create(ConferenceDto dto) {
        Conference conference = new Conference();
        copyToEntity(dto, conference);
        return ConferenceMapper.toDto(conferenceRepository.save(conference));
    }

    public ConferenceDto update(Long id, ConferenceDto dto) {
        Conference conference = getEntity(id);
        copyToEntity(dto, conference);
        return ConferenceMapper.toDto(conference);
    }

    public void delete(Long id) {
        conferenceRepository.delete(getEntity(id));
    }

    // ---------------------------------------------------------------- réservations

    /** Réserve une place : nbrReservation + 1, refusé (409) si la conférence est complète. */
    public ConferenceDto reserve(Long id) {
        Conference conference = getEntity(id);
        if (conference.getNbrReservation() >= conference.getNbrMax()) {
            throw new ConflictException("La conférence \"" + conference.getTitle() + "\" est complète");
        }
        conference.setNbrReservation(conference.getNbrReservation() + 1);
        return ConferenceMapper.toDto(conference);
    }

    /** Annule une réservation : nbrReservation - 1, refusé (409) s'il n'y a aucune réservation. */
    public ConferenceDto cancelReservation(Long id) {
        Conference conference = getEntity(id);
        if (conference.getNbrReservation() == 0) {
            throw new ConflictException("Aucune réservation à annuler pour cette conférence");
        }
        conference.setNbrReservation(conference.getNbrReservation() - 1);
        return ConferenceMapper.toDto(conference);
    }

    // ---------------------------------------------------------------- organisateurs d'une conférence

    public ConferenceDto addOrganizer(Long conferenceId, Long organizerId) {
        Conference conference = getEntity(conferenceId);
        Organizer organizer = organizerRepository.findById(organizerId)
                .orElseThrow(() -> new ResourceNotFoundException("Organisateur", organizerId));
        conference.getOrganizers().add(organizer);
        return ConferenceMapper.toDto(conference);
    }

    public ConferenceDto removeOrganizer(Long conferenceId, Long organizerId) {
        Conference conference = getEntity(conferenceId);
        boolean removed = conference.getOrganizers().removeIf(o -> o.getId().equals(organizerId));
        if (!removed) {
            throw new ResourceNotFoundException("Organisateur de cette conférence", organizerId);
        }
        return ConferenceMapper.toDto(conference);
    }

    // ---------------------------------------------------------------- utilitaires

    private Conference getEntity(Long id) {
        return conferenceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Conférence", id));
    }

    private void copyToEntity(ConferenceDto dto, Conference conference) {
        int nbrReservation = dto.nbrReservation() == null ? 0 : dto.nbrReservation();
        if (nbrReservation > dto.nbrMax()) {
            throw new BadRequestException("nbrReservation (" + nbrReservation
                    + ") ne peut pas dépasser nbrMax (" + dto.nbrMax() + ")");
        }
        conference.setTitle(dto.title().trim());
        conference.setDescription(dto.description());
        conference.setDate(dto.date());
        conference.setNbrMax(dto.nbrMax());
        conference.setNbrReservation(nbrReservation);
        conference.setPicture(dto.picture());
        conference.getOrganizers().clear();
        conference.getOrganizers().addAll(resolveOrganizers(dto.organizers()));
    }

    /** Transforme [{ "id": 1 }, { "id": 3 }] en entités Organizer (404 si un id n'existe pas). */
    private Set<Organizer> resolveOrganizers(List<OrganizerDto> organizers) {
        if (organizers == null || organizers.isEmpty()) {
            return new LinkedHashSet<>();
        }
        Set<Long> ids = new LinkedHashSet<>();
        for (OrganizerDto o : organizers) {
            if (o == null || o.id() == null) {
                throw new BadRequestException("Chaque organisateur doit avoir un id (créez-le d'abord via POST /api/organizers)");
            }
            ids.add(o.id());
        }
        Map<Long, Organizer> found = organizerRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(Organizer::getId, Function.identity()));
        Set<Organizer> result = new LinkedHashSet<>();
        for (Long id : ids) {
            Organizer organizer = found.get(id);
            if (organizer == null) {
                throw new ResourceNotFoundException("Organisateur", id);
            }
            result.add(organizer);
        }
        return result;
    }
}
