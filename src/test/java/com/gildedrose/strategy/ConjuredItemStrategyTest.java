package com.gildedrose.strategy;

import com.gildedrose.Item;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ConjuredItemStrategyTest {

    private final ConjuredItemStrategy strategy = new ConjuredItemStrategy();

    @Test
    void conjuredItem_beforeSellByDate_decreasesQualityByTwo() {
        Item item = new Item("Conjured Mana Cake", 10, 20);
        strategy.update(item);

        assertAll(
            () -> assertEquals(18, item.quality, "Quality should decrease by 2"),
            () -> assertEquals(9, item.sellIn, "SellIn should decrease by 1")
        );
    }

    @Test
    void conjuredItem_onSellByDate_decreasesQualityByFour() {
        Item item = new Item("Conjured Mana Cake", 0, 20);
        strategy.update(item);

        assertAll(
            () -> assertEquals(16, item.quality, "Quality should decrease by 4 when sellIn <= 0"),
            () -> assertEquals(-1, item.sellIn, "SellIn should decrease by 1")
        );
    }

    @Test
    void conjuredItem_afterSellByDate_decreasesQualityByFour() {
        Item item = new Item("Conjured Mana Cake", -1, 20);
        strategy.update(item);

        assertAll(
            () -> assertEquals(16, item.quality, "Quality should decrease by 4 after sell-by date"),
            () -> assertEquals(-2, item.sellIn, "SellIn should decrease by 1")
        );
    }

    @Test
    void conjuredItem_qualityZero_remainsZero() {
        Item item = new Item("Conjured Mana Cake", 5, 0);
        strategy.update(item);

        assertAll(
            () -> assertEquals(0, item.quality, "Quality should never go below 0"),
            () -> assertEquals(4, item.sellIn, "SellIn should still decrease")
        );
    }

    @Test
    void conjuredItem_qualityOne_decreasesToZero() {
        Item item = new Item("Conjured Mana Cake", 5, 1);
        strategy.update(item);

        assertAll(
            () -> assertEquals(0, item.quality, "Quality should decrease to 0"),
            () -> assertEquals(4, item.sellIn, "SellIn should decrease by 1")
        );
    }

    @Test
    void conjuredItem_qualityTwo_decreasesToZero() {
        Item item = new Item("Conjured Mana Cake", 5, 2);
        strategy.update(item);

        assertAll(
            () -> assertEquals(0, item.quality, "Quality should decrease to 0"),
            () -> assertEquals(4, item.sellIn, "SellIn should decrease by 1")
        );
    }

    @Test
    void conjuredItem_qualityThreeAfterSellBy_decreasesToZero() {
        Item item = new Item("Conjured Mana Cake", 0, 3);
        strategy.update(item);

        assertAll(
            () -> assertEquals(0, item.quality, "Quality should not go below 0 even with -4 degradation"),
            () -> assertEquals(-1, item.sellIn, "SellIn should decrease by 1")
        );
    }

    @Test
    void conjuredItem_multipleUpdates_continuesDoubleDegradation() {
        Item item = new Item("Conjured Mana Cake", 5, 20);

        for (int i = 0; i < 5; i++) {
            strategy.update(item);
        }

        assertAll(
            () -> assertEquals(10, item.quality, "Quality should be 20 - (5 * 2) = 10"),
            () -> assertEquals(0, item.sellIn, "SellIn should be 0")
        );

        strategy.update(item);

        assertAll(
            () -> assertEquals(6, item.quality, "Quality should degrade by 4 after sell-by date"),
            () -> assertEquals(-1, item.sellIn, "SellIn should be -1")
        );
    }

    @Test
    void conjuredItem_highQuality_degradesNormally() {
        Item item = new Item("Conjured Mana Cake", 10, 50);
        strategy.update(item);

        assertAll(
            () -> assertEquals(48, item.quality, "Quality should decrease by 2"),
            () -> assertEquals(9, item.sellIn, "SellIn should decrease by 1")
        );
    }

    @Test
    void conjuredItem_negativeSellIn_continuesQuadrupleDegradation() {
        Item item = new Item("Conjured Mana Cake", -10, 20);
        strategy.update(item);

        assertAll(
            () -> assertEquals(16, item.quality, "Quality should decrease by 4"),
            () -> assertEquals(-11, item.sellIn, "SellIn should continue to decrease")
        );
    }

    @Test
    void conjuredItem_variousNames_allDegrade() {
        Item item1 = new Item("Conjured Elixir", 10, 20);
        Item item2 = new Item("Conjured Sword", 10, 20);

        strategy.update(item1);
        strategy.update(item2);

        assertAll(
            () -> assertEquals(18, item1.quality, "Conjured Elixir quality should decrease by 2"),
            () -> assertEquals(18, item2.quality, "Conjured Sword quality should decrease by 2")
        );
    }

    @Test
    void conjuredItem_degradationFasterThanNormal_verified() {
        Item conjured = new Item("Conjured Item", 5, 20);
        Item normal = new Item("Normal Item", 5, 20);

        NormalItemStrategy normalStrategy = new NormalItemStrategy();

        strategy.update(conjured);
        normalStrategy.update(normal);

        assertTrue(conjured.quality < normal.quality,
            "Conjured item should degrade faster than normal item");
        assertEquals(18, conjured.quality, "Conjured item quality");
        assertEquals(19, normal.quality, "Normal item quality");
    }
}
