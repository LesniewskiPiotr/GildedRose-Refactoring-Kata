package com.gildedrose.strategy;

import com.gildedrose.Item;
import com.gildedrose.QualityBounds;

public class AgedBrieStrategy implements ItemUpdateStrategy {
    private static final int NORMAL_IMPROVEMENT = 1;
    private static final int EXPIRED_IMPROVEMENT = 2;

    @Override
    public void update(Item item) {
        int improvement = item.sellIn > 0 ? NORMAL_IMPROVEMENT : EXPIRED_IMPROVEMENT;
        QualityBounds.increaseQuality(item, improvement);
        item.sellIn--;
    }
}
