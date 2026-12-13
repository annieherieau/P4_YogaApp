package com.openclassrooms.starterjwt.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/** Signale une ressource introuvable, associée au statut HTTP 404. */
@ResponseStatus(value = HttpStatus.NOT_FOUND)
public class NotFoundException extends RuntimeException {

  /** Crée une exception sans motif */
  public NotFoundException() {
    super();
  }

  /**
   * Crée une exception avec le motif de l'échec.
   * 
   * @param ressource nom de la ressource
   * @param idL        identifiant de la ressource
   */
  public NotFoundException(String ressource, Long idL) {
    super(ressource + " not found with id " + idL);
  }

}
