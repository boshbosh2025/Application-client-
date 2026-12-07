package com.awd.conference.organizer.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Représentation JSON d'un organisateur, identique à la classe Angular :
 * class Organizer { id: number; name: string; email: string; picture: string; university: string; }
 */
@Schema(name = "Organizer")
public record OrganizerDto(

        @Schema(description = "Identifiant : ignoré à la création d'un organisateur, "
                + "obligatoire dans la liste organizers d'une conférence", example = "1")
        Long id,

        @Schema(example = "Badia Bouhdid")
        @NotBlank(message = "Le nom est obligatoire")
        @Size(max = 100, message = "Le nom ne doit pas dépasser 100 caractères")
        String name,

        @Schema(example = "badia.bouhdid@esprit.tn")
        @NotBlank(message = "L'email est obligatoire")
        @Email(message = "Format d'email invalide")
        String email,

        @Schema(description = "Chemin de l'image", example = "/images/organizers/o1.jpg")
        String picture,

        @Schema(example = "ESPRIT")
        String university
) {
}
