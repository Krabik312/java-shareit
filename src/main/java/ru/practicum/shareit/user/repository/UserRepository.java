package ru.practicum.shareit.user.repository;

import ru.practicum.shareit.user.User;

import java.util.Optional;

public interface UserRepository {

    User createUser(User user);

    User updateUser(User user);

    Optional<User> findById(Long userId);

    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(String email, Long userId);

    void deleteUser(Long userId);
}