package com.gildedrose.strategy;

import com.gildedrose.Item;

public class SulfurasStrategy implements ItemUpdateStrategy {
    @Override
    public void update(Item item) {
        // Sulfuras never decreases in quality or sell-in value
        // Legendary items are immutable in the Gilded Rose domain
    }
}
