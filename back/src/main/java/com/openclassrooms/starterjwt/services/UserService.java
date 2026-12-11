package com.openclassrooms.starterjwt.services;

import com.openclassrooms.starterjwt.models.User;
import com.openclassrooms.starterjwt.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/** Fournit les opérations de consultation et de suppression des comptes. */
@Slf4j
@Service
public class UserService {
    /** Dépôt utilisé pour rechercher et supprimer les comptes. */
    private final UserRepository userRepository;

    /**
     * Initialise le service de gestion des comptes.
     *
     * @param userRepository dépôt des utilisateurs
     */
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Demande la suppression d’un utilisateur par son identifiant.
     *
     * @param id identifiant de l’utilisateur
     */
    public void delete(Long id) {
        log.debug("Entrée dans UserService::delete");
        this.userRepository.deleteById(id);
    }

    /**
     * Recherche un utilisateur par son identifiant.
     *
     * @param id identifiant de l’utilisateur
     * @return utilisateur trouvé, ou {@code null} s’il est introuvable
     */
    public User findById(Long id) {
        log.debug("Entrée dans UserService::findById");
        return this.userRepository.findById(id).orElse(null);
    }
}
