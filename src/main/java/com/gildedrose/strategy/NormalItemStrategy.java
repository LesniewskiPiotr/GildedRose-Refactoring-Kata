package com.gildedrose.strategy;

import com.gildedrose.Item;
import com.gildedrose.QualityBounds;

public class NormalItemStrategy implements ItemUpdateStrategy {
    private static final int NORMAL_DEGRADATION = 1;
    private static final int EXPIRED_DEGRADATION = 2;

    @Override
    public void update(Item item) {
        int degradation = item.sellIn > 0 ? NORMAL_DEGRADATION : EXPIRED_DEGRADATION;
        QualityBounds.decreaseQuality(item, degradation);
        item.sellIn--;
    }
}
