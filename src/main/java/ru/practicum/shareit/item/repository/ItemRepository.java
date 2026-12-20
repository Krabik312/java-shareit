package ru.practicum.shareit.item.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ru.practicum.shareit.item.model.Item;

import java.util.List;

public interface ItemRepository extends JpaRepository<Item, Long> {

    List<Item> findByOwnerId(Long ownerId);

    @Query("""
        SELECT i FROM Item i
        WHERE i.available = true
          AND (LOCATE(LOWER(?1), LOWER(i.name)) > 0
               OR LOCATE(LOWER(?1), LOWER(i.description)) > 0)
        """)
    List<Item> searchAvailableItems(String text);
}