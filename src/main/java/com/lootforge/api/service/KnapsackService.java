package com.lootforge.api.service;

import com.lootforge.api.dto.ItemDTO;
import com.lootforge.api.dto.KnapsackRequest;
import com.lootforge.api.dto.KnapsackResponse;
import com.lootforge.api.model.Item;
import com.lootforge.api.repository.ItemRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 0/1 Knapsack Optimization Service.
 *
 * Solved via Dynamic Programming (DP).
 * Time Complexity: O(N × W)
 * Space Complexity: O(N × W)
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class KnapsackService {

    private final ItemRepository itemRepository;

    /**
     * Runs the knapsack optimization.
     *
     * @param request Contains maxWeight and optional itemIds
     * @return The optimal selection of items
     */
    public KnapsackResponse optimize(KnapsackRequest request) {
        // 1. Fetch items
        List<Item> items;
        if (request.getItemIds() != null && !request.getItemIds().isEmpty()) {
            items = itemRepository.findAllById(request.getItemIds());
        } else {
            items = itemRepository.findAll();
        }

        // Filter out items with 0 weight
        items = items.stream()
                .filter(item -> item.getWeight() > 0)
                .collect(Collectors.toList());

        log.info("🎒 Knapsack started: {} items, max weight: {} lb",
                items.size(), request.getMaxWeight());

        // 2. Solve DP Knapsack
        List<Item> selectedItems = solveKnapsack(items, request.getMaxWeight());

        // 3. Calculate results
        double totalWeight = selectedItems.stream()
                .mapToDouble(Item::getWeight)
                .sum();

        double totalValue = selectedItems.stream()
                .mapToDouble(Item::getValue)
                .sum();

        double capacityUsed = request.getMaxWeight() > 0
                ? Math.round((totalWeight / request.getMaxWeight()) * 10000.0) / 100.0
                : 0.0;

        log.info("✅ Knapsack completed: {}/{} items selected, total value: {}, weight: {}/{} lb",
                selectedItems.size(), items.size(), totalValue, totalWeight, request.getMaxWeight());

        // 4. Build response
        List<ItemDTO> selectedDTOs = selectedItems.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());

        return KnapsackResponse.builder()
                .selectedItems(selectedDTOs)
                .totalWeight(Math.round(totalWeight * 100.0) / 100.0)
                .totalValue(Math.round(totalValue * 100.0) / 100.0)
                .maxWeight(request.getMaxWeight())
                .totalItemsConsidered(items.size())
                .selectedItemCount(selectedItems.size())
                .capacityUsedPercent(capacityUsed)
                .build();
    }

    /**
     * 0/1 Knapsack — Dynamic Programming solution.
     * Weights are multiplied by 10 to handle decimals.
     */
    private List<Item> solveKnapsack(List<Item> items, double maxWeight) {
        int n = items.size();
        if (n == 0) return new ArrayList<>();

        // Scale weights by 10 (e.g., 0.5 -> 5)
        int scale = 10;
        int W = (int) (maxWeight * scale);

        int[] weights = new int[n];
        double[] values = new double[n];

        for (int i = 0; i < n; i++) {
            weights[i] = (int) (items.get(i).getWeight() * scale);
            values[i] = items.get(i).getValue();
        }

        // DP table
        double[][] dp = new double[n + 1][W + 1];

        for (int i = 1; i <= n; i++) {
            for (int w = 0; w <= W; w++) {
                // Without item
                dp[i][w] = dp[i - 1][w];

                // With item
                if (weights[i - 1] <= w) {
                    double withItem = dp[i - 1][w - weights[i - 1]] + values[i - 1];
                    dp[i][w] = Math.max(dp[i][w], withItem);
                }
            }
        }

        // Backtracking
        List<Item> selected = new ArrayList<>();
        int w = W;

        for (int i = n; i > 0; i--) {
            if (dp[i][w] != dp[i - 1][w]) {
                // Item selected
                selected.add(items.get(i - 1));
                w -= weights[i - 1];
            }
        }

        return selected;
    }

    private ItemDTO toDTO(Item item) {
        return ItemDTO.builder()
                .id(item.getId())
                .name(item.getName())
                .type(item.getType())
                .weight(item.getWeight())
                .value(item.getValue())
                .build();
    }
}
