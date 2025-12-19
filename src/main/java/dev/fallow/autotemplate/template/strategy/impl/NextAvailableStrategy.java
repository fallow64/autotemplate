package dev.fallow.autotemplate.template.strategy.impl;

import dev.fallow.autotemplate.template.strategy.PlacementStrategy;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3i;

/**
 * Finds the next available position by checking for existing blocks.
 * Scans the grid from the start and places at the first empty position.
 * Uses the same grid layout as FixedGridStrategy but skips occupied positions.
 */
public class NextAvailableStrategy implements PlacementStrategy {
    private final FixedGridStrategy fixedGrid = new FixedGridStrategy();
    private int nextSearchIndex = 0;

    @Override
    public Vec3i getPosition(int index, ItemStack template, Vec3i devOrigin, MinecraftClient client) {
        if (client == null || client.world == null) {
            return fixedGrid.getPosition(index, template, devOrigin, client);
        }

        for (int searchIndex = nextSearchIndex; searchIndex < 1000; searchIndex++) {
            Vec3i pos = fixedGrid.getPosition(searchIndex, template, devOrigin, client);
            BlockPos blockPos = new BlockPos(pos.getX(), pos.getY(), pos.getZ());

            if (client.world.getBlockState(blockPos).isAir()) {
                nextSearchIndex = searchIndex + 1;
                return pos;
            }
        }

        return fixedGrid.getPosition(index, template, devOrigin, client);
    }

    @Override
    public boolean shouldSort() {
        return false;
    }
}
