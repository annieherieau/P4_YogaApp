package com.openclassrooms.starterjwt.models;

import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;

/** Vérifie le contrat d’égalité et les contraintes de validation de {@link Teacher}. */
class TeacherTest {
    /** Fabrique Jakarta Validation partagée par les tests de validation. */
    private static ValidatorFactory validatorFactory;

    /** Initialise la fabrique à partir du fournisseur de validation par défaut avant les tests. */
    @BeforeAll
    static void setUpValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
    }

    /** Libère les ressources de la fabrique après les tests. */
    @AfterAll
    static void closeValidatorFactory() {
        validatorFactory.close();
    }

    /**
     * Vérifie que l’identifiant détermine l’égalité entre enseignants et que deux enseignants égaux
     * ont le même code de hachage.
     */
    @Test
    @DisplayName("L’égalité et le code de hachage reposent sur l’identifiant")
    void equalsAndHashCodeUseTeacherId() {
        Teacher teacher = new Teacher().setId(1L).setFirstName("Alice").setLastName("Martin");
        Teacher sameId = new Teacher().setId(1L).setFirstName("Samir").setLastName("Bernard");
        Teacher differentId = new Teacher().setId(2L).setFirstName("Alice").setLastName("Martin");

        assertThat(teacher).isEqualTo(sameId).hasSameHashCodeAs(sameId);
        assertThat(teacher).isNotEqualTo(differentId);
    }

    /**
     * Vérifie qu’une valeur invalide déclenche exactement une violation, sur le champ attendu.
     *
     * @param scenario libellé affiché pour le cas de test
     * @param teacher enseignant dont un seul champ est invalide
     * @param invalidField nom du champ sur lequel la violation est attendue
     */
    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidNames")
    void rejectsInvalidName(String scenario, Teacher teacher, String invalidField) {
        assertThat(validatorFactory.getValidator().validate(teacher))
                .extracting(violation -> violation.getPropertyPath().toString())
                .containsExactly(invalidField);
    }

    /**
     * Fournit les cas où le prénom ou le nom est blanc ou contient 21 caractères.
     *
     * @return flux contenant le libellé du scénario, l’enseignant et le nom du champ attendu pour chaque cas
     */
    private static Stream<Arguments> invalidNames() {
        // L’autre champ reste valide pour isoler la violation attendue.
        return Stream.of(
                arguments("Prénom blanc", new Teacher().setFirstName("   ").setLastName("Martin"), "firstName"),
                arguments("Prénom de 21 caractères", new Teacher().setFirstName("a".repeat(21)).setLastName("Martin"), "firstName"),
                arguments("Nom blanc", new Teacher().setFirstName("Alice").setLastName("   "), "lastName"),
                arguments("Nom de 21 caractères", new Teacher().setFirstName("Alice").setLastName("m".repeat(21)), "lastName")
        );
    }

    /** Vérifie que le prénom et le nom peuvent tous deux atteindre la limite de 20 caractères. */
    @Test
    @DisplayName("Le prénom et le nom acceptent 20 caractères")
    void acceptsNamesAtMaximumLength() {
        Teacher teacher = new Teacher().setFirstName("a".repeat(20)).setLastName("m".repeat(20));

        assertThat(validatorFactory.getValidator().validate(teacher)).isEmpty();
    }
}
