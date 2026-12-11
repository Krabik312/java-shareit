package ru.practicum.shareit.user.service;

import jakarta.validation.Validator;
import org.springframework.stereotype.Service;
import ru.practicum.shareit.exceptions.ConflictException;
import ru.practicum.shareit.exceptions.NotFoundException;
import ru.practicum.shareit.exceptions.ValidException;
import ru.practicum.shareit.user.User;
import ru.practicum.shareit.user.dto.UserDto;
import ru.practicum.shareit.user.mappers.UserMapper;
import ru.practicum.shareit.user.repository.UserRepository;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final Validator validator;

    public UserServiceImpl(
            UserRepository userRepository,
            Validator validator) {

        this.userRepository = userRepository;
        this.validator = validator;
    }

    @Override
    public UserDto createUser(User user) {
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new ConflictException(
                    "Этот email уже зарегистрирован");
        }

        User savedUser = userRepository.createUser(user);
        return UserMapper.userToDto(savedUser);
    }

    @Override
    public UserDto updateUser(Long userId, User user) {
        User existingUser = findUserOrThrow(userId);

        if (user.getEmail() != null) {
            var errors = validator.validateProperty(user, "email");

            if (!errors.isEmpty()) {
                throw new ValidException(
                        errors.iterator().next().getMessage());
            }

            if (userRepository.existsByEmailAndIdNot(
                    user.getEmail(), userId)) {

                throw new ConflictException(
                        "Этот email уже зарегистрирован");
            }
        }

        existingUser.setEmail(user.getEmail());

        if (user.getName() != null && !user.getName().isBlank()) {
            existingUser.setName(user.getName());
        }

        return UserMapper.userToDto(existingUser);
    }

    @Override
    public UserDto getUser(Long userId) {
        User user = findUserOrThrow(userId);
        return UserMapper.userToDto(user);
    }

    @Override
    public void deleteUser(Long userId) {
        findUserOrThrow(userId);
        userRepository.deleteUser(userId);
    }

    private User findUserOrThrow(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() ->
                        new NotFoundException(
                                "Такого пользователя не существует"));
    }
}