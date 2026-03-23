package com.lootforge.api.controller;

import com.lootforge.api.dto.KnapsackRequest;
import com.lootforge.api.dto.KnapsackResponse;
import com.lootforge.api.service.KnapsackService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * Knapsack optimization endpoint.
 *
 * POST /api/knapsack/optimize
 * Body: { "maxWeight": 50.0, "itemIds": [1,2,3] }  (itemIds optional)
 *
 * The user specifies a satchel capacity; the algorithm finds the
 * most valuable combination of items.
 */
@RestController
@RequestMapping("/api/knapsack")
@RequiredArgsConstructor
public class KnapsackController {

    private final KnapsackService knapsackService;

    /**
     * Runs the knapsack optimization.
     *
     * @param request maxWeight (required) and itemIds (optional)
     * @return Optimal item selection and statistics
     */
    @PostMapping("/optimize")
    public KnapsackResponse optimize(@Valid @RequestBody KnapsackRequest request) {
        return knapsackService.optimize(request);
    }
}
