package com.openclassrooms.starterjwt.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


import java.time.LocalDateTime;

/** Transporte les données d’un enseignant de yoga dans l’API. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TeacherDto {
    /** Identifiant de l’enseignant. */
    private Long id;

    /** Nom de famille non blanc, limité à 20 caractères. */
    @NotBlank
    @Size(max = 20)
    private String lastName;

    /** Prénom non blanc, limité à 20 caractères. */
    @NotBlank
    @Size(max = 20)
    private String firstName;

    /** Date et heure de création de la fiche de l’enseignant. */
    private LocalDateTime createdAt;

    /** Date et heure de dernière mise à jour de la fiche. */
    private LocalDateTime updatedAt;
}
