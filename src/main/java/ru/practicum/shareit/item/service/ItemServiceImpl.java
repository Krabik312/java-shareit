package ru.practicum.shareit.item.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.shareit.booking.Booking;
import ru.practicum.shareit.booking.Status;
import ru.practicum.shareit.booking.repository.BookingRepository;
import ru.practicum.shareit.exceptions.NotFoundException;
import ru.practicum.shareit.exceptions.ValidException;
import ru.practicum.shareit.item.dto.CommentDto;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.mappers.CommentMapper;
import ru.practicum.shareit.item.mappers.ItemMapper;
import ru.practicum.shareit.item.model.Comment;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.item.repository.CommentRepository;
import ru.practicum.shareit.item.repository.ItemRepository;
import ru.practicum.shareit.user.User;
import ru.practicum.shareit.user.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ItemServiceImpl implements ItemService {

    private final ItemRepository itemRepository;
    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;
    private final CommentRepository commentRepository;

    @Override
    @Transactional
    public ItemDto createItem(Long userId, ItemDto itemDto) {
        User owner = findUserOrThrow(userId);

        Item item = ItemMapper.dtoToItem(itemDto);

        item.setOwner(owner);

        return ItemMapper.itemToDto(itemRepository.save(item));
    }

    @Override
    @Transactional
    public ItemDto updateItem(Long userId, Long itemId, ItemDto itemDto) {
        Item existingItem = findItemOrThrow(itemId);

        if (!existingItem.getOwner().getId().equals(userId)) {
            throw new NotFoundException("Вещь не принадлежит пользователю");
        }

        if (itemDto.getName() != null && !itemDto.getName().isBlank()) {
            existingItem.setName(itemDto.getName());
        }

        if (itemDto.getDescription() != null && !itemDto.getDescription().isBlank()) {
            existingItem.setDescription(itemDto.getDescription());
        }

        if (itemDto.getAvailable() != null) {
            existingItem.setAvailable(itemDto.getAvailable());
        }

        return ItemMapper.itemToDto(existingItem);
    }

    @Override
    public List<ItemDto> getAllUserItems(Long userId) {
        findUserOrThrow(userId);

        List<ItemDto> items = itemRepository.findByOwnerId(userId).stream()
                .map(ItemMapper::itemToDto)
                .toList();

        fillItemDetails(items, true);

        return items;
    }

    @Override
    public ItemDto getUserItem(Long itemId, Long userId) {
        Item item = findItemOrThrow(itemId);

        ItemDto itemDto = ItemMapper.itemToDto(item);

        boolean isOwner = item.getOwner().getId().equals(userId);

        fillItemDetails(List.of(itemDto), isOwner);

        return itemDto;
    }

    @Override
    public List<ItemDto> searchItem(String text) {
        if (text == null || text.isBlank()) {
            return List.of();
        }

        return itemRepository.searchAvailableItems(text).stream()
                .map(ItemMapper::itemToDto)
                .toList();
    }

    @Override
    @Transactional
    public CommentDto addComment(Long userId, Long itemId, CommentDto commentDto) {
        User author = findUserOrThrow(userId);
        Item item = findItemOrThrow(itemId);

        LocalDateTime now = LocalDateTime.now();

        boolean hasBooking = bookingRepository
                .existsByItemIdAndBookerIdAndStatusAndEndBefore(
                        itemId,
                        userId,
                        Status.APPROVED,
                        now
                );

        if (!hasBooking) {
            throw new ValidException(
                    "Нельзя оставить отзыв без завершённого бронирования");
        }

        Comment comment = CommentMapper.dtoToComment(commentDto, author, item, now);

        return CommentMapper.commentToDto(commentRepository.save(comment));
    }
    
    private User findUserOrThrow(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() ->
                        new NotFoundException(
                                "Такого пользователя не существует"));
    }

    private Item findItemOrThrow(Long itemId) {
        return itemRepository.findById(itemId)
                .orElseThrow(() ->
                        new NotFoundException(
                                "Такой вещи не существует"));
    }

    private void fillItemDetails(List<ItemDto> items, boolean isOwner) {
        if (items.isEmpty()) {
            return;
        }

        Map<Long, ItemDto> itemsById = new HashMap<>();

        for (ItemDto item : items) {
            itemsById.put(item.getId(), item);
        }

        List<Long> itemIds = items.stream()
                .map(ItemDto::getId)
                .toList();

        List<Comment> comments = commentRepository.findByItemIdIn(itemIds);

        for (Comment comment : comments) {
            ItemDto item = itemsById.get(comment.getItem().getId());

            item.getComments().add(CommentMapper.commentToDto(comment));
        }

        if (isOwner) {
            fillBookingDates(itemsById, itemIds);
        }
    }

    private void fillBookingDates(
            Map<Long, ItemDto> itemsById,
            List<Long> itemIds) {

        LocalDateTime now = LocalDateTime.now();

        List<Booking> bookings = bookingRepository.findBookingsByItemIds(
                itemIds,
                Status.APPROVED
        );

        for (Booking booking : bookings) {
            ItemDto item = itemsById.get(booking.getItem().getId());

            LocalDateTime start = booking.getStart();

            if (!start.isAfter(now)) {
                item.setLastBooking(start);
            } else if (item.getNextBooking() == null) {
                item.setNextBooking(start);
            }
        }
    }
}