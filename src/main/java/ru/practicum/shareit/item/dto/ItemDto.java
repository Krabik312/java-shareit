package ru.practicum.shareit.item.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import ru.practicum.shareit.request.ItemRequest;
import ru.practicum.shareit.user.User;

@Data
public class ItemDto {
    @Positive(message = "неверный id")
    Long id;

    @NotBlank(message = "название не может быть пустым")
    String name;

    @NotBlank(message = "описание не может быть пустым")
    String description;


    @NotNull(message = "Укажите доступность вещи")
    private Boolean available;

    User owner;

    ItemRequest request;
}
