package com.gildedrose;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for the GildedRose system.
 * Tests the interaction between GildedRose, factory, and strategies.
 */
class GildedRoseIntegrationTest {

    @Test
    void integration_emptyInventory_noErrors() {
        Item[] items = {};
        GildedRose app = new GildedRose(items);

        assertDoesNotThrow(() -> app.updateQuality(),
            "Empty inventory should not cause errors");
    }

    @Test
    void integration_singleItem_updatesCorrectly() {
        Item[] items = {new Item("Normal Item", 10, 20)};
        GildedRose app = new GildedRose(items);

        app.updateQuality();

        assertAll(
            () -> assertEquals(19, items[0].quality),
            () -> assertEquals(9, items[0].sellIn)
        );
    }

    @Test
    void integration_multipleNormalItems_eachUpdatesIndependently() {
        Item[] items = {
            new Item("Item 1", 10, 20),
            new Item("Item 2", 5, 15),
            new Item("Item 3", 0, 10)
        };
        GildedRose app = new GildedRose(items);

        app.updateQuality();

        assertAll(
            () -> assertEquals(19, items[0].quality, "Item 1 quality"),
            () -> assertEquals(14, items[1].quality, "Item 2 quality"),
            () -> assertEquals(8, items[2].quality, "Item 3 quality (double degradation)"),
            () -> assertEquals(9, items[0].sellIn, "Item 1 sellIn"),
            () -> assertEquals(4, items[1].sellIn, "Item 2 sellIn"),
            () -> assertEquals(-1, items[2].sellIn, "Item 3 sellIn")
        );
    }

    @Test
    void integration_allItemTypes_updateWithoutInterference() {
        Item[] items = {
            new Item("Normal", 5, 10),
            new Item(ItemNames.AGED_BRIE, 5, 10),
            new Item(ItemNames.SULFURAS, 5, 80),
            new Item(ItemNames.BACKSTAGE_PASS, 5, 10),
            new Item("Conjured Item", 5, 10)
        };
        GildedRose app = new GildedRose(items);

        app.updateQuality();

        assertAll(
            () -> assertEquals(9, items[0].quality, "Normal item degrades"),
            () -> assertEquals(11, items[1].quality, "Aged Brie improves"),
            () -> assertEquals(80, items[2].quality, "Sulfuras unchanged"),
            () -> assertEquals(13, items[3].quality, "Backstage pass improves by 3"),
            () -> assertEquals(8, items[4].quality, "Conjured degrades by 2"),
            () -> assertEquals(4, items[0].sellIn, "Normal sellIn"),
            () -> assertEquals(4, items[1].sellIn, "Aged Brie sellIn"),
            () -> assertEquals(5, items[2].sellIn, "Sulfuras sellIn unchanged"),
            () -> assertEquals(4, items[3].sellIn, "Backstage pass sellIn"),
            () -> assertEquals(4, items[4].sellIn, "Conjured sellIn")
        );
    }

    @Test
    void integration_multipleDays_simulation() {
        Item[] items = {
            new Item("Normal", 2, 10),
            new Item(ItemNames.AGED_BRIE, 2, 10)
        };
        GildedRose app = new GildedRose(items);

        // Day 1: sellIn 2->1, normal quality 10->9, brie 10->11
        // Day 2: sellIn 1->0, normal quality 9->8, brie 11->12
        // Day 3: sellIn 0->-1, normal quality 8->6 (x2), brie 12->14 (x2)
        // Day 4: sellIn -1->-2, normal quality 6->4 (x2), brie 14->16 (x2)
        // Day 5: sellIn -2->-3, normal quality 4->2 (x2), brie 16->18 (x2)

        for (int day = 1; day <= 5; day++) {
            app.updateQuality();
        }

        assertAll(
            () -> assertEquals(2, items[0].quality, "Normal item quality after 5 days"),
            () -> assertEquals(-3, items[0].sellIn, "Normal item sellIn after 5 days"),
            () -> assertEquals(18, items[1].quality, "Aged Brie quality after 5 days"),
            () -> assertEquals(-3, items[1].sellIn, "Aged Brie sellIn after 5 days")
        );
    }

    @Test
    void integration_backstagePassLifecycle() {
        Item item = new Item(ItemNames.BACKSTAGE_PASS, 12, 10);
        GildedRose app = new GildedRose(new Item[]{item});

        // sellIn 12->11, quality 10->11 (+1, more than 10 days)
        app.updateQuality();
        assertEquals(11, item.quality, "12 days before: +1");
        assertEquals(11, item.sellIn);

        // sellIn 11->10, quality 11->12 (+1, more than 10 days)
        app.updateQuality();
        assertEquals(12, item.quality, "11 days before: +1");
        assertEquals(10, item.sellIn);

        // sellIn 10->9, quality 12->14 (+2, 10 days or less)
        app.updateQuality();
        assertEquals(14, item.quality, "10 days before: +2");
        assertEquals(9, item.sellIn);

        // Days 9, 8, 7, 6: each +2
        for (int i = 0; i < 4; i++) {
            app.updateQuality();
        }
        assertEquals(22, item.quality, "After 4 more updates (sellIn 9->5): 14+2+2+2+2=22");
        assertEquals(5, item.sellIn);

        // sellIn 5->4, quality 22->25 (+3, 5 days or less)
        app.updateQuality();
        assertEquals(25, item.quality, "5 days before: +3");
        assertEquals(4, item.sellIn);

        // Days 4, 3, 2, 1: each +3 = 12 total
        for (int i = 0; i < 4; i++) {
            app.updateQuality();
        }
        assertEquals(37, item.quality, "After 4 more updates: 25+12=37");
        assertEquals(0, item.sellIn, "sellIn should be 0");

        // Day with sellIn=0: no increase happens, then sellIn--, then quality drops to 0
        app.updateQuality();
        assertEquals(0, item.quality, "After concert: quality drops to 0");
        assertEquals(-1, item.sellIn);
    }

    @Test
    void integration_conjuredVsNormalDegradation() {
        Item[] items = {
            new Item("Normal", 5, 20),
            new Item("Conjured Item", 5, 20)
        };
        GildedRose app = new GildedRose(items);

        for (int i = 0; i < 3; i++) {
            app.updateQuality();
        }

        assertAll(
            () -> assertEquals(17, items[0].quality, "Normal degrades by 1/day"),
            () -> assertEquals(14, items[1].quality, "Conjured degrades by 2/day")
        );
    }

    @Test
    void integration_qualityBoundariesRespected() {
        Item[] items = {
            new Item("Normal", 5, 0),
            new Item(ItemNames.AGED_BRIE, 5, 50),
            new Item(ItemNames.BACKSTAGE_PASS, 5, 50)
        };
        GildedRose app = new GildedRose(items);

        for (int i = 0; i < 10; i++) {
            app.updateQuality();
        }

        assertAll(
            () -> assertEquals(0, items[0].quality, "Quality never goes below 0"),
            () -> assertEquals(50, items[1].quality, "Quality never exceeds 50 for Aged Brie"),
            () -> assertEquals(0, items[2].quality, "Backstage pass drops to 0 after concert")
        );
    }

    @Test
    void integration_largeInventory_performance() {
        Item[] items = new Item[1000];
        for (int i = 0; i < 1000; i++) {
            items[i] = new Item("Item " + i, 10, 20);
        }
        GildedRose app = new GildedRose(items);

        long startTime = System.currentTimeMillis();
        app.updateQuality();
        long endTime = System.currentTimeMillis();

        assertTrue(endTime - startTime < 1000,
            "Updating 1000 items should complete in less than 1 second");
        assertEquals(19, items[0].quality);
        assertEquals(19, items[999].quality);
    }

    @Test
    void integration_mixedQualityValues_correctUpdates() {
        Item[] items = {
            new Item("Normal", 5, 0),
            new Item("Normal", 5, 1),
            new Item("Normal", 5, 25),
            new Item("Normal", 5, 49),
            new Item("Normal", 5, 50)
        };
        GildedRose app = new GildedRose(items);

        app.updateQuality();

        assertAll(
            () -> assertEquals(0, items[0].quality, "Quality 0 stays 0"),
            () -> assertEquals(0, items[1].quality, "Quality 1 becomes 0"),
            () -> assertEquals(24, items[2].quality, "Quality 25 becomes 24"),
            () -> assertEquals(48, items[3].quality, "Quality 49 becomes 48"),
            () -> assertEquals(49, items[4].quality, "Quality 50 becomes 49")
        );
    }

    @Test
    void integration_mixedSellInValues_correctDegradation() {
        Item[] items = {
            new Item("Normal", 10, 20),
            new Item("Normal", 1, 20),
            new Item("Normal", 0, 20),
            new Item("Normal", -1, 20),
            new Item("Normal", -10, 20)
        };
        GildedRose app = new GildedRose(items);

        app.updateQuality();

        assertAll(
            () -> assertEquals(19, items[0].quality, "sellIn 10: -1"),
            () -> assertEquals(19, items[1].quality, "sellIn 1: -1"),
            () -> assertEquals(18, items[2].quality, "sellIn 0: -2"),
            () -> assertEquals(18, items[3].quality, "sellIn -1: -2"),
            () -> assertEquals(18, items[4].quality, "sellIn -10: -2")
        );
    }

    @Test
    void integration_constructor_nullArray_throwsException() {
        assertThrows(IllegalArgumentException.class, () ->
            new GildedRose(null),
            "Constructor should reject null items array");
    }

    @Test
    void integration_multipleGildedRoseInstances_independent() {
        Item[] items1 = {new Item("Item 1", 10, 20)};
        Item[] items2 = {new Item("Item 2", 10, 20)};

        GildedRose app1 = new GildedRose(items1);
        GildedRose app2 = new GildedRose(items2);

        app1.updateQuality();

        assertAll(
            () -> assertEquals(19, items1[0].quality, "Instance 1 updated"),
            () -> assertEquals(20, items2[0].quality, "Instance 2 not updated"),
            () -> assertEquals(9, items1[0].sellIn),
            () -> assertEquals(10, items2[0].sellIn)
        );
    }

    @Test
    void integration_repeatedUpdates_convergeToStableState() {
        Item item = new Item("Normal", 5, 10);
        GildedRose app = new GildedRose(new Item[]{item});

        for (int i = 0; i < 100; i++) {
            app.updateQuality();
        }

        assertAll(
            () -> assertEquals(0, item.quality, "Quality reaches 0 and stays there"),
            () -> assertEquals(-95, item.sellIn, "SellIn continues decreasing")
        );
    }

    @Test
    void integration_specialCharactersInName_handledCorrectly() {
        Item[] items = {
            new Item("Item-123", 10, 20),
            new Item("Item_456", 10, 20),
            new Item("Item (789)", 10, 20)
        };
        GildedRose app = new GildedRose(items);

        assertDoesNotThrow(() -> app.updateQuality(),
            "Special characters in names should not cause errors");

        assertAll(
            () -> assertEquals(19, items[0].quality),
            () -> assertEquals(19, items[1].quality),
            () -> assertEquals(19, items[2].quality)
        );
    }

    @Test
    void integration_veryLongItemName_handledCorrectly() {
        String longName = "A".repeat(1000);
        Item item = new Item(longName, 10, 20);
        GildedRose app = new GildedRose(new Item[]{item});

        assertDoesNotThrow(() -> app.updateQuality(),
            "Very long item names should not cause errors");
        assertEquals(19, item.quality);
    }

    @Test
    void integration_conjuredItemVariations_allDetected() {
        Item[] items = {
            new Item("Conjured Mana Cake", 5, 10),
            new Item("Conjured Health Potion", 5, 10),
            new Item("Conjured Elixir of the Mongoose", 5, 10),
            new Item("Conjured Sword of Justice", 5, 10),
            new Item("Conjured", 5, 10)
        };
        GildedRose app = new GildedRose(items);

        app.updateQuality();

        for (int i = 0; i < items.length; i++) {
            assertEquals(8, items[i].quality,
                "Item " + i + " (" + items[i].name + ") should degrade by 2");
        }
    }
}
