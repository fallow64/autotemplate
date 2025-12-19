package dev.fallow.autotemplate;

import dev.dfonline.flint.FlintAPI;
import dev.dfonline.flint.feature.impl.CommandSenderFeature;
import dev.fallow.autotemplate.config.AutoTemplateConfig;
import dev.fallow.autotemplate.features.ClearPlotFeature;
import dev.fallow.autotemplate.features.MainCommandFeature;
import dev.fallow.autotemplate.server.CodeClientServer;
import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Main entry point for the AutoTemplate mod.
 */
public class AutoTemplateClient implements ClientModInitializer {
    public static final String MOD_ID = "autotemplate";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        // setup YACL
        AutoTemplateConfig.HANDLER.load();

        // register FlintAPI stuff
        FlintAPI.confirmLocationWithLocate();
        FlintAPI.registerFeature(new MainCommandFeature());
        FlintAPI.registerFeature(new ClearPlotFeature());
        FlintAPI.registerFeature(new CommandSenderFeature());

        // Start CodeClient server if enabled
        if (AutoTemplateConfig.HANDLER.instance().enableCodeClientServer) {
            CodeClientServer.startServer();
        }
    }

}