package ru.yandex.practicum.filmorate;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import ru.yandex.practicum.filmorate.model.Film;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

public class FilmValidationTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    private Film film;

    @BeforeAll
    static void init() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void destroy() {
        factory.close();
    }

    @BeforeEach
    void setUp() {
        film = Film.builder()
                .name("Interstellar")
                .description("Описание фильма")
                .releaseDate(LocalDate.of(2014, 11, 7))
                .duration(169)
                .build();
    }

    @Test
    void shouldPassValidationWhenFilmIsValid() {
        assertThat(validator.validate(film)).isEmpty();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   ", "\t", "\n"})
    void shouldFailValidationWhenNameIsBlank(String name) {
        film.setName(name);
        assertViolation("name", "Название фильма не должно быть пустым");
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 199, 200})
    void shouldPassValidationWhenDescriptionLengthIsValid(int length) {
        film.setDescription("a".repeat(length));
        assertThat(validator.validate(film)).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(ints = {201, 202, 1000})
    void shouldFailValidationWhenDescriptionIsTooLong(int length) {
        film.setDescription("a".repeat(length));

        assertViolation(
                "description",
                "Максимальная длина строки 200 символов"
        );
    }

    @Test
    void shouldPassValidationWhenDescriptionIsNull() {
        film.setDescription(null);

        assertThat(validator.validate(film)).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {"1895-12-27", "1895-01-01", "1800-01-01"})
    void shouldFailValidationWhenReleaseDateIsBeforeMinDate(String date) {
        film.setReleaseDate(LocalDate.parse(date));

        assertViolation(
                "releaseDate",
                "Дата релиза не может быть раньше 28.12.1895"
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {"1895-12-28", "1895-12-29", "2014-11-07"})
    void shouldPassValidationWhenReleaseDateIsValid(String date) {
        film.setReleaseDate(LocalDate.parse(date));

        assertThat(validator.validate(film)).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(ints = {-100, -1, 0})
    void shouldFailValidationWhenDurationIsNotPositive(int duration) {
        film.setDuration(duration);
        assertViolation("duration", "Продолжительность фильма должна быть положительным числом");
    }

    @Test
    void shouldFailValidationWhenDurationIsNull() {
        film.setDuration(null);
        assertViolation("duration", "Продолжительность фильма обязательна");
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 169, Integer.MAX_VALUE})
    void shouldPassValidationWhenDurationIsPositive(int duration) {
        film.setDuration(duration);
        assertThat(validator.validate(film)).isEmpty();
    }

    private void assertViolation(String field, String message) {
        assertThat(validator.validate(film))
                .singleElement()
                .satisfies(violation -> {
                    assertThat(violation.getPropertyPath().toString())
                            .isEqualTo(field);

                    assertThat(violation.getMessage())
                            .isEqualTo(message);
                });
    }
}
