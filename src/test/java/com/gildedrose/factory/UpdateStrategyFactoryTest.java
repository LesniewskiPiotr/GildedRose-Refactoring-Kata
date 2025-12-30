package com.gildedrose.factory;

import com.gildedrose.Item;
import com.gildedrose.ItemNames;
import com.gildedrose.strategy.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UpdateStrategyFactoryTest {

    private UpdateStrategyFactory factory;

    @BeforeEach
    void setUp() {
        factory = new UpdateStrategyFactory();
    }

    @Test
    void getStrategy_agedBrie_returnsAgedBrieStrategy() {
        Item item = new Item(ItemNames.AGED_BRIE, 10, 20);
        ItemUpdateStrategy strategy = factory.getStrategy(item);

        assertInstanceOf(AgedBrieStrategy.class, strategy,
            "Should return AgedBrieStrategy for Aged Brie");
    }

    @Test
    void getStrategy_sulfuras_returnsSulfurasStrategy() {
        Item item = new Item(ItemNames.SULFURAS, 10, 80);
        ItemUpdateStrategy strategy = factory.getStrategy(item);

        assertInstanceOf(SulfurasStrategy.class, strategy,
            "Should return SulfurasStrategy for Sulfuras");
    }

    @Test
    void getStrategy_backstagePass_returnsBackstagePassStrategy() {
        Item item = new Item(ItemNames.BACKSTAGE_PASS, 10, 20);
        ItemUpdateStrategy strategy = factory.getStrategy(item);

        assertInstanceOf(BackstagePassStrategy.class, strategy,
            "Should return BackstagePassStrategy for Backstage passes");
    }

    @Test
    void getStrategy_conjuredManaCake_returnsConjuredItemStrategy() {
        Item item = new Item("Conjured Mana Cake", 10, 20);
        ItemUpdateStrategy strategy = factory.getStrategy(item);

        assertInstanceOf(ConjuredItemStrategy.class, strategy,
            "Should return ConjuredItemStrategy for Conjured Mana Cake");
    }

    @Test
    void getStrategy_conjuredElixir_returnsConjuredItemStrategy() {
        Item item = new Item("Conjured Elixir of the Mongoose", 10, 20);
        ItemUpdateStrategy strategy = factory.getStrategy(item);

        assertInstanceOf(ConjuredItemStrategy.class, strategy,
            "Should return ConjuredItemStrategy for any item starting with 'Conjured'");
    }

    @Test
    void getStrategy_conjuredPrefix_returnsConjuredItemStrategy() {
        Item item = new Item("Conjured", 10, 20);
        ItemUpdateStrategy strategy = factory.getStrategy(item);

        assertInstanceOf(ConjuredItemStrategy.class, strategy,
            "Should return ConjuredItemStrategy for item named exactly 'Conjured'");
    }

    @Test
    void getStrategy_normalItem_returnsNormalItemStrategy() {
        Item item = new Item("Regular Item", 10, 20);
        ItemUpdateStrategy strategy = factory.getStrategy(item);

        assertInstanceOf(NormalItemStrategy.class, strategy,
            "Should return NormalItemStrategy for regular items");
    }

    @Test
    void getStrategy_unknownItem_returnsNormalItemStrategy() {
        Item item = new Item("Some Random Item", 10, 20);
        ItemUpdateStrategy strategy = factory.getStrategy(item);

        assertInstanceOf(NormalItemStrategy.class, strategy,
            "Should return NormalItemStrategy for unknown items");
    }

    @Test
    void getStrategy_emptyName_returnsNormalItemStrategy() {
        Item item = new Item("", 10, 20);
        ItemUpdateStrategy strategy = factory.getStrategy(item);

        assertInstanceOf(NormalItemStrategy.class, strategy,
            "Should return NormalItemStrategy for empty name");
    }

    @Test
    void getStrategy_partialConjuredName_returnsNormalItemStrategy() {
        Item item = new Item("Conj", 10, 20);
        ItemUpdateStrategy strategy = factory.getStrategy(item);

        assertInstanceOf(NormalItemStrategy.class, strategy,
            "Should return NormalItemStrategy if name doesn't start with 'Conjured'");
    }

    @Test
    void getStrategy_conjuredInMiddle_returnsNormalItemStrategy() {
        Item item = new Item("The Conjured Item", 10, 20);
        ItemUpdateStrategy strategy = factory.getStrategy(item);

        assertInstanceOf(NormalItemStrategy.class, strategy,
            "Should return NormalItemStrategy if 'Conjured' is not at the start");
    }

    @Test
    void getStrategy_nullItem_throwsException() {
        assertThrows(IllegalArgumentException.class, () ->
            factory.getStrategy(null),
            "Should throw exception for null item");
    }

    @Test
    void getStrategy_sameItemMultipleTimes_returnsSameStrategyInstance() {
        Item item1 = new Item(ItemNames.AGED_BRIE, 10, 20);
        Item item2 = new Item(ItemNames.AGED_BRIE, 5, 30);

        ItemUpdateStrategy strategy1 = factory.getStrategy(item1);
        ItemUpdateStrategy strategy2 = factory.getStrategy(item2);

        assertSame(strategy1, strategy2,
            "Should return the same strategy instance for items of the same type");
    }

    @Test
    void getStrategy_allSpecialItems_returnCorrectStrategies() {
        assertAll(
            () -> assertInstanceOf(AgedBrieStrategy.class,
                factory.getStrategy(new Item(ItemNames.AGED_BRIE, 10, 20))),
            () -> assertInstanceOf(SulfurasStrategy.class,
                factory.getStrategy(new Item(ItemNames.SULFURAS, 10, 80))),
            () -> assertInstanceOf(BackstagePassStrategy.class,
                factory.getStrategy(new Item(ItemNames.BACKSTAGE_PASS, 10, 20))),
            () -> assertInstanceOf(ConjuredItemStrategy.class,
                factory.getStrategy(new Item("Conjured Item", 10, 20))),
            () -> assertInstanceOf(NormalItemStrategy.class,
                factory.getStrategy(new Item("Normal Item", 10, 20)))
        );
    }

    @Test
    void getStrategy_caseSensitive_conjuredMustMatchCase() {
        Item item = new Item("conjured item", 10, 20);
        ItemUpdateStrategy strategy = factory.getStrategy(item);

        assertInstanceOf(NormalItemStrategy.class, strategy,
            "Should be case-sensitive - lowercase 'conjured' should not match");
    }
}
