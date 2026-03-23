package com.lootforge.api.service;

import com.lootforge.api.dto.ItemDTO;
import com.lootforge.api.model.Item;
import com.lootforge.api.model.User;
import com.lootforge.api.repository.ItemRepository;
import com.lootforge.api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Business logic layer for Item.
 * Handles Entity ↔ DTO conversions.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ItemService {

    private final ItemRepository itemRepository;
    private final UserRepository userRepository;

    /**
     * Retrieves global items for unauthenticated users.
     */
    public List<ItemDTO> getAllGlobalItems() {
        return itemRepository.findAllByOwnerIsNull().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves Global + Owned items for an authenticated user.
     */
    public List<ItemDTO> getAllItemsForUser(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
        return itemRepository.findAllByOwnerIsNullOrOwnerId(user.getId()).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves a single item by ID.
     */
    public ItemDTO getItemById(Long id) {
        Item item = itemRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Item not found id: " + id));
        return toDTO(item);
    }

    /**
     * Creates a new item.
     */
    public ItemDTO createItem(ItemDTO itemDTO, String username) {
        User owner = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));

        Item item = Item.builder()
                .name(itemDTO.getName())
                .type(itemDTO.getType())
                .weight(itemDTO.getWeight())
                .value(itemDTO.getValue())
                .owner(owner)
                .build();
        
        Item savedItem = itemRepository.save(item);
        log.info("New item added: {} (Owner: {})", savedItem.getName(), username);
        return toDTO(savedItem);
    }

    public ItemDTO updateItem(Long id, ItemDTO request, String username) {
        Item item = itemRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Item not found"));

        if (item.getOwner() == null || !item.getOwner().getUsername().equals(username)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You do not have permission to edit this item.");
        }

        item.setName(request.getName());
        item.setType(request.getType());
        item.setWeight(request.getWeight());
        item.setValue(request.getValue());

        Item updatedItem = itemRepository.save(item);
        log.info("Item updated: {} (By: {})", updatedItem.getName(), username);
        return toDTO(updatedItem);
    }

    public void deleteItem(Long id, String username) {
        Item item = itemRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Item not found"));

        if (item.getOwner() == null || !item.getOwner().getUsername().equals(username)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You do not have permission to delete this item.");
        }

        itemRepository.delete(item);
        log.info("Item deleted: {} (By: {})", item.getName(), username);
    }

    /**
     * Item Entity → ItemDTO conversion.
     */
    private ItemDTO toDTO(Item item) {
        return ItemDTO.builder()
                .id(item.getId())
                .name(item.getName())
                .type(item.getType())
                .weight(item.getWeight())
                .value(item.getValue())
                .ownerId(item.getOwner() != null ? item.getOwner().getId() : null)
                .build();
    }
}
