package com.openclassrooms.starterjwt.security.services;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.HashSet;
import java.util.Objects;

/** Représente le profil utilisé par Spring Security pendant l’authentification. */
@Builder
@AllArgsConstructor
@Getter
public class UserDetailsImpl implements UserDetails {
    /** Identifiant de version de la forme sérialisée. */
    private static final long serialVersionUID = 1L;

    /** Identifiant du compte, utilisé pour comparer les profils. */
    private Long id;

    /** Identifiant de connexion renseigné à partir de l’adresse e-mail. */
    private String username;

    /** Prénom du titulaire du compte. */
    private String firstName;

    /** Nom de famille du titulaire du compte. */
    private String lastName;

    /** Statut administrateur du profil lorsqu’il est renseigné. */
    private Boolean admin;

    /** Valeur du mot de passe utilisée pour l’authentification et exclue du JSON. */
    @JsonIgnore
    private String password;

    /**
     * Fournit les autorités du profil à Spring Security.
     *
     * @return un nouvel ensemble vide
     */
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return new HashSet<GrantedAuthority>();
    }

    /**
     * Indique que le compte est considéré comme non expiré.
     *
     * @return toujours {@code true}
     */
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    /**
     * Indique que le compte est considéré comme non verrouillé.
     *
     * @return toujours {@code true}
     */
    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    /**
     * Indique que les identifiants sont considérés comme non expirés.
     *
     * @return toujours {@code true}
     */
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    /**
     * Indique que le compte est considéré comme actif.
     *
     * @return toujours {@code true}
     */
    @Override
    public boolean isEnabled() {
        return true;
    }

    /**
     * Compare ce profil au profil de même classe par leur identifiant.
     *
     * @param o objet à comparer à ce profil
     * @return {@code true} pour le même objet ou pour un profil de même classe avec un identifiant
     *     égal, y compris si les deux identifiants sont nuls
     */
    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        UserDetailsImpl user = (UserDetailsImpl) o;
        return Objects.equals(id, user.id);
    }
}
