package com.openclassrooms.starterjwt.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/** Signale une opération invalide, associée au statut HTTP 400. */
@ResponseStatus(value = HttpStatus.BAD_REQUEST)
public class BadRequestException extends RuntimeException {
  /** Crée une exception sans motif */
  public BadRequestException() {
    super();
  }

  /**
   * Crée une exception avec le motif de l'échec
   * 
   * @param message
   */
  public BadRequestException(String message) {
    super(message);
  }
}
