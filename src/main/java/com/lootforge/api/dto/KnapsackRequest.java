package com.lootforge.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO for the knapsack optimization request.
 *
 * The user specifies the maximum carrying capacity (maxWeight).
 * Optionally, specific item IDs can be provided;
 * if omitted, all items in the database are used.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class KnapsackRequest {

    @NotNull(message = "Max weight cannot be null")
    @Min(value = 1, message = "Max weight must be at least 1")
    private Double maxWeight;

    /**
     * Optional: List of item IDs to include only specific items.
     * If null or empty, all items are used.
     */
    private List<Long> itemIds;
}
