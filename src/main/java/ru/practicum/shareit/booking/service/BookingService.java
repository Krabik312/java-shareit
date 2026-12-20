package ru.practicum.shareit.booking.service;

import ru.practicum.shareit.booking.BookingState;
import ru.practicum.shareit.booking.dto.BookingDto;
import ru.practicum.shareit.booking.dto.BookingRequest;

import java.util.List;

public interface BookingService {

    BookingDto createBooking(Long userId, BookingRequest bookingRequest);

    BookingDto changeBookingStatus(Long bookingId, boolean approved, Long userId);

    BookingDto getBooking(Long bookingId, Long userId);

    List<BookingDto> getAllBookings(BookingState state, Long userId);

    List<BookingDto> getAllBookedItems(BookingState state, Long userId);
}