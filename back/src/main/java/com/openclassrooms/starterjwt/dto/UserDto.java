package com.openclassrooms.starterjwt.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;

import java.time.LocalDateTime;

/** Transporte les données de profil d’un utilisateur dans l’API. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDto {
    /** Identifiant du compte. */
    private Long id;

    /** Adresse e-mail du compte, limitée à 50 caractères. */
    @NonNull
    @Size(max = 50)
    @Email
    private String email;

    /** Nom de famille, limité à 20 caractères. */
    @NonNull
    @Size(max = 20)
    private String lastName;

    /** Prénom, limité à 20 caractères. */
    @NonNull
    @Size(max = 20)
    private String firstName;

    /** Indique si le compte a le statut d’administrateur. */
    @NonNull
    private boolean admin;

    /** Mot de passe associé au compte, exclu des échanges JSON. */
    @JsonIgnore
    @Size(max = 120)
    private String password;

    /** Date et heure de création du compte. */
    private LocalDateTime createdAt;

    /** Date et heure de dernière mise à jour du compte. */
    private LocalDateTime updatedAt;
}
