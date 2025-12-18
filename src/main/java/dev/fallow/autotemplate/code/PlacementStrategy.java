package dev.fallow.autotemplate.code;

/**
 * Defines how template positions are determined during placement.
 */
public enum PlacementStrategy {
    /**
     * Place templates in a fixed grid pattern based on index.
     * Position is calculated using TEMPLATES_PER_ROW and spacing constants.
     */
    FIXED_GRID,

    /**
     * Find the next available position by checking for existing blocks.
     * Scans the grid from the start and places at the first empty position.
     */
    NEXT_AVAILABLE
}
