package com.openclassrooms.starterjwt.mapper;

import com.openclassrooms.starterjwt.dto.TeacherDto;
import com.openclassrooms.starterjwt.models.Teacher;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** Vérifie les conversions réalisées par le mapper MapStruct généré pour {@link Teacher}. */
class TeacherMapperTest {
    /** Implémentation de {@link TeacherMapper} générée par MapStruct. */
    private final TeacherMapper teacherMapper = new TeacherMapperImpl();

    /** Vérifie que chaque conversion préserve l’identifiant, les noms et les deux horodatages. */
    @Test
    @DisplayName("Conserve tous les champs dans les deux sens")
    void mapsTeacherAndDtoWithAllFields() {
        LocalDateTime createdAt = LocalDateTime.of(2025, 1, 10, 9, 0);
        LocalDateTime updatedAt = LocalDateTime.of(2025, 2, 15, 14, 30);
        Teacher teacher = new Teacher()
                .setId(1L)
                .setFirstName("Alice")
                .setLastName("Martin")
                .setCreatedAt(createdAt)
                .setUpdatedAt(updatedAt);
        TeacherDto teacherDto = new TeacherDto(1L, "Martin", "Alice", createdAt, updatedAt);

        assertThat(teacherMapper.toDto(teacher)).isEqualTo(teacherDto);
        // Teacher.equals compare uniquement l’identifiant.
        assertThat(teacherMapper.toEntity(teacherDto)).usingRecursiveComparison().isEqualTo(teacher);
    }

    /** Vérifie que les conversions vers les entités et vers les DTO renvoient une liste vide pour une source vide. */
    @Test
    @DisplayName("Convertit les listes vides dans les deux sens")
    void mapsEmptyListsToEmptyLists() {
        assertThat(teacherMapper.toDto(List.of())).isEmpty();
        assertThat(teacherMapper.toEntity(List.of())).isEmpty();
    }

    /** Vérifie que chaque conversion conserve les éléments dans l’ordre de la liste source. */
    @Test
    @DisplayName("Préserve l’ordre des enseignants dans les deux sens")
    void mapsPopulatedListsInSourceOrder() {
        // Les identifiants décroissants permettent de détecter un tri par identifiant.
        Teacher samir = new Teacher().setId(2L).setFirstName("Samir").setLastName("Bernard");
        Teacher alice = new Teacher().setId(1L).setFirstName("Alice").setLastName("Martin");
        TeacherDto samirDto = new TeacherDto(2L, "Bernard", "Samir", null, null);
        TeacherDto aliceDto = new TeacherDto(1L, "Martin", "Alice", null, null);

        assertThat(teacherMapper.toDto(List.of(samir, alice))).containsExactly(samirDto, aliceDto);
        assertThat(teacherMapper.toEntity(List.of(samirDto, aliceDto)))
                .usingRecursiveComparison()
                .isEqualTo(List.of(samir, alice));
    }
}
