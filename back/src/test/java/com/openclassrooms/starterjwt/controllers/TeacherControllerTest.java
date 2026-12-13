package com.openclassrooms.starterjwt.controllers;

import com.openclassrooms.starterjwt.dto.TeacherDto;
import com.openclassrooms.starterjwt.mapper.TeacherMapper;
import com.openclassrooms.starterjwt.models.Teacher;
import com.openclassrooms.starterjwt.services.TeacherService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/** Vérifie par appel direct les réponses de {@link TeacherController} avec des dépendances simulées. */
@ExtendWith(MockitoExtension.class)
class TeacherControllerTest {
    /** Service simulé qui fournit les enseignants recherchés ou listés. */
    @Mock
    private TeacherService teacherService;

    /** Mapper simulé qui fournit les DTO attendus dans les réponses. */
    @Mock
    private TeacherMapper teacherMapper;

    /** Contrôleur soumis aux tests. */
    private TeacherController teacherController;

    /** Crée un contrôleur avec le service et le mapper simulés avant chaque test. */
    @BeforeEach
    void setUp() {
        teacherController = new TeacherController(teacherService, teacherMapper);
    }

    /** Vérifie que la réponse HTTP 200 contient l’instance de DTO renvoyée par le mapper. */
    @Test
    @DisplayName("Renvoie 200 et le DTO de l’enseignant trouvé")
    void findByIdReturnsMappedTeacherWhenFound() {
        Teacher teacher = new Teacher().setId(1L).setFirstName("Alice").setLastName("Martin");
        TeacherDto teacherDto = new TeacherDto(1L, "Martin", "Alice", null, null);
        when(teacherService.findById(1L)).thenReturn(teacher);
        when(teacherMapper.toDto(teacher)).thenReturn(teacherDto);

        ResponseEntity<?> response = teacherController.findById("1");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isSameAs(teacherDto);
    }

    /** Vérifie que la recherche d’un enseignant absent renvoie HTTP 404 sans corps ni appel au mapper. */
    @Test
    @DisplayName("Renvoie 404 quand l’enseignant est introuvable")
    void findByIdReturnsNotFoundWhenTeacherIsAbsent() {
        when(teacherService.findById(2L)).thenReturn(null);

        ResponseEntity<?> response = teacherController.findById("2");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNull();
        verify(teacherService).findById(2L);
        verifyNoInteractions(teacherMapper);
    }

    /** Vérifie qu’un identifiant non numérique entraîne une réponse HTTP 400 sans solliciter les dépendances. */
    @Test
    @DisplayName("Renvoie 400 sans appeler le service si l’identifiant est non numérique")
    void findByIdReturnsBadRequestWhenIdIsNotNumeric() {
        ResponseEntity<?> response = teacherController.findById("abc");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNull();
        verifyNoInteractions(teacherService, teacherMapper);
    }

    /** Vérifie que la liste vide est transmise au mapper et que la réponse HTTP 200 contient une liste vide. */
    @Test
    @DisplayName("Renvoie 200 et une liste vide quand aucun enseignant n’est enregistré")
    void findAllReturnsEmptyListWhenNoTeachersExist() {
        List<Teacher> teachers = List.of();
        when(teacherService.findAll()).thenReturn(teachers);
        when(teacherMapper.toDto(teachers)).thenReturn(List.of());

        ResponseEntity<?> response = teacherController.findAll();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(List.of());
        verify(teacherMapper).toDto(teachers);
    }

    /** Vérifie que la réponse HTTP 200 contient les DTO dans l’ordre fourni par le mapper. */
    @Test
    @DisplayName("Renvoie 200 et la liste des DTO quand des enseignants sont enregistrés")
    void findAllReturnsMappedTeachersWhenListIsPopulated() {
        Teacher alice = new Teacher().setId(1L).setFirstName("Alice").setLastName("Martin");
        Teacher samir = new Teacher().setId(2L).setFirstName("Samir").setLastName("Bernard");
        List<Teacher> teachers = List.of(alice, samir);
        List<TeacherDto> teacherDtos = List.of(
                new TeacherDto(1L, "Martin", "Alice", null, null),
                new TeacherDto(2L, "Bernard", "Samir", null, null));
        when(teacherService.findAll()).thenReturn(teachers);
        when(teacherMapper.toDto(teachers)).thenReturn(teacherDtos);

        ResponseEntity<?> response = teacherController.findAll();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(teacherDtos);
    }
}
