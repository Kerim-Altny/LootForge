package com.lootforge.api.model;

import jakarta.persistence.*;
import lombok.*;

/**
 * JPA Entity class representing RPG items.
 * Corresponds to the "items" table in the database.
 */
@Entity
@Table(name = "items")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Item {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ItemType type;

    @Column(nullable = false)
    private Double weight;

    /**
     * Used as damage score (for Weapons) or armor rating (for Armors).
     */
    @Column(nullable = false)
    private Double value;

    /**
     * The owner of this item.
     * If null, this item is "Global" (default D&D items, visible to everyone).
     * If set, it is a custom item forged exclusively by that user.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User owner;
}
