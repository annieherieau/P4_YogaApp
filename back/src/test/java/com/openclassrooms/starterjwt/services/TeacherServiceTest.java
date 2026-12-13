package com.openclassrooms.starterjwt.services;

import com.openclassrooms.starterjwt.models.Teacher;
import com.openclassrooms.starterjwt.repository.TeacherRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Vérifie le comportement de {@link TeacherService} avec un dépôt simulé. */
@ExtendWith(MockitoExtension.class)
class TeacherServiceTest {
    /** Dépôt simulé qui fournit les résultats de recherche propres à chaque scénario. */
    @Mock
    private TeacherRepository teacherRepository;

    /** Service soumis aux tests. */
    private TeacherService teacherService;

    /** Crée une nouvelle instance du service avec le dépôt simulé avant chaque test. */
    @BeforeEach
    void setUp() {
        teacherService = new TeacherService(teacherRepository);
    }

    /** Vérifie que le service renvoie l’instance fournie par le dépôt pour l’identifiant demandé. */
    @Test
    void findByIdReturnsTeacherWhenFound() {
        Long id = 1L;
        Teacher teacher = new Teacher().setId(id).setFirstName("Alice").setLastName("Martin");
        when(teacherRepository.findById(id)).thenReturn(Optional.of(teacher));

        assertThat(teacherService.findById(id)).isSameAs(teacher);
    }

    /** Vérifie que le service renvoie {@code null} lorsque le dépôt ne trouve pas l’enseignant demandé. */
    @Test
    void findByIdReturnsNullWhenTeacherIsAbsent() {
        Long id = 2L;
        when(teacherRepository.findById(id)).thenReturn(Optional.empty());

        assertThat(teacherService.findById(id)).isNull();
        verify(teacherRepository).findById(id);
    }

    /** Vérifie que le service renvoie les deux enseignants dans l’ordre fourni par le dépôt. */
    @Test
    void findAllReturnsTeachersWhenListIsPopulated() {
        Teacher alice = new Teacher().setId(1L).setFirstName("Alice").setLastName("Martin");
        Teacher samir = new Teacher().setId(2L).setFirstName("Samir").setLastName("Bernard");
        when(teacherRepository.findAll()).thenReturn(List.of(alice, samir));

        assertThat(teacherService.findAll()).containsExactly(alice, samir);
    }

    /** Vérifie que le service renvoie une liste vide lorsque le dépôt ne contient aucun enseignant. */
    @Test
    void findAllReturnsEmptyListWhenNoTeachersExist() {
        when(teacherRepository.findAll()).thenReturn(List.of());

        assertThat(teacherService.findAll()).isEmpty();
        verify(teacherRepository).findAll();
    }
}
