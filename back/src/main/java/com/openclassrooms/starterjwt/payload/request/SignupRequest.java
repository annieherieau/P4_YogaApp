package com.openclassrooms.starterjwt.payload.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;



/** Contient les informations saisies pour inscrire un utilisateur. */
@Data
public class SignupRequest {
    /** Adresse e-mail valide, non blanche et limitée à 50 caractères. */
    @NotBlank
    @Size(max = 50)
    @Email
    private String email;

    /** Prénom non blanc, de 3 à 20 caractères. */
    @NotBlank
    @Size(min = 3, max = 20)
    private String firstName;

    /** Nom de famille non blanc, de 3 à 20 caractères. */
    @NotBlank
    @Size(min = 3, max = 20)
    private String lastName;

    /** Mot de passe non blanc, de 6 à 40 caractères avant encodage. */
    @NotBlank
    @Size(min = 6, max = 40)
    private String password;
}
