package com.openclassrooms.starterjwt.security;

import com.openclassrooms.starterjwt.security.jwt.AuthTokenFilter;
import com.openclassrooms.starterjwt.security.services.UserDetailsServiceImpl;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/** Configure l’authentification Spring Security et le contrôle d’accès aux requêtes HTTP. */
@Slf4j
@Configuration
@EnableWebSecurity
public class WebSecurityConfig {
    /** Service de chargement des comptes utilisé par le fournisseur d’authentification. */
    @Autowired
    private UserDetailsServiceImpl userDetailsService;

    /**
     * Obtient le gestionnaire d’authentification configuré par Spring Security.
     *
     * @param authConfig configuration d’authentification de Spring Security
     * @return gestionnaire d’authentification
     * @throws Exception si la configuration ne peut pas fournir le gestionnaire
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        log.debug("Entrée dans WebSecurityConfig::authenticationManager");
        return authConfig.getAuthenticationManager();
    }

    /**
     * Crée le filtre chargé de traiter les jetons JWT entrants.
     *
     * @return filtre JWT
     */
    @Bean
    public AuthTokenFilter authenticationJwtTokenFilter() {
        log.debug("Entrée dans WebSecurityConfig::authenticationJwtTokenFilter");
        return new AuthTokenFilter();
    }


    /**
     * Crée l’encodeur BCrypt utilisé pour les mots de passe.
     *
     * @return encodeur BCrypt
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        log.debug("Entrée dans WebSecurityConfig::passwordEncoder");
        return new BCryptPasswordEncoder();
    }

    /**
     * Configure un fournisseur d’authentification qui charge les utilisateurs et vérifie leur mot
     * de passe avec BCrypt.
     *
     * @return fournisseur d’authentification configuré
     */
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        log.debug("Entrée dans WebSecurityConfig::authenticationProvider");
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        log.debug("Fournisseur d’authentification configuré");
        return authProvider;
    }

    /**
     * Construit une chaîne sans session qui autorise les routes d’authentification et de
     * documentation, et exige une authentification pour les autres requêtes.
     *
     * @param http constructeur de la configuration de sécurité HTTP
     * @return chaîne de filtres configurée
     * @throws Exception si la chaîne de sécurité ne peut pas être configurée ou construite
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        log.debug("Entrée dans WebSecurityConfig::securityFilterChain");
        http
                .cors(AbstractHttpConfigurer::disable)
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(management -> management.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authenticationProvider(authenticationProvider())
                .authorizeHttpRequests(authorize -> authorize
                        // No auth needed on :
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/swagger-config", "/openapi.yaml").permitAll()
                        .requestMatchers("/api/**").authenticated()
                        .anyRequest().authenticated()
                )
                .addFilterBefore(authenticationJwtTokenFilter(), UsernamePasswordAuthenticationFilter.class)
                .exceptionHandling(exceptionHandling -> exceptionHandling.authenticationEntryPoint(
                        (request, response, exception) -> {
                            log.debug("Requête refusée : authentification requise");
                            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, exception.getMessage());
                        }));
        return http.build();
    }
}
