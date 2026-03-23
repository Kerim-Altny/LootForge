package com.lootforge.api.dto;

import com.lootforge.api.model.ItemType;
import lombok.*;

/**
 * Data Transfer Object for the Item entity.
 * Used instead of the entity for data flowing in/out via the API.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ItemDTO {

    private Long id;
    private String name;
    private ItemType type;
    private Double weight;
    private Double value;
    private Long ownerId;
}
