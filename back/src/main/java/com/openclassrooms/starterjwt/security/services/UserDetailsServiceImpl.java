package com.openclassrooms.starterjwt.security.services;

import com.openclassrooms.starterjwt.models.User;
import com.openclassrooms.starterjwt.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Charge les comptes par adresse e-mail pour Spring Security. */
@Slf4j
@Service
public class UserDetailsServiceImpl implements UserDetailsService {
    /** Dépôt consulté pour retrouver les comptes. */
    UserRepository userRepository;

    /**
     * Initialise le service de chargement des comptes.
     *
     * @param userRepository dépôt des utilisateurs
     */
    UserDetailsServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Recherche le compte par adresse e-mail et construit son profil d’authentification.
     *
     * @param username adresse e-mail utilisée comme identifiant de connexion
     * @return profil contenant l’identifiant, l’adresse e-mail, les noms et la valeur du mot de
     *     passe du compte
     * @throws UsernameNotFoundException si aucun compte ne correspond à cette adresse
     */
    @Override
    @Transactional
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.debug("Entrée dans UserDetailsServiceImpl::loadUserByUsername");
        User user = userRepository.findByEmail(username)
                .orElseThrow(() -> {
                    log.debug("Compte introuvable lors du chargement du profil de sécurité");
                    return new UsernameNotFoundException("User Not Found with email: " + username);
                });

        return UserDetailsImpl
                .builder()
                .id(user.getId())
                .username(user.getEmail())
                .lastName(user.getLastName())
                .firstName(user.getFirstName())
                .password(user.getPassword())
                .build();
    }

}
