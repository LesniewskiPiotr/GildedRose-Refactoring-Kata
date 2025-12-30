package com.gildedrose.strategy;

import com.gildedrose.Item;
import com.gildedrose.QualityBounds;

public class BackstagePassStrategy implements ItemUpdateStrategy {
    private static final int DISTANT_THRESHOLD = 10;
    private static final int NEAR_THRESHOLD = 5;
    private static final int DISTANT_INCREASE = 1;
    private static final int NEAR_INCREASE = 2;
    private static final int VERY_NEAR_INCREASE = 3;

    @Override
    public void update(Item item) {
        if (item.sellIn > DISTANT_THRESHOLD) {
            QualityBounds.increaseQuality(item, DISTANT_INCREASE);
        } else if (item.sellIn > NEAR_THRESHOLD) {
            QualityBounds.increaseQuality(item, NEAR_INCREASE);
        } else if (item.sellIn > 0) {
            QualityBounds.increaseQuality(item, VERY_NEAR_INCREASE);
        }
        item.sellIn--;
        if (item.sellIn < 0) {
            item.quality = QualityBounds.MIN_QUALITY;
        }
    }
}
