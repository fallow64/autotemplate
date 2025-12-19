package dev.fallow.autotemplate.util;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ContainerComponent;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;

import java.io.ByteArrayInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.zip.GZIPInputStream;

/**
 * Utility class for working with DiamondFire code templates.
 * Provides methods for identifying and filtering template items.
 */
public class TemplateUtil {
    private static final String DEFAULT_TEMPLATE_DATA = """
            {"author":"AutoTemplate","name":"Generated Template","version":1,"code":"%s"}""";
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
        return items.stream().filter(TemplateUtil::isTemplate).collect(Collectors.toList());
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

    public static ItemStack defaultTemplateFromData(String uncompressedData) {
        ItemStack stack = new ItemStack(Items.ENDER_CHEST, 1);

        NbtCompound publicBukkitValues = new NbtCompound();
        publicBukkitValues.putString(TEMPLATE_DATA_KEY, DEFAULT_TEMPLATE_DATA.formatted(uncompressedData));

        NbtCompound customData = new NbtCompound();
        customData.put("PublicBukkitValues", publicBukkitValues);
        stack.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(customData));
        return stack;
    }

    /**
     * Gets the length of a template by counting the number of blocks.
     * Returns 0 if the item is not a valid template or if an error occurs during decoding.
     */
    public static int getTemplateLength(ItemStack item) {
        if (!isTemplate(item)) {
            throw new IllegalArgumentException("ItemStack is not a template");
        }

        try {
            NbtComponent customData = item.get(DataComponentTypes.CUSTOM_DATA);
            if (customData == null) {
                throw new IllegalArgumentException("Item does not have custom data component");
            }

            NbtCompound tag = customData.copyNbt();
            Optional<NbtCompound> bukkitValues = tag.getCompound(BUKKIT_VALUES_KEY);
            if (bukkitValues.isEmpty()) {
                throw new IllegalArgumentException("Item does not have PublicBukkitValues");
            }

            Optional<String> templateData = bukkitValues.get().getString(TEMPLATE_DATA_KEY);
            if (templateData.isEmpty()) {
                throw new IllegalArgumentException("Item does not have template data");
            }

            // Parse the template data JSON to get the "code" property
            JsonObject templateJson = JsonParser.parseString(templateData.get()).getAsJsonObject();
            if (!templateJson.has("code")) {
                throw new IllegalArgumentException("Template data does not have code property");
            }

            String encodedCode = templateJson.get("code").getAsString();

            // Base64 decode
            byte[] decodedBytes = Base64.getDecoder().decode(encodedCode);

            // Gunzip
            try (GZIPInputStream gzipInputStream = new GZIPInputStream(new ByteArrayInputStream(decodedBytes)); InputStreamReader reader = new InputStreamReader(gzipInputStream, StandardCharsets.UTF_8)) {

                // Parse the decompressed JSON
                JsonObject codeJson = JsonParser.parseReader(reader).getAsJsonObject();

                // Get the blocks array and count non-bracket blocks
                if (codeJson.has("blocks") && codeJson.get("blocks").isJsonArray()) {
                    long count = codeJson.getAsJsonArray("blocks").asList().stream().filter(blockElement -> {
                        // skip opening bracket block
                        var block = blockElement.getAsJsonObject();
                        boolean isOpenBracket = block.has("id") && "bracket".equals(block.get("id").getAsString()) && block.has("direct") && "open".equals(block.get("direct").getAsString());

                        return !isOpenBracket;
                    }).count();

                    return (int) count;
                }
            }

            throw new IllegalArgumentException("Template data code is malformed");
        } catch (Exception e) {
            // TODO: this logic should be improved
            throw new IllegalArgumentException("Item is not proper template");
        }
    }
}
