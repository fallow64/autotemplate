package dev.fallow.autotemplate.template.strategy.impl;

import dev.fallow.autotemplate.template.strategy.PlacementStrategy;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Vec3i;

/**
 * Places templates in a fixed grid pattern based on index.
 * Position is calculated using TEMPLATES_PER_ROW and spacing constants.
 * Layout: 6 templates per row, 3-block x-spacing, 5-block y-spacing between rows.
 * First template at (-1, 1, 1) offset from devOrigin.
 */
public class FixedGridStrategy implements PlacementStrategy {
    private static final int TEMPLATES_PER_ROW = 6;
    private static final int X_SPACING = 3;
    private static final int Y_SPACING = 5;

    @Override
    public Vec3i getPosition(int index, ItemStack template, Vec3i devOrigin, MinecraftClient client) {
        int row = index / TEMPLATES_PER_ROW;
        int col = index % TEMPLATES_PER_ROW;

        int x = devOrigin.getX() - 1 - (col * X_SPACING);
        int y = devOrigin.getY() + 1 + (row * Y_SPACING);
        int z = devOrigin.getZ() + 1;

        return new Vec3i(x, y, z);
    }

    @Override
    public boolean shouldSort() {
        return false;
    }
}
