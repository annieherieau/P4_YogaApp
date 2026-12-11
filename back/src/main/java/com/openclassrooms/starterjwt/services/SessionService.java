package com.openclassrooms.starterjwt.services;

import com.openclassrooms.starterjwt.exception.BadRequestException;
import com.openclassrooms.starterjwt.exception.NotFoundException;
import com.openclassrooms.starterjwt.models.Session;
import com.openclassrooms.starterjwt.models.User;
import com.openclassrooms.starterjwt.repository.SessionRepository;
import com.openclassrooms.starterjwt.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/** Gère la persistance des séances de yoga et les inscriptions aux séances. */
@Slf4j
@Service
public class SessionService {
    /** Dépôt utilisé pour lire et enregistrer les séances et leurs participants. */
    private final SessionRepository sessionRepository;

    /** Dépôt utilisé pour retrouver un utilisateur avant son inscription. */
    private final UserRepository userRepository;

    /**
     * Initialise le service de gestion des séances.
     *
     * @param sessionRepository dépôt des séances
     * @param userRepository    dépôt des utilisateurs
     */
    public SessionService(SessionRepository sessionRepository, UserRepository userRepository) {
        this.sessionRepository = sessionRepository;
        this.userRepository = userRepository;
    }

    /**
     * Enregistre la séance fournie.
     *
     * @param session séance à enregistrer
     * @return séance retournée par le dépôt après enregistrement
     */
    public Session create(Session session) {
        log.debug("Entrée dans SessionService::create");
        return this.sessionRepository.save(session);
    }

    /**
     * Demande la suppression d’une séance par son identifiant.
     *
     * @param id identifiant de la séance
     */
    public void delete(Long id) {
        log.debug("Entrée dans SessionService::delete");
        this.sessionRepository.deleteById(id);
    }

    /**
     * Récupère les séances enregistrées.
     *
     * @return liste des séances renvoyée par le dépôt
     */
    public List<Session> findAll() {
        log.debug("Entrée dans SessionService::findAll");
        return this.sessionRepository.findAll();
    }

    /**
     * Recherche une séance par son identifiant.
     *
     * @param id identifiant de la séance
     * @return séance trouvée, ou {@code null} si elle est introuvable
     */
    public Session getById(Long id) {
        log.debug("Entrée dans SessionService::getById");
        return this.sessionRepository.findById(id).orElse(null);
    }

    /**
     * Affecte l’identifiant fourni à la séance reçue et l’enregistre.
     *
     * @param id      identifiant à affecter à la séance
     * @param session séance à modifier et à enregistrer
     * @return séance retournée par le dépôt après enregistrement
     */
    public Session update(Long id, Session session) {
        log.debug("Entrée dans SessionService::update");
        session.setId(id);
        return this.sessionRepository.save(session);
    }

    /**
     * Ajoute l’utilisateur aux participants puis enregistre la séance.
     *
     * @param id     identifiant de la séance
     * @param userId identifiant de l’utilisateur à inscrire
     * @throws NotFoundException   si la séance ou l’utilisateur est introuvable
     * @throws BadRequestException si l’utilisateur est déjà inscrit
     */
    public void participate(Long id, Long userId) {
        log.debug("Entrée dans SessionService::participate");
        Session session = this.sessionRepository.findById(id).orElse(null);
        User user = this.userRepository.findById(userId).orElse(null);
        if (session == null || user == null) {
            log.debug("Inscription à la séance refusée : séance ou utilisateur introuvable (séanceId={}, userId={})",
                    id, userId);
            throw new NotFoundException();
        }

        boolean alreadyParticipate = session.getUsers().stream().anyMatch(o -> o.getId().equals(userId));
        if (alreadyParticipate) {
            log.debug("Inscription à la séance refusée : utilisateur déjà inscrit (séanceId={}, userId={})", id,
                    userId);
            throw new BadRequestException();
        }

        session.getUsers().add(user);

        this.sessionRepository.save(session);
        log.info("Inscription à la séance enregistrée (séanceId={}, userId={})", id, userId);
    }

    /**
     * Retire les entrées correspondant à l’utilisateur de la liste des participants
     * puis enregistre la séance.
     *
     * @param id     identifiant de la séance
     * @param userId identifiant de l’utilisateur à retirer
     * @throws NotFoundException   si la séance est introuvable
     * @throws BadRequestException si l’utilisateur ne figure pas parmi les
     *                             participants
     */
    public void noLongerParticipate(Long id, Long userId) {
        log.debug("Entrée dans SessionService::noLongerParticipate");
        Session session = this.sessionRepository.findById(id).orElse(null);
        if (session == null) {
            log.debug("Désinscription de la séance refusée : séance introuvable (séanceId={})", id);
            throw new NotFoundException();
        }

        boolean alreadyParticipate = session.getUsers().stream().anyMatch(o -> o.getId().equals(userId));
        if (!alreadyParticipate) {
            log.debug("Désinscription de la séance refusée : utilisateur non inscrit (séanceId={}, userId={})", id,
                    userId);
            throw new BadRequestException();
        }

        session.setUsers(
                session.getUsers().stream().filter(user -> !user.getId().equals(userId)).collect(Collectors.toList()));

        this.sessionRepository.save(session);
        log.info("Désinscription de la séance enregistrée (séanceId={}, userId={})", id, userId);
    }
}
