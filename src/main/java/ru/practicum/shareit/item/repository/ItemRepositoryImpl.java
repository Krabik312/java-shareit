package ru.practicum.shareit.item.repository;

import org.springframework.stereotype.Repository;
import ru.practicum.shareit.item.model.Item;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

@Repository
public class ItemRepositoryImpl implements ItemRepository {

    private final Map<Long, Item> itemMap = new HashMap<>();
    private long nextId = 1;

    @Override
    public Item createItem(Item item) {
        item.setId(nextId++);
        itemMap.put(item.getId(), item);
        return item;
    }

    @Override
    public Item updateItem(Item item) {
        itemMap.put(item.getId(), item);
        return item;
    }

    @Override
    public Optional<Item> findById(Long itemId) {
        return Optional.ofNullable(itemMap.get(itemId));
    }

    @Override
    public List<Item> findByOwnerId(Long ownerId) {
        return itemMap.values().stream()
                .filter(item -> item.getOwner().getId().equals(ownerId))
                .sorted(Comparator.comparing(Item::getId))
                .toList();
    }

    @Override
    public List<Item> searchAvailableItems(String text) {
        String searchText = text.toLowerCase(Locale.ROOT);

        return itemMap.values().stream()
                .filter(item -> Boolean.TRUE.equals(item.getAvailable()))
                .filter(item ->
                        item.getName()
                                .toLowerCase(Locale.ROOT)
                                .contains(searchText)
                                || item.getDescription()
                                .toLowerCase(Locale.ROOT)
                                .contains(searchText))
                .sorted(Comparator.comparing(Item::getId))
                .toList();
    }
}