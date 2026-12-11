package com.openclassrooms.starterjwt.payload.request;


import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/** Contient les identifiants fournis lors de la connexion. */
@Data
public class LoginRequest {
    /** Adresse e-mail de connexion, obligatoire et non blanche. */
    @NotBlank
    private String email;

    /** Mot de passe saisi, obligatoire et non blanc. */
    @NotBlank
    private String password;

}
