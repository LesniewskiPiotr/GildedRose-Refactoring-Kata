package com.gildedrose;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ItemNamesTest {

    @Test
    void constants_haveCorrectValues() {
        assertEquals("Aged Brie", ItemNames.AGED_BRIE);
        assertEquals("Sulfuras, Hand of Ragnaros", ItemNames.SULFURAS);
        assertEquals("Backstage passes to a TAFKAL80ETC concert", ItemNames.BACKSTAGE_PASS);
        assertEquals("Conjured", ItemNames.CONJURED_PREFIX);
    }

    @Test
    void constants_areNotNull() {
        assertNotNull(ItemNames.AGED_BRIE);
        assertNotNull(ItemNames.SULFURAS);
        assertNotNull(ItemNames.BACKSTAGE_PASS);
        assertNotNull(ItemNames.CONJURED_PREFIX);
    }

    @Test
    void constructor_cannotBeInstantiated() {
        Exception exception = assertThrows(Exception.class, () -> {
            var constructor = ItemNames.class.getDeclaredConstructor();
            constructor.setAccessible(true);
            constructor.newInstance();
        });
        assertTrue(exception.getCause() instanceof AssertionError,
            "Constructor should throw AssertionError");
    }
}
