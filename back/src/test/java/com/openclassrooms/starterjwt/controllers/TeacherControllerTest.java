package com.openclassrooms.starterjwt.controllers;

import com.openclassrooms.starterjwt.dto.TeacherDto;
import com.openclassrooms.starterjwt.mapper.TeacherMapper;
import com.openclassrooms.starterjwt.repository.TeacherRepository;
import com.openclassrooms.starterjwt.services.TeacherService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

/**
 * Vérifie les réponses de {@link TeacherController}. Les cas d’erreur passent
 * par Spring MVC et le service réel avec un dépôt simulé.
 */
@ExtendWith(MockitoExtension.class)
class TeacherControllerTest {
    /** Service simulé qui fournit les enseignants recherchés ou listés. */
    @Mock
    private TeacherService teacherService;

    /** Dépôt simulé utilisé par le service réel dans les cas d’erreur. */
    @Mock
    private TeacherRepository teacherRepository;

    /** Mapper simulé fourni au service réel. */
    @Mock
    private TeacherMapper teacherMapper;

    /** Contrôleur soumis aux tests. */
    private TeacherController teacherController;

    /**
     * Exécute les requêtes des cas d’erreur avec le gestionnaire REST de
     * l’application.
     */
    private MockMvc mockMvc;

    /**
     * Initialise le contrôleur pour les appels directs et configure le parcours
     * HTTP des cas d’erreur avec le service réel.
     */
    @BeforeEach
    void setUp() {
        teacherController = new TeacherController(teacherService);
        TeacherService lookupService = new TeacherService(teacherRepository, teacherMapper);
        mockMvc = standaloneSetup(new TeacherController(lookupService)).setControllerAdvice(new ApiExceptionHandler())
                .build();
    }

    /**
     * Vérifie que la réponse HTTP 200 contient l’instance de DTO renvoyée par le
     * mapper.
     */
    @Test
    @DisplayName("Renvoie 200 et le DTO de l’enseignant trouvé")
    void findByIdReturnsMappedTeacherWhenFound() {
        TeacherDto teacherDto = new TeacherDto(1L, "Martin", "Alice", null, null);
        String id = "1";
        when(teacherService.findById(id)).thenReturn(teacherDto);

        ResponseEntity<TeacherDto> response = teacherController.findById(id);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isSameAs(teacherDto);
    }

    /**
     * Vérifie que l’absence d’enseignant dans le dépôt produit un HTTP 404 avec le
     * message attendu.
     *
     * @throws Exception si la requête simulée échoue
     */
    @Test
    @DisplayName("Renvoie 404 quand l’enseignant est introuvable")
    void findByIdReturnsNotFoundWhenTeacherIsAbsent() throws Exception {
        when(teacherRepository.findById(999L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/teacher/{id}", "999")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Teacher not found with id 999"));

        verify(teacherRepository).findById(999L);
    }

    /**
     * Vérifie que le service rejette un identifiant non numérique avant de
     * consulter le dépôt.
     *
     * @throws Exception si la requête simulée échoue
     */
    @Test
    @DisplayName("Renvoie 400 sans consulter le dépôt si l’identifiant est non numérique")
    void findByIdReturnsBadRequestWhenIdIsNotNumeric() throws Exception {
        mockMvc.perform(get("/api/teacher/{id}", "wrong")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Identifiant Teacher invalide"));

        verifyNoInteractions(teacherRepository);
    }

    /**
     * Vérifie que la liste vide renvoyée par le service donne une réponse HTTP 200
     * avec une liste vide.
     */
    @Test
    @DisplayName("Renvoie 200 et une liste vide quand aucun enseignant n’est enregistré")
    void findAllReturnsEmptyListWhenNoTeachersExist() {
        when(teacherService.findAll()).thenReturn(List.of());

        ResponseEntity<List<TeacherDto>> response = teacherController.findAll();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEmpty();
        verify(teacherService).findAll();
    }

    /**
     * Vérifie que la réponse HTTP 200 contient les DTO dans l’ordre fourni par le
     * service.
     */
    @Test
    @DisplayName("Renvoie 200 et la liste des DTO quand des enseignants sont enregistrés")
    void findAllReturnsTeacherDtosWhenListIsPopulated() {
        List<TeacherDto> teacherDtos = List.of(new TeacherDto(1L, "Martin", "Alice", null, null),
                new TeacherDto(2L, "Bernard", "Samir", null, null));
        when(teacherService.findAll()).thenReturn(teacherDtos);

        ResponseEntity<List<TeacherDto>> response = teacherController.findAll();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(teacherDtos);
    }
}
