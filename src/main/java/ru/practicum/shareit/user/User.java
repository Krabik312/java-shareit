package ru.practicum.shareit.user;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Positive(message = "неверный id")
    private Long id;

    @NotBlank(message = "имя не может быть пустым")
    private String name;

    @Email(message = "неверный email")
    @NotBlank(message = "email не может быть пустым")
    private String email;
}
