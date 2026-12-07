package com.awd.conference.organizer.controller;

import com.awd.conference.conference.dto.ConferenceDto;
import com.awd.conference.conference.service.ConferenceService;
import com.awd.conference.organizer.dto.OrganizerDto;
import com.awd.conference.organizer.service.OrganizerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/organizers")
@Tag(name = "Organizers", description = "Gestion des organisateurs")
public class OrganizerController {

    private final OrganizerService organizerService;
    private final ConferenceService conferenceService;

    public OrganizerController(OrganizerService organizerService, ConferenceService conferenceService) {
        this.organizerService = organizerService;
        this.conferenceService = conferenceService;
    }

    @GetMapping
    @Operation(summary = "Lister tous les organisateurs")
    public List<OrganizerDto> findAll() {
        return organizerService.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Récupérer un organisateur par son id")
    @ApiResponse(responseCode = "404", description = "Organisateur introuvable")
    public OrganizerDto findById(@PathVariable Long id) {
        return organizerService.findById(id);
    }

    @PostMapping
    @Operation(summary = "Créer un organisateur")
    @ApiResponse(responseCode = "201", description = "Organisateur créé")
    @ApiResponse(responseCode = "409", description = "Email déjà utilisé")
    public ResponseEntity<OrganizerDto> create(@Valid @RequestBody OrganizerDto dto) {
        OrganizerDto created = organizerService.create(dto);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un organisateur")
    @ApiResponse(responseCode = "404", description = "Organisateur introuvable")
    @ApiResponse(responseCode = "409", description = "Email déjà utilisé")
    public OrganizerDto update(@PathVariable Long id, @Valid @RequestBody OrganizerDto dto) {
        return organizerService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un organisateur (il est retiré de ses conférences)")
    @ApiResponse(responseCode = "204", description = "Organisateur supprimé")
    @ApiResponse(responseCode = "404", description = "Organisateur introuvable")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        organizerService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/conferences")
    @Operation(summary = "Lister les conférences d'un organisateur")
    @ApiResponse(responseCode = "404", description = "Organisateur introuvable")
    public List<ConferenceDto> findConferences(@PathVariable Long id) {
        return conferenceService.findByOrganizer(id);
    }
}
