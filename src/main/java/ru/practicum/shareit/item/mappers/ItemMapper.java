package ru.practicum.shareit.item.mappers;

import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.dto.ItemShortDto;
import ru.practicum.shareit.item.model.Item;

public class ItemMapper {

    public static ItemDto itemToDto(Item item) {
        ItemDto itemDto = new ItemDto();

        itemDto.setId(item.getId());
        itemDto.setAvailable(item.getAvailable());
        itemDto.setName(item.getName());
        itemDto.setDescription(item.getDescription());

        return itemDto;
    }

    public static Item dtoToItem(ItemDto itemDto) {
        Item item = new Item();

        item.setAvailable(itemDto.getAvailable());
        item.setName(itemDto.getName());
        item.setDescription(itemDto.getDescription());

        return item;
    }

    public static ItemShortDto itemToShortDto(Item item) {
        return new ItemShortDto(
                item.getId(),
                item.getName()
        );
    }
}