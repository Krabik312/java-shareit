package ru.practicum.shareit.booking;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.user.User;

import java.time.LocalDate;

@Data
public class Booking {

    @Positive(message = "неверный id")
    Long id;

    @FutureOrPresent(message = "неверное время бронирования")
    LocalDate start;

    @FutureOrPresent(message = "неверное время бронирования")
    LocalDate end;

    Item item;

    User booker;

    Status status;

}
