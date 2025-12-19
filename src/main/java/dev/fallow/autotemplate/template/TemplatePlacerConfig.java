package dev.fallow.autotemplate.template;

import dev.fallow.autotemplate.template.strategy.PlacementStrategy;

/**
 * Configuration options for template placement timing and movement.
 *
 * @param maxMoveDistance    Maximum distance to move per tick
 * @param positionTolerance  How close to target position before considering "arrived"
 * @param moveStepDelay      Ticks to wait between movement steps
 * @param afterArriveDelay   Ticks to wait after arriving at position
 * @param afterGiveItemDelay Ticks to wait after giving item to hotbar
 * @param afterPlaceDelay    Ticks to wait after placing a template
 * @param placementStrategy  Strategy for determining template positions
 */
public record TemplatePlacerConfig(
        double maxMoveDistance,
        double positionTolerance,
        int moveStepDelay,
        int afterArriveDelay,
        int afterGiveItemDelay,
        int afterPlaceDelay,
        PlacementStrategy placementStrategy
) {
}
