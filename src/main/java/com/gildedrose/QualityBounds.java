package com.gildedrose;

public final class QualityBounds {
    public static final int MIN_QUALITY = 0;

    public static final int MAX_QUALITY = 50;

    public static final int SULFURAS_QUALITY = 80;

    private QualityBounds() {
        throw new AssertionError("Utility class cannot be instantiated");
    }

    public static int clamp(int quality) {
        if (quality < MIN_QUALITY) {
            return MIN_QUALITY;
        }
        if (quality > MAX_QUALITY) {
            return MAX_QUALITY;
        }
        return quality;
    }

    public static void decreaseQuality(Item item, int amount) {
        if (item == null) {
            throw new IllegalArgumentException("Item cannot be null");
        }
        if (amount < 0) {
            throw new IllegalArgumentException("Amount must be non-negative");
        }
        item.quality = Math.max(MIN_QUALITY, item.quality - amount);
    }

    public static void increaseQuality(Item item, int amount) {
        if (item == null) {
            throw new IllegalArgumentException("Item cannot be null");
        }
        if (amount < 0) {
            throw new IllegalArgumentException("Amount must be non-negative");
        }
        item.quality = Math.min(MAX_QUALITY, item.quality + amount);
    }
}
