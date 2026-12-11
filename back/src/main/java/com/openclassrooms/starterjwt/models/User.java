package com.openclassrooms.starterjwt.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;


import java.time.LocalDateTime;

/** Représente un compte utilisateur persisté, identifié par une adresse e-mail unique. */
@Entity
@Table(name = "users", uniqueConstraints = {
        @UniqueConstraint(columnNames = "email")
})
@Data
@Accessors(chain = true)
@EntityListeners(AuditingEntityListener.class)
@EqualsAndHashCode(of = {"id"})
@Builder
@NoArgsConstructor
@RequiredArgsConstructor
@AllArgsConstructor
@ToString
public class User {
    /** Identifiant du compte généré à l’insertion. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Adresse e-mail unique du compte, limitée à 50 caractères. */
    @NonNull
    @Size(max = 50)
    @Email
    @Column(nullable = false)
    private String email;

    /** Nom de famille du titulaire, limité à 20 caractères. */
    @NonNull
    @Size(max = 20)
    @Column(nullable = false)
    private String lastName;

    /** Prénom du titulaire, limité à 20 caractères. */
    @NonNull
    @Size(max = 20)
    @Column(nullable = false)
    private String firstName;

    /**
     * Valeur du mot de passe enregistrée en base, encodée lors de l’inscription et limitée à 120
     * caractères.
     */
    @NonNull
    @Size(max = 120)
    @Column(nullable = false)
    private String password;

    /** Indique si le titulaire du compte est administrateur. */
    @NonNull
    private boolean admin;

    /** Date et heure de création, conservées lors des mises à jour. */
    @CreatedDate
    @Column(updatable = false, columnDefinition="TIMESTAMP DEFAULT CURRENT_TIMESTAMP")
    private LocalDateTime createdAt;

    /** Date et heure de dernière mise à jour, renseignées par Hibernate. */
    @UpdateTimestamp
    @Column(columnDefinition="TIMESTAMP DEFAULT CURRENT_TIMESTAMP")
    private LocalDateTime updatedAt;

}
