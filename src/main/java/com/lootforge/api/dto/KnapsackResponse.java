package com.lootforge.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO returning the knapsack optimization result.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KnapsackResponse {

    /** List of selected items */
    private List<ItemDTO> selectedItems;

    /** Total weight of selected items */
    private Double totalWeight;

    /** Total value of selected items (the maximized objective) */
    private Double totalValue;

    /** Maximum capacity of the satchel */
    private Double maxWeight;

    /** Total number of items considered */
    private Integer totalItemsConsidered;

    /** Number of selected items */
    private Integer selectedItemCount;

    /** Capacity usage percentage */
    private Double capacityUsedPercent;
}
