package com.openclassrooms.starterjwt.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

/** Transporte les données d’une séance de yoga dans l’API. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SessionDto {
    /** Identifiant de la séance. */
    private Long id;

    /** Nom non blanc de la séance, limité à 50 caractères. */
    @NotBlank
    @Size(max = 50)
    private String name;

    /** Date prévue de la séance, obligatoire. */
    @NotNull
    private Date date;

    /** Identifiant obligatoire de l’enseignant associé. */
    @NotNull
    private Long teacher_id;

    /** Description obligatoire de la séance, limitée à 2 500 caractères. */
    @NotNull
    @Size(max = 2500)
    private String description;

    /** Identifiants des utilisateurs inscrits à la séance. */
    private List<Long> users;

    /** Date et heure de création de la séance. */
    private LocalDateTime createdAt;

    /** Date et heure de dernière mise à jour de la séance. */
    private LocalDateTime updatedAt;
}
