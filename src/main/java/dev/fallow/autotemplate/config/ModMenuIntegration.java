package dev.fallow.autotemplate.config;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import dev.fallow.autotemplate.code.PlacementStrategy;
import dev.isxander.yacl3.api.*;
import dev.fallow.autotemplate.server.CodeClientServer;
import dev.isxander.yacl3.api.controller.BooleanControllerBuilder;
import dev.isxander.yacl3.api.controller.DoubleSliderControllerBuilder;
import dev.isxander.yacl3.api.controller.EnumControllerBuilder;
import dev.isxander.yacl3.api.controller.IntegerFieldControllerBuilder;
import dev.isxander.yacl3.api.controller.IntegerSliderControllerBuilder;
import net.minecraft.text.Text;

public class ModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parentScreen -> YetAnotherConfigLib.createBuilder()
                .title(Text.literal("AutoTemplate Options"))
                .category(ConfigCategory.createBuilder()
                        .name(Text.literal("Template Placer"))
                        .group(OptionGroup.createBuilder()
                                .name(Text.literal("Movement"))
                                .description(OptionDescription.of(Text.literal("Configure how the template placer moves between positions")))
                                .option(Option.<Double>createBuilder()
                                        .name(Text.literal("Maximum Move Distance"))
                                        .description(OptionDescription.of(Text.literal("Maximum amount of blocks to move per tick while teleporting to template positions")))
                                        .binding(
                                                10.0,
                                                () -> AutoTemplateConfig.HANDLER.instance().maxMoveDistance,
                                                newVal -> AutoTemplateConfig.HANDLER.instance().maxMoveDistance = newVal
                                        )
                                        .controller(opt -> DoubleSliderControllerBuilder.create(opt).range(0.5, 20.0).step(0.5))
                                        .build())
                                .option(Option.<Double>createBuilder()
                                        .name(Text.literal("Position Tolerance"))
                                        .description(OptionDescription.of(Text.literal("How close to the target position before considering 'arrived' (lower = more precise)")))
                                        .binding(
                                                0.1,
                                                () -> AutoTemplateConfig.HANDLER.instance().positionTolerance,
                                                newVal -> AutoTemplateConfig.HANDLER.instance().positionTolerance = newVal
                                        )
                                        .controller(opt -> DoubleSliderControllerBuilder.create(opt).range(0.01, 5.0).step(0.01))
                                        .build())
                                .option(Option.<Integer>createBuilder()
                                        .name(Text.literal("Move Step Delay"))
                                        .description(OptionDescription.of(Text.literal("Ticks to wait between each movement step (lower = faster)")))
                                        .binding(
                                                1,
                                                () -> AutoTemplateConfig.HANDLER.instance().moveStepDelay,
                                                newVal -> AutoTemplateConfig.HANDLER.instance().moveStepDelay = newVal
                                        )
                                        .controller(opt -> IntegerSliderControllerBuilder.create(opt).range(0, 10).step(1))
                                        .build())
                                .build())
                        .group(OptionGroup.createBuilder()
                                .name(Text.literal("Placement Delays"))
                                .description(OptionDescription.of(Text.literal("Configure delays between placement steps")))
                                .option(Option.<Integer>createBuilder()
                                        .name(Text.literal("After Arrive Delay"))
                                        .description(OptionDescription.of(Text.literal("Ticks to wait after arriving at position before giving item")))
                                        .binding(
                                                1,
                                                () -> AutoTemplateConfig.HANDLER.instance().afterArriveDelay,
                                                newVal -> AutoTemplateConfig.HANDLER.instance().afterArriveDelay = newVal
                                        )
                                        .controller(opt -> IntegerSliderControllerBuilder.create(opt).range(0, 20).step(1))
                                        .build())
                                .option(Option.<Integer>createBuilder()
                                        .name(Text.literal("After Give Item Delay"))
                                        .description(OptionDescription.of(Text.literal("Ticks to wait after giving template item before placing")))
                                        .binding(
                                                1,
                                                () -> AutoTemplateConfig.HANDLER.instance().afterGiveItemDelay,
                                                newVal -> AutoTemplateConfig.HANDLER.instance().afterGiveItemDelay = newVal
                                        )
                                        .controller(opt -> IntegerSliderControllerBuilder.create(opt).range(0, 20).step(1))
                                        .build())
                                .option(Option.<Integer>createBuilder()
                                        .name(Text.literal("After Place Delay"))
                                        .description(OptionDescription.of(Text.literal("Ticks to wait after placing template before moving to next")))
                                        .binding(
                                                1,
                                                () -> AutoTemplateConfig.HANDLER.instance().afterPlaceDelay,
                                                newVal -> AutoTemplateConfig.HANDLER.instance().afterPlaceDelay = newVal
                                        )
                                        .controller(opt -> IntegerSliderControllerBuilder.create(opt).range(0, 20).step(1))
                                        .build())
                                .build())
                        .group(OptionGroup.createBuilder()
                                .name(Text.literal("Placement Strategy"))
                                .description(OptionDescription.of(Text.literal("How templates are positioned on the plot")))
                                .option(Option.<PlacementStrategy>createBuilder()
                                        .name(Text.literal("Strategy"))
                                        .description(OptionDescription.of(Text.literal(
                                                "FIXED_GRID: Place at fixed positions based on index\n" +
                                                "NEXT_AVAILABLE: Find next empty position by checking for blocks"
                                        )))
                                        .binding(
                                                PlacementStrategy.NEXT_AVAILABLE,
                                                () -> AutoTemplateConfig.HANDLER.instance().placementStrategy,
                                                newVal -> AutoTemplateConfig.HANDLER.instance().placementStrategy = newVal
                                        )
                                        .controller(opt -> EnumControllerBuilder.create(opt).enumClass(PlacementStrategy.class))
                                        .build())
                                .build())
                        .build())
                .category(ConfigCategory.createBuilder()
                        .name(Text.literal("ItemAPI Server"))
                        .group(OptionGroup.createBuilder()
                                .name(Text.literal("Server Settings"))
                                .description(OptionDescription.of(Text.literal("WebSocket server for CodeClient API compatibility (Recode, etc.)")))
                                .option(Option.<Boolean>createBuilder()
                                        .name(Text.literal("Enable Server"))
                                        .description(OptionDescription.of(Text.literal("Enable WebSocket server for remote template placement. Requires restart.")))
                                        .binding(
                                                false,
                                                () -> AutoTemplateConfig.HANDLER.instance().enableCodeClientServer,
                                                newVal -> {
                                                    AutoTemplateConfig.HANDLER.instance().enableCodeClientServer = newVal;
                                                    if (newVal) {
                                                        CodeClientServer.startServer();
                                                    } else {
                                                        CodeClientServer.stopServer();
                                                    }
                                                }
                                        )
                                        .controller(BooleanControllerBuilder::create)
                                        .build())
                                .option(Option.<Integer>createBuilder()
                                        .name(Text.literal("Server Port"))
                                        .description(OptionDescription.of(Text.literal("Port for the WebSocket server. Change requires server restart.")))
                                        .binding(
                                                31375,
                                                () -> AutoTemplateConfig.HANDLER.instance().codeClientServerPort,
                                                newVal -> {
                                                    AutoTemplateConfig.HANDLER.instance().codeClientServerPort = newVal;
                                                    if (AutoTemplateConfig.HANDLER.instance().enableCodeClientServer) {
                                                        CodeClientServer.restartServer();
                                                    }
                                                }
                                        )
                                        .controller(opt -> IntegerFieldControllerBuilder.create(opt).range(1024, 65535).formatValue((value) -> Text.of(value.toString())))
                                        .build())
                                .build())
                        .build())
                .save(AutoTemplateConfig.HANDLER::save)
                .build()
                .generateScreen(parentScreen);
    }
}
