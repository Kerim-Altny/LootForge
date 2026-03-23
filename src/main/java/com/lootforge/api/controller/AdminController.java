package com.lootforge.api.controller;

import com.lootforge.api.service.DataSeederService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Development controller to manually trigger database seed operations.
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final DataSeederService dataSeederService;

    /**
     * Fetches data again from the D&D API to the database.
     * POST /api/admin/seed
     */
    @PostMapping("/seed")
    public Map<String, String> seedDatabase() {
        dataSeederService.run();
        return Map.of("status", "Seed process completed. Check /api/items endpoint.");
    }
}
