package com.openclassrooms.starterjwt;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/** Démarre l’application Spring Boot et active l’audit des entités JPA. */
@SpringBootApplication
@EnableJpaAuditing
public class SpringBootSecurityJwtApplication {
    /**
     * Lance le serveur et initialise le contexte Spring.
     *
     * @param args arguments de démarrage transmis à Spring Boot
     */
    public static void main(String[] args) {
        SpringApplication.run(SpringBootSecurityJwtApplication.class, args);
    }
}
