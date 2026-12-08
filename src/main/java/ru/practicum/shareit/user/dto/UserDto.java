package ru.practicum.shareit.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class UserDto {
    @Positive(message = "неверный id")
    Long id;

    @NotNull(message = "имя не может быть пустым")
    String name;

    @Email(message = "неверный email")
    @NotBlank(message = "email не может быть пустым")
    String email;
}
