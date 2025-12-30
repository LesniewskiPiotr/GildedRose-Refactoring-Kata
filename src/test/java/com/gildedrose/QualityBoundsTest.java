package com.gildedrose;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class QualityBoundsTest {

    @Test
    void clamp_valueWithinBounds_returnsOriginalValue() {
        assertEquals(25, QualityBounds.clamp(25));
        assertEquals(0, QualityBounds.clamp(0));
        assertEquals(50, QualityBounds.clamp(50));
    }

    @Test
    void clamp_valueBelowMinimum_returnsMinimum() {
        assertEquals(0, QualityBounds.clamp(-1));
        assertEquals(0, QualityBounds.clamp(-100));
    }

    @Test
    void clamp_valueAboveMaximum_returnsMaximum() {
        assertEquals(50, QualityBounds.clamp(51));
        assertEquals(50, QualityBounds.clamp(100));
    }

    @Test
    void decreaseQuality_normalDecrease_reducesQuality() {
        Item item = new Item("Test", 10, 20);
        QualityBounds.decreaseQuality(item, 5);
        assertEquals(15, item.quality);
    }

    @Test
    void decreaseQuality_toZero_stopsAtMinimum() {
        Item item = new Item("Test", 10, 5);
        QualityBounds.decreaseQuality(item, 5);
        assertEquals(0, item.quality);
    }

    @Test
    void decreaseQuality_belowZero_stopsAtMinimum() {
        Item item = new Item("Test", 10, 3);
        QualityBounds.decreaseQuality(item, 10);
        assertEquals(0, item.quality);
    }

    @Test
    void decreaseQuality_alreadyZero_remainsZero() {
        Item item = new Item("Test", 10, 0);
        QualityBounds.decreaseQuality(item, 5);
        assertEquals(0, item.quality);
    }

    @Test
    void decreaseQuality_nullItem_throwsException() {
        assertThrows(IllegalArgumentException.class, () ->
            QualityBounds.decreaseQuality(null, 5));
    }

    @Test
    void decreaseQuality_negativeAmount_throwsException() {
        Item item = new Item("Test", 10, 20);
        assertThrows(IllegalArgumentException.class, () ->
            QualityBounds.decreaseQuality(item, -1));
    }

    @Test
    void increaseQuality_normalIncrease_increasesQuality() {
        Item item = new Item("Test", 10, 20);
        QualityBounds.increaseQuality(item, 5);
        assertEquals(25, item.quality);
    }

    @Test
    void increaseQuality_toMaximum_stopsAtMaximum() {
        Item item = new Item("Test", 10, 45);
        QualityBounds.increaseQuality(item, 5);
        assertEquals(50, item.quality);
    }

    @Test
    void increaseQuality_aboveMaximum_stopsAtMaximum() {
        Item item = new Item("Test", 10, 48);
        QualityBounds.increaseQuality(item, 10);
        assertEquals(50, item.quality);
    }

    @Test
    void increaseQuality_alreadyAtMaximum_remainsAtMaximum() {
        Item item = new Item("Test", 10, 50);
        QualityBounds.increaseQuality(item, 5);
        assertEquals(50, item.quality);
    }

    @Test
    void increaseQuality_nullItem_throwsException() {
        assertThrows(IllegalArgumentException.class, () ->
            QualityBounds.increaseQuality(null, 5));
    }

    @Test
    void increaseQuality_negativeAmount_throwsException() {
        Item item = new Item("Test", 10, 20);
        assertThrows(IllegalArgumentException.class, () ->
            QualityBounds.increaseQuality(item, -1));
    }

    @Test
    void constants_haveCorrectValues() {
        assertEquals(0, QualityBounds.MIN_QUALITY);
        assertEquals(50, QualityBounds.MAX_QUALITY);
        assertEquals(80, QualityBounds.SULFURAS_QUALITY);
    }

    @Test
    void constructor_cannotBeInstantiated() {
        Exception exception = assertThrows(Exception.class, () -> {
            var constructor = QualityBounds.class.getDeclaredConstructor();
            constructor.setAccessible(true);
            constructor.newInstance();
        });
        assertTrue(exception.getCause() instanceof AssertionError,
            "Constructor should throw AssertionError");
    }
}
