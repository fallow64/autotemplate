package dev.fallow.autotemplate.template.strategy;

import dev.fallow.autotemplate.template.strategy.impl.CompactStrategy;
import dev.fallow.autotemplate.template.strategy.impl.FixedGridStrategy;
import dev.fallow.autotemplate.template.strategy.impl.NextAvailableStrategy;

/**
 * Enum for selecting placement strategy in configuration.
 * Maps to actual PlacementStrategy implementations.
 */
public enum PlacementStrategyType {
    /**
     * Place templates in a fixed grid pattern based on index.
     */
    FIXED_GRID,

    /**
     * Find the next available position by checking for existing blocks.
     */
    NEXT_AVAILABLE,

    /**
     * Place templates compactly along the z-axis based on their actual lengths.
     */
    COMPACT;

    /**
     * Get the PlacementStrategy instance for this type.
     * Note: Stateful strategies (NEXT_AVAILABLE, COMPACT) create new instances each time.
     */
    public PlacementStrategy getStrategy() {
        return switch (this) {
            case FIXED_GRID -> new FixedGridStrategy();
            case NEXT_AVAILABLE -> new NextAvailableStrategy();
            case COMPACT -> new CompactStrategy();
        };
    }
}
