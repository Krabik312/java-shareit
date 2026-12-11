package ru.practicum.shareit.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import ru.practicum.shareit.user.User;

import java.time.LocalDate;

@Data
public class ItemRequest {
    @Positive(message = "неверный id")
    Long id;

    @NotBlank(message = "описание не может быть пустым")
    String description;

    User requestor;

    @PastOrPresent(message = "неверное время запроса")
    LocalDate created;
}
