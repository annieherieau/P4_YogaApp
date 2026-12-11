package com.openclassrooms.starterjwt.payload.response;

import lombok.AllArgsConstructor;
import lombok.Data;

/** Contient le message renvoyé par une opération de l’API. */
@Data
@AllArgsConstructor
public class MessageResponse {
    /** Texte destiné au client. */
    private String message;
}
