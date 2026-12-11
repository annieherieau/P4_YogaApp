package com.openclassrooms.starterjwt.repository;

import com.openclassrooms.starterjwt.models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Fournit les opérations de persistance JPA pour les utilisateurs et les recherches par adresse
 * e-mail.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    /**
     * Recherche le compte associé à une adresse e-mail.
     *
     * @param email adresse e-mail recherchée
     * @return résultat contenant le compte trouvé, ou vide si aucun compte ne correspond
     */
    Optional<User> findByEmail(String email);

    /**
     * Vérifie si une adresse e-mail est déjà associée à un compte.
     *
     * @param email adresse e-mail à vérifier
     * @return {@code true} si un compte correspond, {@code false} sinon
     */
    Boolean existsByEmail(String email);
}
