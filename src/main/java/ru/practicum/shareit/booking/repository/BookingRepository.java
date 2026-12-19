package ru.practicum.shareit.booking.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.practicum.shareit.booking.Booking;
import ru.practicum.shareit.booking.Status;

import java.time.LocalDateTime;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    String BASE_QUERY = """
            SELECT b FROM Booking b
            JOIN FETCH b.item
            JOIN FETCH b.booker
            WHERE ((?2 = false AND b.booker.id = ?1)
                OR (?2 = true AND b.item.owner.id = ?1))
            """;

    String SORT = " ORDER BY b.start DESC, b.id DESC";

    @Query(BASE_QUERY + SORT)
    List<Booking> findBookings(Long userId, boolean asOwner);

    @Query(BASE_QUERY + " AND b.start <= ?3 AND b.end >= ?3" + SORT)
    List<Booking> findCurrent(Long userId, boolean asOwner, LocalDateTime now);

    @Query(BASE_QUERY + " AND b.end < ?3" + SORT)
    List<Booking> findPast(Long userId, boolean asOwner, LocalDateTime now);

    @Query(BASE_QUERY + " AND b.start > ?3" + SORT)
    List<Booking> findFuture(Long userId, boolean asOwner, LocalDateTime now);

    @Query(BASE_QUERY + " AND b.status = ?3" + SORT)
    List<Booking> findWithStatus(Long userId, boolean asOwner, Status status);

    boolean existsByItemIdAndBookerIdAndStatusAndEndBefore(
            Long itemId,
            Long bookerId,
            Status status,
            LocalDateTime now);

    @Query("""
            SELECT b FROM Booking b
            WHERE b.item.id IN ?1
              AND b.status = ?2
            ORDER BY b.start ASC
            """)
    List<Booking> findBookingsByItemIds(
            List<Long> itemIds,
            Status status);

    @Query("""
            SELECT CASE WHEN COUNT(b) > 0 THEN true ELSE false END
            FROM Booking b
            WHERE b.item.id = :itemId
              AND b.status IN :statuses
              AND b.start < :end
              AND b.end > :start
            """)
    boolean existsOverlappingBooking(
            @Param("itemId") Long itemId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end,
            @Param("statuses") List<Status> statuses);
}