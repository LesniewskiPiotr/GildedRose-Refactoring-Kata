package com.gildedrose.strategy;

import com.gildedrose.Item;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BackstagePassStrategyTest {

    private final BackstagePassStrategy strategy = new BackstagePassStrategy();

    @Test
    void backstagePass_moreThan10Days_increasesQualityByOne() {
        Item item = new Item("Backstage passes", 11, 20);
        strategy.update(item);

        assertAll(
            () -> assertEquals(21, item.quality, "Quality should increase by 1 when sellIn > 10"),
            () -> assertEquals(10, item.sellIn, "SellIn should decrease by 1")
        );
    }

    @Test
    void backstagePass_exactly11Days_increasesQualityByOne() {
        Item item = new Item("Backstage passes", 15, 20);
        strategy.update(item);

        assertAll(
            () -> assertEquals(21, item.quality, "Quality should increase by 1"),
            () -> assertEquals(14, item.sellIn, "SellIn should decrease by 1")
        );
    }

    @Test
    void backstagePass_exactly10Days_increasesQualityByTwo() {
        Item item = new Item("Backstage passes", 10, 20);
        strategy.update(item);

        assertAll(
            () -> assertEquals(22, item.quality, "Quality should increase by 2 when sellIn = 10"),
            () -> assertEquals(9, item.sellIn, "SellIn should decrease by 1")
        );
    }

    @Test
    void backstagePass_between6And10Days_increasesQualityByTwo() {
        Item item = new Item("Backstage passes", 7, 20);
        strategy.update(item);

        assertAll(
            () -> assertEquals(22, item.quality, "Quality should increase by 2 when 6 <= sellIn <= 10"),
            () -> assertEquals(6, item.sellIn, "SellIn should decrease by 1")
        );
    }

    @Test
    void backstagePass_exactly6Days_increasesQualityByTwo() {
        Item item = new Item("Backstage passes", 6, 20);
        strategy.update(item);

        assertAll(
            () -> assertEquals(22, item.quality, "Quality should increase by 2 when sellIn = 6"),
            () -> assertEquals(5, item.sellIn, "SellIn should decrease by 1")
        );
    }

    @Test
    void backstagePass_exactly5Days_increasesQualityByThree() {
        Item item = new Item("Backstage passes", 5, 20);
        strategy.update(item);

        assertAll(
            () -> assertEquals(23, item.quality, "Quality should increase by 3 when sellIn = 5"),
            () -> assertEquals(4, item.sellIn, "SellIn should decrease by 1")
        );
    }

    @Test
    void backstagePass_between1And5Days_increasesQualityByThree() {
        Item item = new Item("Backstage passes", 3, 20);
        strategy.update(item);

        assertAll(
            () -> assertEquals(23, item.quality, "Quality should increase by 3 when 1 <= sellIn <= 5"),
            () -> assertEquals(2, item.sellIn, "SellIn should decrease by 1")
        );
    }

    @Test
    void backstagePass_exactly1Day_increasesQualityByThree() {
        Item item = new Item("Backstage passes", 1, 20);
        strategy.update(item);

        assertAll(
            () -> assertEquals(23, item.quality, "Quality should increase by 3 when sellIn = 1"),
            () -> assertEquals(0, item.sellIn, "SellIn should decrease by 1")
        );
    }

    @Test
    void backstagePass_concertDay_qualityDropsToZero() {
        Item item = new Item("Backstage passes", 0, 20);
        strategy.update(item);

        assertAll(
            () -> assertEquals(0, item.quality, "Quality should drop to 0 after concert"),
            () -> assertEquals(-1, item.sellIn, "SellIn should decrease by 1")
        );
    }

    @Test
    void backstagePass_afterConcert_qualityRemainsZero() {
        Item item = new Item("Backstage passes", -1, 20);
        strategy.update(item);

        assertAll(
            () -> assertEquals(0, item.quality, "Quality should be 0 after concert"),
            () -> assertEquals(-2, item.sellIn, "SellIn should decrease by 1")
        );
    }

    @Test
    void backstagePass_qualityNearMaximum_capsAt50() {
        Item item = new Item("Backstage passes", 5, 49);
        strategy.update(item);

        assertAll(
            () -> assertEquals(50, item.quality, "Quality should cap at 50"),
            () -> assertEquals(4, item.sellIn, "SellIn should decrease by 1")
        );
    }

    @Test
    void backstagePass_qualityAt50_remainsAt50() {
        Item item = new Item("Backstage passes", 5, 50);
        strategy.update(item);

        assertAll(
            () -> assertEquals(50, item.quality, "Quality should remain at 50"),
            () -> assertEquals(4, item.sellIn, "SellIn should decrease by 1")
        );
    }

    @Test
    void backstagePass_multipleUpdatesAcrossThresholds_qualityChangesCorrectly() {
        Item item = new Item("Backstage passes", 12, 10);

        strategy.update(item); // 12 -> 11, quality +1 = 11
        assertEquals(11, item.quality);
        assertEquals(11, item.sellIn);

        strategy.update(item); // 11 -> 10, quality +1 = 12
        assertEquals(12, item.quality);
        assertEquals(10, item.sellIn);

        strategy.update(item); // 10 -> 9, quality +2 = 14
        assertEquals(14, item.quality);
        assertEquals(9, item.sellIn);

        strategy.update(item); // 9 -> 8, quality +2 = 16
        assertEquals(16, item.quality);
        assertEquals(8, item.sellIn);

        for (int i = 0; i < 3; i++) { // Move to sellIn = 5
            strategy.update(item);
        }
        assertEquals(22, item.quality); // 16 + 2 + 2 + 2 = 22
        assertEquals(5, item.sellIn);

        strategy.update(item); // 5 -> 4, quality +3 = 25
        assertEquals(25, item.quality);
        assertEquals(4, item.sellIn);

        for (int i = 0; i < 4; i++) { // Move to sellIn = 0
            strategy.update(item);
        }
        assertEquals(37, item.quality); // 25 + 3 + 3 + 3 + 3 = 37
        assertEquals(0, item.sellIn);

        strategy.update(item); // Concert passed, quality = 0
        assertEquals(0, item.quality);
        assertEquals(-1, item.sellIn);
    }

    @Test
    void backstagePass_qualityZero_increases() {
        Item item = new Item("Backstage passes", 5, 0);
        strategy.update(item);

        assertAll(
            () -> assertEquals(3, item.quality, "Quality should increase from 0"),
            () -> assertEquals(4, item.sellIn, "SellIn should decrease by 1")
        );
    }

    @Test
    void backstagePass_highQualityBeforeConcert_dropsToZero() {
        Item item = new Item("Backstage passes", 1, 50);
        strategy.update(item);
        assertEquals(50, item.quality); // Still 50
        assertEquals(0, item.sellIn);

        strategy.update(item);
        assertEquals(0, item.quality); // Drops to 0
        assertEquals(-1, item.sellIn);
    }
}
