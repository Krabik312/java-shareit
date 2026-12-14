package ru.practicum.shareit.item.service;

import ru.practicum.shareit.item.dto.CommentDto;
import ru.practicum.shareit.item.dto.ItemDto;

import java.util.List;

public interface ItemService {

    ItemDto createItem(Long userId, ItemDto itemDto);

    ItemDto updateItem(Long userId, Long itemId, ItemDto itemDto);

    List<ItemDto> getAllUserItems(Long userId);

    ItemDto getUserItem(Long itemId, Long userId);

    List<ItemDto> searchItem(String text);

    CommentDto addComment(Long userId, Long itemId, CommentDto commentDto);
}