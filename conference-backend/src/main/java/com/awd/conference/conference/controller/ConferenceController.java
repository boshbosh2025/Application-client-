package com.awd.conference.conference.controller;

import com.awd.conference.conference.dto.ConferenceDto;
import com.awd.conference.conference.service.ConferenceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/conferences")
@Tag(name = "Conferences", description = "Gestion des conférences, de leurs réservations et de leurs organisateurs")
public class ConferenceController {

    private final ConferenceService conferenceService;

    public ConferenceController(ConferenceService conferenceService) {
        this.conferenceService = conferenceService;
    }

    @GetMapping
    @Operation(summary = "Lister les conférences (triées par date), avec recherche optionnelle par titre")
    public List<ConferenceDto> findAll(
            @Parameter(description = "Filtre sur le titre (contient, insensible à la casse)", example = "spring")
            @RequestParam(required = false) String title) {
        return conferenceService.findAll(title);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Récupérer une conférence avec ses organisateurs")
    @ApiResponse(responseCode = "404", description = "Conférence introuvable")
    public ConferenceDto findById(@PathVariable Long id) {
        return conferenceService.findById(id);
    }

    @PostMapping
    @Operation(summary = "Créer une conférence",
            description = "Les organisateurs doivent déjà exister ; seul leur id est lu : \"organizers\": [{\"id\": 1}]")
    @ApiResponse(responseCode = "201", description = "Conférence créée")
    @ApiResponse(responseCode = "400", description = "Données invalides (ex : nbrReservation > nbrMax)")
    @ApiResponse(responseCode = "404", description = "Organisateur introuvable")
    public ResponseEntity<ConferenceDto> create(@Valid @RequestBody ConferenceDto dto) {
        ConferenceDto created = conferenceService.create(dto);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier une conférence (remplace aussi la liste des organisateurs)")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @ApiResponse(responseCode = "404", description = "Conférence ou organisateur introuvable")
    public ConferenceDto update(@PathVariable Long id, @Valid @RequestBody ConferenceDto dto) {
        return conferenceService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer une conférence")
    @ApiResponse(responseCode = "204", description = "Conférence supprimée")
    @ApiResponse(responseCode = "404", description = "Conférence introuvable")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        conferenceService.delete(id);
        return ResponseEntity.noContent().build();
    }

    // ---------------------------------------------------------------- réservations

    @PostMapping("/{id}/reservations")
    @Operation(summary = "Réserver une place (nbrReservation + 1)")
    @ApiResponse(responseCode = "200", description = "Réservation enregistrée, renvoie la conférence à jour")
    @ApiResponse(responseCode = "409", description = "Conférence complète")
    public ConferenceDto reserve(@PathVariable Long id) {
        return conferenceService.reserve(id);
    }

    @DeleteMapping("/{id}/reservations")
    @Operation(summary = "Annuler une réservation (nbrReservation - 1)")
    @ApiResponse(responseCode = "409", description = "Aucune réservation à annuler")
    public ConferenceDto cancelReservation(@PathVariable Long id) {
        return conferenceService.cancelReservation(id);
    }

    // ---------------------------------------------------------------- organisateurs

    @PutMapping("/{id}/organizers/{organizerId}")
    @Operation(summary = "Ajouter un organisateur existant à la conférence")
    @ApiResponse(responseCode = "404", description = "Conférence ou organisateur introuvable")
    public ConferenceDto addOrganizer(@PathVariable Long id, @PathVariable Long organizerId) {
        return conferenceService.addOrganizer(id, organizerId);
    }

    @DeleteMapping("/{id}/organizers/{organizerId}")
    @Operation(summary = "Retirer un organisateur de la conférence")
    @ApiResponse(responseCode = "404", description = "Conférence introuvable ou organisateur non rattaché")
    public ConferenceDto removeOrganizer(@PathVariable Long id, @PathVariable Long organizerId) {
        return conferenceService.removeOrganizer(id, organizerId);
    }
}
