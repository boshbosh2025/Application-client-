package com.awd.conference.organizer.service;

import com.awd.conference.common.exception.ConflictException;
import com.awd.conference.common.exception.ResourceNotFoundException;
import com.awd.conference.conference.entity.Conference;
import com.awd.conference.conference.repository.ConferenceRepository;
import com.awd.conference.organizer.dto.OrganizerDto;
import com.awd.conference.organizer.entity.Organizer;
import com.awd.conference.organizer.mapper.OrganizerMapper;
import com.awd.conference.organizer.repository.OrganizerRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class OrganizerService {

    private final OrganizerRepository organizerRepository;
    private final ConferenceRepository conferenceRepository;

    public OrganizerService(OrganizerRepository organizerRepository, ConferenceRepository conferenceRepository) {
        this.organizerRepository = organizerRepository;
        this.conferenceRepository = conferenceRepository;
    }

    @Transactional(readOnly = true)
    public List<OrganizerDto> findAll() {
        return organizerRepository.findAll(Sort.by("id")).stream()
                .map(OrganizerMapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrganizerDto findById(Long id) {
        return OrganizerMapper.toDto(getEntity(id));
    }

    public OrganizerDto create(OrganizerDto dto) {
        if (organizerRepository.existsByEmailIgnoreCase(dto.email().trim())) {
            throw new ConflictException("Un organisateur utilise déjà l'email " + dto.email());
        }
        Organizer organizer = new Organizer();
        OrganizerMapper.copyToEntity(dto, organizer);
        return OrganizerMapper.toDto(organizerRepository.save(organizer));
    }

    public OrganizerDto update(Long id, OrganizerDto dto) {
        Organizer organizer = getEntity(id);
        if (organizerRepository.existsByEmailIgnoreCaseAndIdNot(dto.email().trim(), id)) {
            throw new ConflictException("Un autre organisateur utilise déjà l'email " + dto.email());
        }
        OrganizerMapper.copyToEntity(dto, organizer);
        return OrganizerMapper.toDto(organizer);
    }

    /** Supprime l'organisateur après l'avoir retiré de toutes ses conférences. */
    public void delete(Long id) {
        Organizer organizer = getEntity(id);
        for (Conference conference : conferenceRepository.findByOrganizers_IdOrderByDateAsc(id)) {
            conference.getOrganizers().remove(organizer);
        }
        organizerRepository.delete(organizer);
    }

    private Organizer getEntity(Long id) {
        return organizerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Organisateur", id));
    }
}
