package ru.practicum.shareit.item.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class ItemDto {

    @Positive(message = "Неверный id")
    private Long id;

    @NotBlank(message = "Название не может быть пустым")
    private String name;

    @NotBlank(message = "Описание не может быть пустым")
    private String description;

    @NotNull(message = "Необходимо указать доступность вещи")
    private Boolean available;

    @JsonInclude(JsonInclude.Include.ALWAYS)
    private LocalDateTime lastBooking;

    @JsonInclude(JsonInclude.Include.ALWAYS)
    private LocalDateTime nextBooking;

    private List<CommentDto> comments = new ArrayList<>();
}