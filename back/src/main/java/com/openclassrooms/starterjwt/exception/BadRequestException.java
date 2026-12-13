package com.openclassrooms.starterjwt.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import lombok.extern.slf4j.Slf4j;

/** Signale une opération invalide, associée au statut HTTP 400. */
@ResponseStatus(value = HttpStatus.BAD_REQUEST)
@Slf4j
public class BadRequestException extends RuntimeException {
  /** Crée une exception sans motif */
  public BadRequestException() {
    super("Bad Request");
    log.debug("Bad Request");
  }

  /**
   * Crée une exception avec le motif de l'échec
   * 
   * @param message
   */
  public BadRequestException(String message) {
    super(message);
    log.debug("Bad Request (message={})", message);
  }
}
