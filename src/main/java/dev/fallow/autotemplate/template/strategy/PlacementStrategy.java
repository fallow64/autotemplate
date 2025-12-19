package dev.fallow.autotemplate.template.strategy;

import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Vec3i;

/**
 * Defines how template positions are determined during placement.
 */
public interface PlacementStrategy {
    /**
     * Calculate the position for a template.
     *
     * @param index     The index of the template being placed
     * @param template  The template ItemStack being placed
     * @param devOrigin The dev origin position of the plot
     * @param client    The Minecraft client (may be null for strategies that don't need it)
     * @return The position where the template should be placed
     */
    Vec3i getPosition(int index, ItemStack template, Vec3i devOrigin, MinecraftClient client);

    /**
     * @return Whether the template placer should sort the templates by size beforehand.
     */
    boolean shouldSort();
}
