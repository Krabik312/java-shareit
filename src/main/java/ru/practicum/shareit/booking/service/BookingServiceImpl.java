package ru.practicum.shareit.booking.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.shareit.booking.Booking;
import ru.practicum.shareit.booking.BookingState;
import ru.practicum.shareit.booking.Status;
import ru.practicum.shareit.booking.dto.BookingDto;
import ru.practicum.shareit.booking.dto.BookingRequest;
import ru.practicum.shareit.booking.mappers.BookingMapper;
import ru.practicum.shareit.booking.repository.BookingRepository;
import ru.practicum.shareit.exceptions.NotFoundException;
import ru.practicum.shareit.exceptions.ValidException;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.item.repository.ItemRepository;
import ru.practicum.shareit.user.User;
import ru.practicum.shareit.user.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookingServiceImpl implements BookingService {

    private static final List<Status> BLOCKING_STATUSES =
            List.of(Status.WAITING, Status.APPROVED);

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final ItemRepository itemRepository;

    @Override
    @Transactional
    public BookingDto createBooking(Long userId, BookingRequest bookingRequest) {
        User booker = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Пользователь не найден"));

        Item item = itemRepository.findById(bookingRequest.getItemId())
                .orElseThrow(() -> new NotFoundException("Вещь не найдена"));

        if (!bookingRequest.getEnd().isAfter(bookingRequest.getStart())) {
            throw new ValidException("Некорректные даты бронирования");
        }

        if (!Boolean.TRUE.equals(item.getAvailable())) {
            throw new ValidException("Вещь недоступна для аренды");
        }

        boolean hasOverlappingBooking = bookingRepository.existsOverlappingBooking(
                item.getId(),
                bookingRequest.getStart(),
                bookingRequest.getEnd(),
                BLOCKING_STATUSES
        );

        if (hasOverlappingBooking) {
            throw new ValidException("Вещь уже забронирована на указанное время");
        }

        Booking booking = BookingMapper.requestToBooking(bookingRequest, booker, item);

        booking.setStatus(Status.WAITING);

        return BookingMapper.bookingToBookingDto(bookingRepository.save(booking));
    }

    @Override
    @Transactional
    public BookingDto changeBookingStatus(Long bookingId, boolean approved, Long userId) {
        Booking booking = findBookingOrThrow(bookingId);

        if (!booking.getItem().getOwner().getId().equals(userId)) {
            throw new ValidException("Вы не можете ответить на эту бронь");
        }

        booking.setStatus(approved ? Status.APPROVED : Status.REJECTED);

        return BookingMapper.bookingToBookingDto(booking);
    }

    @Override
    public BookingDto getBooking(Long bookingId, Long userId) {
        Booking booking = findBookingOrThrow(bookingId);

        if (!booking.getBooker().getId().equals(userId)
                && !booking.getItem().getOwner().getId().equals(userId)) {
            throw new ValidException("У вас нет доступа к этой брони");
        }

        return BookingMapper.bookingToBookingDto(booking);
    }

    @Override
    public List<BookingDto> getAllBookings(BookingState state, Long userId) {
        return findBookings(state, userId, false);
    }

    @Override
    public List<BookingDto> getAllBookedItems(BookingState state, Long userId) {
        return findBookings(state, userId, true);
    }

    private List<BookingDto> findBookings(
            BookingState state,
            Long userId,
            boolean asOwner) {

        if (!userRepository.existsById(userId)) {
            throw new NotFoundException("Пользователь не найден");
        }

        LocalDateTime now = LocalDateTime.now();

        List<Booking> bookings = switch (state) {
            case ALL -> bookingRepository.findBookings(userId, asOwner);
            case CURRENT -> bookingRepository.findCurrent(userId, asOwner, now);
            case PAST -> bookingRepository.findPast(userId, asOwner, now);
            case FUTURE -> bookingRepository.findFuture(userId, asOwner, now);
            case WAITING -> bookingRepository.findWithStatus(
                    userId, asOwner, Status.WAITING);
            case REJECTED -> bookingRepository.findWithStatus(
                    userId, asOwner, Status.REJECTED);
        };

        return bookings.stream()
                .map(BookingMapper::bookingToBookingDto)
                .toList();
    }

    private Booking findBookingOrThrow(Long bookingId) {
        return bookingRepository.findById(bookingId)
                .orElseThrow(() -> new NotFoundException("Такой брони не существует"));
    }
}