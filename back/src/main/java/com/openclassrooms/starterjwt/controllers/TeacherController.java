package com.openclassrooms.starterjwt.controllers;

import com.openclassrooms.starterjwt.mapper.TeacherMapper;
import com.openclassrooms.starterjwt.models.Teacher;
import com.openclassrooms.starterjwt.services.TeacherService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Expose la consultation des enseignants de yoga. */
@Slf4j
@RestController
@RequestMapping("/api/teacher")
public class TeacherController {
    /** Convertisseur des enseignants vers les objets exposés par l’API. */
    private final TeacherMapper teacherMapper;
    /** Service de consultation des enseignants. */
    private final TeacherService teacherService;


    /**
     * Initialise le contrôleur des enseignants.
     *
     * @param teacherService service de consultation
     * @param teacherMapper convertisseur de données d’enseignant
     */
    public TeacherController(TeacherService teacherService,
                             TeacherMapper teacherMapper) {
        this.teacherMapper = teacherMapper;
        this.teacherService = teacherService;
    }

    /**
     * Consulte un enseignant par son identifiant.
     *
     * @param id identifiant d’enseignant reçu dans le chemin de la requête
     * @return réponse HTTP 200 contenant l’enseignant, 404 s’il est introuvable ou 400 si
     *     l’identifiant est invalide
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> findById(@PathVariable("id") String id) {
        log.debug("Entrée dans TeacherController::findById");
        try {
            Teacher teacher = this.teacherService.findById(Long.valueOf(id));

            if (teacher == null) {
                log.debug("Enseignant introuvable");
                return ResponseEntity.notFound().build();
            }

            log.debug("Enseignant trouvé (enseignantId={})", teacher.getId());
            return ResponseEntity.ok().body(this.teacherMapper.toDto(teacher));
        } catch (NumberFormatException e) {
            log.debug("Consultation d’enseignant refusée : identifiant invalide");
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Liste les enseignants enregistrés.
     *
     * @return réponse HTTP 200 contenant la liste des enseignants convertis
     */
    @GetMapping()
    public ResponseEntity<?> findAll() {
        log.debug("Entrée dans TeacherController::findAll");
        List<Teacher> teachers = this.teacherService.findAll();

        log.debug("Enseignants chargés (nombre={})", teachers.size());
        return ResponseEntity.ok().body(this.teacherMapper.toDto(teachers));
    }
}
