package com.lootforge.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.List;

/**
 * Wrapper class matching an equipment list response from the D&D 5e API.
 * Endpoint: GET /api/equipment
 *
 * Example response:
 * {
 *   "count": 237,
 *   "results": [
 *     { "index": "longsword", "name": "Longsword", "url": "/api/2014/equipment/longsword" }
 *   ]
 * }
 */
@Data
public class DndEquipmentListResponse {

    private int count;
    private List<EquipmentSummary> results;

    @Data
    public static class EquipmentSummary {
        private String index;
        private String name;
        private String url;
    }
}
