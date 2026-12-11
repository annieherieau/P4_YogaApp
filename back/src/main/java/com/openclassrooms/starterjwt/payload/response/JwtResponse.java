package com.openclassrooms.starterjwt.payload.response;

import lombok.Getter;
import lombok.Setter;

/** Contient le jeton de connexion et les données de profil renvoyées après authentification. */
@Getter
@Setter
public class JwtResponse {
    /** Jeton JWT émis pour l’utilisateur. */
    private String token;
    /** Type du jeton, initialisé à {@code Bearer}. */
    private String type = "Bearer";
    /** Identifiant du compte authentifié. */
    private Long id;
    /** Identifiant de connexion, correspondant à l’adresse e-mail du compte. */
    private String username;
    /** Prénom du titulaire du compte. */
    private String firstName;
    /** Nom de famille du titulaire du compte. */
    private String lastName;

    /** Statut administrateur communiqué au client. */
    private Boolean admin;

    /**
     * Construit la réponse de connexion avec le jeton et le profil de l’utilisateur.
     *
     * @param accessToken jeton d’accès émis
     * @param id identifiant du compte
     * @param username identifiant de connexion
     * @param firstName prénom de l’utilisateur
     * @param lastName nom de famille de l’utilisateur
     * @param admin statut administrateur de l’utilisateur
     */
    public JwtResponse(String accessToken, Long id, String username, String firstName, String lastName, Boolean admin) {
        this.token = accessToken;
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.username = username;
        this.admin = admin;
    }
}
