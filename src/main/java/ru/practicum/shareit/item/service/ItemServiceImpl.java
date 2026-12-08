package ru.practicum.shareit.item.service;

import org.springframework.stereotype.Service;
import ru.practicum.shareit.exceptions.NotFoundException;
import ru.practicum.shareit.exceptions.ValidException;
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

        // Обязательные поля проверяются через @Valid в контроллере.
        Item item = ItemMapper.dtoToItem(itemDto);

        // Владельца определяем по заголовку, а не по JSON.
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

        if (!existingItem.getOwner().getId().equals(userId)) {
            throw new NotFoundException(
                    "Вещь не найдена или не принадлежит пользователю");
        }

        // Сначала проверяем все переданные поля.
        if (itemDto.getName() != null
                && itemDto.getName().isBlank()) {

            throw new ValidException(
                    "Название не может быть пустым");
        }

        if (itemDto.getDescription() != null
                && itemDto.getDescription().isBlank()) {

            throw new ValidException(
                    "Описание не может быть пустым");
        }

        // Создаём обновлённый объект после успешных проверок.
        Item updatedItem = new Item();
        updatedItem.setId(existingItem.getId());
        updatedItem.setOwner(existingItem.getOwner());
        updatedItem.setRequest(existingItem.getRequest());

        updatedItem.setName(
                itemDto.getName() != null
                        ? itemDto.getName()
                        : existingItem.getName());

        updatedItem.setDescription(
                itemDto.getDescription() != null
                        ? itemDto.getDescription()
                        : existingItem.getDescription());

        updatedItem.setAvailable(
                itemDto.getAvailable() != null
                        ? itemDto.getAvailable()
                        : existingItem.getAvailable());

        Item savedItem = itemRepository.updateItem(updatedItem);
        return ItemMapper.itemToDto(savedItem);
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