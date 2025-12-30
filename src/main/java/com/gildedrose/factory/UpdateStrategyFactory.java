package com.gildedrose.factory;

import com.gildedrose.Item;
import com.gildedrose.ItemNames;
import com.gildedrose.strategy.AgedBrieStrategy;
import com.gildedrose.strategy.BackstagePassStrategy;
import com.gildedrose.strategy.ConjuredItemStrategy;
import com.gildedrose.strategy.ItemUpdateStrategy;
import com.gildedrose.strategy.NormalItemStrategy;
import com.gildedrose.strategy.SulfurasStrategy;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class UpdateStrategyFactory {
    private final Map<String, ItemUpdateStrategy> exactMatches;
    private final ItemUpdateStrategy normalStrategy = new NormalItemStrategy();
    private final ItemUpdateStrategy conjuredStrategy = new ConjuredItemStrategy();

    public UpdateStrategyFactory() {
        Map<String, ItemUpdateStrategy> strategies = new HashMap<>();
        strategies.put(ItemNames.AGED_BRIE, new AgedBrieStrategy());
        strategies.put(ItemNames.SULFURAS, new SulfurasStrategy());
        strategies.put(ItemNames.BACKSTAGE_PASS, new BackstagePassStrategy());
        this.exactMatches = Collections.unmodifiableMap(strategies);
    }

    public ItemUpdateStrategy getStrategy(Item item) {
        if (item == null) {
            throw new IllegalArgumentException("Item cannot be null");
        }

        ItemUpdateStrategy strategy = exactMatches.get(item.name);
        if (strategy != null) {
            return strategy;
        }

        if (item.name.startsWith(ItemNames.CONJURED_PREFIX)) {
            return conjuredStrategy;
        }

        return normalStrategy;
    }
}
