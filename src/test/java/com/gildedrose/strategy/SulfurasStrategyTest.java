package com.gildedrose.strategy;

import com.gildedrose.Item;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SulfurasStrategyTest {

    private final SulfurasStrategy strategy = new SulfurasStrategy();

    @Test
    void sulfuras_quality_neverChanges() {
        Item item = new Item("Sulfuras, Hand of Ragnaros", 10, 80);
        strategy.update(item);

        assertAll(
            () -> assertEquals(80, item.quality, "Quality should remain at 80"),
            () -> assertEquals(10, item.sellIn, "SellIn should not change")
        );
    }

    @Test
    void sulfuras_sellIn_neverChanges() {
        Item item = new Item("Sulfuras, Hand of Ragnaros", 0, 80);
        strategy.update(item);

        assertAll(
            () -> assertEquals(80, item.quality, "Quality should remain at 80"),
            () -> assertEquals(0, item.sellIn, "SellIn should remain at 0")
        );
    }

    @Test
    void sulfuras_negativeSellIn_remainsUnchanged() {
        Item item = new Item("Sulfuras, Hand of Ragnaros", -1, 80);
        strategy.update(item);

        assertAll(
            () -> assertEquals(80, item.quality, "Quality should remain at 80"),
            () -> assertEquals(-1, item.sellIn, "SellIn should remain at -1")
        );
    }

    @Test
    void sulfuras_multipleUpdates_remainsUnchanged() {
        Item item = new Item("Sulfuras, Hand of Ragnaros", 5, 80);

        for (int i = 0; i < 100; i++) {
            strategy.update(item);
        }

        assertAll(
            () -> assertEquals(80, item.quality, "Quality should still be 80 after 100 updates"),
            () -> assertEquals(5, item.sellIn, "SellIn should still be 5 after 100 updates")
        );
    }

    @Test
    void sulfuras_withDifferentQuality_doesNotChange() {
        Item item = new Item("Sulfuras, Hand of Ragnaros", 10, 75);
        strategy.update(item);

        assertAll(
            () -> assertEquals(75, item.quality, "Quality should remain unchanged"),
            () -> assertEquals(10, item.sellIn, "SellIn should remain unchanged")
        );
    }

    @Test
    void sulfuras_extremelNegativeSellIn_remainsUnchanged() {
        Item item = new Item("Sulfuras, Hand of Ragnaros", -100, 80);
        strategy.update(item);

        assertAll(
            () -> assertEquals(80, item.quality, "Quality should remain at 80"),
            () -> assertEquals(-100, item.sellIn, "SellIn should remain at -100")
        );
    }
}
