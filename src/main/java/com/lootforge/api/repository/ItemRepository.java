package com.lootforge.api.repository;

import com.lootforge.api.model.Item;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Database access layer for the Item entity.
 * Spring Data JPA automatically implements CRUD operations from this interface.
 * No need to write additional SQL.
 */
@Repository
public interface ItemRepository extends JpaRepository<Item, Long> {

    /**
     * Checks if an item with the same name exists.
     * Used by DataSeederService to prevent duplication.
     */
    boolean existsByName(String name);

    // Fetch only Global items (no specific owner)
    List<Item> findAllByOwnerIsNull();

    // Fetch only items of a specific user
    List<Item> findAllByOwnerId(Long ownerId);

    // Fetch Global + User's Custom Items
    List<Item> findAllByOwnerIsNullOrOwnerId(Long ownerId);
}
