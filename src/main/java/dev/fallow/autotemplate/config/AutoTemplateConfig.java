package dev.fallow.autotemplate.config;

import com.google.gson.GsonBuilder;
import dev.fallow.autotemplate.AutoTemplateClient;
import dev.fallow.autotemplate.template.strategy.PlacementStrategyType;
import dev.fallow.autotemplate.template.TemplatePlacerConfig;
import dev.isxander.yacl3.config.v2.api.ConfigClassHandler;
import dev.isxander.yacl3.config.v2.api.SerialEntry;
import dev.isxander.yacl3.config.v2.api.serializer.GsonConfigSerializerBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.util.Identifier;

/**
 * YACL config saving
 */
public class AutoTemplateConfig {
    public static ConfigClassHandler<AutoTemplateConfig> HANDLER = ConfigClassHandler.createBuilder(AutoTemplateConfig.class)
            .id(Identifier.of(AutoTemplateClient.MOD_ID, "config"))
            .serializer(config -> GsonConfigSerializerBuilder.create(config)
                    .setPath(FabricLoader.getInstance().getConfigDir().resolve(AutoTemplateClient.MOD_ID + ".json5"))
                    .appendGsonBuilder(GsonBuilder::setPrettyPrinting)
                    .setJson5(true)
                    .build())
            .build();

    @SerialEntry
    public double maxMoveDistance = 10.0;

    @SerialEntry
    public double positionTolerance = 0.1;

    @SerialEntry
    public int moveStepDelay = 1;

    @SerialEntry
    public int afterArriveDelay = 1;

    @SerialEntry
    public int afterGiveItemDelay = 1;

    @SerialEntry
    public int afterPlaceDelay = 1;

    @SerialEntry
    public PlacementStrategyType placementStrategyType = PlacementStrategyType.NEXT_AVAILABLE;

    @SerialEntry
    public boolean enableCodeClientServer = false;

    @SerialEntry
    public int codeClientServerPort = 31375;

    public TemplatePlacerConfig getTemplatePlacerConfig() {
        return new TemplatePlacerConfig(
                maxMoveDistance,
                positionTolerance,
                moveStepDelay,
                afterArriveDelay,
                afterGiveItemDelay,
                afterPlaceDelay,
                placementStrategyType.getStrategy()
        );
    }
}