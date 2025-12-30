package com.gildedrose.strategy;

import com.gildedrose.Item;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AgedBrieStrategyTest {

    private final AgedBrieStrategy strategy = new AgedBrieStrategy();

    @Test
    void agedBrie_beforeSellByDate_increasesQualityByOne() {
        Item item = new Item("Aged Brie", 10, 20);
        strategy.update(item);

        assertAll(
            () -> assertEquals(21, item.quality, "Quality should increase by 1"),
            () -> assertEquals(9, item.sellIn, "SellIn should decrease by 1")
        );
    }

    @Test
    void agedBrie_onSellByDate_increasesQualityByTwo() {
        Item item = new Item("Aged Brie", 0, 20);
        strategy.update(item);

        assertAll(
            () -> assertEquals(22, item.quality, "Quality should increase by 2 when sellIn <= 0"),
            () -> assertEquals(-1, item.sellIn, "SellIn should decrease by 1")
        );
    }

    @Test
    void agedBrie_afterSellByDate_increasesQualityByTwo() {
        Item item = new Item("Aged Brie", -1, 20);
        strategy.update(item);

        assertAll(
            () -> assertEquals(22, item.quality, "Quality should increase by 2 after sell-by date"),
            () -> assertEquals(-2, item.sellIn, "SellIn should decrease by 1")
        );
    }

    @Test
    void agedBrie_qualityAtMaximum_remainsAtMaximum() {
        Item item = new Item("Aged Brie", 10, 50);
        strategy.update(item);

        assertAll(
            () -> assertEquals(50, item.quality, "Quality should not exceed 50"),
            () -> assertEquals(9, item.sellIn, "SellIn should still decrease")
        );
    }

    @Test
    void agedBrie_qualityNearMaximum_capsAtMaximum() {
        Item item = new Item("Aged Brie", 10, 49);
        strategy.update(item);

        assertAll(
            () -> assertEquals(50, item.quality, "Quality should cap at 50"),
            () -> assertEquals(9, item.sellIn, "SellIn should decrease by 1")
        );
    }

    @Test
    void agedBrie_qualityNearMaximumAfterSellBy_capsAtMaximum() {
        Item item = new Item("Aged Brie", 0, 49);
        strategy.update(item);

        assertAll(
            () -> assertEquals(50, item.quality, "Quality should cap at 50 even with +2 increase"),
            () -> assertEquals(-1, item.sellIn, "SellIn should decrease by 1")
        );
    }

    @Test
    void agedBrie_multipleUpdates_continuesImproving() {
        Item item = new Item("Aged Brie", 5, 10);

        for (int i = 0; i < 5; i++) {
            strategy.update(item);
        }

        assertAll(
            () -> assertEquals(15, item.quality, "Quality should be 10 + 5 = 15"),
            () -> assertEquals(0, item.sellIn, "SellIn should be 0")
        );

        strategy.update(item);

        assertAll(
            () -> assertEquals(17, item.quality, "Quality should increase by 2 after sell-by date"),
            () -> assertEquals(-1, item.sellIn, "SellIn should be -1")
        );
    }

    @Test
    void agedBrie_qualityZero_increases() {
        Item item = new Item("Aged Brie", 10, 0);
        strategy.update(item);

        assertAll(
            () -> assertEquals(1, item.quality, "Quality should increase from 0"),
            () -> assertEquals(9, item.sellIn, "SellIn should decrease by 1")
        );
    }

    @Test
    void agedBrie_negativeSellIn_continuesDoubleIncrease() {
        Item item = new Item("Aged Brie", -10, 20);
        strategy.update(item);

        assertAll(
            () -> assertEquals(22, item.quality, "Quality should increase by 2"),
            () -> assertEquals(-11, item.sellIn, "SellIn should continue to decrease")
        );
    }

    @Test
    void agedBrie_approachingMaximumSlowly_capsCorrectly() {
        Item item = new Item("Aged Brie", 10, 48);
        strategy.update(item);
        assertEquals(49, item.quality, "Quality should be 49");

        strategy.update(item);
        assertEquals(50, item.quality, "Quality should cap at 50");

        strategy.update(item);
        assertEquals(50, item.quality, "Quality should remain at 50");
    }
}
