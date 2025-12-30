package com.gildedrose;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GildedRoseTest {

    @Test
    void normalItem_decreasesQuality() {
        Item[] items = {new Item("Normal Item", 10, 20)};
        GildedRose app = new GildedRose(items);
        app.updateQuality();

        assertAll(
            () -> assertEquals(19, items[0].quality),
            () -> assertEquals(9, items[0].sellIn)
        );
    }

    @Test
    void normalItem_afterSellBy_degradesTwiceAsFast() {
        Item[] items = {new Item("Normal Item", 0, 20)};
        GildedRose app = new GildedRose(items);
        app.updateQuality();

        assertAll(
            () -> assertEquals(18, items[0].quality),
            () -> assertEquals(-1, items[0].sellIn)
        );
    }

    @Test
    void agedBrie_increasesQuality() {
        Item[] items = {new Item(ItemNames.AGED_BRIE, 10, 20)};
        GildedRose app = new GildedRose(items);
        app.updateQuality();

        assertAll(
            () -> assertEquals(21, items[0].quality),
            () -> assertEquals(9, items[0].sellIn)
        );
    }

    @Test
    void agedBrie_qualityCapsAt50() {
        Item[] items = {new Item(ItemNames.AGED_BRIE, 10, 50)};
        GildedRose app = new GildedRose(items);
        app.updateQuality();

        assertEquals(50, items[0].quality);
    }

    @Test
    void sulfuras_neverChanges() {
        Item[] items = {new Item(ItemNames.SULFURAS, 10, 80)};
        GildedRose app = new GildedRose(items);
        app.updateQuality();

        assertAll(
            () -> assertEquals(80, items[0].quality),
            () -> assertEquals(10, items[0].sellIn)
        );
    }

    @Test
    void backstagePass_increasesQuality_moreThan10Days() {
        Item[] items = {new Item(ItemNames.BACKSTAGE_PASS, 11, 20)};
        GildedRose app = new GildedRose(items);
        app.updateQuality();

        assertEquals(21, items[0].quality);
    }

    @Test
    void backstagePass_increasesBy2_10DaysOrLess() {
        Item[] items = {new Item(ItemNames.BACKSTAGE_PASS, 10, 20)};
        GildedRose app = new GildedRose(items);
        app.updateQuality();

        assertEquals(22, items[0].quality);
    }

    @Test
    void backstagePass_increasesBy3_5DaysOrLess() {
        Item[] items = {new Item(ItemNames.BACKSTAGE_PASS, 5, 20)};
        GildedRose app = new GildedRose(items);
        app.updateQuality();

        assertEquals(23, items[0].quality);
    }

    @Test
    void backstagePass_dropsToZero_afterConcert() {
        Item[] items = {new Item(ItemNames.BACKSTAGE_PASS, 0, 20)};
        GildedRose app = new GildedRose(items);
        app.updateQuality();

        assertEquals(0, items[0].quality);
    }

    @Test
    void conjuredItem_degradesTwiceAsFast() {
        Item[] items = {new Item("Conjured Mana Cake", 10, 20)};
        GildedRose app = new GildedRose(items);
        app.updateQuality();

        assertAll(
            () -> assertEquals(18, items[0].quality),
            () -> assertEquals(9, items[0].sellIn)
        );
    }

    @Test
    void conjuredItem_afterSellBy_degradesByFour() {
        Item[] items = {new Item("Conjured Mana Cake", 0, 20)};
        GildedRose app = new GildedRose(items);
        app.updateQuality();

        assertAll(
            () -> assertEquals(16, items[0].quality),
            () -> assertEquals(-1, items[0].sellIn)
        );
    }

    @Test
    void quality_neverNegative() {
        Item[] items = {new Item("Normal Item", 10, 0)};
        GildedRose app = new GildedRose(items);
        app.updateQuality();

        assertTrue(items[0].quality >= 0);
    }

    @Test
    void quality_neverExceeds50_exceptSulfuras() {
        Item[] items = {
            new Item(ItemNames.AGED_BRIE, 10, 50),
            new Item(ItemNames.BACKSTAGE_PASS, 5, 50)
        };
        GildedRose app = new GildedRose(items);
        app.updateQuality();

        assertAll(
            () -> assertTrue(items[0].quality <= 50),
            () -> assertTrue(items[1].quality <= 50)
        );
    }

    @Test
    void multipleItems_updateIndependently() {
        Item[] items = {
            new Item("Normal Item", 10, 20),
            new Item(ItemNames.AGED_BRIE, 10, 20),
            new Item(ItemNames.SULFURAS, 10, 80)
        };
        GildedRose app = new GildedRose(items);
        app.updateQuality();

        assertAll(
            () -> assertEquals(19, items[0].quality),
            () -> assertEquals(21, items[1].quality),
            () -> assertEquals(80, items[2].quality)
        );
    }
}
