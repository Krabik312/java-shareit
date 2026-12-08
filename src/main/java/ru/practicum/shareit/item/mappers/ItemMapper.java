package ru.practicum.shareit.item.mappers;

import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.model.Item;

public class ItemMapper {

    public static ItemDto itemToDto(Item item) {
        ItemDto itemDto = new ItemDto();
        itemDto.setId(item.getId());
        itemDto.setAvailable(item.getAvailable());
        itemDto.setName(item.getName());
        itemDto.setOwner(item.getOwner());
        itemDto.setDescription(item.getDescription());
        return itemDto;
    }

    public static Item dtoToItem(ItemDto itemDto) {
        Item item = new Item();
        item.setId(itemDto.getId());
        item.setAvailable(itemDto.getAvailable());
        item.setName(itemDto.getName());
        item.setOwner(itemDto.getOwner());
        item.setDescription(itemDto.getDescription());
        return item;
    }
}
