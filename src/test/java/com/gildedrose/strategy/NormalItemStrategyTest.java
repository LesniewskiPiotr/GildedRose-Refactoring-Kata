package com.gildedrose.strategy;

import com.gildedrose.Item;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NormalItemStrategyTest {

    private final NormalItemStrategy strategy = new NormalItemStrategy();

    @Test
    void normalItem_beforeSellByDate_decreasesQualityByOne() {
        Item item = new Item("Normal Item", 10, 20);
        strategy.update(item);

        assertAll(
            () -> assertEquals(19, item.quality, "Quality should decrease by 1"),
            () -> assertEquals(9, item.sellIn, "SellIn should decrease by 1")
        );
    }

    @Test
    void normalItem_onSellByDate_decreasesQualityByTwo() {
        Item item = new Item("Normal Item", 0, 20);
        strategy.update(item);

        assertAll(
            () -> assertEquals(18, item.quality, "Quality should decrease by 2 when sellIn <= 0"),
            () -> assertEquals(-1, item.sellIn, "SellIn should decrease by 1")
        );
    }

    @Test
    void normalItem_afterSellByDate_decreasesQualityByTwo() {
        Item item = new Item("Normal Item", -1, 20);
        strategy.update(item);

        assertAll(
            () -> assertEquals(18, item.quality, "Quality should decrease by 2 after sell-by date"),
            () -> assertEquals(-2, item.sellIn, "SellIn should decrease by 1")
        );
    }

    @Test
    void normalItem_qualityZero_remainsZero() {
        Item item = new Item("Normal Item", 5, 0);
        strategy.update(item);

        assertAll(
            () -> assertEquals(0, item.quality, "Quality should never go below 0"),
            () -> assertEquals(4, item.sellIn, "SellIn should still decrease")
        );
    }

    @Test
    void normalItem_qualityOne_decreasesToZero() {
        Item item = new Item("Normal Item", 5, 1);
        strategy.update(item);

        assertAll(
            () -> assertEquals(0, item.quality, "Quality should decrease to 0"),
            () -> assertEquals(4, item.sellIn, "SellIn should decrease by 1")
        );
    }

    @Test
    void normalItem_qualityOneAfterSellBy_decreasesToZero() {
        Item item = new Item("Normal Item", 0, 1);
        strategy.update(item);

        assertAll(
            () -> assertEquals(0, item.quality, "Quality should not go below 0 even with double degradation"),
            () -> assertEquals(-1, item.sellIn, "SellIn should decrease by 1")
        );
    }

    @Test
    void normalItem_multipleUpdates_continuesToDegrade() {
        Item item = new Item("Normal Item", 5, 10);

        for (int i = 0; i < 5; i++) {
            strategy.update(item);
        }

        assertAll(
            () -> assertEquals(5, item.quality, "Quality should be 10 - 5 = 5"),
            () -> assertEquals(0, item.sellIn, "SellIn should be 0")
        );

        strategy.update(item);

        assertAll(
            () -> assertEquals(3, item.quality, "Quality should degrade by 2 after sell-by date"),
            () -> assertEquals(-1, item.sellIn, "SellIn should be -1")
        );
    }

    @Test
    void normalItem_highQuality_degradesNormally() {
        Item item = new Item("Normal Item", 10, 50);
        strategy.update(item);

        assertAll(
            () -> assertEquals(49, item.quality, "Quality should decrease by 1"),
            () -> assertEquals(9, item.sellIn, "SellIn should decrease by 1")
        );
    }

    @Test
    void normalItem_negativeSellIn_continuesDoubleDegrade() {
        Item item = new Item("Normal Item", -10, 20);
        strategy.update(item);

        assertAll(
            () -> assertEquals(18, item.quality, "Quality should decrease by 2"),
            () -> assertEquals(-11, item.sellIn, "SellIn should continue to decrease")
        );
    }
}
