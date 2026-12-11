package com.openclassrooms.starterjwt.security.jwt;

import com.openclassrooms.starterjwt.security.services.UserDetailsImpl;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.SignatureException;
import io.jsonwebtoken.UnsupportedJwtException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.util.Date;

/** Émet et lit les jetons JWT d’authentification. */
@Slf4j
@Component
public class JwtUtils {
    /** Secret configuré pour signer et vérifier les jetons. */
    @Value("${oc.app.jwtSecret}")
    private String jwtSecret;

    /** Durée de validité d’un jeton émis, en millisecondes. */
    @Value("${oc.app.jwtExpirationMs}")
    private int jwtExpirationMs;

    /**
     * Émet un jeton signé dont le sujet est l’identifiant de connexion de l’utilisateur
     * authentifié.
     *
     * @param authentication authentification dont le principal est un {@link UserDetailsImpl}
     * @return jeton JWT signé
     */
    public String generateJwtToken(Authentication authentication) {
        log.debug("Entrée dans JwtUtils::generateJwtToken");

        UserDetailsImpl userPrincipal = (UserDetailsImpl) authentication.getPrincipal();

        return Jwts.builder()
                .setSubject((userPrincipal.getUsername()))
                .setIssuedAt(new Date())
                .setExpiration(new Date((new Date()).getTime() + jwtExpirationMs))
                .signWith(SignatureAlgorithm.HS512, jwtSecret)
                .compact();
    }

    /**
     * Lit le sujet du jeton après vérification par le parseur JWT.
     *
     * @param token jeton JWT signé
     * @return identifiant de connexion enregistré comme sujet
     * @throws io.jsonwebtoken.JwtException si le parseur rejette le jeton
     * @throws IllegalArgumentException si le jeton est nul, vide ou blanc
     */
    public String getUserNameFromJwtToken(String token) {
        log.debug("Entrée dans JwtUtils::getUserNameFromJwtToken");
        return Jwts.parser().setSigningKey(jwtSecret).build().parseClaimsJws(token).getBody().getSubject();
    }

    /**
     * Vérifie si le parseur accepte le jeton signé avec le secret configuré.
     *
     * @param authToken jeton à vérifier
     * @return {@code true} si le parseur accepte le jeton, {@code false} pour une signature
     *     invalide, un jeton mal formé, expiré, non pris en charge ou absent
     */
    public boolean validateJwtToken(String authToken) {
        log.debug("Entrée dans JwtUtils::validateJwtToken");
        try {
            Jwts.parser().setSigningKey(jwtSecret).build().parseClaimsJws(authToken);
            log.debug("JWT validé");
            return true;
        } catch (SignatureException e) {
            log.debug("JWT rejeté : signature invalide");
        } catch (MalformedJwtException e) {
            log.debug("JWT rejeté : format invalide");
        } catch (ExpiredJwtException e) {
            log.debug("JWT rejeté : jeton expiré");
        } catch (UnsupportedJwtException e) {
            log.debug("JWT rejeté : jeton non pris en charge");
        } catch (IllegalArgumentException e) {
            log.debug("Validation du JWT impossible : argument invalide");
        }
        return false;
    }
}
