package ru.yandex.practicum.filmorate.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.filmorate.exception.NotFoundException;
import ru.yandex.practicum.filmorate.model.User;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class UserService {

    private final List<User> users = new ArrayList<>();
    private long seq = 1L;

    public User createUser(User user) {
        user.setId(seq++);
        users.add(user);

        log.info("Добавлен новый пользователь, email={}, id={}", user.getEmail(), user.getId());
        return user;
    }

    public User updateUser(Long id, User updateUser) {
        updateUser.setId(id);
        User updated = users.stream()
                .filter(u -> u.getId().equals(updateUser.getId()))
                .map(user -> updateUser)
                .findAny()
                .orElseThrow(() -> new NotFoundException(String.format("Пользователь с id=%d не найден", id)));

        log.info("Изменен пользователь id={}", id);
        return updated;
    }

    public List<User> getAll() {
        return users;
    }

}
