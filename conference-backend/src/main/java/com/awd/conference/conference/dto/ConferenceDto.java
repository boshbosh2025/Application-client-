package com.awd.conference.conference.dto;

import com.awd.conference.organizer.dto.OrganizerDto;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

/**
 * Représentation JSON d'une conférence, identique à la classe Angular :
 * class Conference { id: number; title: string; description: string; date: string;
 *                    nbrMax: number; nbrReservation: number; picture: string; organizers: Organizer[] }
 *
 * En écriture (POST / PUT), seul l'id de chaque organisateur est utilisé :
 * "organizers": [ { "id": 1 }, { "id": 3 } ]
 */
@Schema(name = "Conference")
public record ConferenceDto(

        @Schema(description = "Identifiant (ignoré à la création)", example = "1",
                accessMode = Schema.AccessMode.READ_ONLY)
        Long id,

        @Schema(example = "Spring Boot & Angular Day")
        @NotBlank(message = "Le titre est obligatoire")
        @Size(max = 150, message = "Le titre ne doit pas dépasser 150 caractères")
        String title,

        @Schema(example = "Une journée pour construire une application full stack Spring Boot / Angular.")
        @Size(max = 2000, message = "La description ne doit pas dépasser 2000 caractères")
        String description,

        @Schema(description = "Date au format yyyy-MM-dd", example = "2027-03-15", type = "string", format = "date")
        @NotNull(message = "La date est obligatoire")
        LocalDate date,

        @Schema(description = "Nombre maximum de places", example = "100")
        @NotNull(message = "nbrMax est obligatoire")
        @Min(value = 1, message = "nbrMax doit être au moins 1")
        Integer nbrMax,

        @Schema(description = "Nombre de places déjà réservées (0 par défaut)", example = "0")
        @Min(value = 0, message = "nbrReservation ne peut pas être négatif")
        Integer nbrReservation,

        @Schema(description = "Chemin de l'image", example = "/images/conferences/c1.jpg")
        String picture,

        @Schema(description = "Organisateurs. En écriture, seul l'id est lu : [{\"id\": 1}]")
        List<OrganizerDto> organizers
) {
}
