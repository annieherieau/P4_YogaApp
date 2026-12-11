package com.openclassrooms.starterjwt.controllers;


import com.openclassrooms.starterjwt.models.User;
import com.openclassrooms.starterjwt.payload.request.LoginRequest;
import com.openclassrooms.starterjwt.payload.request.SignupRequest;
import com.openclassrooms.starterjwt.payload.response.JwtResponse;
import com.openclassrooms.starterjwt.payload.response.MessageResponse;
import com.openclassrooms.starterjwt.repository.UserRepository;
import com.openclassrooms.starterjwt.security.jwt.JwtUtils;
import com.openclassrooms.starterjwt.security.services.UserDetailsImpl;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Expose les opérations de connexion et d’inscription. */
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    /** Gestionnaire chargé de vérifier les identifiants de connexion. */
    private final AuthenticationManager authenticationManager;
    /** Composant qui émet le jeton de connexion après authentification. */
    private final JwtUtils jwtUtils;
    /** Encodeur appliqué au mot de passe lors de l’inscription. */
    private final PasswordEncoder passwordEncoder;
    /** Dépôt consulté pour vérifier les adresses e-mail et enregistrer les comptes. */
    private final UserRepository userRepository;

    /**
     * Initialise le contrôleur avec les composants de connexion et d’inscription.
     *
     * @param authenticationManager gestionnaire d’authentification
     * @param passwordEncoder encodeur de mots de passe
     * @param jwtUtils composant d’émission des jetons
     * @param userRepository dépôt des utilisateurs
     */
    public AuthController(AuthenticationManager authenticationManager,
                   PasswordEncoder passwordEncoder,
                   JwtUtils jwtUtils,
                   UserRepository userRepository) {
        this.authenticationManager = authenticationManager;
        this.jwtUtils = jwtUtils;
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
    }

    /**
     * Authentifie les identifiants, renseigne le contexte de sécurité et émet un jeton JWT. Le
     * statut administrateur est lu dans le compte enregistré et vaut {@code false} si ce compte est
     * introuvable.
     *
     * @param loginRequest adresse e-mail et mot de passe saisis
     * @return réponse HTTP 200 contenant le jeton et le profil de l’utilisateur
     * @throws org.springframework.security.core.AuthenticationException si le gestionnaire rejette
     *     l’authentification
     */
    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword()));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtils.generateJwtToken(authentication);
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();

        boolean isAdmin = false;
        User user = this.userRepository.findByEmail(userDetails.getUsername()).orElse(null);
        if (user != null) {
            isAdmin = user.isAdmin();
        }

        return ResponseEntity.ok(new JwtResponse(jwt,
                userDetails.getId(),
                userDetails.getUsername(),
                userDetails.getFirstName(),
                userDetails.getLastName(),
                isAdmin));
    }

    /**
     * Crée un compte sans droits d’administration et enregistre son mot de passe sous forme
     * encodée.
     *
     * @param signUpRequest données d’inscription
     * @return réponse HTTP 200 avec un message de confirmation, ou 400 si l’adresse e-mail est déjà
     *     utilisée
     */
    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@Valid @RequestBody SignupRequest signUpRequest) {
        if (userRepository.existsByEmail(signUpRequest.getEmail())) {
            return ResponseEntity
                    .badRequest()
                    .body(new MessageResponse("Error: Email is already taken!"));
        }

        // Create new user's account
        User user = new User(signUpRequest.getEmail(),
                signUpRequest.getLastName(),
                signUpRequest.getFirstName(),
                passwordEncoder.encode(signUpRequest.getPassword()),
                false);

        userRepository.save(user);

        return ResponseEntity.ok(new MessageResponse("User registered successfully!"));
    }
}
