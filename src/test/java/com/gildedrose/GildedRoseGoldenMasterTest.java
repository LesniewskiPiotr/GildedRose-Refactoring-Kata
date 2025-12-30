package com.gildedrose;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Golden Master test to verify the refactored implementation produces
 * identical results to the original specification over 30 days.
 */
class GildedRoseGoldenMasterTest {

    @Test
    void goldenMaster_normalItem_30Days() {
        Item[] items = {new Item("Normal Item", 10, 20)};
        GildedRose app = new GildedRose(items);

        List<String> results = captureResults(app, 30);

        assertEquals("Normal Item, 9, 19", results.get(0));
        assertEquals("Normal Item, 8, 18", results.get(1));
        assertEquals("Normal Item, 0, 10", results.get(9));
        assertEquals("Normal Item, -1, 8", results.get(10));
        assertEquals("Normal Item, -2, 6", results.get(11));
        assertEquals("Normal Item, -20, 0", results.get(29));
    }

    @Test
    void goldenMaster_agedBrie_30Days() {
        Item[] items = {new Item(ItemNames.AGED_BRIE, 10, 20)};
        GildedRose app = new GildedRose(items);

        List<String> results = captureResults(app, 30);

        assertEquals("Aged Brie, 9, 21", results.get(0));
        assertEquals("Aged Brie, 0, 30", results.get(9));
        assertEquals("Aged Brie, -1, 32", results.get(10));
        assertEquals("Aged Brie, -10, 50", results.get(19));
        assertEquals("Aged Brie, -20, 50", results.get(29));
    }

    @Test
    void goldenMaster_sulfuras_30Days() {
        Item[] items = {new Item(ItemNames.SULFURAS, 10, 80)};
        GildedRose app = new GildedRose(items);

        List<String> results = captureResults(app, 30);

        for (int i = 0; i < 30; i++) {
            assertEquals("Sulfuras, Hand of Ragnaros, 10, 80", results.get(i),
                "Sulfuras should never change on day " + (i + 1));
        }
    }

    @Test
    void goldenMaster_backstagePass_beforeConcert() {
        Item[] items = {new Item(ItemNames.BACKSTAGE_PASS, 15, 20)};
        GildedRose app = new GildedRose(items);

        List<String> results = captureResults(app, 16);

        assertEquals("Backstage passes to a TAFKAL80ETC concert, 14, 21", results.get(0));
        assertEquals("Backstage passes to a TAFKAL80ETC concert, 10, 25", results.get(4));
        assertEquals("Backstage passes to a TAFKAL80ETC concert, 9, 27", results.get(5));
        assertEquals("Backstage passes to a TAFKAL80ETC concert, 5, 35", results.get(9));
        assertEquals("Backstage passes to a TAFKAL80ETC concert, 4, 38", results.get(10));
        assertEquals("Backstage passes to a TAFKAL80ETC concert, 0, 50", results.get(14));
        assertEquals("Backstage passes to a TAFKAL80ETC concert, -1, 0", results.get(15));
    }

    @Test
    void goldenMaster_conjuredItem_30Days() {
        Item[] items = {new Item("Conjured Mana Cake", 10, 20)};
        GildedRose app = new GildedRose(items);

        List<String> results = captureResults(app, 30);

        assertEquals("Conjured Mana Cake, 9, 18", results.get(0));
        assertEquals("Conjured Mana Cake, 8, 16", results.get(1));
        assertEquals("Conjured Mana Cake, 0, 0", results.get(9));
        assertEquals("Conjured Mana Cake, -1, 0", results.get(10));
    }

    @Test
    void goldenMaster_allItemTypes_together() {
        Item[] items = {
            new Item("Normal Item", 10, 20),
            new Item(ItemNames.AGED_BRIE, 5, 10),
            new Item(ItemNames.SULFURAS, 0, 80),
            new Item(ItemNames.BACKSTAGE_PASS, 15, 20),
            new Item("Conjured Mana Cake", 5, 10)
        };
        GildedRose app = new GildedRose(items);

        app.updateQuality();

        assertAll(
            () -> assertEquals("Normal Item, 9, 19", items[0].toString()),
            () -> assertEquals("Aged Brie, 4, 11", items[1].toString()),
            () -> assertEquals("Sulfuras, Hand of Ragnaros, 0, 80", items[2].toString()),
            () -> assertEquals("Backstage passes to a TAFKAL80ETC concert, 14, 21", items[3].toString()),
            () -> assertEquals("Conjured Mana Cake, 4, 8", items[4].toString())
        );
    }

    @Test
    void goldenMaster_edgeCase_qualityAtMinimum() {
        Item[] items = {
            new Item("Normal Item", 5, 0),
            new Item("Conjured Item", 5, 0)
        };
        GildedRose app = new GildedRose(items);

        app.updateQuality();

        assertAll(
            () -> assertEquals(0, items[0].quality, "Normal item quality should stay at 0"),
            () -> assertEquals(0, items[1].quality, "Conjured item quality should stay at 0")
        );
    }

    @Test
    void goldenMaster_edgeCase_qualityAtMaximum() {
        Item[] items = {
            new Item(ItemNames.AGED_BRIE, 5, 50),
            new Item(ItemNames.BACKSTAGE_PASS, 5, 50)
        };
        GildedRose app = new GildedRose(items);

        app.updateQuality();

        assertAll(
            () -> assertEquals(50, items[0].quality, "Aged Brie quality should stay at 50"),
            () -> assertEquals(50, items[1].quality, "Backstage pass quality should stay at 50")
        );
    }

    @Test
    void goldenMaster_edgeCase_qualityNearMaxWithMultipleIncreases() {
        Item item = new Item(ItemNames.BACKSTAGE_PASS, 5, 49);
        GildedRose app = new GildedRose(new Item[]{item});

        app.updateQuality();

        assertEquals(50, item.quality, "Quality should cap at 50 even with +3 increase");
    }

    @Test
    void goldenMaster_edgeCase_backstagePassConcertDayBoundary() {
        Item[] items = {
            new Item(ItemNames.BACKSTAGE_PASS, 1, 20),
            new Item(ItemNames.BACKSTAGE_PASS, 0, 20)
        };
        GildedRose app = new GildedRose(items);

        app.updateQuality();

        assertAll(
            () -> assertEquals(23, items[0].quality, "1 day before concert: quality +3"),
            () -> assertEquals(0, items[0].sellIn, "SellIn should be 0"),
            () -> assertEquals(0, items[1].quality, "Concert day: quality drops to 0"),
            () -> assertEquals(-1, items[1].sellIn, "SellIn should be -1")
        );
    }

    @Test
    void goldenMaster_edgeCase_backstagePass10DayBoundary() {
        Item[] items = {
            new Item(ItemNames.BACKSTAGE_PASS, 11, 20),
            new Item(ItemNames.BACKSTAGE_PASS, 10, 20)
        };
        GildedRose app = new GildedRose(items);

        app.updateQuality();

        assertAll(
            () -> assertEquals(21, items[0].quality, "11 days: quality +1"),
            () -> assertEquals(22, items[1].quality, "10 days: quality +2")
        );
    }

    @Test
    void goldenMaster_edgeCase_backstagePass5DayBoundary() {
        Item[] items = {
            new Item(ItemNames.BACKSTAGE_PASS, 6, 20),
            new Item(ItemNames.BACKSTAGE_PASS, 5, 20)
        };
        GildedRose app = new GildedRose(items);

        app.updateQuality();

        assertAll(
            () -> assertEquals(22, items[0].quality, "6 days: quality +2"),
            () -> assertEquals(23, items[1].quality, "5 days: quality +3")
        );
    }

    @Test
    void goldenMaster_edgeCase_sulfurasWithNegativeSellIn() {
        Item item = new Item(ItemNames.SULFURAS, -1, 80);
        GildedRose app = new GildedRose(new Item[]{item});

        app.updateQuality();

        assertAll(
            () -> assertEquals(80, item.quality, "Quality should remain 80"),
            () -> assertEquals(-1, item.sellIn, "SellIn should remain -1")
        );
    }

    @Test
    void goldenMaster_edgeCase_normalItemCrossingSellByDate() {
        Item item = new Item("Normal Item", 1, 10);
        GildedRose app = new GildedRose(new Item[]{item});

        app.updateQuality();
        assertEquals(9, item.quality, "Day 1: quality -1");
        assertEquals(0, item.sellIn, "Day 1: sellIn = 0");

        app.updateQuality();
        assertEquals(7, item.quality, "Day 2: quality -2 (after sell-by)");
        assertEquals(-1, item.sellIn, "Day 2: sellIn = -1");
    }

    @Test
    void goldenMaster_edgeCase_agedBrieAfterSellByDate() {
        Item item = new Item(ItemNames.AGED_BRIE, 0, 10);
        GildedRose app = new GildedRose(new Item[]{item});

        app.updateQuality();

        assertAll(
            () -> assertEquals(12, item.quality, "Quality should increase by 2 after sell-by date"),
            () -> assertEquals(-1, item.sellIn, "SellIn should be -1")
        );
    }

    @Test
    void goldenMaster_edgeCase_conjuredItemNaming() {
        Item[] items = {
            new Item("Conjured Mana Cake", 5, 10),
            new Item("Conjured Elixir of the Mongoose", 5, 10),
            new Item("Conjured", 5, 10)
        };
        GildedRose app = new GildedRose(items);

        app.updateQuality();

        assertAll(
            () -> assertEquals(8, items[0].quality, "Conjured Mana Cake should degrade by 2"),
            () -> assertEquals(8, items[1].quality, "Conjured Elixir should degrade by 2"),
            () -> assertEquals(8, items[2].quality, "Item named 'Conjured' should degrade by 2")
        );
    }

    @Test
    void goldenMaster_edgeCase_multipleItemsNoInterference() {
        Item[] items = {
            new Item("Item A", 5, 10),
            new Item("Item B", 5, 20),
            new Item("Item C", 5, 30)
        };
        GildedRose app = new GildedRose(items);

        app.updateQuality();

        assertAll(
            () -> assertEquals(9, items[0].quality, "Item A quality"),
            () -> assertEquals(19, items[1].quality, "Item B quality"),
            () -> assertEquals(29, items[2].quality, "Item C quality"),
            () -> assertEquals(4, items[0].sellIn, "All items should have sellIn = 4"),
            () -> assertEquals(4, items[1].sellIn),
            () -> assertEquals(4, items[2].sellIn)
        );
    }

    @Test
    void goldenMaster_boundaryValues_comprehensive() {
        Item[] items = {
            new Item("Normal", -5, 0),
            new Item("Normal", -1, 1),
            new Item("Normal", 0, 49),
            new Item("Normal", 1, 50),
            new Item(ItemNames.AGED_BRIE, -5, 49),
            new Item(ItemNames.AGED_BRIE, 0, 50),
            new Item(ItemNames.BACKSTAGE_PASS, 5, 47),
            new Item(ItemNames.BACKSTAGE_PASS, 10, 48),
            new Item("Conjured", -1, 3),
            new Item("Conjured", 1, 2)
        };
        GildedRose app = new GildedRose(items);

        app.updateQuality();

        assertAll(
            () -> assertEquals(0, items[0].quality, "Normal at min stays at min"),
            () -> assertEquals(0, items[1].quality, "Normal quality 1 with double degrade"),
            () -> assertEquals(47, items[2].quality, "Normal quality 49 with double degrade"),
            () -> assertEquals(49, items[3].quality, "Normal quality 50 degrades"),
            () -> assertEquals(50, items[4].quality, "Aged Brie at 49 caps at 50"),
            () -> assertEquals(50, items[5].quality, "Aged Brie at max stays at max"),
            () -> assertEquals(50, items[6].quality, "Backstage pass +3 caps at 50"),
            () -> assertEquals(50, items[7].quality, "Backstage pass +2 caps at 50"),
            () -> assertEquals(0, items[8].quality, "Conjured quality 3 with quad degrade"),
            () -> assertEquals(0, items[9].quality, "Conjured quality 2 with double degrade")
        );
    }

    @Test
    void goldenMaster_nullItemInArray_skipped() {
        Item[] items = {
            new Item("Normal Item", 10, 20),
            null,
            new Item(ItemNames.AGED_BRIE, 10, 20)
        };
        GildedRose app = new GildedRose(items);

        app.updateQuality();

        assertAll(
            () -> assertEquals(19, items[0].quality, "First item should update"),
            () -> assertNull(items[1], "Null item should remain null"),
            () -> assertEquals(21, items[2].quality, "Third item should update")
        );
    }

    private List<String> captureResults(GildedRose app, int days) {
        List<String> results = new ArrayList<>();
        for (int i = 0; i < days; i++) {
            app.updateQuality();
            results.add(app.items[0].toString());
        }
        return results;
    }
}
