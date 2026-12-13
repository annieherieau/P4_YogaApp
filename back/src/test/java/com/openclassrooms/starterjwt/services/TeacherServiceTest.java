package com.openclassrooms.starterjwt.services;

import com.openclassrooms.starterjwt.dto.TeacherDto;
import com.openclassrooms.starterjwt.exception.NotFoundException;
import com.openclassrooms.starterjwt.mapper.TeacherMapper;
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
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/** Vérifie le comportement de {@link TeacherService} avec un dépôt simulé. */
@ExtendWith(MockitoExtension.class)
class TeacherServiceTest {
    /**
     * Dépôt simulé qui fournit les résultats de recherche propres à chaque
     * scénario.
     */
    @Mock
    private TeacherRepository teacherRepository;

    /** Mapper simulé qui fournit les DTO attendus dans les réponses. */
    @Mock
    private TeacherMapper teacherMapper;

    /** Service soumis aux tests. */
    private TeacherService teacherService;

    /**
     * Crée une nouvelle instance du service avec le dépôt simulé avant chaque test.
     */
    @BeforeEach
    void setUp() {
        teacherService = new TeacherService(teacherRepository, teacherMapper);
    }

    /** Vérifie que le service recherche l’enseignant par son identifiant numérique et renvoie le DTO du mapper. */
    @Test
    void findByIdReturnsTeacherDtoWhenFound() {
        Teacher teacher = new Teacher().setId(1L).setFirstName("Alice").setLastName("Martin");
        TeacherDto teacherDto = new TeacherDto(1L, "Martin", "Alice", null, null);
        when(teacherRepository.findById(1L)).thenReturn(Optional.of(teacher));
        when(teacherMapper.toDto(teacher)).thenReturn(teacherDto);

        assertThat(teacherService.findById("1")).isSameAs(teacherDto);
    }

    /** Vérifie que le service lève une {@link NotFoundException} si le dépôt ne trouve pas l’enseignant. */
    @Test
    void findByIdThrowsNotFoundWhenTeacherIsAbsent() {
        when(teacherRepository.findById(2L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> teacherService.findById("2"))
                .isInstanceOf(NotFoundException.class);
        verify(teacherRepository).findById(2L);
        verifyNoInteractions(teacherMapper);
    }

    /**
     * Vérifie que le service transmet la liste du dépôt au mapper et renvoie ses DTO dans le même ordre.
     */
    @Test
    void findAllReturnsTeacherDtosWhenListIsPopulated() {
        Teacher alice = new Teacher().setId(1L).setFirstName("Alice").setLastName("Martin");
        Teacher samir = new Teacher().setId(2L).setFirstName("Samir").setLastName("Bernard");
        List<Teacher> teachers = List.of(alice, samir);
        List<TeacherDto> teacherDtos = List.of(
                new TeacherDto(1L, "Martin", "Alice", null, null),
                new TeacherDto(2L, "Bernard", "Samir", null, null));
        when(teacherRepository.findAll()).thenReturn(teachers);
        when(teacherMapper.toDto(teachers)).thenReturn(teacherDtos);

        assertThat(teacherService.findAll()).containsExactlyElementsOf(teacherDtos);
    }

    /**
     * Vérifie que le service renvoie une liste vide lorsque le dépôt ne contient
     * aucun enseignant.
     */
    @Test
    void findAllReturnsEmptyListWhenNoTeachersExist() {
        when(teacherRepository.findAll()).thenReturn(List.of());

        assertThat(teacherService.findAll()).isEmpty();
        verify(teacherRepository).findAll();
    }
}
