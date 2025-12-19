package dev.fallow.autotemplate.features;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import dev.dfonline.flint.Flint;
import dev.dfonline.flint.User;
import dev.dfonline.flint.feature.trait.CommandFeature;
import dev.dfonline.flint.hypercube.Mode;
import dev.dfonline.flint.hypercube.Plot;
import dev.dfonline.flint.util.message.impl.prefix.ErrorMessage;
import dev.dfonline.flint.util.message.impl.prefix.InfoMessage;
import dev.fallow.autotemplate.config.AutoTemplateConfig;
import dev.fallow.autotemplate.template.TemplatePlacer;
import dev.fallow.autotemplate.template.TemplatePlacerConfig;
import dev.fallow.autotemplate.util.TemplateUtil;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Vec3i;

import java.util.List;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

/**
 * Client-side command for automated template placement.
 * Provides subcommands for placing templates and clearing plots.
 */
public class MainCommandFeature implements CommandFeature {

    @Override
    public String commandName() {
        return "autotemplate";
    }

    @Override
    public LiteralArgumentBuilder<FabricClientCommandSource> createCommand(LiteralArgumentBuilder<FabricClientCommandSource> builder, CommandRegistryAccess ctx) {
        return builder
                .executes(this::showUsage)
                .then(literal("inv").executes(this::runInventory))
                .then(literal("hand").executes(this::runHand))
                .then(literal("abort").executes(context -> {
                    if (TemplatePlacer.Runner.isRunning()) {
                        TemplatePlacer.Runner.abort();
                        return 0;
                    } else {
                        Flint.getUser().sendMessage(new ErrorMessage("No template placement in progress."));
                        return 1;
                    }
                }))
                .then(literal("plot").then(literal("clear").executes(context -> {
                    if (ClearPlotFeature.isRunning()) {
                        Flint.getUser().sendMessage(new ErrorMessage("Plot clear already in progress."));
                        return 1;
                    }
                    ClearPlotFeature.start(() -> Flint.getUser().sendMessage(new InfoMessage("Plot successfully cleared!")));
                    return 0;
                })));
    }

    private int showUsage(CommandContext<FabricClientCommandSource> context) {
        User user = Flint.getUser();
        user.sendMessage(new InfoMessage("Usage:"));
        user.sendMessage(new InfoMessage("  /autotemplate inv - Place all templates from inventory"));
        user.sendMessage(new InfoMessage("  /autotemplate hand - Place template(s) from hand"));
        user.sendMessage(new InfoMessage("  /autotemplate abort - Cancel current placement session"));
        user.sendMessage(new InfoMessage("  /autotemplate plot clear - Clear the current plot"));
        return 0;
    }

    private int runInventory(CommandContext<FabricClientCommandSource> context) {
        User user = Flint.getUser();

        List<ItemStack> templates = TemplateUtil.filterTemplates(user.getPlayer().getInventory().getMainStacks());

        return placeTemplates(user, templates);
    }

    private int runHand(CommandContext<FabricClientCommandSource> context) {
        User user = Flint.getUser();

        ItemStack heldItem = user.getPlayer().getMainHandStack();
        if (heldItem.isEmpty()) {
            user.sendMessage(new ErrorMessage("You must be holding a container item."));
            return 1;
        }

        List<ItemStack> templates = TemplateUtil.getTemplatesFromPotentialContainer(heldItem);
        if (templates.isEmpty()) {
            user.sendMessage(new ErrorMessage("No templates found in the held container."));
            return 1;
        }

        return placeTemplates(user, templates);
    }

    private int placeTemplates(User user, List<ItemStack> templates) {
        // ensure /locate is ran
        Plot plot = user.getPlot();
        if (plot == null) {
            user.sendMessage(new ErrorMessage("You are not currently in a plot."));
            return 1;
        }

        // ensure player is in dev mode
        if (user.getMode() != Mode.DEV) {
            user.sendMessage(new ErrorMessage("You must be in dev mode to perform this action."));
            return 1;
        }

        Vec3i origin = plot.getDevOrigin();
        TemplatePlacerConfig config = AutoTemplateConfig.HANDLER.instance().getTemplatePlacerConfig();
        TemplatePlacer placer = new TemplatePlacer(origin, templates, config);
        try {
            placer.run();
        } catch (Exception e) {
            user.sendMessage(new ErrorMessage("An unknown exception occurred while placing templates."));
            return 1;
        }

        return 0;
    }

}
