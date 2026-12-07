package ru.yandex.practicum.filmorate.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.filmorate.exception.NotFoundException;
import ru.yandex.practicum.filmorate.model.Film;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class FilmService {

    private final List<Film> films = new ArrayList<>();
    private long seq = 1L;

    public Film createFilm(Film film) {
        film.setId(seq++);
        films.add(film);

        log.info("Добавлен фильм {}, id={}", film.getName(), film.getId());
        return film;
    }

    public Film updateFilm(Long id, Film updateFilm) {
        updateFilm.setId(id);
        Film updated = films.stream()
                .filter(f -> f.getId().equals(updateFilm.getId()))
                .map(user -> updateFilm)
                .findAny()
                .orElseThrow(() -> new NotFoundException(String.format("Фильм с id=%d не найден", id)));

        log.info("Изменен фильм с id={}", updated.getId());
        return updated;
    }

    public List<Film> getAll() {
        return films;
    }
}
