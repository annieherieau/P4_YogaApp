package com.openclassrooms.starterjwt.services;

import com.openclassrooms.starterjwt.dto.TeacherDto;
import com.openclassrooms.starterjwt.exception.BadRequestException;
import com.openclassrooms.starterjwt.exception.NotFoundException;
import com.openclassrooms.starterjwt.mapper.TeacherMapper;
import com.openclassrooms.starterjwt.models.Teacher;
import com.openclassrooms.starterjwt.repository.TeacherRepository;

import org.springframework.transaction.annotation.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/** Fournit les opérations de consultation des enseignants. */
@Slf4j
@Transactional
@Service
public class TeacherService {
    /** Dépôt utilisé pour rechercher les enseignants. */
    private final TeacherRepository teacherRepository;

    /** Convertisseur des enseignants vers les objets exposés par l’API. */
    private final TeacherMapper teacherMapper;

    /**
     * Initialise le service de consultation des enseignants.
     *
     * @param teacherRepository dépôt des enseignants
     * @param teacherMapper     convertisseur de données d’enseignant
     */
    public TeacherService(TeacherRepository teacherRepository, TeacherMapper teacherMapper) {
        this.teacherRepository = teacherRepository;
        this.teacherMapper = teacherMapper;
    }

    /**
     * Récupère les enseignants enregistrés.
     *
     * @return liste des dto enseignants, vide si aucun enregistrement
     */
    @Transactional(readOnly = true)
    public List<TeacherDto> findAll() {
        log.debug("Entrée dans TeacherService::findAll");
        log.debug("Chargement des Teachers");
        return teacherMapper.toDto(teacherRepository.findAll());
    }

    /**
     * Recherche un enseignant par son identifiant.
     *
     * @param id identifiant de l’enseignant
     * @return DTO de l'enseignant
     * @throws NotFoundException si enseignant introuvable
     */
    @Transactional(readOnly = true)
    public TeacherDto findById(String id) {
        log.debug("Entrée dans TeacherService::findById");
        log.debug("Recherche du Teacher (id={})", id);
        Long idL;
        try {
            idL = Long.valueOf(id);
        } catch (Exception e) {
            log.debug("Consultation d’enseignant refusée : identifiant invalide");
            throw new BadRequestException("Identifiant Teacher invalide");
        }

        return teacherRepository.findById(idL).map(teacherMapper::toDto)
                .orElseThrow(() -> new NotFoundException("Teacher", id));
    }
}
