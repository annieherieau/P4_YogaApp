package com.openclassrooms.starterjwt.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import lombok.extern.slf4j.Slf4j;

/** Signale une ressource introuvable, associée au statut HTTP 404. */
@ResponseStatus(value = HttpStatus.NOT_FOUND)
@Slf4j
public class NotFoundException extends RuntimeException {

  /** Crée une exception sans motif */
  public NotFoundException() {
    super("Resource not found");
    log.debug("Ressource introuvable");
  }

  /**
   * Crée une exception avec le motif de l'échec.
   * 
   * @param ressource nom de la ressource
   * @param idL       identifiant de la ressource
   */
  public NotFoundException(String ressource, String id) {
    super(ressource + " not found with id " + id);
    log.debug("Ressource introuvable (ressource={}, id={})", ressource, id);
  }

}
