package dev.fallow.autotemplate.template.strategy.impl;

import dev.dfonline.flint.Flint;
import dev.dfonline.flint.hypercube.Plot;
import dev.fallow.autotemplate.template.strategy.PlacementStrategy;
import dev.fallow.autotemplate.util.TemplateUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Vec3i;

/**
 * Places templates compactly on the x-z plane based on their actual lengths.
 * Templates are packed tightly along the z-axis first, then move to the next
 * x position when the z-axis is full. When the x-z plane is filled, moves to
 * the next y level.
 */
public class CompactStrategy implements PlacementStrategy {
    private static final int Y_SPACING = 5;
    private static final int X_SPACING = 3;
    private static final int ROWS_PER_X = 6;  // How many x positions before moving to next y level
    private static final int START_X_OFFSET = -1;
    private static final int START_Y_OFFSET = 1;
    private static final int START_Z_OFFSET = 1;

    // State tracking for compact placement
    private int currentYLevel = 0;
    private int currentXIndex = 0;  // Which x position in the current y level
    private int currentZOffset = 0;

    @Override
    public Vec3i getPosition(int index, ItemStack template, Vec3i devOrigin, MinecraftClient client) {
        // get plot size
        Plot plot = Flint.getUser().getPlot();
        if (plot == null) throw new IllegalStateException("User not within plot when CompactStrategy.getPosition called");
        int plotSize = plot.getSize().getSize();

        System.out.println("Plot Size: " + plotSize + ", Enum Thingy: " + plot.getSize());

        // get template length
        int templateLength = TemplateUtil.getTemplateLength(template) * 2;

        System.out.println("Template length: " + templateLength);

        // check if template fits in current z row
        if (currentZOffset > 0 && currentZOffset + templateLength > plotSize) {
            // this line is full, move to next x position
            currentXIndex++;
            currentZOffset = 0;

            // Check if we need to move to next y level
            if (currentXIndex >= ROWS_PER_X) {
                currentYLevel++;
                currentXIndex = 0;
            }
        }

        // calculate position
        int x = devOrigin.getX() + START_X_OFFSET - (currentXIndex * X_SPACING);
        int y = devOrigin.getY() + START_Y_OFFSET + (currentYLevel * Y_SPACING);
        int z = devOrigin.getZ() + START_Z_OFFSET + currentZOffset;

        // update offset for next template
        currentZOffset += templateLength;

        return new Vec3i(x, y, z);
    }

    @Override
    public boolean shouldSort() {
        return true;
    }
}
