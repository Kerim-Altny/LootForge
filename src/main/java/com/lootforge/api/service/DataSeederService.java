package com.lootforge.api.service;

import com.lootforge.api.dto.DndEquipmentDetailResponse;
import com.lootforge.api.dto.DndEquipmentListResponse;
import com.lootforge.api.model.Item;
import com.lootforge.api.model.ItemType;
import com.lootforge.api.repository.ItemRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;

/**
 * Service that fetches equipment data from the D&D 5e API and
 * saves it to the database on application startup.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeederService implements CommandLineRunner {

    private final WebClient webClient;
    private final ItemRepository itemRepository;

    @Override
    public void run(String... args) {
        if (itemRepository.count() > 0) {
            log.info("✅ Database already contains {} items. Skipping seed.", itemRepository.count());
            return;
        }

        log.info("🌱 Database is empty. Fetching data from D&D 5e API...");

        try {
            // 1. Fetch equipment list
            DndEquipmentListResponse listResponse = webClient.get()
                    .uri("/api/equipment")
                    .retrieve()
                    .bodyToMono(DndEquipmentListResponse.class)
                    .block();

            if (listResponse == null || listResponse.getResults() == null) {
                log.warn("⚠️ Could not retrieve data from D&D API.");
                return;
            }

            log.info("📋 Found {} equipments. Fetching details...", listResponse.getCount());

            List<DndEquipmentListResponse.EquipmentSummary> results = listResponse.getResults();
            int savedCount = 0;

            // 2. Fetch and save each item's details
            for (DndEquipmentListResponse.EquipmentSummary summary : results) {
                try {
                    DndEquipmentDetailResponse detail = webClient.get()
                            .uri(summary.getUrl())
                            .retrieve()
                            .bodyToMono(DndEquipmentDetailResponse.class)
                            .block();

                    if (detail == null)
                        continue;

                    // 3. Map to Entity and save
                    Item item = mapToItem(detail);
                    if (item != null) {
                        itemRepository.save(item);
                        savedCount++;
                        if (savedCount % 50 == 0) {
                            log.info("⏳ {} items saved...", savedCount);
                        }
                    }
                } catch (Exception e) {
                    log.warn("⚠️ Error fetching item '{}': {}", summary.getName(), e.getMessage());
                }
            }

            log.info("✅ Seed completed! {} items saved to database.", savedCount);

        } catch (Exception e) {
            log.error("❌ Error during seeding: {}", e.getMessage(), e);
        }
    }

    /**
     * Maps a D&D API detail response to our Item entity.
     */
    private Item mapToItem(DndEquipmentDetailResponse detail) {
        if (detail.getEquipmentCategory() == null)
            return null;

        String category = detail.getEquipmentCategory().getIndex();
        ItemType itemType;
        Double value;

        switch (category) {
            case "weapon":
                itemType = ItemType.WEAPON;
                value = (detail.getCost() != null && detail.getCost().getQuantity() != null)
                        ? detail.getCost().getQuantity()
                        : 0.0;
                break;
            case "armor":
                itemType = ItemType.ARMOR;
                value = (detail.getArmorClass() != null && detail.getArmorClass().getBase() != null)
                        ? detail.getArmorClass().getBase().doubleValue()
                        : 0.0;
                break;
            default:
                itemType = ItemType.ACCESSORY;
                value = (detail.getCost() != null && detail.getCost().getQuantity() != null)
                        ? detail.getCost().getQuantity()
                        : 0.0;
                break;
        }

        Double weight = (detail.getWeight() != null) ? detail.getWeight() : 0.0;

        return Item.builder()
                .name(detail.getName())
                .type(itemType)
                .weight(weight)
                .value(value)
                .build();
    }
}
