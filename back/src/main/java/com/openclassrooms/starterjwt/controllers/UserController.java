package com.openclassrooms.starterjwt.controllers;

import com.openclassrooms.starterjwt.mapper.UserMapper;
import com.openclassrooms.starterjwt.models.User;
import com.openclassrooms.starterjwt.services.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Objects;

/**
 * Expose la consultation des comptes et la suppression du compte de
 * l’utilisateur connecté.
 */
@Slf4j
@RestController
@RequestMapping("/api/user")
public class UserController {
    /** Convertisseur des comptes vers les objets exposés par l’API. */
    private final UserMapper userMapper;
    /** Service utilisé pour consulter et supprimer les comptes. */
    private final UserService userService;

    /**
     * Initialise le contrôleur des comptes.
     *
     * @param userService service de gestion des utilisateurs
     * @param userMapper  convertisseur de données d’utilisateur
     */
    public UserController(UserService userService, UserMapper userMapper) {
        this.userMapper = userMapper;
        this.userService = userService;
    }

    /**
     * Consulte un compte par son identifiant.
     *
     * @param id identifiant de l’utilisateur reçu dans le chemin de la requête
     * @return réponse HTTP 200 contenant le compte, 404 s’il est introuvable ou 400
     *         si l’identifiant est invalide
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> findById(@PathVariable("id") String id) {
        log.debug("Entrée dans UserController::findById");
        try {
            User user = this.userService.findById(Long.valueOf(id));

            if (user == null) {
                log.debug("Compte introuvable");
                return ResponseEntity.notFound().build();
            }

            log.debug("Compte trouvé (userId={})", user.getId());
            return ResponseEntity.ok().body(this.userMapper.toDto(user));
        } catch (NumberFormatException e) {
            log.debug("Consultation de compte refusée : identifiant invalide");
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Supprime un compte si son adresse e-mail correspond à l’identifiant de
     * connexion de l’utilisateur authentifié.
     *
     * @param id identifiant du compte à supprimer
     * @return réponse HTTP 200 après suppression, 404 si le compte est introuvable,
     *         401 si les identités diffèrent ou 400 si l’identifiant est invalide
     */
    @DeleteMapping("{id}")
    public ResponseEntity<?> save(@PathVariable("id") String id) {
        log.debug("Entrée dans UserController::save");
        try {
            User user = this.userService.findById(Long.valueOf(id));

            if (user == null) {
                log.debug("Suppression de compte refusée : compte introuvable");
                return ResponseEntity.notFound().build();
            }

            UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication()
                    .getPrincipal();

            if (!Objects.equals(userDetails.getUsername(), user.getEmail())) {
                log.debug("Suppression de compte refusée : le compte ne correspond pas à l’utilisateur authentifié");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }

            this.userService.delete(Long.parseLong(id));
            log.info("Compte supprimé (userId={})", user.getId());
            return ResponseEntity.ok().build();
        } catch (NumberFormatException e) {
            log.debug("Suppression de compte refusée : identifiant invalide");
            return ResponseEntity.badRequest().build();
        }
    }
}
