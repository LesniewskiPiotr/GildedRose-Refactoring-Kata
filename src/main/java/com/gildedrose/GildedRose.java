package com.gildedrose;

import com.gildedrose.factory.UpdateStrategyFactory;
import com.gildedrose.strategy.ItemUpdateStrategy;

public class GildedRose {
    Item[] items;
    private final UpdateStrategyFactory factory;

    public GildedRose(Item[] items) {
        if (items == null) {
            throw new IllegalArgumentException("Items array cannot be null");
        }
        this.items = items;
        this.factory = new UpdateStrategyFactory();
    }

    public void updateQuality() {
        for (Item item : items) {
            if (item != null) {
                ItemUpdateStrategy strategy = factory.getStrategy(item);
                strategy.update(item);
            }
        }
    }
}
