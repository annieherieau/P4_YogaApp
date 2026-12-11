package com.openclassrooms.starterjwt.security.jwt;

import com.openclassrooms.starterjwt.security.services.UserDetailsServiceImpl;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;


import java.io.IOException;

/** Établit le contexte de sécurité à partir du jeton Bearer d’une requête HTTP. */
public class AuthTokenFilter extends OncePerRequestFilter {
    /** Journal utilisé pour signaler les erreurs lors de l’établissement de l’authentification. */
    private static final Logger logger = LoggerFactory.getLogger(AuthTokenFilter.class);
    /** Composant qui valide le jeton et en lit le sujet. */
    @Autowired
    private JwtUtils jwtUtils;
    /** Service qui charge le profil correspondant au sujet du jeton. */
    @Autowired
    private UserDetailsServiceImpl userDetailsService;

    /**
     * Tente d’authentifier la requête à partir de son jeton et transmet ensuite la requête à la
     * chaîne de filtres. Toute exception levée durant la tentative est journalisée.
     *
     * @param request requête HTTP entrante
     * @param response réponse HTTP transmise à la chaîne
     * @param filterChain chaîne de filtres à poursuivre
     * @throws ServletException si la chaîne de filtres signale une erreur de traitement
     * @throws IOException si la chaîne de filtres rencontre une erreur d’entrée-sortie
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        logger.debug("Entrée dans AuthTokenFilter::doFilterInternal");
        try {
            String jwt = parseJwt(request);
            if (jwt != null && jwtUtils.validateJwtToken(jwt)) {
                String username = jwtUtils.getUserNameFromJwtToken(jwt);

                UserDetails userDetails = userDetailsService.loadUserByUsername(username);
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,
                                userDetails.getAuthorities());
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                SecurityContextHolder.getContext().setAuthentication(authentication);
                logger.debug("Authentification JWT installée dans le contexte de sécurité");
            }
        } catch (Exception e) {
            logger.warn("Authentification JWT non installée (typeException={})", e.getClass().getSimpleName());
        }

        filterChain.doFilter(request, response);
    }

    /**
     * Extrait le contenu de l’en-tête {@code Authorization} après le préfixe {@code Bearer }.
     *
     * @param request requête dont l’en-tête est lu
     * @return contenu situé après le préfixe, ou {@code null} si l’en-tête est absent ou ne porte
     *     pas ce préfixe
     */
    private String parseJwt(HttpServletRequest request) {
        logger.debug("Entrée dans AuthTokenFilter::parseJwt");
        String headerAuth = request.getHeader("Authorization");

        if (StringUtils.hasText(headerAuth) && headerAuth.startsWith("Bearer ")) {
            logger.debug("En-tête Bearer reconnu");
            return headerAuth.substring(7, headerAuth.length());
        }

        logger.debug("En-tête Bearer absent ou non reconnu");
        return null;
    }
}
