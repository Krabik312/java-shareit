package ru.practicum.shareit.booking.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class BookingRequest {

    @NotNull(message = "Не указан идентификатор вещи")
    @Positive(message = "Некорректный идентификатор вещи")
    private Long itemId;

    @NotNull(message = "Не указано начало бронирования")
    @FutureOrPresent(message = "Начало бронирования не может быть в прошлом")
    private LocalDateTime start;

    @NotNull(message = "Не указано окончание бронирования")
    @Future(message = "Окончание бронирования должно быть в будущем")
    private LocalDateTime end;
}