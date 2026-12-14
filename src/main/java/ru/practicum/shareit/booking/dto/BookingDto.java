package ru.practicum.shareit.booking.dto;

import com.fasterxml.jackson.annotation.JsonIncludeProperties;
import lombok.Data;
import ru.practicum.shareit.booking.Status;
import ru.practicum.shareit.item.dto.ItemShortDto;
import ru.practicum.shareit.user.dto.UserDto;

import java.time.LocalDateTime;

@Data
public class BookingDto {

    private Long id;

    private LocalDateTime start;

    private LocalDateTime end;

    private ItemShortDto item;

    @JsonIncludeProperties("id")
    private UserDto booker;

    private Status status;
}