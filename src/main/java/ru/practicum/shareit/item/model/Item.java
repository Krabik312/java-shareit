package ru.practicum.shareit.item.model;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import ru.practicum.shareit.request.ItemRequest;
import ru.practicum.shareit.user.User;

@Data
public class Item {

    @Positive(message = "неверный id")
    Long id;

    @NotBlank(message = "название не может быть пустым")
    String name;

    @NotBlank(message = "описание не может быть пустым")
    String description;


    Boolean available;

    User owner;

    ItemRequest request;
}
