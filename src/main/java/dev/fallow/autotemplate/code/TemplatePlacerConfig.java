package dev.fallow.autotemplate.code;

/**
 * Configuration options for template placement timing and movement.
 *
 * @param maxMoveDistance    Maximum distance to move per tick
 * @param moveStepDelay      Ticks to wait between movement steps
 * @param afterArriveDelay   Ticks to wait after arriving at position
 * @param afterGiveItemDelay Ticks to wait after giving item to hotbar
 * @param afterPlaceDelay    Ticks to wait after placing a template
 * @param placementStrategy  Strategy for determining template positions
 */
public record TemplatePlacerConfig(
        double maxMoveDistance,
        int moveStepDelay,
        int afterArriveDelay,
        int afterGiveItemDelay,
        int afterPlaceDelay,
        PlacementStrategy placementStrategy
) {
    public static final TemplatePlacerConfig DEFAULT = new TemplatePlacerConfig(
            10.0,   // maxMoveDistance
            1,      // moveStepDelay
            1,      // afterArriveDelay
            1,      // afterGiveItemDelay
            1,      // afterPlaceDelay
            PlacementStrategy.NEXT_AVAILABLE  // placementStrategy
    );
}
