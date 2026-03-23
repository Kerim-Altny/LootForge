package com.lootforge.api.controller;

import com.lootforge.api.dto.ItemDTO;
import com.lootforge.api.service.ItemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

/**
 * REST Controller for Item resources.
 */
@RestController
@RequestMapping("/api/items")
@RequiredArgsConstructor
public class ItemController {

    private final ItemService itemService;

    /**
     * Retrieves all items (Global items + User's own items if authenticated).
     */
    @GetMapping
    public ResponseEntity<List<ItemDTO>> getAllItems(Principal principal) {
        if (principal == null) {
            return ResponseEntity.ok(itemService.getAllGlobalItems());
        } else {
            return ResponseEntity.ok(itemService.getAllItemsForUser(principal.getName()));
        }
    }

    /**
     * Retrieves a single item by ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ItemDTO> getItemById(@PathVariable Long id) {
        return ResponseEntity.ok(itemService.getItemById(id));
    }

    /**
     * Creates a new custom item.
     */
    @PostMapping
    public ResponseEntity<ItemDTO> createItem(@Valid @RequestBody ItemDTO itemDTO, Principal principal) {
        ItemDTO createdItem = itemService.createItem(itemDTO, principal.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(createdItem);
    }

    /**
     * Updates an existing item (Reforge).
     */
    @PutMapping("/{id}")
    public ResponseEntity<ItemDTO> updateItem(@PathVariable Long id, @Valid @RequestBody ItemDTO itemDTO, Principal principal) {
        ItemDTO updatedItem = itemService.updateItem(id, itemDTO, principal.getName());
        return ResponseEntity.ok(updatedItem);
    }

    /**
     * Deletes an item (Smelt).
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteItem(@PathVariable Long id, Principal principal) {
        itemService.deleteItem(id, principal.getName());
        return ResponseEntity.noContent().build();
    }
}
