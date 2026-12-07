package ru.yandex.practicum.filmorate.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ru.yandex.practicum.filmorate.model.Film;
import ru.yandex.practicum.filmorate.service.FilmService;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "/films")
public class FilmController {

    private final FilmService filmService;

    @PostMapping
    public Film createFilm(@Valid @RequestBody Film film) {
        return filmService.createFilm(film);
    }

    @PutMapping("/{filmId}")
    public Film updateFilm(@PathVariable Long filmId, @Valid @RequestBody Film film) {
        return filmService.updateFilm(filmId, film);
    }

    @GetMapping
    public List<Film> getAll() {
        return filmService.getAll();
    }

}
