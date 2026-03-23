package com.lootforge.api.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * API health check endpoint.
 */
@RestController
@RequestMapping("/api")
public class RootController {

    @GetMapping("/health")
    public Map<String, String> healthCheck() {
        return Map.of(
                "status", "UP",
                "message", "LootForge API is running successfully!",
                "version", "1.0.0"
        );
    }
}
