package com.openclassrooms.starterjwt.services;

import com.openclassrooms.starterjwt.models.Teacher;
import com.openclassrooms.starterjwt.repository.TeacherRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/** Fournit les opérations de consultation des enseignants. */
@Slf4j
@Service
public class TeacherService {
    /** Dépôt utilisé pour rechercher les enseignants. */
    private final TeacherRepository teacherRepository;

    /**
     * Initialise le service de consultation des enseignants.
     *
     * @param teacherRepository dépôt des enseignants
     */
    public TeacherService(TeacherRepository teacherRepository) {
        this.teacherRepository = teacherRepository;
    }

    /**
     * Récupère les enseignants enregistrés.
     *
     * @return liste des enseignants renvoyée par le dépôt
     */
    public List<Teacher> findAll() {
        log.debug("Entrée dans TeacherService::findAll");
        return this.teacherRepository.findAll();
    }

    /**
     * Recherche un enseignant par son identifiant.
     *
     * @param id identifiant de l’enseignant
     * @return enseignant trouvé, ou {@code null} s’il est introuvable
     */
    public Teacher findById(Long id) {
        log.debug("Entrée dans TeacherService::findById");
        return this.teacherRepository.findById(id).orElse(null);
    }
}
