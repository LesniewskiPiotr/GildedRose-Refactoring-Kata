package com.gildedrose.strategy;

import com.gildedrose.Item;
import com.gildedrose.QualityBounds;

public class ConjuredItemStrategy implements ItemUpdateStrategy {
    private static final int NORMAL_DEGRADATION = 2;
    private static final int EXPIRED_DEGRADATION = 4;

    @Override
    public void update(Item item) {
        int degradation = item.sellIn > 0 ? NORMAL_DEGRADATION : EXPIRED_DEGRADATION;
        QualityBounds.decreaseQuality(item, degradation);
        item.sellIn--;
    }
}
