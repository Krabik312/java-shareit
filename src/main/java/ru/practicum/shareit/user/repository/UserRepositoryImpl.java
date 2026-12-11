package ru.practicum.shareit.user.repository;

import org.springframework.stereotype.Repository;
import ru.practicum.shareit.user.User;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

@Repository
public class UserRepositoryImpl implements UserRepository {

    private final Map<Long, User> userMap = new HashMap<>();
    private long nextId = 1;

    @Override
    public User createUser(User user) {
        user.setId(nextId++);
        userMap.put(user.getId(), user);
        return user;
    }

    @Override
    public User updateUser(User user) {
        userMap.put(user.getId(), user);
        return user;
    }

    @Override
    public Optional<User> findById(Long userId) {
        return Optional.ofNullable(userMap.get(userId));
    }

    @Override
    public boolean existsByEmail(String email) {
        return userMap.values().stream()
                .anyMatch(user ->
                        Objects.equals(user.getEmail(), email));
    }

    @Override
    public boolean existsByEmailAndIdNot(String email, Long userId) {
        return userMap.values().stream()
                .anyMatch(user ->
                        !Objects.equals(user.getId(), userId)
                                && Objects.equals(user.getEmail(), email));
    }

    @Override
    public void deleteUser(Long userId) {
        userMap.remove(userId);
    }
}