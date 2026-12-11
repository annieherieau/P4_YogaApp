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
        try {
            Jwts.parser().setSigningKey(jwtSecret).build().parseClaimsJws(authToken);
            return true;
        } catch (SignatureException e) {
            log.error("Invalid JWT signature: {}", e.getMessage());
        } catch (MalformedJwtException e) {
            log.error("Invalid JWT token: {}", e.getMessage());
        } catch (ExpiredJwtException e) {
            log.error("JWT token is expired: {}", e.getMessage());
        } catch (UnsupportedJwtException e) {
            log.error("JWT token is unsupported: {}", e.getMessage());
        } catch (IllegalArgumentException e) {
            log.error("JWT claims string is empty: {}", e.getMessage());
        }
        return false;
    }
}
