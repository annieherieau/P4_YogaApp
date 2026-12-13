package com.openclassrooms.starterjwt.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.openclassrooms.starterjwt.exception.BadRequestException;
import com.openclassrooms.starterjwt.exception.NotFoundException;
import com.openclassrooms.starterjwt.payload.response.MessageResponse;

import lombok.extern.slf4j.Slf4j;

/** Convertit les erreurs communes des contrôleurs REST en réponses HTTP. */
@RestControllerAdvice
@Slf4j
public class ApiExceptionHandler {

  /** Initialise le gestionnaire commun des erreurs REST. */
  public ApiExceptionHandler() {
  }

  /**
   * Renvoie une réponse HTTP 404 pour une ressource introuvable.
   *
   * @param exception exception signalant un ressource introuvable
   * @return réponse HTTP 404 avec le message d’erreur
   */
  @ExceptionHandler(NotFoundException.class)
  public ResponseEntity<MessageResponse> handleNotFound(NotFoundException exception) {
    log.info("Entrée dans ApiExceptionHandler::handleUserNotFound");
    log.debug("Ressource introuvable");
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new MessageResponse(exception.getMessage()));
  }

  /**
   * Renvoie une réponse HTTP 400 Bad request.
   *
   * @param exception exception signalant un ressource introuvable
   * @return réponse HTTP 400 avec le message d’erreur
   */
  @ExceptionHandler(BadRequestException.class)
  public ResponseEntity<MessageResponse> handleBadRequest(BadRequestException exception) {
    log.info("Entrée dans ApiExceptionHandler.handleBadRequest");
    log.debug("Bad Request");
    return ResponseEntity.badRequest().body(new MessageResponse(exception.getMessage()));
  }
}
