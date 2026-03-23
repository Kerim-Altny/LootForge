package com.lootforge.api.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * Wrapper class matching a single equipment detail response from the D&D 5e API.
 * Endpoint: GET /api/2014/equipment/{index}
 *
 * Different equipment types return different fields:
 * - Weapon: damage.damage_dice, weapon_category, weight, cost
 * - Armor:  armor_class.base, armor_category, weight, cost
 * - Adventuring Gear: weight, cost
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DndEquipmentDetailResponse {

    private String index;
    private String name;

    @JsonProperty("equipment_category")
    private Category equipmentCategory;

    private Double weight;
    private Cost cost;
    private Damage damage;

    @JsonProperty("armor_class")
    private ArmorClass armorClass;

    // --- Nested classes ---

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Category {
        private String index; // "weapon", "armor", "adventuring-gear", etc.
        private String name;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Cost {
        private Double quantity;
        private String unit;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Damage {
        @JsonProperty("damage_dice")
        private String damageDice; // "1d8", "2d6", etc.
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ArmorClass {
        private Integer base;
    }
}
