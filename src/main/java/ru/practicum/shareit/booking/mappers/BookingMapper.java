package ru.practicum.shareit.booking.mappers;

import ru.practicum.shareit.booking.Booking;
import ru.practicum.shareit.booking.dto.BookingDto;
import ru.practicum.shareit.booking.dto.BookingRequest;
import ru.practicum.shareit.item.mappers.ItemMapper;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.user.User;
import ru.practicum.shareit.user.mappers.UserMapper;

public class BookingMapper {

    public static BookingDto bookingToBookingDto(Booking booking) {
        BookingDto bookingDto = new BookingDto();

        bookingDto.setId(booking.getId());
        bookingDto.setStart(booking.getStart());
        bookingDto.setEnd(booking.getEnd());
        bookingDto.setStatus(booking.getStatus());
        bookingDto.setItem(ItemMapper.itemToShortDto(booking.getItem()));
        bookingDto.setBooker(UserMapper.userToDto(booking.getBooker()));

        return bookingDto;
    }

    public static Booking requestToBooking(
            BookingRequest request,
            User booker,
            Item item) {

        Booking booking = new Booking();

        booking.setStart(request.getStart());
        booking.setEnd(request.getEnd());
        booking.setItem(item);
        booking.setBooker(booker);

        return booking;
    }
}