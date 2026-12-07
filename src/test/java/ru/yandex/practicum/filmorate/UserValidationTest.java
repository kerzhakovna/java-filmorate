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
import ru.yandex.practicum.filmorate.model.User;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

public class UserValidationTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    private User user;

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
        user = User.builder()
                .email("user@mail.ru")
                .login("username")
                .name("User Name")
                .birthday(LocalDate.of(1995, 5, 15))
                .build();
    }

    @Test
    void shouldPassValidationWhenUserIsValid() {
        assertThat(validator.validate(user)).isEmpty();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   ", "\t", "\n"})
    void shouldFailValidationWhenEmailIsBlank(String email) {
        user.setEmail(email);
        assertViolation("email", "Email не может быть пустым");
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "usermail.ru",
            "user@",
            "@mail.ru",
            "user@@mail.ru",
            "user name@mail.ru"
    })
    void shouldFailValidationWhenEmailIsInvalid(String email) {
        user.setEmail(email);
        assertViolation("email", "Некорректный формат email");
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "user@mail.ru",
            "user.name@gmail.com",
            "user+test@example.com",
            "user123@example.org"
    })
    void shouldPassValidationWhenEmailIsValid(String email) {
        user.setEmail(email);
        assertThat(validator.validate(user)).isEmpty();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   ", "\t", "\n"})
    void shouldFailValidationWhenLoginIsBlank(String login) {
        user.setLogin(login);
        assertViolation("login", "Логин не может быть пустым");
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "user name",
            " username",
            "username ",
            "user\tname",
            "user\nname"
    })
    void shouldFailValidationWhenLoginContainsWhitespace(String login) {
        user.setLogin(login);
        assertViolation("login", "Логин не может содержать пробелы");
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "username",
            "user123",
            "user_name",
            "user-name",
            "user.name"
    })
    void shouldPassValidationWhenLoginIsValid(String login) {
        user.setLogin(login);
        assertThat(validator.validate(user)).isEmpty();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   ", "User Name"})
    void shouldPassValidationWhenNameIsOptional(String name) {
        user.setName(name);
        assertThat(validator.validate(user)).isEmpty();
    }

    @Test
    void shouldFailValidationWhenBirthdayIsInFuture() {
        user.setBirthday(LocalDate.now().plusDays(1));
        assertViolation("birthday", "Дата рождения не должна быть в будущем");
    }

    @Test
    void shouldPassValidationWhenBirthdayIsToday() {
        user.setBirthday(LocalDate.now());
        assertThat(validator.validate(user)).isEmpty();
    }

    @Test
    void shouldPassValidationWhenBirthdayIsInPast() {
        user.setBirthday(LocalDate.now().minusDays(1));
        assertThat(validator.validate(user)).isEmpty();
    }

    @Test
    void shouldPassValidationWhenBirthdayIsNull() {
        user.setBirthday(null);
        assertThat(validator.validate(user)).isEmpty();
    }

    private void assertViolation(String field, String message) {
        assertThat(validator.validate(user))
                .anySatisfy(violation -> {
                    assertThat(violation.getPropertyPath().toString())
                            .isEqualTo(field);

                    assertThat(violation.getMessage())
                            .isEqualTo(message);
                });
    }
}
