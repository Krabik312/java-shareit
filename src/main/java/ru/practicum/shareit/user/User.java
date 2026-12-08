package ru.practicum.shareit.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class User {

    @Positive(message = "неверный id")
    Long id;

    @NotBlank(message = "имя не может быть пустым")
    String name;

    @Email(message = "неверный email")
    @NotBlank(message = "email не может быть пустым")
    String email;
}
