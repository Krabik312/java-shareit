package ru.practicum.shareit.item.service;

import org.springframework.stereotype.Service;
import ru.practicum.shareit.exceptions.NotFoundException;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.mappers.ItemMapper;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.item.repository.ItemRepository;
import ru.practicum.shareit.user.User;
import ru.practicum.shareit.user.repository.UserRepository;

import java.util.List;

@Service
public class ItemServiceImpl implements ItemService {

    private final ItemRepository itemRepository;
    private final UserRepository userRepository;

    public ItemServiceImpl(
            ItemRepository itemRepository,
            UserRepository userRepository) {

        this.itemRepository = itemRepository;
        this.userRepository = userRepository;
    }

    @Override
    public ItemDto createItem(Long userId, ItemDto itemDto) {
        User owner = findUserOrThrow(userId);

        Item item = ItemMapper.dtoToItem(itemDto);

        item.setOwner(owner);

        Item savedItem = itemRepository.createItem(item);
        return ItemMapper.itemToDto(savedItem);
    }

    @Override
    public ItemDto updateItem(
            Long userId,
            Long itemId,
            ItemDto itemDto) {

        Item existingItem = findItemOrThrow(itemId);

//у нас в 47 строке уже в методе точно есть id если бы его не было ошибку бы выбросило до этого => мы не можем упасть с NullPointer ниже
        if (!existingItem.getOwner().getId().equals(userId)) {
            throw new NotFoundException(
                    "Вещь не найдена или не принадлежит пользователю");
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

        return itemRepository.findByOwnerId(userId).stream()
                .map(ItemMapper::itemToDto)
                .toList();
    }

    @Override
    public ItemDto getUserItem(Long itemId) {
        Item item = findItemOrThrow(itemId);
        return ItemMapper.itemToDto(item);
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
}