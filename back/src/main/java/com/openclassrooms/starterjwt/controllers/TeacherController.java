package com.openclassrooms.starterjwt.controllers;

import com.openclassrooms.starterjwt.dto.TeacherDto;
import com.openclassrooms.starterjwt.services.TeacherService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Expose la consultation des enseignants de yoga. */
@Slf4j
@Tag(name = "Teachers")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/teacher")
public class TeacherController {
    /** Service de consultation des enseignants. */
    private final TeacherService teacherService;

    /**
     * Initialise le contrôleur des enseignants.
     *
     * @param teacherService service de consultation
     */
    public TeacherController(TeacherService teacherService) {
        this.teacherService = teacherService;
    }

    /**
     * Consulte un enseignant par son identifiant.
     *
     * @param id identifiant d’enseignant reçu dans le chemin de la requête
     * @return réponse HTTP 200 contenant l’enseignant, 404 s’il est introuvable ou
     *         400 si l’identifiant est invalide
     */
    @GetMapping("/{id}")
    public ResponseEntity<TeacherDto> findById(@PathVariable("id") String id) {
        log.debug("Entrée dans TeacherController::findById");
        TeacherDto response = teacherService.findById(id);
        log.debug("Teacher récupéré (id={})", id);
        return ResponseEntity.ok(response);
    }

    /**
     * Liste les enseignants enregistrés.
     *
     * @return réponse HTTP 200 contenant la liste des enseignants convertis
     */
    @GetMapping()
    public ResponseEntity<List<TeacherDto>> findAll() {
        log.debug("Entrée dans TeacherController::findAll");
        List<TeacherDto> response = teacherService.findAll();
        log.debug("Liste des Teachers chargés (nombre={})", response.size());
        return ResponseEntity.ok().body(response);
    }
}
