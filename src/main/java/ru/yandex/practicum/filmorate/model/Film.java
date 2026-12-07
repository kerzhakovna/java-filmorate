package ru.yandex.practicum.filmorate.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ru.yandex.practicum.filmorate.annotation.MinDate;

import java.time.LocalDate;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Film {
    private Long id;

    @NotBlank(message = "Название фильма не должно быть пустым")
    private String name;

    @Size(max = 200, message = "Максимальная длина строки 200 символов")
    private String description;

    @MinDate(value = "1895-12-28", message = "Дата релиза не может быть раньше 28.12.1895")
    private LocalDate releaseDate;

    @NotNull(message = "Продолжительность фильма обязательна")
    @Positive(message = "Продолжительность фильма должна быть положительным числом")
    private Integer duration;
}
