package com.openclassrooms.starterjwt.controllers;


import com.openclassrooms.starterjwt.dto.SessionDto;
import com.openclassrooms.starterjwt.mapper.SessionMapper;
import com.openclassrooms.starterjwt.models.Session;
import com.openclassrooms.starterjwt.services.SessionService;
import jakarta.validation.Valid;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Expose la consultation et la gestion des séances de yoga et de leurs participants. */
@RestController
@RequestMapping("/api/session")
@Log4j2
public class SessionController {
    /** Convertisseur entre les entités de séance et les objets exposés par l’API. */
    private final SessionMapper sessionMapper;
    /** Service chargé de la gestion des séances et des participations. */
    private final SessionService sessionService;


    /**
     * Initialise le contrôleur de séances.
     *
     * @param sessionService service de gestion des séances
     * @param sessionMapper convertisseur de données de séance
     */
    public SessionController(SessionService sessionService,
                             SessionMapper sessionMapper) {
        this.sessionMapper = sessionMapper;
        this.sessionService = sessionService;
    }

    /**
     * Consulte une séance par son identifiant.
     *
     * @param id identifiant de séance reçu dans le chemin de la requête
     * @return réponse HTTP 200 avec la séance, 404 si elle est introuvable ou 400 si l’identifiant
     *     est invalide
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> findById(@PathVariable("id") String id) {
        log.debug("Entrée dans SessionController::findById");
        try {
            Session session = this.sessionService.getById(Long.valueOf(id));

            if (session == null) {
                log.debug("Séance introuvable");
                return ResponseEntity.notFound().build();
            }

            log.debug("Séance trouvée (séanceId={})", session.getId());
            return ResponseEntity.ok().body(this.sessionMapper.toDto(session));
        } catch (NumberFormatException e) {
            log.debug("Consultation de séance refusée : identifiant invalide");
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Liste les séances enregistrées.
     *
     * @return réponse HTTP 200 contenant la liste des séances converties
     */
    @GetMapping()
    public ResponseEntity<?> findAll() {
        log.debug("Entrée dans SessionController::findAll");
        List<Session> sessions = this.sessionService.findAll();

        log.debug("Séances chargées (nombre={})", sessions.size());
        return ResponseEntity.ok().body(this.sessionMapper.toDto(sessions));
    }

    /**
     * Enregistre une séance à partir des données reçues.
     *
     * @param sessionDto données de la séance à enregistrer
     * @return réponse HTTP 200 contenant les données de la séance enregistrée
     */
    @PostMapping()
    public ResponseEntity<?> create(@Valid @RequestBody SessionDto sessionDto) {
        log.debug("Entrée dans SessionController::create");

        Session session = this.sessionService.create(this.sessionMapper.toEntity(sessionDto));

        log.info("Séance créée (séanceId={})", session.getId());
        return ResponseEntity.ok().body(this.sessionMapper.toDto(session));
    }

    /**
     * Enregistre les données de la séance avec l’identifiant fourni dans le chemin de la requête.
     *
     * @param id identifiant de la séance à enregistrer
     * @param sessionDto nouvelles données de la séance
     * @return réponse HTTP 200 contenant la séance enregistrée, ou 400 si l’identifiant est
     *     invalide
     */
    @PutMapping("{id}")
    public ResponseEntity<?> update(@PathVariable("id") String id, @Valid @RequestBody SessionDto sessionDto) {
        log.debug("Entrée dans SessionController::update");
        try {
            Session session = this.sessionService.update(Long.parseLong(id), this.sessionMapper.toEntity(sessionDto));

            log.info("Séance enregistrée (séanceId={})", session.getId());
            return ResponseEntity.ok().body(this.sessionMapper.toDto(session));
        } catch (NumberFormatException e) {
            log.debug("Mise à jour de séance refusée : identifiant invalide");
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Supprime la séance correspondante si elle existe.
     *
     * @param id identifiant de la séance à supprimer
     * @return réponse HTTP 200 après suppression, 404 si la séance est introuvable ou 400 si
     *     l’identifiant est invalide
     */
    @DeleteMapping("{id}")
    public ResponseEntity<?> save(@PathVariable("id") String id) {
        log.debug("Entrée dans SessionController::save");
        try {
            Session session = this.sessionService.getById(Long.valueOf(id));

            if (session == null) {
                log.debug("Suppression de séance refusée : séance introuvable");
                return ResponseEntity.notFound().build();
            }

            this.sessionService.delete(Long.parseLong(id));
            log.info("Séance supprimée (séanceId={})", session.getId());
            return ResponseEntity.ok().build();
        } catch (NumberFormatException e) {
            log.debug("Suppression de séance refusée : identifiant invalide");
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Inscrit un utilisateur à une séance.
     *
     * @param id identifiant de la séance
     * @param userId identifiant de l’utilisateur
     * @return réponse HTTP 200 après inscription, ou 400 si un identifiant est invalide
     * @throws com.openclassrooms.starterjwt.exception.NotFoundException si la séance ou
     *     l’utilisateur est introuvable
     * @throws com.openclassrooms.starterjwt.exception.BadRequestException si l’utilisateur est déjà
     *     inscrit
     */
    @PostMapping("{id}/participate/{userId}")
    public ResponseEntity<?> participate(@PathVariable("id") String id, @PathVariable("userId") String userId) {
        log.debug("Entrée dans SessionController::participate");
        try {
            this.sessionService.participate(Long.parseLong(id), Long.parseLong(userId));

            return ResponseEntity.ok().build();
        } catch (NumberFormatException e) {
            log.debug("Inscription à la séance refusée : identifiant invalide");
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Retire un utilisateur des participants à une séance.
     *
     * @param id identifiant de la séance
     * @param userId identifiant de l’utilisateur
     * @return réponse HTTP 200 après retrait, ou 400 si un identifiant est invalide
     * @throws com.openclassrooms.starterjwt.exception.NotFoundException si la séance est
     *     introuvable
     * @throws com.openclassrooms.starterjwt.exception.BadRequestException si l’utilisateur ne
     *     figure pas parmi les participants
     */
    @DeleteMapping("{id}/participate/{userId}")
    public ResponseEntity<?> noLongerParticipate(@PathVariable("id") String id, @PathVariable("userId") String userId) {
        log.debug("Entrée dans SessionController::noLongerParticipate");
        try {
            this.sessionService.noLongerParticipate(Long.parseLong(id), Long.parseLong(userId));

            return ResponseEntity.ok().build();
        } catch (NumberFormatException e) {
            log.debug("Désinscription de la séance refusée : identifiant invalide");
            return ResponseEntity.badRequest().build();
        }
    }
}
