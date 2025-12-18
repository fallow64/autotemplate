package dev.fallow.autotemplate.util;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;

/**
 * Utility class for working with DiamondFire code templates.
 * Provides methods for identifying and filtering template items.
 */
public class TemplateUtil {
    private static final String BUKKIT_VALUES_KEY = "PublicBukkitValues";
    private static final String TEMPLATE_DATA_KEY = "hypercube:codetemplatedata";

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

    public static List<ItemStack> filterTemplates(List<ItemStack> items) {
        return items.stream()
                .filter(TemplateUtil::isTemplate)
                .collect(Collectors.toList());
    }
}
