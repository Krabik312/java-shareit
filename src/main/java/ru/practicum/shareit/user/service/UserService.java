package ru.practicum.shareit.user.service;

import ru.practicum.shareit.user.User;
import ru.practicum.shareit.user.dto.UserDto;

public interface UserService {

    UserDto createUser(User user);

    UserDto updateUser(Long userId, User user);

    UserDto getUser(Long userId);

    void deleteUser(Long userId);
}