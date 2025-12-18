package dev.fallow.autotemplate.util;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ContainerComponent;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Utility class for working with DiamondFire code templates.
 * Provides methods for identifying and filtering template items.
 */
public class TemplateUtil {
    private static final String BUKKIT_VALUES_KEY = "PublicBukkitValues";
    private static final String TEMPLATE_DATA_KEY = "hypercube:codetemplatedata";

    /**
     * Returns true if an item is a template.
     */
    public static boolean isTemplate(ItemStack item) {
        if (item.isEmpty()) {
            return false;
        }

        NbtComponent customData = item.get(DataComponentTypes.CUSTOM_DATA);
        if (customData == null) {
            return false;
        }

        NbtCompound tag = customData.copyNbt();
        Optional<NbtCompound> bukkitValues = tag.getCompound(BUKKIT_VALUES_KEY);
        return bukkitValues.map(compoundTag -> compoundTag.contains(TEMPLATE_DATA_KEY)).orElse(false);
    }


    /**
     * Filter for only template items.
     */
    public static List<ItemStack> filterTemplates(List<ItemStack> items) {
        return items.stream()
                .filter(TemplateUtil::isTemplate)
                .collect(Collectors.toList());
    }


    /**
     * Extract templates from a container item (shulker box, chest, etc.), or just a normal template.
     */
    public static List<ItemStack> getTemplatesFromPotentialContainer(ItemStack item) {
        if (item.isEmpty()) {
            return List.of();
        } else if (isTemplate(item)) {
            return List.of(item);
        }

        ContainerComponent container = item.get(DataComponentTypes.CONTAINER);
        if (container == null) {
            // item not a container
            return List.of();
        }

        List<ItemStack> templates = new ArrayList<>();
        for (ItemStack element : container.iterateNonEmpty()) {
            if (isTemplate(element)) templates.add(element);
        }

        return templates;
    }
}
